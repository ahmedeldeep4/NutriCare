package com.example.nutricare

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
        PrimaryButton(
            text = if (vm.authBusy) "استنى…" else "حفظ كلمة السر",
            enabled = !vm.authBusy,
            onClick = {
                submitted = true
                if (password.length >= 8 && password != current && confirm == password) {
                    // بنستنى رد Firebase
                    vm.changePassword(current, password) { error ->
                        when {
                            error == null -> {
                                Toast.makeText(context, "اتغيرت كلمة السر ✅", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                            error.contains("الحالية") -> currentError = error
                            else -> Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        )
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

// ===============================================================
// المساعدة (أسئلة شائعة)
// ===============================================================
private val faqs = listOf(
    "السعرات اليومية بتتحسب إزاي؟" to
        "بنستخدم معادلة Mifflin-St Jeor: بنحسب السعرات اللي جسمك بيحرقها وهو مرتاح من وزنك وطولك وسنك ونوعك، " +
        "ونضربها في مستوى نشاطك، وبعدين نقلل 500 سعرة لو هدفك تخس أو نزود 300 لو هدفك تضخم.",
    "إزاي أضيف أكلة مش موجودة؟" to
        "من صفحة \"ضيف أكلة\" انزل لكارت \"أكلة مش في القايمة\" واكتب الاسم والسعرات. الأكلة هتتحفظ في \"أكلاتي\".",
    "الباركود بيشتغل إزاي؟" to
        "بنقرا رقم الباركود بالكاميرا أو من صورة، وبعدين ندوّر عليه في Open Food Facts، وهي قاعدة بيانات مجانية " +
        "فيها ملايين المنتجات. محتاج إنترنت. لو المنتج مش موجود تقدر تضيفه يدوي.",
    "أعدّل أو أمسح أكلة سجلتها إزاي؟" to
        "من صفحة \"اليوم\" دوس على الأكلة: هيفتح شباك تغيّر منه الكمية أو الوجبة أو تمسحها.",
    "أشوف الأيام اللي فاتت إزاي؟" to
        "في صفحة \"اليوم\" استخدم الأسهم اللي جنب التاريخ. ودوس على التاريخ عشان ترجع للنهارده.",
    "بياناتي بتتحفظ فين؟" to
        "حسابك (الإيميل وكلمة السر والاسم) محفوظ على Firebase، فتقدر تدخل بيه من أي موبايل. " +
            "أما الأكل والوزن والإعدادات فمحفوظين على موبايلك."
)

@Composable
fun HelpScreen(onBack: () -> Unit, onContact: () -> Unit) {
    var open by remember { mutableIntStateOf(-1) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackTopBar(onBack = onBack, title = "المساعدة")
        SectionLabel("أسئلة بتتسأل كتير")
        faqs.forEachIndexed { i, (question, answer) ->
            NutriCard(padding = 18.dp, modifier = Modifier.clickable { open = if (open == i) -1 else i }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(question, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink, modifier = Modifier.weight(1f))
                    Text(if (open == i) "−" else "+", fontSize = 22.sp, color = NutriColors.Primary)
                }
                if (open == i) {
                    Spacer(Modifier.height(8.dp))
                    Text(answer, fontSize = 15.sp, lineHeight = 24.sp, color = NutriColors.Muted)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        LightButton("لسه محتاج مساعدة؟ كلّمنا", onClick = onContact)
    }
}

// ===============================================================
// تواصل معانا (Implicit intent للإيميل — Practical 4.4)
// ===============================================================
const val SUPPORT_EMAIL = "support@nutricare.app"   // غيّريه لإيميل الفريق

@Composable
fun ContactScreen(vm: NutriViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackTopBar(onBack = onBack, title = "تواصل معانا")
        Text(
            "عندك اقتراح أو مشكلة؟ ابعتلنا وهنرد عليك على $SUPPORT_EMAIL",
            fontSize = 16.sp, lineHeight = 24.sp, color = NutriColors.Muted
        )
        NutriTextField(
            value = subject, onValueChange = { subject = it },
            label = "الموضوع", placeholder = "مثلاً: اقتراح أكلة جديدة",
            error = if (submitted && subject.isBlank()) "اكتب الموضوع" else null
        )
        NutriTextField(
            value = message, onValueChange = { message = it },
            label = "الرسالة", placeholder = "اكتب رسالتك هنا...",
            singleLine = false, minLines = 5,
            error = if (submitted && message.isBlank()) "اكتب رسالتك" else null
        )
        PrimaryButton("ابعت", onClick = {
            submitted = true
            if (subject.isNotBlank() && message.isNotBlank()) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                    putExtra(Intent.EXTRA_SUBJECT, "NutriCare: $subject")
                    putExtra(Intent.EXTRA_TEXT, "$message\n\n— ${vm.userName} (${vm.email})")
                }
                try {
                    context.startActivity(intent)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, "مفيش تطبيق إيميل على الموبايل", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
}

// ===============================================================
// الشروط والخصوصية
// ===============================================================
@Composable
fun TermsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BackTopBar(onBack = onBack, title = "الشروط والخصوصية")
        NutriCard {
            TextSection(
                "استخدام التطبيق",
                "NutriCare بيساعدك تتابع أكلك وسعراتك. الأرقام اللي بيطلعها تقديرية، ومش بديل عن رأي دكتور أو أخصائي تغذية، " +
                    "خصوصاً لو عندك حالة صحية أو حامل أو بتاخد أدوية."
            )
            Spacer(Modifier.height(18.dp))
            TextSection(
                "بياناتك",
                "حسابك (الاسم والإيميل) محفوظ على Firebase من Google، وكلمة السر متشفرة ومحدش يقدر يشوفها. " +
                    "الوزن والأكل بيتحفظوا على موبايلك بس. تقدر تمسح كل ده في أي وقت من الإعدادات ← حذف الحساب."
            )
            Spacer(Modifier.height(18.dp))
            TextSection(
                "الباركود",
                "لما تمسح باركود، بنبعت رقم الباركود بس لـ Open Food Facts عشان نجيب بيانات المنتج. مش بنبعت أي بيانات عنك."
            )
            Spacer(Modifier.height(18.dp))
            TextSection(
                "الإشعارات",
                "التذكيرات اختيارية، وتقدر تقفلها أو تغيّر مواعيدها من الإعدادات."
            )
        }
    }
}
