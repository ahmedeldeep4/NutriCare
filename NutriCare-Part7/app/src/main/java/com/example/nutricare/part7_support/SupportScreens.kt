package com.example.nutricare.part7_support

import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.outlined.Lock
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
        "كل بياناتك محفوظة على موبايلك بس. لو مسحت التطبيق أو مسحت حسابك، البيانات هتتمسح."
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
                "بياناتك (الاسم، الإيميل، الوزن، الأكل) بتتحفظ على موبايلك بس، ومش بنبعتها لأي سيرفر. " +
                    "تقدر تمسحها كلها في أي وقت من الإعدادات ← حذف الحساب."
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

/** صفحة نصوص بسيطة (الشروط، الخصوصية) */
@Composable
fun TextSection(title: String, body: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
        Spacer(Modifier.height(6.dp))
        Text(body, fontSize = 16.sp, lineHeight = 26.sp, color = NutriColors.Muted)
    }
}

// ===============================================================
// قسم الدعم في الإعدادات
// ===============================================================
@Composable
fun SupportSection(onHelp: () -> Unit, onContact: () -> Unit, onTerms: () -> Unit) {
    SectionLabel("الدعم")
    NutriCard(padding = 18.dp) {
        ListRow("❓", "المساعدة", onClick = onHelp)
        RowDivider()
        ListRow("💬", "تواصل معانا", onClick = onContact)
        RowDivider()
        ListRow("📄", "الشروط والخصوصية", onClick = onTerms)
    }
}
