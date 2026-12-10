package com.example.nutricare.part2_setup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import kotlin.math.roundToInt

// ===============================================================
// 06 — Today   و   07 — Today · empty
// ===============================================================
@Composable
fun TodayScreen(
    vm: NutriViewModel,
    onAddToMeal: (MealType) -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // ---------- الهيدر: الترحيب يمين، الأفاتار شمال ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (vm.isToday) "النهارده" else "يوم فات",
                    fontSize = 16.sp,
                    color = NutriColors.Muted
                )
                Text(
                    "أهلاً يا ${vm.firstName}.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NutriColors.Ink
                )
            }
            SquareIconButton(onClick = onOpenProfile, size = 60.dp) {
                Text(vm.avatar, fontSize = 28.sp)
            }
        }

        DayNavigator(vm)

        CaloriesHero(vm)

        // ---------- الماكروز ----------
        NutriCard(padding = 22.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                MacroRing(vm.eatenProtein, vm.proteinGoal, "بروتين", NutriColors.Protein)
                MacroRing(vm.eatenCarbs, vm.carbsGoal, "كربوهيدرات", NutriColors.Carbs)
                MacroRing(vm.eatenFat, vm.fatGoal, "دهون", NutriColors.Fat)
            }
        }

        if (vm.todayLog.isEmpty()) {
            EmptyState(isToday = vm.isToday, onAdd = { onAddToMeal(MealType.BREAKFAST) })
            WaterCard(vm)   // المياه تتسجل حتى لو لسه مفيش أكل
        } else {
            WaterCard(vm)
            MealsCard(vm, onAddToMeal)
        }
    }
}

// ---------------------------------------------------------------
// الكارت الأخضر: عدّاد السعرات المتبقية
// ---------------------------------------------------------------
@Composable
private fun CaloriesHero(vm: NutriViewModel) {
    val shape = RoundedCornerShape(36.dp)
    val progress = if (vm.calorieGoal == 0) 0f else (vm.eatenCalories.toFloat() / vm.calorieGoal).coerceIn(0f, 1f)
    val over = vm.eatenCalories - vm.calorieGoal

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(shape, elevation = 18.dp)
            .background(HeroGradient, shape)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth(0.82f).aspectRatio(2f / 1.12f),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 22.dp.toPx()
                val diameter = size.width - stroke
                val topLeft = Offset(stroke / 2, stroke / 2)
                val arcSize = Size(diameter, diameter)
                drawArc(
                    color = Color.White.copy(alpha = 0.2f),
                    startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = topLeft, size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                // التقدم بيبدأ من اليمين (اتجاه القراية بالعربي)
                if (progress > 0f) {
                    drawArc(
                        color = if (over > 0) Color(0xFFFFB4B4) else Color.White,
                        startAngle = 0f, sweepAngle = -180f * progress, useCenter = false,
                        topLeft = topLeft, size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (over > 0) "+$over" else "${vm.remainingCalories}",
                    color = Color.White,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    if (over > 0) "سعرة زيادة عن هدفك" else "سعرة متبقية",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 17.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroStat("${vm.eatenCalories}", "اتاكلت", Modifier.weight(1f))
            HeroStat("${vm.calorieGoal}", "هدفك", Modifier.weight(1f))
            HeroStat("${vm.goalPercent}%", "من الهدف", Modifier.weight(1f))
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------
// الحالة الفاضية
// ---------------------------------------------------------------
@Composable
private fun EmptyState(isToday: Boolean, onAdd: () -> Unit) {
    NutriCard(padding = 24.dp) {
        Spacer(Modifier.height(8.dp))
        Text(
            if (isToday) "لسه مسجلتش أكل النهارده" else "مفيش أكل متسجل في اليوم ده",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = NutriColors.Ink
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "ابدأ بالفطار، وكل أكلة هتضيفها هتظهر هنا مع سعراتها.",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 17.sp,
            lineHeight = 26.sp,
            color = NutriColors.Muted
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(if (isToday) "ضيف أول أكلة" else "ضيف أكلة لليوم ده", onClick = onAdd)
        Spacer(Modifier.height(8.dp))
    }
}

// ---------------------------------------------------------------
// المياه: الكوباية يمين، والكلام والأزرار جنبها
// ---------------------------------------------------------------
@Composable
private fun WaterCard(vm: NutriViewModel) {
    NutriCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WaterGlass(fill = if (vm.waterGoal == 0) 0f else vm.waterGlasses.toFloat() / vm.waterGoal)
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                CardTitle("المياه")
                Text("${vm.waterGlasses} من ${vm.waterGoal} أكواب", fontSize = 16.sp, color = NutriColors.Muted)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StepButton("−", onClick = { vm.removeWater() }, size = 46.dp)
                    StepButton(
                        "+", onClick = { vm.addWater() }, size = 46.dp,
                        container = NutriColors.Carbs, content = Color.White
                    )
                }
            }
        }
    }
}

/** كوباية مياه بتتملى حسب عدد الأكواب */
@Composable
private fun WaterGlass(fill: Float) {
    val shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(84.dp)
            .clip(shape)
            .border(3.dp, NutriColors.Carbs, shape)
            .padding(3.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(fill.coerceIn(0f, 1f))
                .background(Brush.verticalGradient(listOf(Color(0xFF6AA2FF), Color(0xFF3B7BF0))))
        )
    }
}

