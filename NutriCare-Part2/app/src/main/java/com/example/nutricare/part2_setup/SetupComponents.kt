package com.example.nutricare.part2_setup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.part1_start.*

// ---------------------------------------------------------------
// كومبوننتس جزء 2: الإعداد + اليوم + الأكل
// ---------------------------------------------------------------

// ===============================================================
// كارت اختيار (النوع، مستوى النشاط، الهدف)
// المختار: أبيض بحدود خضرا وظل — الباقي: رمادي فاتح
// ===============================================================

@Composable
fun SelectOption(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .height(96.dp)
            .then(if (selected) Modifier.softShadow(shape) else Modifier)
            .clip(shape)
            .background(if (selected) NutriColors.Surface else NutriColors.Chip)
            .then(if (selected) Modifier.border(2.dp, NutriColors.Accent, shape) else Modifier)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
    }
}

@Composable
fun StepButton(
    symbol: String,
    onClick: () -> Unit,
    size: Dp = 52.dp,
    container: Color = NutriColors.Chip,
    content: Color = NutriColors.Ink,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(container)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = content)
    }
}

@Composable
fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(NutriColors.Line))
}

// ===============================================================
// عدّاد بيبدأ فاضي "—": المستخدم يكتب الرقم أو يدوس + و −
// ===============================================================

@Composable
fun OptionalNumberStepper(
    label: String,
    value: Double?,
    unit: String,
    step: Double,
    min: Double,
    max: Double,
    start: Double,
    onChange: (Double?) -> Unit
) {
    var text by remember { mutableStateOf(value?.clean() ?: "") }
    // لما الرقم يتغير من + أو − نحدّث المكتوب
    LaunchedEffect(value) {
        if (value != null && text.toDoubleOrNull() != value) text = value.clean()
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 18.sp, color = NutriColors.Ink, modifier = Modifier.weight(1f))
        StepButton("+", onClick = {
            onChange(if (value == null) start else (value + step).coerceIn(min, max))
        })
        Row(
            modifier = Modifier.width(104.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { typed ->
                    val clean = typed.filter { it.isDigit() || it == '.' }.take(5)
                    text = clean
                    onChange(clean.toDoubleOrNull()?.takeIf { it in min..max })
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = TextStyle(
                    fontFamily = ReadexPro,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NutriColors.Ink,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(NutriColors.Accent),
                modifier = Modifier.width(56.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (text.isEmpty()) {
                            Text("—", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = NutriColors.Muted)
                        }
                        inner()
                    }
                }
            )
            Text(unit, fontSize = 14.sp, color = NutriColors.Muted)
        }
        StepButton("−", onClick = {
            onChange(if (value == null) start else (value - step).coerceIn(min, max))
        })
    }
}

// ===============================================================
// النصوص المتكررة
// ===============================================================

/** عنوان الشاشة + سطر صغير فوقه (زي: آخر 7 أيام / تقدمي) */
@Composable
fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(subtitle, color = NutriColors.Muted, fontSize = 15.sp)
        Text(title, color = NutriColors.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** زرار مربع مدوّر أبيض بظل (الإعدادات، المفضلة) */
@Composable
fun SquareIconButton(
    onClick: () -> Unit,
    size: Dp = 52.dp,
    background: Color = NutriColors.Surface,
    withShadow: Boolean = true,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .size(size)
            .then(if (withShadow) Modifier.softShadow(shape) else Modifier)
            .clip(shape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

/** مربع مدوّر فيه إيموجي (الأفاتار وأيقونات الصفوف) */
@Composable
fun EmojiBox(
    emoji: String,
    size: Dp = 44.dp,
    fontSize: Int = 20,
    background: Color = NutriColors.Chip,
    radius: Dp = 14.dp
) {
    Box(
        modifier = Modifier.size(size).background(background, RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = fontSize.sp)
    }
}

// ===============================================================
// اختيار الوجبة (فطار / غدا / عشا / سناكس) — بيتسحب بالعرض
// ===============================================================

@Composable
fun MealPills(selected: MealType, onSelect: (MealType) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MealType.entries.forEach { meal ->
            val isSelected = meal == selected
            val shape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .softShadow(shape, elevation = 6.dp)
                    .clip(shape)
                    .background(if (isSelected) NutriColors.Primary else NutriColors.Surface)
                    .clickable { onSelect(meal) }
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${meal.emoji} ${meal.label}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else NutriColors.Ink,
                    maxLines = 1
                )
            }
        }
    }
}

// ===============================================================
// دايرة الماكروز (بروتين / كربوهيدرات / دهون)
// ===============================================================

@Composable
fun MacroRing(
    eaten: Int,
    goal: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (goal == 0) 0f else (eaten.toFloat() / goal).coerceIn(0f, 1f)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(78.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(78.dp)) {
                val stroke = 10.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2, stroke / 2)
                drawArc(
                    color = NutriColors.Chip,
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                )
                if (progress > 0f) {
                    drawArc(
                        color = color,
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Text("$eaten", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
        }
        Spacer(Modifier.height(12.dp))
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
        Text("من $goal جم", fontSize = 14.sp, color = NutriColors.Muted, textAlign = TextAlign.Center)
    }
}
