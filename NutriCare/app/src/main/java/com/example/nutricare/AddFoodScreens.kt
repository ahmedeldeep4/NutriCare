package com.example.nutricare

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
import kotlin.math.roundToInt

// ===============================================================
// 08 — Add food
// ===============================================================
@Composable
fun AddFoodScreen(
    vm: NutriViewModel,
    initialMeal: MealType,
    onFoodClick: (Food, MealType) -> Unit,
    onScanBarcode: (MealType) -> Unit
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
            SquareIconButton(onClick = { onScanBarcode(meal) }, size = 56.dp, background = NutriColors.Primary) {
                Icon(Icons.Outlined.QrCodeScanner, contentDescription = "مسح باركود", tint = Color.White)
            }
        }

        // الكل / المفضلة / أكلاتي
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("الكل", "♥ المفضلة", "أكلاتي").forEachIndexed { i, label ->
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
                        onOpen = { onFoodClick(food, meal) },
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

// ===============================================================
// 09 — Food details
// ===============================================================
@Composable
fun FoodDetailsScreen(
    food: Food,
    initialMeal: MealType,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onAdd: (quantity: Double, meal: MealType) -> Unit
) {
    var quantity by remember { mutableDoubleStateOf(1.0) }
    var meal by remember { mutableStateOf(initialMeal) }
    val total = (food.calories * quantity).roundToInt()

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // العنوان يمين، والقلب وسهم الرجوع ← شمال جنب بعض
            BackTopBar(onBack = onBack, title = "تفاصيل الأكلة") {
                SquareIconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "مفضلة",
                        tint = NutriColors.Protein
                    )
                }
            }

            // ---------- صورة + اسم ----------
            NutriCard(padding = 24.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(150.dp).background(NutriColors.Chip, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(food.emoji, fontSize = 72.sp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(food.name, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                    Text("${food.calories} سعرة · ${food.perText}", fontSize = 16.sp, color = NutriColors.Muted)
                }
            }

            // ---------- الماكروز ----------
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroBox("بروتين", food.protein * quantity, NutriColors.Protein, Modifier.weight(1f))
                MacroBox("كربوهيدرات", food.carbs * quantity, NutriColors.Carbs, Modifier.weight(1f))
                MacroBox("دهون", food.fat * quantity, NutriColors.Fat, Modifier.weight(1f))
            }

            // ---------- الكمية ----------
            NutriCard {
                Text("الكمية", fontSize = 16.sp, color = NutriColors.Muted)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    StepButton("+", onClick = { if (quantity < 10) quantity += 0.5 }, size = 56.dp)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(quantity.clean(), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                        Text(food.unit, fontSize = 15.sp, color = NutriColors.Muted)
                    }
                    StepButton("−", onClick = { if (quantity > 0.5) quantity -= 0.5 }, size = 56.dp)
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(0.5 to "½", 1.0 to "1", 1.5 to "1½", 2.0 to "2").forEach { (value, label) ->
                        val selected = quantity == value
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(CircleShape)
                                .background(if (selected) NutriColors.Primary else NutriColors.Chip)
                                .clickable { quantity = value },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else NutriColors.Ink
                            )
                        }
                    }
                }
            }

            SectionLabel("الوجبة")
            MealPills(selected = meal, onSelect = { meal = it })
        }

        // ---------- تحت: الإجمالي + زرار الإضافة ----------
        Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                Text("الإجمالي", fontSize = 18.sp, color = NutriColors.Muted, modifier = Modifier.weight(1f))
                Text("$total سعرة", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Primary)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton("أضف لل${meal.label}", onClick = { onAdd(quantity, meal) })
        }
    }
}

@Composable
private fun MacroBox(label: String, grams: Double, color: Color, modifier: Modifier) {
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .softShadow(shape)
            .background(NutriColors.Surface, shape)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.width(28.dp).height(5.dp).background(color, CircleShape))
        Spacer(Modifier.height(10.dp))
        Text("${grams.roundToInt()} جم", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
        Text(label, fontSize = 14.sp, color = NutriColors.Muted)
    }
}
