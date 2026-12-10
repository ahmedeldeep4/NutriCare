package com.example.nutricare.part2_setup

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*

// ===============================================================
// 04 — Forgot password
// ===============================================================
@Composable
fun ForgotPasswordScreen(
    accountExists: (String) -> Boolean,
    onBack: () -> Unit,
    onSent: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BackTopBar(onBack = onBack)
        Spacer(Modifier.height(16.dp))
        BigTitle(
            "نسيت كلمة السر؟",
            "ولا يهمك. اكتب الإيميل اللي سجّلت بيه، وبعدها اختار كلمة سر جديدة على طول."
        )
        Spacer(Modifier.height(8.dp))
        NutriTextField(
            value = email,
            onValueChange = { email = it; error = null },
            label = "الإيميل",
            placeholder = "name@gmail.com",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            error = error
        )

        Spacer(Modifier.weight(1f))

        PrimaryButton("كمّل", onClick = {
            error = when {
                !isValidEmail(email) -> "اكتب إيميل صحيح"
                !accountExists(email) -> "مفيش حساب بالإيميل ده"
                else -> null
            }
            if (error == null) onSent(email.trim())
        })
        FooterLink(question = "افتكرتها؟", action = "سجّل دخول", onClick = onBack)
    }
}

// ===============================================================
// كلمة سر جديدة (من الرابط)
// ===============================================================
@Composable
fun NewPasswordScreen(vm: NutriViewModel, email: String, onBack: () -> Unit, onDone: () -> Unit) {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var accountError by remember { mutableStateOf<String?>(null) }

    val passwordError = if (submitted && password.length < 8) "8 حروف على الأقل" else accountError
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
        BackTopBar(onBack = onBack)
        BigTitle("كلمة سر جديدة", "اختار كلمة سر جديدة لحساب $email")
        NutriCard(padding = 18.dp) {
            NutriTextField(
                value = password, onValueChange = { password = it; accountError = null },
                label = "كلمة السر الجديدة", placeholder = "8 حروف على الأقل",
                leadingIcon = Icons.Outlined.Lock, isPassword = true, error = passwordError
            )
            if (password.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                PasswordStrength(password)
            }
            Spacer(Modifier.height(16.dp))
            NutriTextField(
                value = confirm, onValueChange = { confirm = it },
                label = "تأكيد كلمة السر", placeholder = "اكتبها تاني",
                leadingIcon = Icons.Outlined.Lock, isPassword = true, error = confirmError
            )
        }
        PrimaryButton("حفظ كلمة السر", onClick = {
            submitted = true
            if (password.length >= 8 && confirm == password) {
                accountError = vm.resetPassword(email, password)
                if (accountError == null) {
                    Toast.makeText(context, "اتغيرت ✅ سجّل دخول بكلمة السر الجديدة", Toast.LENGTH_LONG).show()
                    onDone()
                }
            }
        })
    }
}
