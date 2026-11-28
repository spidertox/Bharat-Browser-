package com.bharat.browser.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Core Bharat Browser brand palette
val DeepNavy = Color(0xFF0A1628)
val Saffron = Color(0xFFFF6B00)
val IndianGreen = Color(0xFF138808)
val Gold = Color(0xFFD4A843)
val White = Color(0xFFF5F5F5)

// Supporting tonal & neutral palette
val PureWhite = Color(0xFFFFFFFF)
val NavySurfaceDark = Color(0xFF060E1A)
val NavyContainerDark = Color(0xFF12223A)
val NavySurfaceHighDark = Color(0xFF182C4A)
val BrightNavy = Color(0xFF90B4E8)
val BrightNavyContainer = Color(0xFF1A3254)

val SaffronLight = Color(0xFFFFB68B)
val SaffronContainerLight = Color(0xFFFFEDE0)
val SaffronContainerDark = Color(0xFF5C2400)
val SaffronOnContainerLight = Color(0xFF381300)

val IndianGreenLight = Color(0xFF6BDF5A)
val IndianGreenContainerLight = Color(0xFFD8F6D3)
val IndianGreenContainerDark = Color(0xFF0A3D05)
val IndianGreenOnContainerLight = Color(0xFF042101)

val GoldContainerLight = Color(0xFFFBF2DC)
val GoldContainerDark = Color(0xFF47360B)

val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF1F6)
val LightOnSurface = Color(0xFF0A1628)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)

val DarkSurface = Color(0xFF07101E)
val DarkSurfaceVariant = Color(0xFF15243B)
val DarkOnSurface = Color(0xFFF5F5F5)
val DarkOnSurfaceVariant = Color(0xFFCBD5E1)
val DarkOutline = Color(0xFF334766)
val DarkOutlineVariant = Color(0xFF1E3250)

val ErrorRed = Color(0xFFD92D20)
val ErrorRedLight = Color(0xFFFFB4AB)
val ErrorContainerLight = Color(0xFFFEE4E2)
val ErrorContainerDark = Color(0xFF690005)

val BharatLightColorScheme: ColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFD9E4F5),
    onPrimaryContainer = DeepNavy,
    secondary = Saffron,
    onSecondary = PureWhite,
    secondaryContainer = SaffronContainerLight,
    onSecondaryContainer = SaffronOnContainerLight,
    tertiary = IndianGreen,
    onTertiary = PureWhite,
    tertiaryContainer = IndianGreenContainerLight,
    onTertiaryContainer = IndianGreenOnContainerLight,
    background = White,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE8EEF5),
    surfaceContainerHighest = Color(0xFFE0E7F0),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002),
    inverseSurface = DeepNavy,
    inverseOnSurface = White,
    inversePrimary = BrightNavy,
    scrim = Color(0xFF000000),
)

val BharatDarkColorScheme: ColorScheme = darkColorScheme(
    primary = BrightNavy,
    onPrimary = DeepNavy,
    primaryContainer = BrightNavyContainer,
    onPrimaryContainer = Color(0xFFD9E4F5),
    secondary = SaffronLight,
    onSecondary = Color(0xFF4F1D00),
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = SaffronContainerLight,
    tertiary = IndianGreenLight,
    onTertiary = Color(0xFF022900),
    tertiaryContainer = IndianGreenContainerDark,
    onTertiaryContainer = IndianGreenContainerLight,
    background = NavySurfaceDark,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF040912),
    surfaceContainerLow = DeepNavy,
    surfaceContainer = NavyContainerDark,
    surfaceContainerHigh = NavySurfaceHighDark,
    surfaceContainerHighest = Color(0xFF20385C),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRedLight,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorContainerLight,
    inverseSurface = White,
    inverseOnSurface = DeepNavy,
    inversePrimary = DeepNavy,
    scrim = Color(0xFF000000),
)
