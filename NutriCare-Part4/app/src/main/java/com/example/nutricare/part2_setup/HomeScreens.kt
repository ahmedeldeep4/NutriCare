package com.example.nutricare.part2_setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import java.util.Locale

// ===============================================================
// تاب "حسابي" مؤقتاً: الهدف اليومي والبيانات + تسجيل الخروج
// (صفحة حسابي الكاملة بتتعمل في جزء جاي)
// ===============================================================
@Composable
fun GoalSummaryScreen(vm: NutriViewModel, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BigTitle("حسابي ${vm.avatar}", "${vm.userName} · ${vm.email}")

        // ---------- الهدف اليومي (كارت أخضر) ----------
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
            Text("سعرة · ${vm.goal.emoji} ${vm.goal.longLabel}", fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroChip("بروتين ${vm.proteinGoal} جم", Modifier.weight(1f))
                MacroChip("كارب ${vm.carbsGoal} جم", Modifier.weight(1f))
                MacroChip("دهون ${vm.fatGoal} جم", Modifier.weight(1f))
            }
        }

        // ---------- البيانات اللي اتحسب منها ----------
        SectionLabel("بياناتي")
        NutriCard(padding = 18.dp) {
            InfoRow("النوع", vm.gender?.label ?: "—")
            InfoRow("السن", "${vm.age} سنة")
            InfoRow("الطول", "${vm.heightCm} سم")
            InfoRow("الوزن", "${vm.weightKg.clean()} كجم")
            InfoRow("مستوى النشاط", "${vm.activity.emoji} ${vm.activity.label}")
            vm.targetWeightKg?.let { InfoRow("الوزن المستهدف", "${it.clean()} كجم") }
            InfoRow("مؤشر كتلة الجسم", String.format(Locale.US, "%.1f", vm.bmi))
        }

        LightButton("تسجيل الخروج", onClick = onLogout)
    }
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
private fun InfoRow(key: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(key, fontSize = 16.sp, color = NutriColors.Muted, modifier = Modifier.weight(1f))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
    }
}

// ===============================================================
// التابات اللي لسه شاشاتها جاية في الأجزاء اللي بعد كده
// ===============================================================
@Composable
fun ComingSoonScreen(emoji: String, title: String, text: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 56.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
        Spacer(Modifier.height(6.dp))
        Text(text, fontSize = 16.sp, color = NutriColors.Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.width(1.dp))
    }
}
