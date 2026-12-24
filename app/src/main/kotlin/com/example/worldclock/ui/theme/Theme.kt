package com.example.worldclock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Mirrors DuoFold's dark, near-black surfaces with a soft periwinkle accent.
private val Ink = Color(0xFF101216)
private val Card = Color(0xFF1B1E24)
private val Control = Color(0xFF252B36)
private val Foreground = Color(0xFFF0F2F7)
private val Muted = Color(0xFF9299A6)
private val Accent = Color(0xFFBFD2FF)
private val Outline = Color(0xFF292E38)
private val OutlineVariant = Color(0xFF222730)

private val WorldClockColorScheme = darkColorScheme(
  primary = Accent,
  onPrimary = Ink,
  primaryContainer = Control,
  onPrimaryContainer = Accent,
  secondary = Accent,
  onSecondary = Ink,
  secondaryContainer = Control,
  onSecondaryContainer = Accent,
  background = Ink,
  onBackground = Foreground,
  surface = Card,
  onSurface = Foreground,
  surfaceVariant = Control,
  onSurfaceVariant = Muted,
  surfaceContainerLowest = Ink,
  surfaceContainerLow = Ink,
  surfaceContainer = Card,
  surfaceContainerHigh = Control,
  surfaceContainerHighest = Control,
  outline = Outline,
  outlineVariant = OutlineVariant,
  scrim = Color.Black,
  error = Color(0xFFFFB4AB),
  onError = Color(0xFF690005),
)

@Composable
fun WorldClockTheme(content: @Composable () -> Unit) {
  MaterialTheme(colorScheme = WorldClockColorScheme, content = content)
}
