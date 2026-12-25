package com.dingxin.streak.ui.theme

import androidx.compose.ui.graphics.Color
import com.dingxin.streak.data.model.HabitColor

val BgFrost = Color(0xFFF4F5F9)
val CardSurface = Color(0xFFFFFFFF)
val FillCool = Color(0xFFECEFF6)
val FillCoolMuted = Color(0xFFE0E5F0)
val HairlineCool = Color(0xFFD9DFEB)

val InkObsidian = Color(0xFF19233C)
val SlatePrimary = Color(0xFF334873)
val SlateSoft = Color(0xFFE0E8FA)

val InkSecondary = Color(0xFF465672)
val InkMuted = Color(0xFF5F6F8A)

val GraceSlate = Color(0xFF74552D)
val GraceSlateSoft = Color(0xFFF8F0DF)

val BreakCrimson = Color(0xFF9F3D55)
val BreakCrimsonSoft = Color(0xFFFAE9EE)

fun HabitColor.accentColor(): Color = Color(accentHex)
fun HabitColor.softColor(): Color = Color(softHex)
