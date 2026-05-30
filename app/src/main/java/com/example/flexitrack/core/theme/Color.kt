package com.example.flexitrack.core.theme

import androidx.compose.ui.graphics.Color

// ── Brand ────────────────────────────────────────────────────────────────────
val Brand400 = Color(0xFF818CF8)
val Brand500 = Color(0xFF6366F1)
val Brand600 = Color(0xFF4F46E5)
val Brand700 = Color(0xFF4338CA)

val BrandContainer = Color(0xFFE0E7FF)
val BrandContainerDark = Color(0xFF1E1B4B)

// ── Neutral ───────────────────────────────────────────────────────────────────
val Neutral50  = Color(0xFFFAFAFA)
val Neutral100 = Color(0xFFF4F4F5)
val Neutral200 = Color(0xFFE4E4E7)
val Neutral700 = Color(0xFF3F3F46)
val Neutral800 = Color(0xFF27272A)
val Neutral900 = Color(0xFF18181B)
val Neutral950 = Color(0xFF0F0F14)

// ── Semantic ─────────────────────────────────────────────────────────────────
val Success500 = Color(0xFF10B981)
val Success600 = Color(0xFF059669)
val Warning500 = Color(0xFFF59E0B)
val Error500   = Color(0xFFEF4444)

// ── Goal-type accent colours ──────────────────────────────────────────────────
/** Binary (yes/no) goals */
val GoalBinaryColor  = Color(0xFF10B981)
/** Numeric (e.g. water ml) goals */
val GoalNumericColor = Color(0xFF3B82F6)
/** Timer (e.g. meditation) goals */
val GoalTimerColor   = Color(0xFF8B5CF6)

// ── Streak / motivation ───────────────────────────────────────────────────────
val StreakOrange = Color(0xFFFF6B35)
val StreakGold   = Color(0xFFFBBF24)

// ── Heatmap – Light mode (GitHub-green scale) ─────────────────────────────────
/** No data recorded */
val HeatmapNoneLight   = Color(0xFFEFF1F5)
/** 1–25 % of goals completed */
val HeatmapLevel1Light = Color(0xFFC6EFD0)
/** 26–50 % */
val HeatmapLevel2Light = Color(0xFF86D99A)
/** 51–75 % */
val HeatmapLevel3Light = Color(0xFF3FB867)
/** 76–99 % */
val HeatmapLevel4Light = Color(0xFF1A7F44)
/** 100 % */
val HeatmapLevel5Light = Color(0xFF0D5226)

// ── Heatmap – Dark mode ───────────────────────────────────────────────────────
val HeatmapNoneDark    = Color(0xFF1E1E2A)
val HeatmapLevel1Dark  = Color(0xFF0E3A1F)
val HeatmapLevel2Dark  = Color(0xFF0F5A30)
val HeatmapLevel3Dark  = Color(0xFF1A8045)
val HeatmapLevel4Dark  = Color(0xFF26A655)
val HeatmapLevel5Dark  = Color(0xFF39D868)
