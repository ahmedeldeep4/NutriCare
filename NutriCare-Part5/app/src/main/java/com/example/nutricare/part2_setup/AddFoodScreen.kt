package com.example.nutricare.part2_setup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import kotlin.math.roundToInt

// ===============================================================
// 08 — Add food
// ===============================================================
@Composable
fun AddFoodScreen(
    vm: NutriViewModel,
    initialMeal: MealType,
    // null لحد ما جزء 3 يعمل تفاصيل الأكلة والباركود
    onFoodClick: ((Food, MealType) -> Unit)? = null,
    onScanBarcode: ((MealType) -> Unit)? = null
) {
    val context = LocalContext.current
    var meal by remember(initialMeal) { mutableStateOf(initialMeal) }
    var query by remember { mutableStateOf("") }
    var customName by remember { mutableStateOf("") }
    var customCalories by remember { mutableStateOf("") }

    var filter by remember { mutableStateOf(0) }   // 0 الكل، 1 المفضلة، 2 أكلاتي
    val source = when (filter) {
        1 -> (FoodCatalog.foods + vm.myFoods).filter { vm.isFavorite(it.id) }
        2 -> vm.myFoods.toList()
        else -> FoodCatalog.foods + vm.myFoods
    }
    val results = source.filter { it.matches(query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            title = "ضيف أكلة",
            subtitle = "${meal.label} · ${vm.mealCalories(meal)} سعرة لحد دلوقتي"
        )

        MealPills(selected = meal, onSelect = { meal = it })

        // البحث (أبيض بظل) + زرار الباركود
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).softShadow(RoundedCornerShape(28.dp), elevation = 8.dp)) {
                NutriTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "",
                    placeholder = "ابحث: فول، فراخ، أرز...",
                    leadingIcon = Icons.Outlined.Search,
                    container = NutriColors.Surface
                )
            }
            if (onScanBarcode != null) {
                SquareIconButton(onClick = { onScanBarcode(meal) }, size = 56.dp, background = NutriColors.Primary) {
                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = "مسح باركود", tint = Color.White)
                }
            }
        }

        // الكل / المفضلة / أكلاتي
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // "المفضلة" بتظهر لما تفاصيل الأكلة (اللي فيها زرار القلب) تتعمل
            val chipOptions = if (onFoodClick != null) {
                listOf(0 to "الكل", 1 to "♥ المفضلة", 2 to "أكلاتي")
            } else {
                listOf(0 to "الكل", 2 to "أكلاتي")
            }
            chipOptions.forEach { (i, label) ->
                val selected = filter == i
                Text(
                    label,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) NutriColors.Chip else Color.Transparent)
                        .border(1.dp, if (selected) NutriColors.Accent else NutriColors.Line, CircleShape)
                        .clickable { filter = i }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = NutriColors.Ink
                )
            }
        }

        // ---------- شبكة الأكلات (كل صف فيه 2) ----------
        if (results.isEmpty()) {
            Text(
                when {
                    filter == 1 && query.isBlank() -> "لسه مفيش أكلات في المفضلة. دوس ♡ في تفاصيل أي أكلة."
                    filter == 2 && query.isBlank() -> "الأكلات اللي هتضيفها يدوي أو بالباركود هتظهر هنا."
                    else -> "مفيش أكلة بالاسم ده. ضيفها تحت 👇 أو امسح الباركود"
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = NutriColors.Muted
            )
        }
        results.chunked(2).forEach { rowFoods ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                rowFoods.forEach { food ->
                    FoodTile(
                        food = food,
                        onOpen = {
                            if (onFoodClick != null) {
                                onFoodClick(food, meal)
                            } else {
                                vm.addFood(food, 1.0, meal)
                                Toast.makeText(context, "اتضاف ${food.name} لل${meal.label} ✅", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onQuickAdd = {
                            vm.addFood(food, 1.0, meal)
                            Toast.makeText(context, "اتضاف ${food.name} لل${meal.label} ✅", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                // لو الصف فيه أكلة واحدة، نسيب مكان فاضي عشان متتمطش
                if (rowFoods.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // ---------- أكلة مش في القايمة ----------
        NutriCard {
            CardTitle("أكلة مش في القايمة؟")
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NutriTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    label = "",
                    placeholder = "الاسم",
                    modifier = Modifier.weight(2f)
                )
                NutriTextField(
                    value = customCalories,
                    onValueChange = { text -> customCalories = text.filter { it.isDigit() }.take(4) },
                    label = "",
                    placeholder = "سعرات",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton("إضافة", height = 50.dp, onClick = {
                val kcal = customCalories.toIntOrNull()
                if (customName.isBlank() || kcal == null || kcal == 0) {
                    Toast.makeText(context, "اكتب الاسم والسعرات", Toast.LENGTH_SHORT).show()
                } else {
                    vm.addCustomFood(customName.trim(), kcal, meal)
                    Toast.makeText(context, "اتضافت ${customName.trim()} ✅", Toast.LENGTH_SHORT).show()
                    customName = ""
                    customCalories = ""
                }
            })
        }
    }
}

/** كارت الأكلة: الضغط عليه يفتح التفاصيل، والـ + بيضيف حصة واحدة على طول */
@Composable
private fun FoodTile(food: Food, onOpen: () -> Unit, onQuickAdd: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .softShadow(shape)
            .clip(shape)
            .background(NutriColors.Surface)
            .clickable(onClick = onOpen)
            .padding(18.dp)
    ) {
        Text(food.emoji, fontSize = 40.sp)
        Spacer(Modifier.height(6.dp))
        Text(food.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink, maxLines = 1)
        Text("بروتين ${food.protein} جم", fontSize = 14.sp, color = NutriColors.Muted, maxLines = 1)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${food.calories} سعرة",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = NutriColors.Primary,
                modifier = Modifier.weight(1f)
            )
            StepButton(
                "+", onClick = onQuickAdd, size = 38.dp,
                container = NutriColors.Primary, content = Color.White, shape = CircleShape
            )
        }
    }
}
