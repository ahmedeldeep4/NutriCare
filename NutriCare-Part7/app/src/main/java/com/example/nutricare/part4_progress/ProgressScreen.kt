package com.example.nutricare.part4_progress

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import com.example.nutricare.part2_setup.*

// ===============================================================
// 10 — Progress
// ===============================================================
@Composable
fun ProgressScreen(vm: NutriViewModel) {
    val context = LocalContext.current
    var weightInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(title = "تقدمي", subtitle = "آخر 7 أيام")

        // ---------- كارتين الأرقام ----------
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            StatCard(
                value = if (vm.weekAverage == 0) "—" else "${vm.weekAverage}", unit = "",
                label = "متوسط السعرات اليومي",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = vm.weightKg.clean(), unit = "كجم",
                label = when {
                    vm.weightKg < vm.startWeightKg -> "نزلت ${(vm.startWeightKg - vm.weightKg).clean()} كجم"
                    vm.weightKg > vm.startWeightKg -> "زدت ${(vm.weightKg - vm.startWeightKg).clean()} كجم"
                    else -> "وزنك الحالي"
                },
                modifier = Modifier.weight(1f)
            )
        }

        TargetWeightCard(vm)

        WeeklyCaloriesCard(vm)

        // ---------- الوزن ----------
        NutriCard {
            CardTitle("الوزن")
            Spacer(Modifier.height(12.dp))
            WeightChart(vm.weightLog.sortedBy { it.dayKey }.map { it.kg })
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NutriTextField(
                    value = weightInput,
                    onValueChange = { text -> weightInput = text.filter { it.isDigit() || it == '.' }.take(5) },
                    label = "",
                    placeholder = "وزنك النهارده (كجم)",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(2f)
                )
                PrimaryButton(
                    "حفظ",
                    height = 56.dp,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val kg = weightInput.toDoubleOrNull()
                        if (kg == null || kg < 30 || kg > 250) {
                            Toast.makeText(context, "اكتب وزن صحيح", Toast.LENGTH_SHORT).show()
                        } else {
                            vm.logWeight(kg)
                            weightInput = ""
                        }
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
            // آخر 3 تسجيلات
            vm.weightLog.sortedByDescending { it.dayKey }.take(3).forEach { entry ->
                RowDivider()
                KeyValueRow(key = ArabicDates.dayMonth(ArabicDates.fromKey(entry.dayKey)), value = "${entry.kg.clean()} كجم")
            }
        }
    }
}

@Composable
private fun StatCard(value: String, unit: String, label: String, modifier: Modifier) {
    NutriCard(modifier = modifier, padding = 20.dp) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(unit, fontSize = 18.sp, color = NutriColors.Ink, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
        Text(label, fontSize = 15.sp, color = NutriColors.Muted)
    }
}

// ---------------------------------------------------------------
// سعرات الأسبوع: أعمدة + خط متقطع للهدف
// ---------------------------------------------------------------
@Composable
private fun WeeklyCaloriesCard(vm: NutriViewModel) {
    val values = vm.weekCalories
    val goal = vm.calorieGoal
    val maxScale = (maxOf(values.maxOrNull() ?: 0, goal) * 1.15f).coerceAtLeast(1f)
    val days = (6 downTo 0).map { ArabicDates.shortDay(ArabicDates.daysAgo(it)) }
    val chartHeight = 170.dp

    NutriCard {
        CardTitle("سعرات الأسبوع")
        Spacer(Modifier.height(16.dp))

        Box(Modifier.fillMaxWidth().height(chartHeight)) {
            // الأعمدة (أول يوم على اليمين لأن الاتجاه RTL)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                values.forEachIndexed { index, kcal ->
                    val isToday = index == values.lastIndex
                    val color = when {
                        kcal > goal -> NutriColors.Danger
                        isToday -> NutriColors.Primary
                        else -> NutriColors.Accent
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight((kcal / maxScale).coerceIn(0.02f, 1f))
                            .background(color, RoundedCornerShape(14.dp))
                    )
                }
            }
            // خط الهدف المتقطع
            Canvas(Modifier.fillMaxSize()) {
                val y = size.height * (1f - goal / maxScale)
                drawLine(
                    color = NutriColors.Muted.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEach { day ->
                Text(
                    day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = NutriColors.Muted
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "الخط المتقطع هو هدفك ($goal). الأحمر يعني عديت الهدف.",
            fontSize = 15.sp,
            color = NutriColors.Muted
        )
    }
}

// ---------------------------------------------------------------
// منحنى الوزن
// ---------------------------------------------------------------
@Composable
private fun WeightChart(weights: List<Double>) {
    if (weights.size < 2) {
        Text("سجّل وزنك أكتر من مرة عشان تشوف المنحنى.", fontSize = 13.sp, color = NutriColors.Muted)
        return
    }
    val min = weights.min() - 0.5
    val max = weights.max() + 0.5

    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val padding = 12.dp.toPx()
        val stepX = (size.width - padding * 2) / (weights.size - 1)
        // الشارت بيمشي من الشمال لليمين (القديم → الجديد)
        val points = weights.mapIndexed { i, w ->
            Offset(
                x = padding + i * stepX,
                y = padding + (size.height - padding * 2) * (1f - ((w - min) / (max - min)).toFloat())
            )
        }
        // مساحة ملونة تحت الخط
        val area = Path().apply {
            moveTo(points.first().x, size.height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, size.height)
            close()
        }
        drawPath(
            area,
            Brush.verticalGradient(
                listOf(NutriColors.Accent.copy(alpha = 0.30f), NutriColors.Accent.copy(alpha = 0f))
            )
        )
        // الخط
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(line, NutriColors.Accent, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        // النقط (دواير فاضية)
        points.forEach {
            drawCircle(NutriColors.Surface, radius = 7.dp.toPx(), center = it)
            drawCircle(NutriColors.Primary, radius = 7.dp.toPx(), center = it, style = Stroke(3.dp.toPx()))
        }
    }
}

// ---------------------------------------------------------------
// الوزن المستهدف (لو الهدف أخس أو أضخم)
// ---------------------------------------------------------------
@Composable
private fun TargetWeightCard(vm: NutriViewModel) {
    val target = vm.targetWeightKg ?: return
    val left = vm.kgToTarget ?: 0.0
    val reached = (vm.goal == Goal.LOSE && vm.weightKg <= target) || (vm.goal == Goal.GAIN && vm.weightKg >= target)

    NutriCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                CardTitle("الوزن المستهدف")
                Text(
                    if (reached) "وصلت لهدفك 🎉" else "فاضلك ${left.clean()} كجم",
                    fontSize = 15.sp,
                    color = if (reached) NutriColors.Accent else NutriColors.Muted
                )
            }
            Text("${target.clean()} كجم", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Primary)
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(NutriColors.Chip, RoundedCornerShape(50))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(if (reached) 1f else vm.targetProgress)
                    .fillMaxHeight()
                    .background(NutriColors.Accent, RoundedCornerShape(50))
            )
        }
        Spacer(Modifier.height(8.dp))
        Row {
            Text("البداية ${vm.startWeightKg.clean()}", fontSize = 13.sp, color = NutriColors.Muted, modifier = Modifier.weight(1f))
            Text("الهدف ${target.clean()}", fontSize = 13.sp, color = NutriColors.Muted)
        }
    }
}
