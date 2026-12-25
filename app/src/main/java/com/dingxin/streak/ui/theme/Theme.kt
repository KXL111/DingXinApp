package com.dingxin.streak.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DingXinColorScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = CardSurface,
    primaryContainer = SlateSoft,
    onPrimaryContainer = SlatePrimary,
    secondary = SlatePrimary,
    onSecondary = CardSurface,
    secondaryContainer = FillCool,
    onSecondaryContainer = InkObsidian,
    background = BgFrost,
    onBackground = InkObsidian,
    surface = CardSurface,
    onSurface = InkObsidian,
    surfaceVariant = FillCool,
    onSurfaceVariant = InkSecondary,
    outline = HairlineCool,
    outlineVariant = FillCoolMuted,
    error = BreakCrimson,
    onError = CardSurface,
    errorContainer = BreakCrimsonSoft,
    onErrorContainer = BreakCrimson
)

private val DingXinShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun DingXinTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DingXinColorScheme,
        typography = DingXinTypography,
        shapes = DingXinShapes,
        content = content
    )
}
