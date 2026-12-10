package com.example.nutricare.part1_start

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===============================================================
// شاشة مؤقتة: نقطة التسليم لجزء 2
// بتأكد إن الدخول نجح، وجزء 2 بيبدّلها بالإعداد والتابات
// ===============================================================
@Composable
fun WelcomeScreen(name: String, email: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(DeepGradient, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            NutriLogo(Modifier.size(64.dp))
        }
        Spacer(Modifier.height(20.dp))
        BigTitle("أهلاً يا $name 👋", "دخلت بالحساب: $email")
        Spacer(Modifier.height(20.dp))
        NutriCard {
            CardTitle("حسابك جاهز ✅")
            Spacer(Modifier.height(6.dp))
            Text(
                "بياناتك متحفظة على الموبايل، وكل مرة تفتح التطبيق هتلاقي نفسك داخل.",
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = NutriColors.Muted
            )
        }
        Spacer(Modifier.height(24.dp))
        LightButton("تسجيل الخروج", onClick = onLogout)
    }
}
