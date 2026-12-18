package com.example.nutricare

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===============================================================
// ظل ناعم بلون أخضر غامق (NutriCare/Card effect في فيجما)
// ===============================================================
fun Modifier.softShadow(shape: Shape, elevation: Dp = 12.dp): Modifier =
    this.shadow(
        elevation = elevation,
        shape = shape,
        clip = false,
        ambientColor = Color(0x22075E63),
        spotColor = Color(0x22075E63)
    )

// ===============================================================
// الأزرار — كلها على شكل Pill
// ===============================================================

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = NutriColors.Primary,
    content: Color = Color.White,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    withShadow: Boolean = false,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .then(if (withShadow) Modifier.softShadow(shape) else Modifier)
            .clip(shape)
            .background(if (enabled) container else container.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = content, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

/** الزرار الأساسي (أخضر غامق) */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp
) = PillButton(text, onClick, modifier, height = height, enabled = enabled)

/** الزرار الفاتح (إلغاء) */
@Composable
fun LightButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp
) = PillButton(text, onClick, modifier, container = NutriColors.Chip, content = NutriColors.Ink, height = height)

// ===============================================================
// الكارت الأبيض
// ===============================================================

@Composable
fun NutriCard(
    modifier: Modifier = Modifier,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .softShadow(shape)
            .background(NutriColors.Surface, shape)
            .padding(padding),
        content = content
    )
}

// ===============================================================
// النصوص المتكررة
// ===============================================================

/** عنوان الشاشة + سطر صغير فوقه (زي: آخر 7 أيام / تقدمي) */
@Composable
fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(subtitle, color = NutriColors.Muted, fontSize = 15.sp)
        Text(title, color = NutriColors.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** عنوان كبير + وصف (شاشات الحساب) */
@Composable
fun BigTitle(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, fontSize = 16.sp, color = NutriColors.Muted, lineHeight = 24.sp)
    }
}

/** عنوان صغير رمادي فوق كل مجموعة (زي: بياناتي، أهدافي) */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        color = NutriColors.Muted,
        fontSize = 15.sp
    )
}

