package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.domain.BagSelection
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.PaymentQuote
import io.github.faithinthelord.delta.domain.SeatMap
import io.github.faithinthelord.delta.domain.Session
import io.github.faithinthelord.delta.domain.Trip
import io.github.faithinthelord.delta.domain.UpgradeOffer

interface DeltaGateway {
    suspend fun login(skymilesNumber: String, password: String): Result<Session>

    suspend fun listTrips(session: Session): Result<List<Trip>>

    suspend fun getTrip(session: Session, tripId: String): Result<Trip>

    suspend fun listUpgrades(session: Session, tripId: String): Result<List<UpgradeOffer>>

    suspend fun selectUpgrade(session: Session, tripId: String, offerId: String): Result<Unit>

    suspend fun seatMap(session: Session, tripId: String): Result<SeatMap>

    suspend fun selectSeat(session: Session, tripId: String, seatCode: String): Result<Unit>

    suspend fun bagOffers(session: Session, tripId: String, count: Int): Result<BagSelection>

    suspend fun buildPaymentQuote(session: Session, tripId: String, draft: CheckInDraft): Result<PaymentQuote>

    suspend fun pay(session: Session, tripId: String, quoteId: String): Result<Unit>

    suspend fun completeCheckIn(session: Session, tripId: String, draft: CheckInDraft): Result<BoardingPass>

    suspend fun getBoardingPass(session: Session, tripId: String): Result<BoardingPass>
}