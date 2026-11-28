package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.domain.BagOffer
import io.github.faithinthelord.delta.domain.BagSelection
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.FlightSegment
import io.github.faithinthelord.delta.domain.PaymentLine
import io.github.faithinthelord.delta.domain.PaymentQuote
import io.github.faithinthelord.delta.domain.SeatCell
import io.github.faithinthelord.delta.domain.SeatMap
import io.github.faithinthelord.delta.domain.SeatRow
import io.github.faithinthelord.delta.domain.Session
import io.github.faithinthelord.delta.domain.Trip
import io.github.faithinthelord.delta.domain.UpgradeOffer
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequest(val skymilesNumber: String, val password: String)

@Serializable
internal data class SelectUpgradeRequest(val offerId: String)

@Serializable
internal data class SelectSeatRequest(val seatCode: String)

@Serializable
internal data class BagCountRequest(val count: Int)

@Serializable
internal data class PayRequest(val quoteId: String)

@Serializable
internal data class CheckInDraftDto(
    val tripId: String,
    val upgradeId: String? = null,
    val seatCode: String? = null,
    val bagCount: Int = 0,
    val paymentQuoteId: String? = null,
) {
    fun toDomain() = CheckInDraft(tripId, upgradeId, seatCode, bagCount, paymentQuoteId)

    companion object {
        fun fromDomain(draft: CheckInDraft) = CheckInDraftDto(
            tripId = draft.tripId,
            upgradeId = draft.upgradeId,
            seatCode = draft.seatCode,
            bagCount = draft.bagCount,
            paymentQuoteId = draft.paymentQuoteId,
        )
    }
}

@Serializable
internal data class SessionDto(
    val token: String,
    val skymilesMasked: String,
    val displayName: String,
    val medallionTier: String,
) {
    fun toDomain() = Session(token, skymilesMasked, displayName, medallionTier)
}

@Serializable
internal data class TripsResponse(val trips: List<TripDto>)

@Serializable
internal data class TripDto(
    val id: String,
    val confirmationCode: String,
    val flights: List<FlightDto>,
    val checkInEligible: Boolean,
    val checkInComplete: Boolean,
) {
    fun toDomain() = Trip(
        id = id,
        confirmationCode = confirmationCode,
        flights = flights.map { it.toDomain() },
        checkInEligible = checkInEligible,
        checkInComplete = checkInComplete,
    )
}

@Serializable
internal data class FlightDto(
    val id: String,
    val origin: String,
    val destination: String,
    val departLocal: String,
    val arriveLocal: String,
    val flightNumber: String,
    val aircraft: String,
) {
    fun toDomain() = FlightSegment(id, origin, destination, departLocal, arriveLocal, flightNumber, aircraft)
}

@Serializable
internal data class UpgradesResponse(val offers: List<UpgradeDto>)

@Serializable
internal data class UpgradeDto(
    val id: String,
    val cabin: String,
    val priceCents: Int,
    val currency: String,
) {
    fun toDomain() = UpgradeOffer(id, cabin, priceCents, currency)
}

@Serializable
internal data class SeatMapDto(val rows: List<SeatRowDto>) {
    fun toDomain() = SeatMap(rows.map { it.toDomain() })
}

@Serializable
internal data class SeatRowDto(val rowNumber: Int, val seats: List<SeatDto>) {
    fun toDomain() = SeatRow(rowNumber, seats.map { it.toDomain() })
}

@Serializable
internal data class SeatDto(
    val code: String,
    val state: String,
    val premiumCents: Int = 0,
) {
    fun toDomain(): SeatCell = when (state) {
        "current" -> SeatCell.Current(code)
        "taken" -> SeatCell.Taken(code)
        else -> SeatCell.Available(code, premiumCents)
    }
}

@Serializable
internal data class BagSelectionDto(
    val count: Int,
    val offers: List<BagOfferDto>,
    val totalCents: Int,
) {
    fun toDomain() = BagSelection(count, offers.map { it.toDomain() }, totalCents)
}

@Serializable
internal data class BagOfferDto(val index: Int, val label: String, val priceCents: Int) {
    fun toDomain() = BagOffer(index, label, priceCents)
}

@Serializable
internal data class PaymentQuoteDto(
    val id: String,
    val lines: List<PaymentLineDto>,
    val totalCents: Int,
    val cardLast4: String,
) {
    fun toDomain() = PaymentQuote(id, lines.map { it.toDomain() }, totalCents, cardLast4)
}

@Serializable
internal data class PaymentLineDto(val description: String, val amountCents: Int) {
    fun toDomain() = PaymentLine(description, amountCents)
}

@Serializable
internal data class BoardingPassDto(
    val confirmation: String,
    val passenger: String,
    val flightNumber: String,
    val origin: String,
    val destination: String,
    val seat: String,
    val zone: String,
    val gate: String,
    val boardingTime: String,
    val barcodePayload: String,
) {
    fun toDomain() = BoardingPass(
        confirmation, passenger, flightNumber, origin, destination,
        seat, zone, gate, boardingTime, barcodePayload,
    )
}