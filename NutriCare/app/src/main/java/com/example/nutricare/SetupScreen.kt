package com.example.nutricare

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ===============================================================
// 05 — Setup: أول مرة بعد التسجيل — مفيش أي حاجة مختارة من الأول
// ===============================================================
@Composable
fun SetupScreen(vm: NutriViewModel, onDone: () -> Unit) {
    var gender by remember { mutableStateOf<Gender?>(null) }
    var age by remember { mutableStateOf<Double?>(null) }
    var height by remember { mutableStateOf<Double?>(null) }
    var weight by remember { mutableStateOf<Double?>(null) }
    var activity by remember { mutableStateOf<ActivityLevel?>(null) }
    var goal by remember { mutableStateOf<Goal?>(null) }
    var target by remember { mutableStateOf<Double?>(null) }
    val askNotifications = rememberNotificationPermissionRequest()

    val needsTarget = goal != null && goal != Goal.MAINTAIN
    val missing = buildList {
        if (gender == null) add("النوع")
        if (age == null) add("السن")
        if (height == null) add("الطول")
        if (weight == null) add("الوزن")
        if (activity == null) add("مستوى النشاط")
        if (goal == null) add("الهدف")
        if (needsTarget && target == null) add("الوزن المستهدف")
        val t = target
        val w = weight
        if (needsTarget && t != null && w != null &&
            ((goal == Goal.LOSE && t >= w) || (goal == Goal.GAIN && t <= w))
        ) add("وزن مستهدف صحيح")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()   // الكيبورد مايغطيش الحقول
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BigTitle("أهلاً بيك في NutriCare", "دخّل بياناتك وهنحسبلك السعرات اللي جسمك محتاجها كل يوم.")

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

        PrimaryButton("احسب سعراتي", enabled = missing.isEmpty(), onClick = {
            askNotifications()   // عشان تذكيرات الأكل والمياه تظهر
            vm.completeSetup(
                g = gender!!, a = age!!.roundToInt(), h = height!!.roundToInt(), w = weight!!,
                act = activity!!, gl = goal!!, target = target
            )
            onDone()
        })

        Text(
            if (missing.isEmpty()) {
                "الأرقام تقديرية وبتساعدك تبدأ، مش بديل عن رأي دكتور أو أخصائي تغذية."
            } else {
                "لسه محتاجين: ${missing.joinToString("، ")}"
            },
            modifier = Modifier.fillMaxWidth(),
            color = NutriColors.Muted,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
    }
}

// ---------------------------------------------------------------
// كارت النوع + السن + الطول + الوزن (متستخدم في Setup و Edit profile)
// ---------------------------------------------------------------
@Composable
fun BodyDataCard(
    gender: Gender?, onGender: (Gender) -> Unit,
    age: Double?, onAge: (Double?) -> Unit,
    height: Double?, onHeight: (Double?) -> Unit,
    weight: Double?, onWeight: (Double?) -> Unit
) {
    NutriCard {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Gender.entries.forEach { g ->
                SelectOption(
                    emoji = g.emoji,
                    label = g.label,
                    selected = g == gender,
                    onClick = { onGender(g) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        OptionalNumberStepper(
            label = "السن", value = age, unit = "سنة",
            step = 1.0, min = 12.0, max = 90.0, start = 25.0, onChange = onAge
        )
        RowDivider()
        OptionalNumberStepper(
            label = "الطول", value = height, unit = "سم",
            step = 1.0, min = 120.0, max = 220.0, start = 165.0, onChange = onHeight
        )
        RowDivider()
        OptionalNumberStepper(
            label = "الوزن", value = weight, unit = "كجم",
            step = 0.5, min = 30.0, max = 250.0, start = 70.0, onChange = onWeight
        )
    }
}

// ---------------------------------------------------------------
// كارت مستوى النشاط + الهدف (+ الوزن المستهدف لو الهدف أخس أو أضخم)
// ---------------------------------------------------------------
@Composable
fun ActivityGoalCard(
    activity: ActivityLevel?, onActivity: (ActivityLevel) -> Unit,
    goal: Goal?, onGoal: (Goal) -> Unit,
    target: Double?, onTarget: (Double?) -> Unit,
    currentWeight: Double?
) {
    NutriCard {
        Text("مستوى نشاطك", fontSize = 16.sp, color = NutriColors.Muted)
        Spacer(Modifier.height(12.dp))
        // 4 اختيارات: صفين كل صف فيه 2
        ActivityLevel.entries.chunked(2).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                rowItems.forEach { level ->
                    SelectOption(
                        emoji = level.emoji,
                        label = level.label,
                        selected = level == activity,
                        onClick = { onActivity(level) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("هدفك", fontSize = 16.sp, color = NutriColors.Muted)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Goal.entries.forEach { g ->
                SelectOption(
                    emoji = g.emoji,
                    label = g.label,
                    selected = g == goal,
                    onClick = { onGoal(g) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (goal != null && goal != Goal.MAINTAIN) {
            Spacer(Modifier.height(8.dp))
            OptionalNumberStepper(
                label = "الوزن المستهدف", value = target, unit = "كجم",
                step = 0.5, min = 30.0, max = 250.0,
                start = (currentWeight ?: 70.0) + if (goal == Goal.LOSE) -5.0 else 5.0,
                onChange = onTarget
            )
            if (target != null && currentWeight != null) {
                val wrongWay = (goal == Goal.LOSE && target >= currentWeight) ||
                    (goal == Goal.GAIN && target <= currentWeight)
                if (wrongWay) {
                    Text(
                        if (goal == Goal.LOSE) "الوزن المستهدف لازم يبقى أقل من وزنك الحالي"
                        else "الوزن المستهدف لازم يبقى أكتر من وزنك الحالي",
                        color = NutriColors.Danger,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
