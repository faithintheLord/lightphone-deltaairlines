package io.github.faithinthelord.delta.domain

sealed interface DeltaError {
    data object InvalidCredentials : DeltaError

    data object Offline : DeltaError

    data object NotEligible : DeltaError

    data object SeatTaken : DeltaError

    data object PaymentDeclined : DeltaError

    data class Gateway(val status: Int, val detail: String) : DeltaError

    data class Message(val text: String) : DeltaError
}

fun DeltaError.userMessage(): String = when (this) {
    DeltaError.InvalidCredentials -> "SkyMiles number or password did not match."
    DeltaError.Offline -> "No connection. Try again on Wi-Fi."
    DeltaError.NotEligible -> "This trip is not open for check-in yet."
    DeltaError.SeatTaken -> "That seat was just taken. Pick another."
    DeltaError.PaymentDeclined -> "Payment did not go through. Try again on delta.com."
    is DeltaError.Gateway -> detail.ifBlank { "Server error ($status)." }
    is DeltaError.Message -> text
}