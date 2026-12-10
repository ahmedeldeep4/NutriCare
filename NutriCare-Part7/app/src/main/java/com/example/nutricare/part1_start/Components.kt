package com.example.nutricare.part1_start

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
