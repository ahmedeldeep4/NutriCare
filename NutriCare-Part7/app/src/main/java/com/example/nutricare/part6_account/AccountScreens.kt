package com.example.nutricare.part6_account

import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import com.example.nutricare.part2_setup.*
import com.example.nutricare.part4_progress.*

// ===============================================================
// تغيير كلمة السر
// ===============================================================
@Composable
fun ChangePasswordScreen(vm: NutriViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var current by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var currentError by remember { mutableStateOf<String?>(null) }

    val newError = when {
        submitted && password.length < 8 -> "8 حروف على الأقل"
        submitted && password == current -> "اختار كلمة سر مختلفة عن الحالية"
        else -> null
    }
    val confirmError = if (confirm.isNotEmpty() && confirm != password) "كلمتين السر مش زي بعض" else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BackTopBar(onBack = onBack, title = "تغيير كلمة السر")
        NutriCard(padding = 18.dp) {
            NutriTextField(
                value = current, onValueChange = { current = it; currentError = null },
                label = "كلمة السر الحالية", leadingIcon = Icons.Outlined.Lock,
                isPassword = true, error = currentError
            )
            Spacer(Modifier.height(16.dp))
            NutriTextField(
                value = password, onValueChange = { password = it },
                label = "كلمة السر الجديدة", placeholder = "8 حروف على الأقل",
                leadingIcon = Icons.Outlined.Lock, isPassword = true, error = newError
            )
            if (password.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                PasswordStrength(password)
            }
            Spacer(Modifier.height(16.dp))
            NutriTextField(
                value = confirm, onValueChange = { confirm = it },
                label = "تأكيد كلمة السر الجديدة", leadingIcon = Icons.Outlined.Lock,
                isPassword = true, error = confirmError
            )
        }
        PrimaryButton("حفظ كلمة السر", onClick = {
            submitted = true
            if (password.length >= 8 && password != current && confirm == password) {
                currentError = vm.changePassword(current, password)
                if (currentError == null) {
                    Toast.makeText(context, "اتغيرت كلمة السر ✅", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            }
        })
    }
}

// ===============================================================
// مواعيد التذكيرات
// ===============================================================
@Composable
fun RemindersScreen(vm: NutriViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val askNotifications = rememberNotificationPermissionRequest()
    val r = vm.reminders
    val mealNames = listOf("🌅 الفطار", "☀️ الغدا", "🌙 العشا")

    fun update(newSettings: ReminderSettings) {
        askNotifications()
        vm.updateReminders(newSettings)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BackTopBar(onBack = onBack, title = "مواعيد التذكيرات")

        // ---------- الوجبات ----------
        SectionLabel("تذكير الوجبات")
        NutriCard(padding = 18.dp) {
            ListRow("🍳", "تذكير الوجبات", trailing = {
                NutriSwitch(r.meals) { update(r.copy(meals = it)) }
            })
            r.mealTimes.forEachIndexed { i, minutes ->
                RowDivider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = r.meals) {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    val times = r.mealTimes.toMutableList()
                                    times[i] = h * 60 + m
                                    update(r.copy(mealTimes = times))
                                },
                                minutes / 60, minutes % 60, false
                            ).show()
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(mealNames[i], fontSize = 17.sp, color = NutriColors.Ink, modifier = Modifier.weight(1f))
                    Text(
                        ArabicDates.time(minutes),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (r.meals) NutriColors.Primary else NutriColors.Muted
                    )
                    Spacer(Modifier.width(4.dp))
                    Chevron()
                }
            }
        }

        // ---------- المياه ----------
        SectionLabel("تذكير المياه")
        NutriCard(padding = 18.dp) {
            ListRow("💧", "تذكير المياه", subtitle = "مش بيشتغل من 11 بالليل لـ 8 الصبح", trailing = {
                NutriSwitch(r.water) { update(r.copy(water = it)) }
            })
            Spacer(Modifier.height(8.dp))
            Text("كل قد إيه؟", fontSize = 15.sp, color = NutriColors.Muted)
            Spacer(Modifier.height(10.dp))
            ChoiceRow(
                options = listOf(1, 2, 3, 4).map { it to "كل $it ساعة" },
                selected = r.waterEveryHours,
                enabled = r.water,
                onSelect = { update(r.copy(waterEveryHours = it)) }
            )
        }

        // ---------- الوزن ----------
        SectionLabel("تذكير الوزن")
        NutriCard(padding = 18.dp) {
            ListRow("⚖️", "تذكير الوزن", subtitle = "الساعة 9 الصبح", trailing = {
                NutriSwitch(r.weight) { update(r.copy(weight = it)) }
            })
            Spacer(Modifier.height(8.dp))
            Text("يوم إيه في الأسبوع؟", fontSize = 15.sp, color = NutriColors.Muted)
            Spacer(Modifier.height(10.dp))
            ChoiceRow(
                // Calendar.SUNDAY = 1 ... SATURDAY = 7
                options = ArabicDates.dayNames.mapIndexed { i, name -> (i + 1) to name },
                selected = r.weightDay,
                enabled = r.weight,
                onSelect = { update(r.copy(weightDay = it)) }
            )
        }

        Text(
            "لو الإشعارات مش بتظهر، اتأكد إن إذن الإشعارات مفعّل لـ NutriCare من إعدادات الموبايل.",
            fontSize = 14.sp, lineHeight = 21.sp, color = NutriColors.Muted
        )
    }
}

/** صف اختيارات بيتسحب بالعرض */
@Composable
private fun ChoiceRow(
    options: List<Pair<Int, String>>,
    selected: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Text(
                label,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected && enabled) NutriColors.Primary else NutriColors.Chip)
                    .clickable(enabled = enabled) { onSelect(value) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected && enabled) Color.White else if (enabled) NutriColors.Ink else NutriColors.Muted
            )
        }
    }
}
