package com.laohu2151.shici.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val XuanPaper = Color(0xFFF6F2EA)
val XuanPaperWarm = Color(0xFFEDE6D8)
val InkBlack = Color(0xFF1A1B1F)
val InkSoft = Color(0xFF3A3C42)
val InkMuted = Color(0xFF7A7872)
val SealRed = Color(0xFFB53B2E)
val CeladonAccent = Color(0xFF5A736A)

private val LightColors = lightColorScheme(
    primary = InkBlack,
    onPrimary = XuanPaper,
    secondary = CeladonAccent,
    tertiary = SealRed,
    background = XuanPaper,
    surface = XuanPaper,
    onBackground = InkBlack,
    onSurface = InkBlack
)

val ShiCiTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 40.sp,
        letterSpacing = 1.2.sp,
        color = InkBlack
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.2.sp,
        color = InkSoft
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.6.sp,
        color = InkMuted
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        color = InkMuted
    )
)

@Composable
fun ShiCiInkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = ShiCiTypography,
        content = content
    )
}