// ---------------------------------------------------------------
// وجباتي
// ---------------------------------------------------------------
@Composable
private fun MealsCard(vm: NutriViewModel, onAddToMeal: (MealType) -> Unit) {
    var editing by remember { mutableStateOf<LoggedFood?>(null) }
    editing?.let { item ->
        EditItemSheet(
            item = item,
            onSave = { qty, meal -> vm.updateFood(item.id, qty, meal); editing = null },
            onDelete = { vm.removeFood(item); editing = null },
            onDismiss = { editing = null }
        )
    }
    NutriCard {
        CardTitle("وجباتي")
        MealType.entries.forEachIndexed { index, meal ->
            if (index > 0) {
                Spacer(Modifier.height(8.dp))
                RowDivider()
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox(meal.emoji, size = 46.dp, radius = 14.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(meal.label, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
                    Text("${vm.mealCalories(meal)} سعرة", fontSize = 15.sp, color = NutriColors.Muted)
                }
                StepButton(
                    "+", onClick = { onAddToMeal(meal) }, size = 44.dp,
                    container = NutriColors.Primary, content = Color.White, shape = CircleShape
                )
            }
            vm.mealItems(meal).forEach { item ->
                RowDivider()
                MealItemRow(item, onClick = { editing = item }, onDelete = { vm.removeFood(item) })
            }
        }
    }
}

@Composable
private fun MealItemRow(item: LoggedFood, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(60.dp)) // عشان الاسم يبقى تحت اسم الوجبة
        Column(Modifier.weight(1f)) {
            Text(item.food.name, fontSize = 17.sp, color = NutriColors.Ink)
            if (item.quantity != 1.0) {
                Text("${item.quantity.clean()} ${item.food.unit}", fontSize = 13.sp, color = NutriColors.Muted)
            }
        }
        Text("${item.calories}", fontSize = 16.sp, color = NutriColors.Muted)
        Spacer(Modifier.width(14.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(NutriColors.Chip)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Text("×", fontSize = 18.sp, color = NutriColors.Muted)
        }
    }
}

// ---------------------------------------------------------------
// التنقل بين الأيام  ‹ الثلاثاء، 24 نوفمبر ›
// ---------------------------------------------------------------
@Composable
private fun DayNavigator(vm: NutriViewModel) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .softShadow(shape, elevation = 6.dp)
            .background(NutriColors.Surface, shape)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // اليوم اللي قبله (في الـ RTL السهم ده بيشاور يمين)
        IconButton(onClick = { vm.previousDay() }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "اليوم اللي قبله", tint = NutriColors.Ink)
        }
        Column(
            Modifier.weight(1f).clickable { vm.goToToday() },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                ArabicDates.fullDate(ArabicDates.fromKey(vm.selectedDay)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = NutriColors.Ink
            )
            if (!vm.isToday) {
                Text("ارجع للنهارده", fontSize = 13.sp, color = NutriColors.Accent)
            }
        }
        // اليوم اللي بعده (مش بيروح للمستقبل)
        IconButton(onClick = { vm.nextDay() }, enabled = !vm.isToday) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "اليوم اللي بعده",
                tint = if (vm.isToday) NutriColors.Line else NutriColors.Ink
            )
        }
    }
}

// ---------------------------------------------------------------
// تعديل أكلة متسجلة (الكمية أو الوجبة)
// ---------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditItemSheet(
    item: LoggedFood,
    onSave: (Double, MealType) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var quantity by remember(item.id) { mutableDoubleStateOf(item.quantity) }
    var meal by remember(item.id) { mutableStateOf(item.meal) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = NutriColors.Surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBox(item.food.emoji, size = 56.dp, fontSize = 28, radius = 18.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.food.name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                    Text("${(item.food.calories * quantity).roundToInt()} سعرة", fontSize = 16.sp, color = NutriColors.Primary)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StepButton("+", onClick = { if (quantity < 10) quantity += 0.5 }, size = 52.dp)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(quantity.clean(), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                    Text(item.food.unit, fontSize = 14.sp, color = NutriColors.Muted)
                }
                StepButton("−", onClick = { if (quantity > 0.5) quantity -= 0.5 }, size = 52.dp)
            }
            SectionLabel("الوجبة")
            MealPills(selected = meal, onSelect = { meal = it })
            PrimaryButton("حفظ التعديل", onClick = { onSave(quantity, meal) })
            PillButton("امسح الأكلة", onClick = onDelete, container = NutriColors.Chip, content = NutriColors.Danger)
        }
    }
}
