package com.example.util

import java.security.SecureRandom
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formatters {
    private val inrLocale = Locale("en", "IN")
    private val random = SecureRandom()

    fun formatInr(paise: Long, showDecimals: Boolean = true): String {
        val rupees = paise / 100.0
        val formatter = NumberFormat.getCurrencyInstance(inrLocale).apply {
            minimumFractionDigits = if (showDecimals) 2 else 0
            maximumFractionDigits = if (showDecimals) 2 else 0
        }
        return formatter.format(rupees)
    }

    fun formatRupeesPlain(paise: Long): String {
        val whole = paise / 100L
        val frac = kotlin.math.abs(paise % 100L)
        return if (frac == 0L) whole.toString() else "$whole.${frac.toString().padStart(2, '0')}"
    }

    fun parseRupeesToPaise(input: String): Long? {
        val cleaned = input.trim().replace(",", "").replace("₹", "")
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (value <= 0.0 || value > 100_000.0) return null
        return kotlin.math.round(value * 100.0).toLong()
    }

    fun formatRelativeDate(timestampMs: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestampMs }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dayFmt = SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault())

        val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        if (sameDay) return "Today, ${timeFmt.format(Date(timestampMs))}"

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val isYesterday = yesterday.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
        if (isYesterday) return "Yesterday, ${timeFmt.format(Date(timestampMs))}"

        return dayFmt.format(Date(timestampMs))
    }

    fun formatFullDateTime(timestampMs: Long): String {
        return SimpleDateFormat("dd MMM yyyy • h:mm:ss a", Locale.getDefault())
            .format(Date(timestampMs))
    }

    fun generateGreeting(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

    fun generateReferenceId(): String {
        val num = 100000 + random.nextInt(900000)
        return "FAM-TEST-$num"
    }

    /**
     * Derives a stable 12-digit simulated test tracking number labeled TEST-
     * so every receipt, history row, and detail sheet displays the same ID
     * without changing the local database schema or impersonating a real bank UTR.
     */
    fun deriveSimulatedTestUtr(referenceId: String, timestampMs: Long): String {
        val hashPart = kotlin.math.abs((referenceId.hashCode().toLong() * 31L) + (timestampMs / 1000L))
        val twelveDigits = (hashPart % 900_000_000_000L) + 100_000_000_000L
        return "TEST-$twelveDigits"
    }

    fun initialsFor(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "FA"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val redeemCodeRegex = Regex("TEST-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}")

    fun generateRandomTestRedeemCode(): String {
        fun group(): String = buildString {
            repeat(4) { append(CODE_ALPHABET[random.nextInt(CODE_ALPHABET.length)]) }
        }
        return "TEST-${group()}-${group()}-${group()}"
    }

    fun extractRedeemCode(note: String): String? {
        return redeemCodeRegex.find(note)?.value
    }
}
