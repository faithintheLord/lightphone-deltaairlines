package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.domain.BagOffer
import io.github.faithinthelord.delta.domain.BagSelection
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.DeltaError
import io.github.faithinthelord.delta.domain.userMessage
import io.github.faithinthelord.delta.domain.FlightSegment
import io.github.faithinthelord.delta.domain.PaymentLine
import io.github.faithinthelord.delta.domain.PaymentQuote
import io.github.faithinthelord.delta.domain.SeatCell
import io.github.faithinthelord.delta.domain.SeatMap
import io.github.faithinthelord.delta.domain.SeatRow
import io.github.faithinthelord.delta.domain.Session
import io.github.faithinthelord.delta.domain.Trip
import io.github.faithinthelord.delta.domain.UpgradeOffer

class InProcessDeltaGateway : DeltaGateway {
    private val sessions = mutableMapOf<String, Session>()
    private val upgrades = mutableMapOf<String, String>()
    private val seats = mutableMapOf<String, String>()
    private val bags = mutableMapOf<String, Int>()
    private val quotes = mutableMapOf<String, PaymentQuote>()
    private val paid = mutableSetOf<String>()
    private val checkedIn = mutableSetOf<String>()
    private val boardingPasses = mutableMapOf<String, BoardingPass>()

    override suspend fun login(skymilesNumber: String, password: String): Result<Session> {
        if (skymilesNumber != DEMO_SKYMILES || password != DEMO_PASSWORD) {
            return Result.failure(IllegalStateException(DeltaError.InvalidCredentials.userMessage()))
        }
        val token = "demo-${skymilesNumber.takeLast(4)}"
        val session = Session(
            token = token,
            skymilesMasked = "••••${skymilesNumber.takeLast(4)}",
            displayName = "Alex Morgan",
            medallionTier = "Gold Medallion",
        )
        sessions[token] = session
        return Result.success(session)
    }

    override suspend fun listTrips(session: Session): Result<List<Trip>> =
        Result.success(listOf(demoTrip(session)))

    override suspend fun getTrip(session: Session, tripId: String): Result<Trip> {
        val trip = demoTrip(session).takeIf { it.id == tripId }
            ?: return Result.failure(IllegalStateException("Trip not found"))
        val complete = checkedIn.contains(tripId)
        return Result.success(trip.copy(checkInComplete = complete, checkInEligible = !complete))
    }

    override suspend fun listUpgrades(session: Session, tripId: String): Result<List<UpgradeOffer>> =
        requireTrip(tripId).map {
            listOf(
                UpgradeOffer("up-comfort", "Delta Comfort+", 8_900, "USD"),
                UpgradeOffer("up-first", "First Class", 29_900, "USD"),
            )
        }

    override suspend fun selectUpgrade(session: Session, tripId: String, offerId: String): Result<Unit> =
        requireTrip(tripId).map {
            upgrades[tripId] = offerId
        }

    override suspend fun seatMap(session: Session, tripId: String): Result<SeatMap> = requireTrip(tripId).map {
        val current = seats[tripId] ?: "24A"
        val rows = (20..28).map { row ->
            val letters = listOf("A", "B", "C", "D", "E", "F")
            SeatRow(
                rowNumber = row,
                seats = letters.map { letter ->
                    val code = "$row$letter"
                    when {
                        code == current -> SeatCell.Current(code)
                        code in TAKEN_SEATS -> SeatCell.Taken(code)
                        letter in listOf("A", "F") -> SeatCell.Available(code, premiumCents = 2_500)
                        else -> SeatCell.Available(code, premiumCents = 0)
                    }
                },
            )
        }
        SeatMap(rows)
    }

    override suspend fun selectSeat(session: Session, tripId: String, seatCode: String): Result<Unit> =
        requireTrip(tripId).mapCatching {
            if (seatCode in TAKEN_SEATS) {
                error(DeltaError.SeatTaken.userMessage())
            }
            seats[tripId] = seatCode
        }

    override suspend fun bagOffers(session: Session, tripId: String, count: Int): Result<BagSelection> =
        requireTrip(tripId).map {
            val clamped = count.coerceIn(0, 3)
            bags[tripId] = clamped
            val offers = listOf(
                BagOffer(1, "First bag", 0),
                BagOffer(2, "Second bag", 3_500),
                BagOffer(3, "Third bag", 4_500),
            )
            val total = when (clamped) {
                0 -> 0
                1 -> 0
                2 -> 3_500
                else -> 3_500 + 4_500
            }
            BagSelection(clamped, offers, total)
        }

