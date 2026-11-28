package io.github.faithinthelord.delta

import io.github.faithinthelord.delta.data.ApiBaseUrl
import io.github.faithinthelord.delta.data.DeltaGateway
import io.github.faithinthelord.delta.data.DeltaPreferences
import io.github.faithinthelord.delta.data.HttpDeltaGateway
import io.github.faithinthelord.delta.data.InProcessDeltaGateway
import io.github.faithinthelord.delta.domain.BoardingPass
import io.github.faithinthelord.delta.domain.CheckInDraft
import io.github.faithinthelord.delta.domain.PaymentQuote
import io.github.faithinthelord.delta.domain.Session

class DeltaApp private constructor(
    val preferences: DeltaPreferences,
    private val demoGateway: InProcessDeltaGateway,
) {
  var activeTripId: String? = null
    var checkInDraft: CheckInDraft? = null
    var pendingQuote: PaymentQuote? = null
    var boardingPass: BoardingPass? = null

    suspend fun gateway(apiBase: String): DeltaGateway {
        val normalized = ApiBaseUrl.normalize(apiBase).getOrThrow()
        return if (normalized.isBlank()) demoGateway else HttpDeltaGateway(normalized)
    }

    fun resetCheckIn(tripId: String) {
        activeTripId = tripId
        checkInDraft = CheckInDraft(tripId = tripId)
        pendingQuote = null
        boardingPass = null
    }

    fun clearInMemorySession() {
        activeTripId = null
        checkInDraft = null
        pendingQuote = null
        boardingPass = null
    }

    companion object {
        @Volatile
        private var instance: DeltaApp? = null

        fun get(): DeltaApp = instance ?: error("DeltaApp not initialized")

        fun ensureInitialized(preferences: DeltaPreferences): DeltaApp =
            instance ?: synchronized(this) {
                instance ?: DeltaApp(preferences, InProcessDeltaGateway()).also { instance = it }
            }

    }
}