package io.github.faithinthelord.delta.ui

fun formatUsd(cents: Int): String {
    val dollars = cents / 100
    val remainder = (kotlin.math.abs(cents) % 100).toString().padStart(2, '0')
    return "$$dollars.$remainder"
}