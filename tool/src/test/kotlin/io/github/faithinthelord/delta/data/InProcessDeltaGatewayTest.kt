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
        val pass = gateway.completeCheckIn(session, trip.id, draft.copy(paymentQuoteId = quote.id)).getOrThrow()
        assertEquals("22A", pass.seat)
        assertTrue(pass.barcodePayload.isNotBlank())
        val updated = gateway.getTrip(session, trip.id).getOrThrow()
        assertTrue(updated.checkInComplete)
    }
}