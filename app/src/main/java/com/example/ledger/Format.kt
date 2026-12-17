package com.example.ledger

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

const val EPS = 0.004

private val numberFormat: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

fun money(d: Double): String = "₹" + numberFormat.format(abs(d))

// balance > 0  => I need to pay them
// balance < 0  => I will get from them
// Change the wording here to flip or rename the meaning.
fun statusText(b: Double): String = when {
    b > EPS -> "You need to pay ${money(b)}"
    b < -EPS -> "You will get ${money(b)}"
    else -> "Settled"
}

@Composable
fun statusColor(b: Double): Color = when {
    b > EPS -> Pal.pay
    b < -EPS -> Pal.get
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
