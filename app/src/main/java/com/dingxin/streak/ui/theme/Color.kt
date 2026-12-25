package com.dingxin.streak.ui.theme

import androidx.compose.ui.graphics.Color
import com.dingxin.streak.data.model.HabitColor

val BgFrost = Color(0xFFF3F7F7)
val CardSurface = Color(0xFFFFFFFF)
val FillCool = Color(0xFFEDF1F5)
val FillCoolMuted = Color(0xFFE3E8EE)
val HairlineCool = Color(0xFFE1E7EE)

val InkObsidian = Color(0xFF141C24)
val SlatePrimary = Color(0xFF164B53)
val SlateSoft = Color(0xFFDAEFEB)

val InkSecondary = Color(0xFF52667A)
val InkMuted = Color(0xFF64798B)

val GraceSlate = Color(0xFF735D3E)
val GraceSlateSoft = Color(0xFFF3EFE6)

val BreakCrimson = Color(0xFF9E4A52)
val BreakCrimsonSoft = Color(0xFFF6EBEC)

fun HabitColor.accentColor(): Color = Color(accentHex)
fun HabitColor.softColor(): Color = Color(softHex)
