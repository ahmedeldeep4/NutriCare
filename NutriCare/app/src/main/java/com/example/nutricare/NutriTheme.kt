package com.example.nutricare

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection

// ---------------------------------------------------------------
// ألوان التصميم (Design tokens) — من متغيرات وشاشات فيجما
// ---------------------------------------------------------------
object NutriColors {
    /** الوضع الداكن: لما يتغير كل الألوان بتتغير والشاشات بتترسم تاني */
    var dark by mutableStateOf(false)

    private fun pick(light: Long, darkValue: Long) = Color(if (dark) darkValue else light)

    val Bg: Color get() = pick(0xFFEFF5F3, 0xFF0B171C)        // color/bg   خلفية الشاشات
    val Surface: Color get() = pick(0xFFFFFFFF, 0xFF132429)   // color/surf الكروت
    val Ink: Color get() = pick(0xFF0D1F2D, 0xFFE7F0EE)       // color/ink  النص الأساسي
    val Muted: Color get() = pick(0xFF64778A, 0xFF8FA3AE)     // color/mut  النص الثانوي
    val Line: Color get() = pick(0xFFE0EAE8, 0xFF22363C)      // color/line الحدود والفواصل
    val Chip: Color get() = pick(0xFFE6F0EE, 0xFF1B2F35)      // color/chip الأزرار الفاتحة والحقول
    val Accent: Color get() = Color(0xFF00A386)               // الأخضر الفاتح: الاختيار، السويتش، الأعمدة
    val Primary: Color get() = pick(0xFF075E63, 0xFF0B8A86)   // color/pri2 الأزرار الأساسية
    val Deep = Color(0xFF053E4A)                              // آخر التدرّج في Splash و Login
    val Carbs = Color(0xFF4C8DFF)                             // color/carbs (ولون المياه)
    val Protein = Color(0xFFFF6B57)
    val Fat = Color(0xFF9B6BFF)
    val Orange = Color(0xFFFF9F1C)
    val Mint = Color(0xFF5EE0C3)
    val Danger = Color(0xFFE5484D)
}

/** التدرّج الأخضر (كارت السعرات وهدفك اليومي) */
val HeroGradient = Brush.linearGradient(listOf(Color(0xFF00A386), Color(0xFF075E63)))

/** التدرّج الغامق (Splash و Login) */
val DeepGradient = Brush.linearGradient(listOf(Color(0xFF0A9178), Color(0xFF075E63), Color(0xFF053E4A)))

// ---------------------------------------------------------------
// خط Readex Pro (الملفات في res/font)
// ---------------------------------------------------------------
val ReadexPro = FontFamily(
    Font(R.font.readex_pro_regular, FontWeight.Normal),
    Font(R.font.readex_pro_medium, FontWeight.Medium),
    Font(R.font.readex_pro_semibold, FontWeight.SemiBold),
    Font(R.font.readex_pro_bold, FontWeight.Bold),
    Font(R.font.readex_pro_bold, FontWeight.ExtraBold) // مفيش ExtraBold في الخط، فبنستخدم Bold
)

/** كل أنواع النصوص في Material 3 بقت بخط Readex Pro */
private val NutriTypography: Typography = Typography().run {
    fun TextStyle.readex() = copy(fontFamily = ReadexPro)
    copy(
        displayLarge = displayLarge.readex(), displayMedium = displayMedium.readex(), displaySmall = displaySmall.readex(),
        headlineLarge = headlineLarge.readex(), headlineMedium = headlineMedium.readex(), headlineSmall = headlineSmall.readex(),
        titleLarge = titleLarge.readex(), titleMedium = titleMedium.readex(), titleSmall = titleSmall.readex(),
        bodyLarge = bodyLarge.readex(), bodyMedium = bodyMedium.readex(), bodySmall = bodySmall.readex(),
        labelLarge = labelLarge.readex(), labelMedium = labelMedium.readex(), labelSmall = labelSmall.readex()
    )
}

@Composable
private fun nutriColorScheme() = if (NutriColors.dark) {
    darkColorScheme(
        primary = NutriColors.Primary, onPrimary = Color.White, secondary = NutriColors.Accent,
        background = NutriColors.Bg, onBackground = NutriColors.Ink,
        surface = NutriColors.Surface, onSurface = NutriColors.Ink,
        onSurfaceVariant = NutriColors.Muted, outline = NutriColors.Line, error = NutriColors.Danger
    )
} else {
    lightColorScheme(
        primary = NutriColors.Primary, onPrimary = Color.White, secondary = NutriColors.Accent,
        background = NutriColors.Bg, onBackground = NutriColors.Ink,
        surface = NutriColors.Surface, onSurface = NutriColors.Ink,
        onSurfaceVariant = NutriColors.Muted, outline = NutriColors.Line, error = NutriColors.Danger
    )
}

/**
 * ثيم التطبيق.
 * التطبيق كله بالعربي، فبنثبّت اتجاه الشاشة من اليمين للشمال (RTL)
 * حتى لو لغة الموبايل إنجليزي.
 */
@Composable
fun NutriCareAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = nutriColorScheme(), typography = NutriTypography) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            content()
        }
    }
}
