package io.github.faithinthelord.delta.data

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Accepts blank (demo backend), https:// hosts, or http:// loopback only.
 * Rejects other cleartext hosts so SkyMiles passwords and bearer tokens never leave over LAN HTTP.
 */
object ApiBaseUrl {
    fun normalize(raw: String): Result<String> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return Result.success("")
        val url = trimmed.toHttpUrlOrNull()
            ?: return Result.failure(IllegalArgumentException("API base must be a valid http(s) URL."))
        return when {
            url.scheme.equals("https", ignoreCase = true) ->
                Result.success(trimmed.trimEnd('/'))
            url.scheme.equals("http", ignoreCase = true) && isLoopback(url.host) ->
                Result.success(trimmed.trimEnd('/'))
            url.scheme.equals("http", ignoreCase = true) ->
                Result.failure(
                    IllegalArgumentException(
                        "HTTP is only allowed for localhost / 127.0.0.1. Use HTTPS for remote proxies.",
                    ),
                )
            else ->
                Result.failure(IllegalArgumentException("API base must use https (or http loopback)."))
        }
    }

    private fun isLoopback(host: String): Boolean {
        val h = host.lowercase()
        return h == "localhost" || h == "127.0.0.1" || h == "[::1]" || h == "::1"
    }
}
