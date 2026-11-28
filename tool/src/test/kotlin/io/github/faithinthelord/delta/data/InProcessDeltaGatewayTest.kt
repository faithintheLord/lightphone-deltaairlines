package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.domain.CheckInDraft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InProcessDeltaGatewayTest {
    private val gateway = InProcessDeltaGateway()

    @Test
    fun demoLoginAndFullCheckIn() = kotlinx.coroutines.runBlocking {
        val session = gateway.login(InProcessDeltaGateway.DEMO_SKYMILES, InProcessDeltaGateway.DEMO_PASSWORD).getOrThrow()
        val trip = gateway.listTrips(session).getOrThrow().single()
        gateway.selectUpgrade(session, trip.id, "up-comfort").getOrThrow()
        gateway.selectSeat(session, trip.id, "22A").getOrThrow()
        gateway.bagOffers(session, trip.id, 2).getOrThrow()
        val draft = CheckInDraft(
            tripId = trip.id,
            upgradeId = "up-comfort",
            seatCode = "22A",
            bagCount = 2,
        )
        val quote = gateway.buildPaymentQuote(session, trip.id, draft).getOrThrow()
        assertTrue(quote.totalCents > 0)
        gateway.pay(session, trip.id, quote.id).getOrThrow()
        val paidDraft = draft.copy(paymentQuoteId = quote.id)
        val pass = gateway.completeCheckIn(session, trip.id, paidDraft).getOrThrow()
        assertEquals("22A", pass.seat)
        assertTrue(pass.barcodePayload.isNotBlank())
        val fetched = gateway.getBoardingPass(session, trip.id).getOrThrow()
        assertEquals(pass.barcodePayload, fetched.barcodePayload)
        val updated = gateway.getTrip(session, trip.id).getOrThrow()
        assertTrue(updated.checkInComplete)
    }

    @Test
    fun completeCheckInRequiresPaymentWhenQuoted() = kotlinx.coroutines.runBlocking {
        val session = gateway.login(InProcessDeltaGateway.DEMO_SKYMILES, InProcessDeltaGateway.DEMO_PASSWORD).getOrThrow()
        val trip = gateway.listTrips(session).getOrThrow().single()
        gateway.selectUpgrade(session, trip.id, "up-first").getOrThrow()
        val draft = CheckInDraft(tripId = trip.id, upgradeId = "up-first", seatCode = "24A", bagCount = 0)
        val quote = gateway.buildPaymentQuote(session, trip.id, draft).getOrThrow()
        assertTrue(quote.totalCents > 0)
        val unpaid = gateway.completeCheckIn(session, trip.id, draft.copy(paymentQuoteId = quote.id))
        assertTrue(unpaid.isFailure)
    }
}
