package io.github.faithinthelord.delta.domain

data class Session(
    val token: String,
    val skymilesMasked: String,
    val displayName: String,
    val medallionTier: String,
)

data class Trip(
    val id: String,
    val confirmationCode: String,
    val flights: List<FlightSegment>,
    val checkInEligible: Boolean,
    val checkInComplete: Boolean,
)

data class FlightSegment(
    val id: String,
    val origin: String,
    val destination: String,
    val departLocal: String,
    val arriveLocal: String,
    val flightNumber: String,
    val aircraft: String,
)

data class UpgradeOffer(
    val id: String,
    val cabin: String,
    val priceCents: Int,
    val currency: String,
)

data class SeatMap(
    val rows: List<SeatRow>,
)

data class SeatRow(
    val rowNumber: Int,
    val seats: List<SeatCell>,
)

sealed interface SeatCell {
    val code: String

    data class Available(override val code: String, val premiumCents: Int) : SeatCell

    data class Taken(override val code: String) : SeatCell

    data class Current(override val code: String) : SeatCell
}

data class BagOffer(
    val index: Int,
    val label: String,
    val priceCents: Int,
)

data class BagSelection(
    val count: Int,
    val offers: List<BagOffer>,
    val totalCents: Int,
)

data class PaymentQuote(
    val id: String,
    val lines: List<PaymentLine>,
    val totalCents: Int,
    val cardLast4: String,
)

data class PaymentLine(
    val description: String,
    val amountCents: Int,
)

data class BoardingPass(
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
)

data class CheckInDraft(
    val tripId: String,
    val upgradeId: String? = null,
    val seatCode: String? = null,
    val bagCount: Int = 0,
    val paymentQuoteId: String? = null,
) {
    fun needsPayment(upgradePrice: Int, seatPremium: Int, bagTotal: Int): Boolean =
        upgradePrice + seatPremium + bagTotal > 0
}