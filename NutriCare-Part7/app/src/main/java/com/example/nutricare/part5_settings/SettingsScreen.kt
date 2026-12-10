package com.example.nutricare.part5_settings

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
import com.example.nutricare.part4_progress.*

// ===============================================================
// الإعدادات — الأقسام اللي جاية في أجزاء تانية بتتبعت كـ slots
// ===============================================================
@Composable
fun SettingsScreen(
    vm: NutriViewModel,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onLogout: () -> Unit,
    onChangePassword: (() -> Unit)? = null,
    remindersSection: @Composable () -> Unit = {},
    supportSection: @Composable () -> Unit = {},
    deleteAccountSection: @Composable () -> Unit = {}
) {
    var showLogoutSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BackTopBar(onBack = onBack, title = "الإعدادات")

        // ملخص الحساب
        NutriCard(padding = 18.dp) {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onEditProfile),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmojiBox(vm.avatar, size = 60.dp, fontSize = 30, radius = 20.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(vm.userName, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
                    Text(vm.email, fontSize = 15.sp, color = NutriColors.Muted)
                }
                Chevron()
            }
        }

        SectionLabel("الحساب")
        NutriCard(padding = 18.dp) {
            ListRow("👤", "البيانات الشخصية", onClick = onEditProfile)
            RowDivider()
            ListRow("📧", "البريد الإلكتروني", trailing = {
                Text(vm.email, fontSize = 15.sp, color = NutriColors.Muted)
            })
            if (onChangePassword != null) {
                RowDivider()
                ListRow("🔒", "تغيير كلمة السر", onClick = onChangePassword)
            }
        }

        SectionLabel("الأهداف والوحدات")
        NutriCard(padding = 18.dp) {
            ListRow("🎯", "الهدف اليومي", value = "${vm.calorieGoal} سعرة", onClick = onEditProfile)
            RowDivider()
            // كل ضغطة بتزوّد كوباية (من 6 لـ 12)
            ListRow("💧", "هدف المياه", value = "${vm.waterGoal} أكواب", onClick = {
                vm.changeWaterGoal(if (vm.waterGoal >= 12) 6 else vm.waterGoal + 1)
            })
            RowDivider()
            ListRow("📏", "الوحدات", trailing = {
                Text("كجم · سم", fontSize = 15.sp, color = NutriColors.Muted)
            })
        }

        remindersSection()

        SectionLabel("اللغة")
        NutriCard(padding = 18.dp) {
            ListRow("🌐", "اللغة", trailing = {
                Text("العربية", fontSize = 15.sp, color = NutriColors.Muted)
            })
        }

        supportSection()

        LogoutButton(onClick = { showLogoutSheet = true })
        deleteAccountSection()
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

// ===============================================================
// 13 — Edit profile
// ===============================================================
@Composable
fun EditProfileScreen(vm: NutriViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    // نسخة مؤقتة: مش بنغيّر الـ ViewModel غير لما ندوس حفظ
    var name by remember { mutableStateOf(vm.userName) }
    var gender by remember { mutableStateOf(vm.gender) }
    var age by remember { mutableStateOf<Double?>(vm.age.toDouble().takeIf { it > 0 }) }
    var height by remember { mutableStateOf<Double?>(vm.heightCm.toDouble().takeIf { it > 0 }) }
    var weight by remember { mutableStateOf<Double?>(vm.weightKg.takeIf { it > 0 }) }
    var activity by remember { mutableStateOf<ActivityLevel?>(vm.activity) }
    var goal by remember { mutableStateOf<Goal?>(vm.goal) }
    var target by remember { mutableStateOf(vm.targetWeightKg) }

    val needsTarget = goal != null && goal != Goal.MAINTAIN
    val canSave = name.isNotBlank() && gender != null && age != null && height != null &&
        weight != null && activity != null && goal != null && (!needsTarget || target != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackTopBar(onBack = onClose, title = "تعديل بياناتي")

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiBox(gender?.emoji ?: "🙂", size = 96.dp, fontSize = 46, radius = 30.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                "الصورة بتتغير حسب النوع",
                color = NutriColors.Muted,
                fontSize = 14.sp
            )
        }

        NutriTextField(
            value = name, onValueChange = { name = it },
            label = "الاسم", leadingIcon = Icons.Outlined.Person,
            error = if (name.isBlank()) "اكتب اسمك" else null
        )
        // الإيميل هو اسم الدخول، فمش بيتغير من هنا
        NutriTextField(
            value = vm.email, onValueChange = { },
            label = "البريد الإلكتروني", leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email, readOnly = true
        )

        BodyDataCard(
            gender = gender, onGender = { gender = it },
            age = age, onAge = { age = it },
            height = height, onHeight = { height = it },
            weight = weight, onWeight = { weight = it }
        )
        ActivityGoalCard(
            activity = activity, onActivity = { activity = it },
            goal = goal, onGoal = { goal = it },
            target = target, onTarget = { target = it },
            currentWeight = weight
        )

        Spacer(Modifier.height(4.dp))
        PrimaryButton("حفظ التعديلات", enabled = canSave, onClick = {
            vm.updateProfile(
                name = name, g = gender!!, a = age!!.toInt(), h = height!!.toInt(), w = weight!!,
                act = activity!!, gl = goal!!, target = target
            )
            Toast.makeText(context, "اتحفظت ✅", Toast.LENGTH_SHORT).show()
            onClose()
        })
        LightButton("إلغاء", onClick = onClose)
    }
}