@Composable
fun CardTitle(text: String) {
    Text(text, color = NutriColors.Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
}

// ===============================================================
// شريط فوق فيه زرار رجوع
// ===============================================================

/**
 * backAtStart = false  →  العنوان يمين والسهم ← شمال (الإعدادات، تعديل بياناتي)
 * backAtStart = true   →  السهم → يمين جنب العنوان (تفاصيل الأكلة)
 */
@Composable
fun BackTopBar(
    onBack: () -> Unit,
    title: String = "",
    backAtStart: Boolean = false,
    action: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (backAtStart) {
            IconButton(onClick = onBack) {
                // AutoMirrored: في الـ RTL السهم بيشاور يمين
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = NutriColors.Ink)
            }
            Spacer(Modifier.width(8.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = NutriColors.Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        action()
        if (!backAtStart) {
            IconButton(onClick = onBack) {
                // ArrowForward بيتقلب في الـ RTL فيبقى ←
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = NutriColors.Ink)
            }
        }
    }
}

/** زرار مربع مدوّر أبيض بظل (الإعدادات، المفضلة) */
@Composable
fun SquareIconButton(
    onClick: () -> Unit,
    size: Dp = 52.dp,
    background: Color = NutriColors.Surface,
    withShadow: Boolean = true,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .size(size)
            .then(if (withShadow) Modifier.softShadow(shape) else Modifier)
            .clip(shape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

/** مربع مدوّر فيه إيموجي (الأفاتار وأيقونات الصفوف) */
@Composable
fun EmojiBox(
    emoji: String,
    size: Dp = 44.dp,
    fontSize: Int = 20,
    background: Color = NutriColors.Chip,
    radius: Dp = 14.dp
) {
    Box(
        modifier = Modifier.size(size).background(background, RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = fontSize.sp)
    }
}

// ===============================================================
// حقل الإدخال — رمادي فاتح، ولما يتعمله Focus يبقى أبيض بحدود خضرا
// ===============================================================

@Composable
fun NutriTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    container: Color = NutriColors.Chip,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false
) {
    var showPassword by remember { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(
                label,
                color = NutriColors.Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            placeholder = { Text(placeholder, color = NutriColors.Muted, fontSize = 16.sp) },
            leadingIcon = if (leadingIcon != null) {
                { Icon(leadingIcon, contentDescription = null, tint = NutriColors.Muted) }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "إظهار كلمة السر",
                            tint = NutriColors.Muted
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !showPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            isError = error != null,
            supportingText = if (error != null) {
                { Text(error, fontSize = 14.sp) }
            } else null,
            singleLine = singleLine,
            minLines = minLines,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NutriColors.Accent,
                unfocusedBorderColor = NutriColors.Line,
                errorBorderColor = NutriColors.Danger,
                focusedContainerColor = NutriColors.Surface,
                unfocusedContainerColor = container,
                errorContainerColor = container,
                cursorColor = NutriColors.Accent,
                errorSupportingTextColor = NutriColors.Danger
            )
        )
    }
}

// ===============================================================
// كارت اختيار (النوع، مستوى النشاط، الهدف)
// المختار: أبيض بحدود خضرا وظل — الباقي: رمادي فاتح
// ===============================================================

@Composable
fun SelectOption(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .height(96.dp)
            .then(if (selected) Modifier.softShadow(shape) else Modifier)
            .clip(shape)
            .background(if (selected) NutriColors.Surface else NutriColors.Chip)
            .then(if (selected) Modifier.border(2.dp, NutriColors.Accent, shape) else Modifier)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
    }
}

// ===============================================================
// عدّاد + و − (السن، الطول، الوزن)
// ===============================================================

@Composable
fun NumberStepper(
    label: String,
    value: String,
    unit: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 18.sp, color = NutriColors.Ink, modifier = Modifier.weight(1f))
        StepButton("+", onIncrease)
        Row(
            modifier = Modifier.width(96.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
            Spacer(Modifier.width(4.dp))
            Text(unit, fontSize = 14.sp, color = NutriColors.Muted, modifier = Modifier.padding(bottom = 2.dp))
        }
        StepButton("−", onDecrease)
    }
}

@Composable
fun StepButton(
    symbol: String,
    onClick: () -> Unit,
    size: Dp = 52.dp,
    container: Color = NutriColors.Chip,
    content: Color = NutriColors.Ink,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(container)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = content)
    }
}

// ===============================================================
// صفوف القوايم (الإعدادات، أهدافي، الحساب)
// ===============================================================

@Composable
fun ListRow(
    emoji: String,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EmojiBox(emoji)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, color = NutriColors.Ink)
            if (subtitle != null) {
                Text(subtitle, fontSize = 13.sp, color = NutriColors.Muted)
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            if (value != null) {
                Text(value, fontSize = 15.sp, color = NutriColors.Muted)
                Spacer(Modifier.width(2.dp))
            }
            Chevron()
        }
    }
}

/** السهم الصغير ‹ (AutoMirrored: في الـ RTL بيشاور شمال) */
@Composable
fun Chevron() {
    Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = NutriColors.Ink,
        modifier = Modifier.size(20.dp)
    )
}

@Composable
fun RowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(NutriColors.Line))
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

/** صف "مفتاح : قيمة" (بياناتي، سجل الوزن) */
@Composable
fun KeyValueRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(key, fontSize = 16.sp, color = NutriColors.Muted, modifier = Modifier.weight(1f))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
    }
}

// ===============================================================
// اختيار الوجبة (فطار / غدا / عشا / سناكس) — بيتسحب بالعرض
// ===============================================================

@Composable
fun MealPills(selected: MealType, onSelect: (MealType) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MealType.entries.forEach { meal ->
            val isSelected = meal == selected
            val shape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .softShadow(shape, elevation = 6.dp)
                    .clip(shape)
                    .background(if (isSelected) NutriColors.Primary else NutriColors.Surface)
                    .clickable { onSelect(meal) }
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${meal.emoji} ${meal.label}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else NutriColors.Ink,
                    maxLines = 1
                )
            }
        }
    }
}

