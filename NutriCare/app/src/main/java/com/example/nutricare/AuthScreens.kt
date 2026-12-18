package com.example.nutricare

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

private fun isValidEmail(email: String): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

// ===============================================================
// 01 — Splash
// ===============================================================
@Composable
fun SplashScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepGradient)
            .systemBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NutriLogo(Modifier.size(100.dp))
            Spacer(Modifier.height(28.dp))
            Text("NutriCare", color = Color.White, fontSize = 50.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text("اعرف سعراتك. وصّل لهدفك.", color = Color.White.copy(alpha = 0.92f), fontSize = 21.sp)
            Spacer(Modifier.height(10.dp))
            Text("أكل مصري · بالعربي · بسيط", color = Color.White.copy(alpha = 0.6f), fontSize = 17.sp)
        }

        PillButton(
            text = "ابدأ الآن",
            onClick = onStart,
            container = Color.White,
            content = NutriColors.Deep,
            height = 52.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .fillMaxWidth(0.72f)
        )
    }
}

/** اللوجو: دايرة بيضا مفتوحة من فوق + ورقة نعناعي + نقطة برتقالي */
@Composable
fun NutriLogo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val center = Offset(size.width / 2, size.height / 2)
        val radius = s * 0.36f
        val stroke = s * 0.13f

        // الدايرة (فيها فتحة فوق على اليمين)
        drawArc(
            color = Color.White,
            startAngle = -55f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // الورقة
        val leaf = Path().apply {
            val a = Offset(center.x + s * 0.04f, center.y - s * 0.27f)  // أسفل الورقة
            val b = Offset(center.x + s * 0.30f, center.y - s * 0.47f)  // طرف الورقة
            moveTo(a.x, a.y)
            quadraticTo(center.x + s * 0.03f, center.y - s * 0.47f, b.x, b.y)
            quadraticTo(center.x + s * 0.30f, center.y - s * 0.26f, a.x, a.y)
            close()
        }
        drawPath(leaf, NutriColors.Mint)

        // النقطة البرتقالي في النص
        drawCircle(Color(0xFFF0A43A), radius = s * 0.07f, center = center)
    }
}

