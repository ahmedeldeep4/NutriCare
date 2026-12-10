package com.example.nutricare.part4_progress

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
// 11 — Profile  (+ 14 — Logout confirm)
// ===============================================================
@Composable
fun ProfileScreen(
    vm: NutriViewModel,
    onLogout: () -> Unit,
    // الصفحات دي بتتوصل في الأجزاء الجاية (null = الزرار مش ظاهر)
    onSettings: (() -> Unit)? = null,
    onEditProfile: (() -> Unit)? = null,
    onReminders: (() -> Unit)? = null,
    onHelp: (() -> Unit)? = null,
    remindersLabel: String? = null
) {
    var showLogoutSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------- الهيدر ----------
        Row(verticalAlignment = Alignment.CenterVertically) {
            ScreenHeader(title = "حسابي", subtitle = "بياناتك وهدفك", modifier = Modifier.weight(1f))
            if (onSettings != null) {
                SquareIconButton(onClick = onSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "الإعدادات", tint = NutriColors.Ink)
                }
            }
        }

        // ---------- كارت المستخدم ----------
        NutriCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBox(vm.avatar, size = 72.dp, fontSize = 34, radius = 24.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.userName, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                    Text(vm.email, fontSize = 15.sp, color = NutriColors.Muted)
                }
                if (onEditProfile != null) {
                    SquareIconButton(onClick = onEditProfile, size = 46.dp, background = NutriColors.Chip, withShadow = false) {
                        Icon(Icons.Outlined.Edit, contentDescription = "تعديل", tint = NutriColors.Ink, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // ---------- هدفك اليومي (كارت أخضر) ----------
        val heroShape = RoundedCornerShape(32.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .softShadow(heroShape, elevation = 18.dp)
                .background(HeroGradient, heroShape)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("هدفك اليومي", fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
            Text("${vm.calorieGoal}", fontSize = 60.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(
                "سعرة · ${vm.goal.emoji} ${vm.goal.longLabel}",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroChip("بروتين ${vm.proteinGoal} جم", Modifier.weight(1f))
                MacroChip("كارب ${vm.carbsGoal} جم", Modifier.weight(1f))
                MacroChip("دهون ${vm.fatGoal} جم", Modifier.weight(1f))
            }
        }

        // ---------- الإنجازات ----------
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Achievement("${vm.streakDays}", "يوم ورا بعض", Modifier.weight(1f))
            Achievement(vm.kgLost.clean(), "كجم نزلتهم", Modifier.weight(1f))
            Achievement("${vm.totalMealsLogged}", "وجبة متسجلة", Modifier.weight(1f))
        }

        // ---------- بياناتي ----------
        SectionLabel("بياناتي")
        NutriCard(padding = 18.dp) {
            val goalText = when (vm.goal) {
                Goal.MAINTAIN -> "أحافظ على وزني"
                Goal.LOSE -> "أخس"
                Goal.GAIN -> "أضخم"
            }
            val rows = listOf(
                "النوع" to (vm.gender?.label ?: "—"),
                "السن" to "${vm.age} سنة",
                "الطول" to "${vm.heightCm} سم",
                "الوزن الحالي" to "${vm.weightKg.clean()} كجم",
                "وزن البداية" to "${vm.startWeightKg.clean()} كجم",
                "الوزن المستهدف" to (vm.targetWeightKg?.let { "${it.clean()} كجم" } ?: "—"),
                "مستوى النشاط" to "${vm.activity.emoji} ${vm.activity.label}",
                "الهدف" to "${vm.goal.emoji} $goalText"
            )
            rows.forEachIndexed { i, (key, value) ->
                if (i > 0) RowDivider()
                KeyValueRow(key, value)
            }
        }

        BmiCard(vm)

        // ---------- أهدافي ----------
        SectionLabel("أهدافي")
        NutriCard(padding = 18.dp) {
            ListRow("🎯", "السعرات اليومية", value = "${vm.calorieGoal} سعرة", onClick = onEditProfile)
            RowDivider()
            ListRow("💧", "المياه", value = "${vm.waterGoal} أكواب", onClick = onSettings)
            RowDivider()
            ListRow("⚖️", "الوزن", value = weightGoalText(vm), onClick = onEditProfile)
        }

        // ---------- الحساب (الصفوف بتظهر لما صفحاتها تتعمل) ----------
        val accountRows = buildList<Triple<String, String, () -> Unit>> {
            onEditProfile?.let { add(Triple("✏️", "تعديل بياناتي", it)) }
            onSettings?.let { add(Triple("⚙️", "الإعدادات", it)) }
            onReminders?.let { add(Triple("🔔", "التذكيرات", it)) }
            onHelp?.let { add(Triple("❓", "المساعدة والدعم", it)) }
        }
        if (accountRows.isNotEmpty()) {
            SectionLabel("الحساب")
            NutriCard(padding = 18.dp) {
                accountRows.forEachIndexed { index, (emoji, title, action) ->
                    if (index > 0) RowDivider()
                    ListRow(emoji, title, value = if (emoji == "🔔") remindersLabel else null, onClick = action)
                }
            }
        }

        LogoutButton(onClick = { showLogoutSheet = true })
    }

    if (showLogoutSheet) {
        LogoutSheet(
            onConfirm = {
                showLogoutSheet = false
                onLogout()
            },
            onDismiss = { showLogoutSheet = false }
        )
    }
}

private fun weightGoalText(vm: NutriViewModel): String = when (vm.goal) {
    Goal.MAINTAIN -> "ثبات حوالين ${vm.weightKg.clean()}"
    Goal.LOSE -> vm.targetWeightKg?.let { "توصل لـ ${it.clean()} كجم" } ?: "نزول تدريجي"
    Goal.GAIN -> vm.targetWeightKg?.let { "توصل لـ ${it.clean()} كجم" } ?: "زيادة تدريجية"
}

@Composable
private fun MacroChip(text: String, modifier: Modifier) {
    Text(
        text,
        modifier = modifier
            .background(Color.White.copy(alpha = 0.15f), CircleShape)
            .padding(vertical = 10.dp),
        textAlign = TextAlign.Center,
        fontSize = 14.sp,
        color = Color.White,
        maxLines = 1
    )
}

@Composable
private fun Achievement(value: String, label: String, modifier: Modifier) {
    NutriCard(modifier = modifier, padding = 14.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
            Text(label, fontSize = 14.sp, color = NutriColors.Muted, textAlign = TextAlign.Center)
        }
    }
}

// ---------------------------------------------------------------
// مؤشر كتلة الجسم
// ---------------------------------------------------------------
@Composable
private fun BmiCard(vm: NutriViewModel) {
    val badgeColor = when {
        vm.bmi < 18.5 -> NutriColors.Carbs
        vm.bmi < 25 -> NutriColors.Accent
        vm.bmi < 30 -> NutriColors.Orange
        else -> NutriColors.Danger
    }
    // المقياس من 15 لـ 40 — نحيف يمين وسمنة شمال
    val ranges = listOf(
        Triple("نحيف", 3.5f, NutriColors.Carbs),     // 15 → 18.5
        Triple("طبيعي", 6.5f, NutriColors.Accent),   // 18.5 → 25
        Triple("زيادة", 5f, NutriColors.Orange),     // 25 → 30
        Triple("سمنة", 10f, NutriColors.Danger)      // 30 → 40
    )
    val position = ((vm.bmi.toFloat() - 15f) / 25f).coerceIn(0f, 1f)

    NutriCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "مؤشر كتلة الجسم",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = NutriColors.Ink,
                modifier = Modifier.weight(1f)
            )
            Text(
                String.format(java.util.Locale.US, "%.1f", vm.bmi),
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NutriColors.Ink
            )
            Spacer(Modifier.width(8.dp))
            Text(
                vm.bmiLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NutriColors.Ink,
                modifier = Modifier
                    .background(badgeColor, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(16.dp))

        // الشريط الملون + علامة مكانك (start = يمين في RTL)
        BoxWithConstraints(Modifier.fillMaxWidth().height(26.dp)) {
            Row(
                Modifier.fillMaxWidth().height(8.dp).align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ranges.forEach { (_, share, color) ->
                    Box(Modifier.weight(share).fillMaxSize().background(color, CircleShape))
                }
            }
            val markerSize = 24.dp
            Box(
                Modifier
                    .padding(start = (maxWidth - markerSize) * position)
                    .size(markerSize)
                    .align(Alignment.CenterStart)
                    .background(NutriColors.Surface, CircleShape)
                    .border(3.dp, NutriColors.Ink, CircleShape)
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            ranges.forEach { (label, share, _) ->
                Text(
                    label,
                    modifier = Modifier.weight(share),
                    textAlign = TextAlign.Start,
                    fontSize = 13.sp,
                    color = NutriColors.Muted
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(vm.bmiAdvice, fontSize = 15.sp, color = NutriColors.Muted, lineHeight = 22.sp)
    }
}

@Composable
fun LogoutButton(onClick: () -> Unit) {
    PillButton(
        text = "تسجيل الخروج",
        onClick = onClick,
        container = NutriColors.Danger,
        icon = Icons.AutoMirrored.Outlined.Logout
    )
}

// ===============================================================
// 14 — Logout confirm (Bottom sheet)
// ===============================================================
@Composable
fun LogoutSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ConfirmSheet(
        emoji = "👋",
        title = "عايز تسجّل خروج؟",
        text = "بياناتك محفوظة، وتقدر ترجع تكمّل من مكان ما وقفت في أي وقت.",
        confirmText = "تسجيل الخروج",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}