    override suspend fun buildPaymentQuote(
        session: Session,
        tripId: String,
        draft: CheckInDraft,
    ): Result<PaymentQuote> = requireTrip(tripId).map {
        val lines = mutableListOf<PaymentLine>()
        val upgrade = draft.upgradeId?.let { id ->
            when (id) {
                "up-comfort" -> PaymentLine("Comfort+ upgrade", 8_900)
                "up-first" -> PaymentLine("First Class upgrade", 29_900)
                else -> null
            }
        }
        if (upgrade != null) lines += upgrade
        val seatCode = draft.seatCode ?: seats[tripId] ?: "24A"
        if (seatCode.endsWith("A") || seatCode.endsWith("F")) {
            lines += PaymentLine("Preferred seat $seatCode", 2_500)
        }
        val bagTotal = bags[tripId] ?: draft.bagCount.let { c ->
            when {
                c <= 1 -> 0
                c == 2 -> 3_500
                else -> 8_000
            }
        }
        if (bagTotal > 0) lines += PaymentLine("Checked bags", bagTotal)
        val total = lines.sumOf { it.amountCents }
        val id = "quote-$tripId-${lines.size}-$total"
        PaymentQuote(id, lines, total, "4242").also { quotes[it.id] = it }
    }

    override suspend fun pay(session: Session, tripId: String, quoteId: String): Result<Unit> =
        requireTrip(tripId).mapCatching {
            val quote = quotes[quoteId]
                ?: error(DeltaError.Message("Unknown payment quote.").userMessage())
            if (quote.totalCents <= 0) return@mapCatching
            paid += quoteId
        }

    override suspend fun completeCheckIn(
        session: Session,
        tripId: String,
        draft: CheckInDraft,
    ): Result<BoardingPass> = requireTrip(tripId).mapCatching {
        val quoteId = draft.paymentQuoteId
        val quote = quoteId?.let { quotes[it] }
        if (quote != null && quote.totalCents > 0 && quoteId !in paid) {
            error(DeltaError.PaymentDeclined.userMessage())
        }
        checkedIn += tripId
        val seat = draft.seatCode ?: seats[tripId] ?: "24A"
        BoardingPass(
            confirmation = DEMO_CONFIRMATION,
            passenger = session.displayName,
            flightNumber = "DL 1042",
            origin = "ATL",
            destination = "LAX",
            seat = seat,
            zone = "1",
            gate = "B12",
            boardingTime = "6:45 AM",
            barcodePayload = "M1MORGAN/ALEX       EABC123 ATLLAXDL 0104214${seat}0001",
        ).also { boardingPasses[tripId] = it }
    }

    override suspend fun getBoardingPass(session: Session, tripId: String): Result<BoardingPass> =
        requireTrip(tripId).mapCatching {
            boardingPasses[tripId]
                ?: error(DeltaError.NotEligible.userMessage())
        }

    private fun requireTrip(tripId: String): Result<Unit> =
        if (tripId == DEMO_TRIP_ID) Result.success(Unit)
        else Result.failure(IllegalStateException("Trip not found"))

    private fun demoTrip(session: Session): Trip {
        val complete = checkedIn.contains(DEMO_TRIP_ID)
        return Trip(
            id = DEMO_TRIP_ID,
            confirmationCode = DEMO_CONFIRMATION,
            flights = listOf(
                FlightSegment(
                    id = "seg-1",
                    origin = "Atlanta (ATL)",
                    destination = "Los Angeles (LAX)",
                    departLocal = "Fri 7:30 AM",
                    arriveLocal = "Fri 9:15 AM PT",
                    flightNumber = "DL 1042",
                    aircraft = "A321",
                ),
            ),
            checkInEligible = !complete,
            checkInComplete = complete,
        )
    }

    companion object {
        const val DEMO_SKYMILES = "1234567890"
        const val DEMO_PASSWORD = "demo"
        const val DEMO_TRIP_ID = "trip-demo-atl-lax"
        const val DEMO_CONFIRMATION = "ABC123"

        private val TAKEN_SEATS = setOf("22B", "23C", "25D", "26E")
    }
}