// ===============================================================
// 02 — Login
// ===============================================================
@Composable
fun LoginScreen(
    vm: NutriViewModel,
    onLoggedIn: () -> Unit,
    onSignUp: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // ---------- الهيدر الأخضر ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGradient, RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
                .statusBarsPadding()
                .padding(start = 28.dp, end = 28.dp, top = 48.dp, bottom = 52.dp)
        ) {
            Text("أهلاً بيك 👋", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "سجّل دخولك وكمّل رحلتك مع NutriCare",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 18.sp
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            NutriCard(padding = 18.dp) {
                NutriTextField(
                    value = email,
                    onValueChange = { email = it; emailError = null },
                    label = "الإيميل",
                    placeholder = "name@gmail.com",
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    error = emailError
                )
                Spacer(Modifier.height(16.dp))
                NutriTextField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "كلمة السر",
                    placeholder = "••••••••",
                    leadingIcon = Icons.Outlined.Lock,
                    isPassword = true,
                    error = passwordError
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "نسيت كلمة السر؟",
                    color = NutriColors.Primary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable(onClick = onForgotPassword)
                )
            }

            PrimaryButton(
                text = if (vm.authBusy) "استنى…" else "تسجيل الدخول",
                enabled = !vm.authBusy,
                onClick = {
                    emailError = if (isValidEmail(email)) null else "اكتب إيميل صحيح"
                    passwordError = if (password.isNotEmpty()) null else "اكتب كلمة السر"
                    if (emailError == null && passwordError == null) {
                        // بنستنى رد Firebase
                        vm.login(email, password) { error ->
                            when {
                                error == null -> onLoggedIn()
                                error.contains("كلمة السر") -> passwordError = error
                                error.contains("حساب") -> emailError = error
                                else -> Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            )

            // ------ أو كمّل بـ ------
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                Box(Modifier.weight(1f).height(1.dp).background(NutriColors.Line))
                Text(
                    "أو كمّل بـ",
                    color = NutriColors.Muted,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Box(Modifier.weight(1f).height(1.dp).background(NutriColors.Line))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                listOf("Google", "Apple").forEach { name ->
                    PillButton(
                        text = name,
                        onClick = { Toast.makeText(context, "الدخول بـ $name قريباً", Toast.LENGTH_SHORT).show() },
                        container = NutriColors.Surface,
                        content = NutriColors.Ink,
                        withShadow = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))
            FooterLink(question = "معندكش حساب؟", action = "اعمل حساب", onClick = onSignUp)
        }
    }
}

// ===============================================================
// 03 — Sign up
// ===============================================================
@Composable
fun SignUpScreen(vm: NutriViewModel, onBack: () -> Unit, onSignedUp: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var accountError by remember { mutableStateOf<String?>(null) }

    // الأخطاء بتظهر بعد أول ضغطة على الزرار (ما عدا تأكيد كلمة السر)
    val nameError = if (submitted && name.isBlank()) "اكتب اسمك" else null
    val emailError = if (submitted && !isValidEmail(email)) "اكتب إيميل صحيح" else accountError
    val passwordError = if (submitted && password.length < 8) "8 حروف على الأقل" else null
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
        BigTitle("اعمل حساب جديد", "دقيقة واحدة وهنظبطلك خطة أكل على مقاسك.")

        NutriCard(padding = 18.dp) {
            NutriTextField(
                value = name, onValueChange = { name = it },
                label = "الاسم", placeholder = "أحمد محمد",
                leadingIcon = Icons.Outlined.Person, error = nameError
            )
            Spacer(Modifier.height(16.dp))
            NutriTextField(
                value = email, onValueChange = { email = it; accountError = null },
                label = "الإيميل", placeholder = "ahmed@gmail.com",
                leadingIcon = Icons.Outlined.Email, keyboardType = KeyboardType.Email, error = emailError
            )
            Spacer(Modifier.height(16.dp))
            NutriTextField(
                value = password, onValueChange = { password = it },
                label = "كلمة السر", placeholder = "8 حروف على الأقل",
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

        // ---------- الموافقة على الشروط ----------
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { acceptedTerms = !acceptedTerms }
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (acceptedTerms) NutriColors.Primary else NutriColors.Surface)
                    .border(
                        2.dp,
                        when {
                            acceptedTerms -> NutriColors.Primary
                            submitted -> NutriColors.Danger
                            else -> NutriColors.Line
                        },
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (acceptedTerms) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                buildAnnotatedString {
                    append("موافق على ")
                    withStyle(SpanStyle(color = NutriColors.Primary)) { append("الشروط وسياسة الخصوصية") }
                },
                fontSize = 16.sp,
                color = NutriColors.Ink
            )
        }

        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = if (vm.authBusy) "استنى…" else "إنشاء الحساب",
            enabled = !vm.authBusy,
            onClick = {
                submitted = true
                val ok = name.isNotBlank() && isValidEmail(email) && password.length >= 8 &&
                    confirm == password && acceptedTerms
                if (ok) {
                    // بنستنى رد Firebase
                    vm.signUp(name, email, password) { error ->
                        when {
                            error == null -> onSignedUp()
                            error.contains("إيميل") -> accountError = error
                            else -> Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        )
        FooterLink(question = "عندك حساب؟", action = "سجّل دخول", onClick = onBack)
    }
}

/** شريط قوة كلمة السر (4 أجزاء بتتملى من اليمين) */
@Composable
fun PasswordStrength(password: String) {
    var score = 0
    if (password.length >= 8) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { it.isUpperCase() } || password.length >= 10) score++
    if (password.any { !it.isLetterOrDigit() }) score++

    val (label, color) = when (score) {
        0, 1 -> "ضعيفة" to NutriColors.Danger
        2 -> "متوسطة" to NutriColors.Orange
        3 -> "قوية" to NutriColors.Accent
        else -> "قوية جداً" to NutriColors.Accent
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(if (i < score) color else NutriColors.Chip, CircleShape)
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

// ===============================================================
// 04 — Forgot password
// Firebase بيبعت إيميل فيه رابط، والمستخدم بيغيّر كلمة السر منه
// ===============================================================
@Composable
fun ForgotPasswordScreen(vm: NutriViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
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
            "ولا يهمك. اكتب الإيميل اللي سجّلت بيه، وهنبعتلك رابط تختار منه كلمة سر جديدة."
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

        PrimaryButton(
            text = if (vm.authBusy) "استنى…" else "ابعت الرابط",
            enabled = !vm.authBusy,
            onClick = {
                error = if (isValidEmail(email)) null else "اكتب إيميل صحيح"
                if (error == null) {
                    vm.sendPasswordReset(email) { result ->
                        if (result == null) {
                            Toast.makeText(
                                context,
                                "لو الإيميل متسجل عندنا، هيوصلك رابط تغيير كلمة السر ✉️ (بص في الـ Spam كمان)",
                                Toast.LENGTH_LONG
                            ).show()
                            onBack()
                        } else {
                            error = result
                        }
                    }
                }
            }
        )
        FooterLink(question = "افتكرتها؟", action = "سجّل دخول", onClick = onBack)
    }
}

@Composable
private fun FooterLink(question: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(question, color = NutriColors.Muted, fontSize = 17.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            action,
            color = NutriColors.Primary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onClick)
        )
    }
}
