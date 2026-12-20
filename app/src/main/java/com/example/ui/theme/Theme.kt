package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.AccentColorOption
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStringsFor

@Immutable
data class TakaFlowSemanticColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val cardBorder: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val mutedText: Color,
    val warning: Color
)

val LocalTakaFlowColors = staticCompositionLocalOf {
    TakaFlowSemanticColors(
        income = EmeraldIncome,
        incomeContainer = EmeraldIncomeDarkContainer,
        expense = RoseExpense,
        expenseContainer = RoseExpenseDarkContainer,
        cardBorder = DarkBorder,
        cardSurface = DarkSurface,
        elevatedSurface = DarkSurfaceElevated,
        mutedText = DarkOnSurfaceVariant,
        warning = AmberWarning
    )
}

object TakaFlowTheme {
    val colors: TakaFlowSemanticColors
        @Composable get() = LocalTakaFlowColors.current
}

private val TakaFlowShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TakaFlowAppTheme(
    preferences: UserPreferences = UserPreferences(),
    themeMode: ThemeMode = preferences.themeMode,
    accentOption: AccentColorOption = preferences.accentColor,
    customAccentHex: String? = preferences.customAccentHex,
    language: AppLanguage = preferences.language,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val basePrimary = preferences.resolvedPrimaryColor()

    // Dynamic contrast adjustment for crisp icon/text readability
    val activePrimary = if (useDark) {
        if (basePrimary.luminance() < 0.15f) {
            lerp(basePrimary, Color.White, 0.40f)
        } else {
            basePrimary
        }
    } else {
        if (basePrimary.luminance() > 0.65f) {
            lerp(basePrimary, Color.Black, 0.22f)
        } else {
            basePrimary
        }
    }

    val onPrimaryContrast = if (basePrimary.luminance() > 0.52f) Color(0xFF111827) else Color.White
    val primaryContainer = activePrimary.copy(alpha = 0.16f)

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = activePrimary,
            onPrimary = onPrimaryContrast,
            primaryContainer = primaryContainer,
            onPrimaryContainer = activePrimary,
            secondary = EmeraldIncome,
            onSecondary = Color(0xFF022C22),
            secondaryContainer = EmeraldIncomeDarkContainer,
            onSecondaryContainer = EmeraldIncome,
            tertiary = RoseExpense,
            onTertiary = Color.White,
            tertiaryContainer = RoseExpenseDarkContainer,
            onTertiaryContainer = RoseExpense,
            background = DarkBackground,
            onBackground = DarkOnBackground,
            surface = DarkSurface,
            onSurface = DarkOnBackground,
            surfaceVariant = DarkSurfaceElevated,
            onSurfaceVariant = DarkOnSurfaceVariant,
            surfaceContainerLowest = DarkBackground,
            surfaceContainerLow = DarkSurface,
            surfaceContainer = DarkSurface,
            surfaceContainerHigh = DarkSurfaceElevated,
            surfaceContainerHighest = DarkBorder,
            outline = DarkBorder,
            outlineVariant = DarkBorder,
            error = RoseExpense,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = activePrimary,
            onPrimary = onPrimaryContrast,
            primaryContainer = primaryContainer,
            onPrimaryContainer = activePrimary,
            secondary = EmeraldIncome,
            onSecondary = Color.White,
            secondaryContainer = EmeraldIncomeLightContainer,
            onSecondaryContainer = Color(0xFF065F46),
            tertiary = RoseExpense,
            onTertiary = Color.White,
            tertiaryContainer = RoseExpenseLightContainer,
            onTertiaryContainer = Color(0xFF9F1239),
            background = LightBackground,
            onBackground = LightOnBackground,
            surface = LightSurface,
            onSurface = LightOnBackground,
            surfaceVariant = LightSurfaceElevated,
            onSurfaceVariant = LightOnSurfaceVariant,
            surfaceContainerLowest = LightSurface,
            surfaceContainerLow = LightSurface,
            surfaceContainer = LightSurface,
            surfaceContainerHigh = LightSurfaceElevated,
            surfaceContainerHighest = LightBorder,
            outline = LightBorder,
            outlineVariant = LightBorder,
            error = RoseExpense,
            onError = Color.White
        )
    }

    val semanticColors = if (useDark) {
        TakaFlowSemanticColors(
            income = EmeraldIncome,
            incomeContainer = EmeraldIncomeDarkContainer,
            expense = RoseExpense,
            expenseContainer = RoseExpenseDarkContainer,
            cardBorder = DarkBorder,
            cardSurface = DarkSurface,
            elevatedSurface = DarkSurfaceElevated,
            mutedText = DarkOnSurfaceVariant,
            warning = AmberWarning
        )
    } else {
        TakaFlowSemanticColors(
            income = EmeraldIncome,
            incomeContainer = EmeraldIncomeLightContainer,
            expense = RoseExpense,
            expenseContainer = RoseExpenseLightContainer,
            cardBorder = LightBorder,
            cardSurface = LightSurface,
            elevatedSurface = LightSurfaceElevated,
            mutedText = LightOnSurfaceVariant,
            warning = AmberWarning
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDark
            insetsController.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(
        LocalTakaFlowColors provides semanticColors,
        LocalAppStrings provides appStringsFor(language)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = TakaFlowShapes,
            content = content
        )
    }
}
