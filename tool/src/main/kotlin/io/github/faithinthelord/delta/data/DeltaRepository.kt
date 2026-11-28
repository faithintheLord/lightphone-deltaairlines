package io.github.faithinthelord.delta.data

import io.github.faithinthelord.delta.DeltaApp
import io.github.faithinthelord.delta.domain.Session
import kotlinx.coroutines.flow.first

class DeltaRepository(
    private val app: DeltaApp,
    private val preferences: DeltaPreferences,
) {
    suspend fun gateway(): DeltaGateway {
        val base = preferences.apiBaseUrl.first()
        return app.gateway(base)
    }

    suspend fun session(): Session? = preferences.session.first()

    suspend fun saveSession(session: Session) = preferences.saveSession(session)

    suspend fun clearSession() = preferences.clearSession()
}