// ===============================================================
// دايرة الماكروز (بروتين / كربوهيدرات / دهون)
// ===============================================================

@Composable
fun MacroRing(
    eaten: Int,
    goal: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (goal == 0) 0f else (eaten.toFloat() / goal).coerceIn(0f, 1f)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(78.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(78.dp)) {
                val stroke = 10.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2, stroke / 2)
                drawArc(
                    color = NutriColors.Chip,
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                )
                if (progress > 0f) {
                    drawArc(
                        color = color,
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Text("$eaten", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink)
        }
        Spacer(Modifier.height(12.dp))
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
        Text("من $goal جم", fontSize = 14.sp, color = NutriColors.Muted, textAlign = TextAlign.Center)
    }
}

// ===============================================================
// عدّاد بيبدأ فاضي "—": المستخدم يكتب الرقم أو يدوس + و −
// ===============================================================

@Composable
fun OptionalNumberStepper(
    label: String,
    value: Double?,
    unit: String,
    step: Double,
    min: Double,
    max: Double,
    start: Double,
    onChange: (Double?) -> Unit
) {
    var text by remember { mutableStateOf(value?.clean() ?: "") }
    // لما الرقم يتغير من + أو − نحدّث المكتوب
    LaunchedEffect(value) {
        if (value != null && text.toDoubleOrNull() != value) text = value.clean()
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 18.sp, color = NutriColors.Ink, modifier = Modifier.weight(1f))
        StepButton("+", onClick = {
            onChange(if (value == null) start else (value + step).coerceIn(min, max))
        })
        Row(
            modifier = Modifier.width(104.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = text,
                onValueChange = { typed ->
                    val clean = typed.filter { it.isDigit() || it == '.' }.take(5)
                    text = clean
                    onChange(clean.toDoubleOrNull()?.takeIf { it in min..max })
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = TextStyle(
                    fontFamily = ReadexPro,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NutriColors.Ink,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(NutriColors.Accent),
                modifier = Modifier.width(56.dp),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (text.isEmpty()) {
                            Text("—", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = NutriColors.Muted)
                        }
                        inner()
                    }
                }
            )
            Text(unit, fontSize = 14.sp, color = NutriColors.Muted)
        }
        StepButton("−", onClick = {
            onChange(if (value == null) start else (value - step).coerceIn(min, max))
        })
    }
}

// ===============================================================
// Bottom sheet للتأكيد (تسجيل الخروج، حذف الحساب، ...)
// ===============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmSheet(
    emoji: String,
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmColor: Color = NutriColors.Danger,
    extraContent: @Composable () -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = NutriColors.Surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(80.dp).background(NutriColors.Chip, RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 38.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = NutriColors.Ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(text, fontSize = 17.sp, lineHeight = 26.sp, color = NutriColors.Muted, textAlign = TextAlign.Center)
            extraContent()
            Spacer(Modifier.height(22.dp))
            PillButton(confirmText, onClick = onConfirm, container = confirmColor)
            Spacer(Modifier.height(12.dp))
            LightButton("إلغاء", onClick = onDismiss)
        }
    }
}

// ===============================================================
// رسالة حالة (مفيش نتايج، مفيش إنترنت، حصلت مشكلة ...)
// ===============================================================

@Composable
fun StateMessage(
    emoji: String,
    title: String,
    text: String,
    actionText: String? = null,
    onAction: () -> Unit = {}
) {
    NutriCard(padding = 24.dp) {
        Text(emoji, fontSize = 44.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(10.dp))
        Text(
            title,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = NutriColors.Ink
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = NutriColors.Muted
        )
        if (actionText != null) {
            Spacer(Modifier.height(18.dp))
            PrimaryButton(actionText, onClick = onAction)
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
