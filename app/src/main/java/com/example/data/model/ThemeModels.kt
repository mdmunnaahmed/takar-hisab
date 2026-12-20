package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color

@Keep
enum class LogoColorPreset(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val hexColor: String
) {
    EMERALD_GREEN(
        id = "logo_green",
        nameEn = "Emerald Green (Default)",
        nameBn = "এমেরাল্ড গ্রিন (ডিফল্ট)",
        hexColor = "#00B86B"
    ),
    ROYAL_BLUE(
        id = "logo_blue",
        nameEn = "Royal Blue",
        nameBn = "রয়েল ব্লু",
        hexColor = "#1A73E8"
    ),
    AMBER_GOLD(
        id = "logo_gold",
        nameEn = "Amber Gold",
        nameBn = "অ্যাম্বার গোল্ড",
        hexColor = "#FBBC04"
    ),
    CORAL_RED(
        id = "logo_red",
        nameEn = "Coral Red",
        nameBn = "কোরাল রেড",
        hexColor = "#EA4335"
    );

    val color: Color
        get() = Color(0xFF000000L or hexColor.removePrefix("#").toLong(16))

    companion object {
        fun fromId(id: String?): LogoColorPreset = when (id) {
            "logo_green", "emerald_glow", "emerald_flow", "midnight_gold" -> EMERALD_GREEN
            "logo_blue", "electric_sky", "ocean_pulse" -> ROYAL_BLUE
            "logo_gold", "golden_citrus", "sunset_orange", "sunset_coral" -> AMBER_GOLD
            "logo_red", "vivid_berry", "royal_violet" -> CORAL_RED
            else -> EMERALD_GREEN
        }
    }
}
