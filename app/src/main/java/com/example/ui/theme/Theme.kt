package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.localization.AppStrings

enum class ThemeMode(val title: String, val subtitle: String) {
    SYSTEM("تلقائي (حسب النظام)", "يتغير تلقائياً مع مظهر النظام لتحسين الراحة وتوفير الطاقة"),
    DARK("الوضع الداكن", "ألوان داكنة مريحة للعين في الإضاءة المنخفضة وتوفر البطارية"),
    LIGHT("الوضع الفاتح", "مظهر نهاري ناصع ومشرق مع تباين فائق");

    fun localizedTitle(strings: AppStrings): String = when (this) {
        SYSTEM -> strings.themeSystemTitle
        DARK -> strings.themeDarkTitle
        LIGHT -> strings.themeLightTitle
    }

    fun localizedSubtitle(strings: AppStrings): String = when (this) {
        SYSTEM -> strings.themeSystemSubtitle
        DARK -> strings.themeDarkSubtitle
        LIGHT -> strings.themeLightSubtitle
    }
}

val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = GeminiDarkPrimary,
    onPrimary = GeminiDarkOnPrimary,
    primaryContainer = GeminiDarkPrimaryContainer,
    onPrimaryContainer = GeminiDarkOnPrimaryContainer,
    secondary = GeminiDarkSecondary,
    onSecondary = GeminiDarkOnSecondary,
    secondaryContainer = GeminiDarkSecondaryContainer,
    onSecondaryContainer = GeminiDarkOnSecondaryContainer,
    tertiary = GeminiDarkTertiary,
    onTertiary = GeminiDarkOnTertiary,
    tertiaryContainer = GeminiDarkTertiaryContainer,
    onTertiaryContainer = GeminiDarkOnTertiaryContainer,
    error = GeminiDarkError,
    onError = GeminiDarkOnError,
    errorContainer = GeminiDarkErrorContainer,
    onErrorContainer = GeminiDarkOnErrorContainer,
    background = GeminiDarkBackground,
    onBackground = GeminiDarkOnBackground,
    surface = GeminiDarkSurface,
    onSurface = GeminiDarkOnSurface,
    surfaceVariant = GeminiDarkSurfaceVariant,
    onSurfaceVariant = GeminiDarkOnSurfaceVariant,
    surfaceContainerLowest = GeminiDarkSurfaceContainerLowest,
    surfaceContainerLow = GeminiDarkSurfaceContainerLow,
    surfaceContainer = GeminiDarkSurfaceContainer,
    surfaceContainerHigh = GeminiDarkSurfaceContainerHigh,
    surfaceContainerHighest = GeminiDarkSurfaceContainerHighest,
    outline = GeminiDarkOutline,
    outlineVariant = GeminiDarkOutlineVariant,
    inverseSurface = GeminiDarkInverseSurface,
    inverseOnSurface = GeminiDarkInverseOnSurface,
    inversePrimary = GeminiDarkInversePrimary
)

val LightColorScheme: ColorScheme = lightColorScheme(
    primary = GeminiLightPrimary,
    onPrimary = GeminiLightOnPrimary,
    primaryContainer = GeminiLightPrimaryContainer,
    onPrimaryContainer = GeminiLightOnPrimaryContainer,
    secondary = GeminiLightSecondary,
    onSecondary = GeminiLightOnSecondary,
    secondaryContainer = GeminiLightSecondaryContainer,
    onSecondaryContainer = GeminiLightOnSecondaryContainer,
    tertiary = GeminiLightTertiary,
    onTertiary = GeminiLightOnTertiary,
    tertiaryContainer = GeminiLightTertiaryContainer,
    onTertiaryContainer = GeminiLightOnTertiaryContainer,
    error = GeminiLightError,
    onError = GeminiLightOnError,
    errorContainer = GeminiLightErrorContainer,
    onErrorContainer = GeminiLightOnErrorContainer,
    background = GeminiLightBackground,
    onBackground = GeminiLightOnBackground,
    surface = GeminiLightSurface,
    onSurface = GeminiLightOnSurface,
    surfaceVariant = GeminiLightSurfaceVariant,
    onSurfaceVariant = GeminiLightOnSurfaceVariant,
    surfaceContainerLowest = GeminiLightSurfaceContainerLowest,
    surfaceContainerLow = GeminiLightSurfaceContainerLow,
    surfaceContainer = GeminiLightSurfaceContainer,
    surfaceContainerHigh = GeminiLightSurfaceContainerHigh,
    surfaceContainerHighest = GeminiLightSurfaceContainerHighest,
    outline = GeminiLightOutline,
    outlineVariant = GeminiLightOutlineVariant,
    inverseSurface = GeminiLightInverseSurface,
    inverseOnSurface = GeminiLightInverseOnSurface,
    inversePrimary = GeminiLightInversePrimary
)

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkTheme: Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    },
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Adjust system status bar and navigation bar appearance based on theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
