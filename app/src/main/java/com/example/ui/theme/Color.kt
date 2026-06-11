package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Premium Al Aswani UAE Color Palette (Red-Green-Black Theme)
// Based on exact professional distribution rules: 
// 70% Dark Black (Backgrounds), 20% White/Gray (Text), 10% Red + Green (CTAs & Status Highlights)
val AswaniBaseDark = Color(0xFF121212)       // Base Deep Black for backgrounds (70%)
val AswaniSurfaceDark = Color(0xFF1E1E1E)    // Transparent black lighter card surface (أسود خفيف)
val AswaniRedCTA = Color(0xFFE53935)         // Primary Attraction (اطلب / عرض / خصم)
val AswaniSuccessGreen = Color(0xFF00C853)   // Green Trust / Proximity / Status Success 
val AswaniTextWhite = Color(0xFFFFFFFF)      // Primary White Bold headers (20%)
val AswaniTextGray = Color(0xFFB0B0B0)       // Secondary Text Gray

// Backward compatibility design mappings for the core layout
val AswaniTealPrimary = AswaniRedCTA         // Main CTA active color mapping to Luxury Red
val AswaniGoldAccent = AswaniSuccessGreen    // Golden details mapped to Success Green (متاح، قريب منك)
val AswaniTealDark = AswaniSurfaceDark       // Dark surface containers
val AswaniDarkBackground = AswaniBaseDark    // Screen backgrounds
val AswaniLightBackground = AswaniBaseDark   // Consolidated dark theme even in light context for maximum luxury

// Material Light Theme Palette (Consolidated Dark Aesthetic)
val LightPrimary = AswaniRedCTA
val LightSecondary = AswaniSuccessGreen
val LightTertiary = Color(0xFF2C2C2C)
val LightSurface = AswaniSurfaceDark
val LightOnSurface = AswaniTextWhite

// Material Dark Theme Palette (Unified Dark Luxury)
val DarkPrimary = AswaniRedCTA
val DarkSecondary = AswaniSuccessGreen
val DarkTertiary = Color(0xFF2C2C2C)
val DarkSurface = AswaniSurfaceDark
val DarkOnSurface = AswaniTextWhite
