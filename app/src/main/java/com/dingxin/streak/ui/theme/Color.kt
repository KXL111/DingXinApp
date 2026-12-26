package com.dingxin.streak.ui.theme

import androidx.compose.ui.graphics.Color
import com.dingxin.streak.data.model.HabitColor

val BgFrost = Color(0xFFF8F7F2)
val CardSurface = Color(0xFFFFFFFF)
val FillCool = Color(0xFFEEF1F3)
val FillCoolMuted = Color(0xFFE3E9EB)
val HairlineCool = Color(0xFFE2E4DF)

val InkObsidian = Color(0xFF202F3D)
val SlatePrimary = Color(0xFF36546E)
val SlateSoft = Color(0xFFDFEAF1)

val InkSecondary = Color(0xFF4D6071)
val InkMuted = Color(0xFF586C7B)

val GraceSlate = Color(0xFF74552D)
val GraceSlateSoft = Color(0xFFF8F0DF)

val BreakCrimson = Color(0xFF9F3D55)
val BreakCrimsonSoft = Color(0xFFFAE9EE)

fun HabitColor.accentColor(): Color = Color(accentHex)
fun HabitColor.softColor(): Color = Color(softHex)
