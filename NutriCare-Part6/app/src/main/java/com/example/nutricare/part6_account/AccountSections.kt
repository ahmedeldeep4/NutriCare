package com.example.nutricare.part6_account

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import com.example.nutricare.part2_setup.*
import com.example.nutricare.part4_progress.*

// ===============================================================
// قسم التذكيرات في الإعدادات
// ===============================================================
@Composable
fun RemindersSettingsSection(vm: NutriViewModel, onReminders: () -> Unit) {
    val askNotifications = rememberNotificationPermissionRequest()
    val r = vm.reminders

    SectionLabel("التذكيرات")
    NutriCard(padding = 18.dp) {
        ListRow("🍳", "تذكير الوجبات", subtitle = r.mealTimes.joinToString(" · ") { ArabicDates.time(it) }, trailing = {
            NutriSwitch(r.meals) { on ->
                if (on) askNotifications()
                vm.updateReminders(r.copy(meals = on))
            }
        })
        RowDivider()
        ListRow("💧", "تذكير المياه", subtitle = "كل ${r.waterEveryHours} ساعات", trailing = {
            NutriSwitch(r.water) { on ->
                if (on) askNotifications()
                vm.updateReminders(r.copy(water = on))
            }
        })
        RowDivider()
        ListRow("⚖️", "تذكير الوزن", subtitle = "كل ${ArabicDates.dayNames[r.weightDay - 1]}", trailing = {
            NutriSwitch(r.weight) { on ->
                if (on) askNotifications()
                vm.updateReminders(r.copy(weight = on))
            }
        })
        RowDivider()
        ListRow("⏰", "مواعيد التذكيرات", onClick = onReminders)
    }
}

// ===============================================================
// حذف الحساب (الكلمة الحمرا + شيت التأكيد)
// ===============================================================
@Composable
fun DeleteAccountSection(vm: NutriViewModel, onDeleted: () -> Unit) {
    val context = LocalContext.current
    var showDeleteSheet by remember { mutableStateOf(false) }

    Text(
        "حذف الحساب",
        modifier = Modifier.fillMaxWidth().clickable { showDeleteSheet = true }.padding(8.dp),
        textAlign = TextAlign.Center,
        color = NutriColors.Danger,
        fontSize = 16.sp
    )

    if (showDeleteSheet) {
        ConfirmSheet(
            emoji = "🗑️",
            title = "متأكد إنك عايز تمسح حسابك؟",
            text = "كل بياناتك هتتمسح: الأكل والوزن والإعدادات. الخطوة دي مينفعش ترجع فيها.",
            confirmText = "امسح حسابي نهائياً",
            onConfirm = {
                showDeleteSheet = false
                vm.deleteAccount()
                Toast.makeText(context, "اتمسح الحساب", Toast.LENGTH_SHORT).show()
                onDeleted()
            },
            onDismiss = { showDeleteSheet = false }
        )
    }
}

@Composable
fun NutriSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = NutriColors.Accent,
            checkedBorderColor = NutriColors.Accent,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = NutriColors.Chip,
            uncheckedBorderColor = NutriColors.Chip
        )
    )
}
