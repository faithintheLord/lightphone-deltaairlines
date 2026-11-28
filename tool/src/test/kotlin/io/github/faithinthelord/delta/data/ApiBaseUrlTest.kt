package io.github.faithinthelord.delta.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiBaseUrlTest {
    @Test
    fun blankMeansDemo() {
        assertEquals("", ApiBaseUrl.normalize("  ").getOrThrow())
    }

    @Test
    fun httpsAllowed() {
        assertEquals(
            "https://proxy.example/v1",
            ApiBaseUrl.normalize("https://proxy.example/v1/").getOrThrow(),
        )
    }

    @Test
    fun loopbackHttpAllowed() {
        assertEquals("http://127.0.0.1:8080", ApiBaseUrl.normalize("http://127.0.0.1:8080").getOrThrow())
        assertEquals("http://localhost:9000", ApiBaseUrl.normalize("http://localhost:9000").getOrThrow())
    }

    @Test
    fun remoteHttpRejected() {
        val result = ApiBaseUrl.normalize("http://evil.example/v1")
        assertTrue(result.isFailure)
    }
}
