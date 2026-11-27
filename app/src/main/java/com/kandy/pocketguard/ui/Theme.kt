package com.kandy.pocketguard.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kandy.pocketguard.data.Bucket

// Nothing OS Color Palette
val NothingBlack = Color(0xFF000000)
val NothingSurface = Color(0xFF121214)
val NothingSurfaceVariant = Color(0xFF1C1C1F)
val NothingBorder = Color(0xFF28282C)
val NothingRed = Color(0xFFFF2A2A)
val NothingWhite = Color(0xFFFFFFFF)
val NothingTextSecondary = Color(0xFF8E8E93)

// Bucket Theme Colors
val NeedsColor = Color(0xFFE0E0E0)
val WantsColor = Color(0xFFFFB800)
val SavingsColor = Color(0xFF00E676)
val OverColor = NothingRed

fun Bucket.color(): Color = when (this) {
    Bucket.NEEDS -> NeedsColor
    Bucket.WANTS -> WantsColor
    Bucket.SAVINGS -> SavingsColor
}

private val NothingColorScheme = darkColorScheme(
    primary = NothingWhite,
    onPrimary = NothingBlack,
    primaryContainer = NothingSurfaceVariant,
    onPrimaryContainer = NothingWhite,
    secondary = NothingRed,
    onSecondary = NothingWhite,
    background = NothingBlack,
    onBackground = NothingWhite,
    surface = NothingSurface,
    onSurface = NothingWhite,
    surfaceVariant = NothingSurfaceVariant,
    onSurfaceVariant = NothingTextSecondary,
    outline = NothingBorder,
    error = NothingRed,
    onError = NothingWhite
)

@Composable
fun PocketGuardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NothingColorScheme,
        content = content
    )
}
