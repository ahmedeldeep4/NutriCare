package com.example.nutricare.part1_start

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.example.nutricare.R

// ---------------------------------------------------------------
// ألوان التصميم (Design tokens) — من متغيرات وشاشات فيجما
// ---------------------------------------------------------------
object NutriColors {
    val Bg = Color(0xFFEFF5F3)          // color/bg   خلفية الشاشات
    val Surface = Color(0xFFFFFFFF)     // color/surf الكروت
    val Ink = Color(0xFF0D1F2D)         // color/ink  النص الأساسي
    val Muted = Color(0xFF64778A)       // color/mut  النص الثانوي
    val Line = Color(0xFFE0EAE8)        // color/line الحدود والفواصل
    val Chip = Color(0xFFE6F0EE)        // color/chip الأزرار الفاتحة والحقول
    val Accent = Color(0xFF00A386)      // الأخضر الفاتح: الاختيار والسويتشات
    val Primary = Color(0xFF075E63)     // color/pri2 الأزرار الأساسية
    val Deep = Color(0xFF053E4A)        // آخر التدرّج في Splash و Login
    val Carbs = Color(0xFF4C8DFF)       // color/carbs
    val Protein = Color(0xFFFF6B57)
    val Fat = Color(0xFF9B6BFF)
    val Orange = Color(0xFFFF9F1C)
    val Mint = Color(0xFF5EE0C3)
    val Danger = Color(0xFFE5484D)
}

private val NutriColorScheme = lightColorScheme(
    primary = NutriColors.Primary, onPrimary = Color.White, secondary = NutriColors.Accent,
    background = NutriColors.Bg, onBackground = NutriColors.Ink,
    surface = NutriColors.Surface, onSurface = NutriColors.Ink,
    onSurfaceVariant = NutriColors.Muted, outline = NutriColors.Line, error = NutriColors.Danger
)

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

/**
 * ثيم التطبيق.
 * التطبيق كله بالعربي، فبنثبّت اتجاه الشاشة من اليمين للشمال (RTL)
 * حتى لو لغة الموبايل إنجليزي.
 */
@Composable
fun NutriCareAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NutriColorScheme, typography = NutriTypography) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            content()
        }
    }
}
