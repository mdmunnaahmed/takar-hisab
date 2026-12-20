package com.example.data.model

enum class TransactionType(val value: String) {
    EXPENSE("EXPENSE"),
    INCOME("INCOME");

    companion object {
        fun fromValue(value: String): TransactionType =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: EXPENSE
    }
}

enum class LoanEntryType(val value: String) {
    LENT("LENT"),
    BORROWED("BORROWED"),
    RECEIVED_REPAYMENT("RECEIVED_REPAYMENT"),
    PAID_REPAYMENT("PAID_REPAYMENT");

    /**
     * Signed impact on the user's net receivable balance with this person:
     * Positive = person owes user more; Negative = user owes person more.
     */
    fun signedAmount(amount: Double): Double = when (this) {
        LENT -> amount
        RECEIVED_REPAYMENT -> -amount
        BORROWED -> -amount
        PAID_REPAYMENT -> amount
    }

    companion object {
        fun fromValue(value: String): LoanEntryType =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: LENT
    }
}

enum class ThemeMode(val value: String) {
    DARK("DARK"),
    LIGHT("LIGHT"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromValue(value: String?): ThemeMode =
            entries.firstOrNull { it.value == value } ?: DARK
    }
}

enum class AccentColorOption(
    val key: String,
    val label: String,
    val colorLong: Long,
    val containerDarkLong: Long,
    val containerLightLong: Long
) {
    TEAL(
        key = "TEAL",
        label = "Electric Teal",
        colorLong = 0xFF14B8A6,
        containerDarkLong = 0xFF0F2F2E,
        containerLightLong = 0xFFCCFBF1
    ),
    INDIGO(
        key = "INDIGO",
        label = "Indigo",
        colorLong = 0xFF6366F1,
        containerDarkLong = 0xFF1E1F47,
        containerLightLong = 0xFFE0E7FF
    ),
    SKY(
        key = "SKY",
        label = "Sky Blue",
        colorLong = 0xFF0EA5E9,
        containerDarkLong = 0xFF0E2A3F,
        containerLightLong = 0xFFE0F2FE
    ),
    VIOLET(
        key = "VIOLET",
        label = "Violet",
        colorLong = 0xFF8B5CF6,
        containerDarkLong = 0xFF281D48,
        containerLightLong = 0xFFEDE9FE
    );

    companion object {
        fun fromKey(key: String?): AccentColorOption =
            entries.firstOrNull { it.key == key } ?: TEAL
    }
}

enum class StatsTimeframe {
    WEEKLY,
    MONTHLY,
    ANNUAL,
    CUSTOM
}

enum class LoanFilter {
    ACTIVE,
    TO_GET,
    TO_GIVE,
    SETTLED
}

enum class AppLanguage(val code: String) {
    EN("EN"),
    BN("BN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}
