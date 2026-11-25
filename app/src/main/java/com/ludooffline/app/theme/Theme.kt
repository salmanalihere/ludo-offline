package com.ludooffline.app.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography

val DeepGreen = Color(0xFF183C3A)
val WarmIvory = Color(0xFFF5F3EC)
val SoftGold = Color(0xFFE8A45B)
val Coral = Color(0xFFE66B60)
val GameBlue = Color(0xFF5595D6)
val LudoRed = Color(0xFFE53935)
val LudoGreen = Color(0xFF2E9E5B)
val LudoYellow = Color(0xFFF2C230)
val LudoBlue = Color(0xFF5595D6)
val Ink = Color(0xFF1E2A29)
val Muted = Color(0xFF6B7A77)

private val Scheme = lightColorScheme(
    primary = DeepGreen, onPrimary = WarmIvory, secondary = SoftGold, onSecondary = Ink,
    tertiary = Coral, background = WarmIvory, onBackground = Ink, surface = Color.White,
    onSurface = Ink, surfaceVariant = Color(0xFFEAE6D8), onSurfaceVariant = Muted)

private val Type = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp))

@Composable fun LudoOfflineTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Type, content = content)
}
