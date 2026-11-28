package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.domain.BagSelection
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.DeltaError
import io.github.faithinthelord.delta.domain.PaymentQuote
import io.github.faithinthelord.delta.domain.SeatMap
import io.github.faithinthelord.delta.domain.Session
import io.github.faithinthelord.delta.domain.Trip
import io.github.faithinthelord.delta.domain.UpgradeOffer
import io.github.faithinthelord.delta.domain.userMessage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class HttpDeltaGateway(
    private val baseUrl: String,
    client: OkHttpClient? = null,
) : DeltaGateway {
    private val json = Json { ignoreUnknownKeys = true }
    private val http = client ?: OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        // Do not follow redirects: Authorization must not be replayed onto another host.
        .followRedirects(false)
        .followSslRedirects(false)
        .build()
    private val media = "application/json".toMediaType()
    private val root = ApiBaseUrl.normalize(baseUrl).getOrThrow()

    override suspend fun login(skymilesNumber: String, password: String): Result<Session> =
        postUnauth("/v1/login", json.encodeToString(LoginRequest(skymilesNumber, password))) {
            json.decodeFromString<SessionDto>(it).toDomain()
        }

    override suspend fun listTrips(session: Session): Result<List<Trip>> =
        get("/v1/trips", session) { json.decodeFromString<TripsResponse>(it).trips.map { t -> t.toDomain() } }

    override suspend fun getTrip(session: Session, tripId: String): Result<Trip> =
        get("/v1/trips/$tripId", session) { json.decodeFromString<TripDto>(it).toDomain() }

    override suspend fun listUpgrades(session: Session, tripId: String): Result<List<UpgradeOffer>> =
        get("/v1/trips/$tripId/upgrades", session) {
            json.decodeFromString<UpgradesResponse>(it).offers.map { o -> o.toDomain() }
        }

    override suspend fun selectUpgrade(session: Session, tripId: String, offerId: String): Result<Unit> =
        postAuthEmpty(session, "/v1/trips/$tripId/upgrades", json.encodeToString(SelectUpgradeRequest(offerId)))

    override suspend fun seatMap(session: Session, tripId: String): Result<SeatMap> =
        get("/v1/trips/$tripId/seats", session) { json.decodeFromString<SeatMapDto>(it).toDomain() }

    override suspend fun selectSeat(session: Session, tripId: String, seatCode: String): Result<Unit> =
        postAuthEmpty(session, "/v1/trips/$tripId/seats", json.encodeToString(SelectSeatRequest(seatCode)))

    override suspend fun bagOffers(session: Session, tripId: String, count: Int): Result<BagSelection> =
        postAuth(session, "/v1/trips/$tripId/bags", json.encodeToString(BagCountRequest(count))) {
            json.decodeFromString<BagSelectionDto>(it).toDomain()
        }

    override suspend fun buildPaymentQuote(
        session: Session,
        tripId: String,
        draft: CheckInDraft,
    ): Result<PaymentQuote> = postAuth(
        session,
        "/v1/trips/$tripId/payment-quote",
        json.encodeToString(CheckInDraftDto.fromDomain(draft)),
    ) { json.decodeFromString<PaymentQuoteDto>(it).toDomain() }

    override suspend fun pay(session: Session, tripId: String, quoteId: String): Result<Unit> =
        postAuthEmpty(session, "/v1/trips/$tripId/pay", json.encodeToString(PayRequest(quoteId)))

    override suspend fun completeCheckIn(
        session: Session,
        tripId: String,
        draft: CheckInDraft,
    ): Result<BoardingPass> = postAuth(
        session,
        "/v1/trips/$tripId/check-in",
        json.encodeToString(CheckInDraftDto.fromDomain(draft)),
    ) { json.decodeFromString<BoardingPassDto>(it).toDomain() }

    override suspend fun getBoardingPass(session: Session, tripId: String): Result<BoardingPass> =
        get("/v1/trips/$tripId/boarding-pass", session) {
            json.decodeFromString<BoardingPassDto>(it).toDomain()
        }

    private inline fun <T> get(path: String, session: Session, crossinline parse: (String) -> T): Result<T> =
        runCatching {
            val request = Request.Builder()
                .url(url(path))
                .header("Authorization", "Bearer ${session.token}")
                .get()
                .build()
            decode(request, parse)
        }

    private inline fun <T> postUnauth(path: String, body: String, crossinline parse: (String) -> T): Result<T> =
        runCatching {
            val request = Request.Builder()
                .url(url(path))
                .post(body.toRequestBody(media))
                .build()
            decode(request, parse)
        }

    private inline fun <T> postAuth(
        session: Session,
        path: String,
        body: String,
        crossinline parse: (String) -> T,
    ): Result<T> = runCatching {
        val request = Request.Builder()
            .url(url(path))
            .header("Authorization", "Bearer ${session.token}")
            .post(body.toRequestBody(media))
            .build()
        decodeBody(request, parse)
    }

    private fun postAuthEmpty(session: Session, path: String, body: String): Result<Unit> = runCatching {
        val request = Request.Builder()
            .url(url(path))
            .header("Authorization", "Bearer ${session.token}")
            .post(body.toRequestBody(media))
            .build()
        ensureSuccess(request)
    }

    private inline fun <T> decodeBody(request: Request, parse: (String) -> T): T {
        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(DeltaError.Gateway(response.code, body).userMessage())
            }
            return parse(body)
        }
    }

    private fun ensureSuccess(request: Request) {
        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException(DeltaError.Gateway(response.code, body).userMessage())
            }
        }
    }

    private inline fun <T> decode(request: Request, parse: (String) -> T): T = decodeBody(request, parse)

    private fun url(path: String) = "$root$path"
}