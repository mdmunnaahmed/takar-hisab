package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

data class IconOption(
    val key: String,
    val label: String,
    val vector: ImageVector
)

object CategoryIconRegistry {
    const val EMOJI_PREFIX = "emoji:"

    val materialIcons: List<IconOption> = listOf(
        IconOption("restaurant", "Food", Icons.Rounded.Restaurant),
        IconOption("coffee", "Coffee", Icons.Rounded.Coffee),
        IconOption("local_grocery_store", "Groceries", Icons.Rounded.LocalGroceryStore),
        IconOption("directions_car", "Transport", Icons.Rounded.DirectionsCar),
        IconOption("local_gas_station", "Fuel", Icons.Rounded.LocalGasStation),
        IconOption("home", "Rent & Home", Icons.Rounded.Home),
        IconOption("bolt", "Bills", Icons.Rounded.Bolt),
        IconOption("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        IconOption("checkroom", "Clothing", Icons.Rounded.Checkroom),
        IconOption("medical_services", "Health", Icons.Rounded.MedicalServices),
        IconOption("wifi", "Mobile & Net", Icons.Rounded.Wifi),
        IconOption("phone_android", "Phone", Icons.Rounded.PhoneAndroid),
        IconOption("diversity_3", "Family", Icons.Rounded.Diversity3),
        IconOption("sports_esports", "Fun", Icons.Rounded.SportsEsports),
        IconOption("movie", "Movies", Icons.Rounded.Movie),
        IconOption("school", "Education", Icons.Rounded.School),
        IconOption("fitness_center", "Fitness", Icons.Rounded.FitnessCenter),
        IconOption("flight", "Travel", Icons.Rounded.Flight),
        IconOption("pets", "Pets", Icons.Rounded.Pets),
        IconOption("work", "Salary", Icons.Rounded.Work),
        IconOption("storefront", "Business", Icons.Rounded.Storefront),
        IconOption("laptop_mac", "Freelance", Icons.Rounded.LaptopMac),
        IconOption("trending_up", "Investments", Icons.Rounded.TrendingUp),
        IconOption("savings", "Savings", Icons.Rounded.Savings),
        IconOption("account_balance", "Bank", Icons.Rounded.AccountBalance),
        IconOption("card_giftcard", "Gift", Icons.Rounded.CardGiftcard),
        IconOption("payments", "Cash", Icons.Rounded.Payments),
        IconOption("category", "Other", Icons.Rounded.Category)
    )

    val quickEmojis: List<String> = listOf(
        "🍜", "☕", "🛒", "🚗", "🏠", "⚡", "🛍️", "💊",
        "📱", "👨‍👩‍👧", "🎮", "🎓", "💼", "💻", "🎁", "✈️",
        "🏋️", "🐾", "🎬", "💰"
    )

    val categoryColorSwatches: List<Long> = listOf(
        0xFF14B8A6, // Electric Teal
        0xFF10B981, // Emerald
        0xFF0EA5E9, // Sky
        0xFF6366F1, // Indigo
        0xFF8B5CF6, // Violet
        0xFFA855F7, // Purple
        0xFFEC4899, // Pink
        0xFFF43F5E, // Rose
        0xFFF97316, // Orange
        0xFFEAB308, // Amber
        0xFF06B6D4, // Cyan
        0xFF64748B  // Slate
    )

    private val iconMap: Map<String, ImageVector> = materialIcons.associate { it.key to it.vector }

    fun isEmoji(iconKey: String): Boolean = iconKey.startsWith(EMOJI_PREFIX)

    fun extractEmoji(iconKey: String): String = iconKey.removePrefix(EMOJI_PREFIX)

    fun emojiKey(emoji: String): String = "$EMOJI_PREFIX$emoji"

    fun vectorFor(iconKey: String): ImageVector = iconMap[iconKey] ?: Icons.Rounded.Category
}
