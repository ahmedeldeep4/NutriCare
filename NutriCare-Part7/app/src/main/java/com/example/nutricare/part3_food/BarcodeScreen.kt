package com.example.nutricare.part3_food

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutricare.NutriViewModel
import com.example.nutricare.part1_start.*
import com.example.nutricare.part2_setup.*
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

// ---------------------------------------------------------------
// حالات الشاشة
// ---------------------------------------------------------------
sealed class ScanState {
    data object Idle : ScanState()
    data class Loading(val code: String) : ScanState()
    data class Found(val food: Food) : ScanState()
    data class NotFound(val code: String) : ScanState()
    data class NoInternet(val code: String) : ScanState()
    data class Error(val message: String) : ScanState()
}

// ---------------------------------------------------------------
// البحث عن المنتج في Open Food Facts (قاعدة بيانات مجانية للمنتجات)
// ---------------------------------------------------------------
suspend fun lookupBarcode(code: String): ScanState = withContext(Dispatchers.IO) {
    try {
        val url = URL(
            "https://world.openfoodfacts.org/api/v2/product/$code.json" +
                "?fields=product_name,product_name_ar,brands,nutriments"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.setRequestProperty("User-Agent", "NutriCare-StudentApp/1.0 (Android)")
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000

        val status = conn.responseCode
        if (status == 404) return@withContext ScanState.NotFound(code)
        val stream = if (status in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
        conn.disconnect()

        val json = JSONObject(body.ifBlank { "{}" })
        if (json.optInt("status") != 1) return@withContext ScanState.NotFound(code)

        val product = json.optJSONObject("product") ?: JSONObject()
        val n = product.optJSONObject("nutriments") ?: JSONObject()

        // السعرات لكل 100 جم (لو مش موجودة بالكالوري نحوّلها من الكيلوجول)
        var kcal = n.optDouble("energy-kcal_100g", Double.NaN)
        if (kcal.isNaN()) kcal = n.optDouble("energy_100g", Double.NaN) / 4.184
        if (kcal.isNaN()) kcal = 0.0

        val name = product.optString("product_name_ar")
            .ifBlank { product.optString("product_name") }
            .ifBlank { "منتج $code" }

        ScanState.Found(
            Food(
                id = 0,
                name = name,
                emoji = "📦",
                calories = kcal.roundToInt(),
                unit = "100 جم",
                perText = "لكل 100 جم",
                fat = n.optDouble("fat_100g", 0.0).roundToInt(),
                carbs = n.optDouble("carbohydrates_100g", 0.0).roundToInt(),
                protein = n.optDouble("proteins_100g", 0.0).roundToInt(),
                keywords = product.optString("brands"),
                barcode = code
            )
        )
    } catch (e: UnknownHostException) {
        ScanState.NoInternet(code)
    } catch (e: ConnectException) {
        ScanState.NoInternet(code)
    } catch (e: SocketTimeoutException) {
        ScanState.NoInternet(code)
    } catch (e: Exception) {
        ScanState.Error("حصلت مشكلة وإحنا بندوّر: ${e.message ?: "مش معروفة"}")
    }
}

// ===============================================================
// شاشة مسح الباركود
// ===============================================================
@Composable
fun BarcodeScreen(
    vm: NutriViewModel,
    onBack: () -> Unit,
    onFound: (Food) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ScanState>(ScanState.Idle) }
    var manualCode by remember { mutableStateOf("") }

    fun search(code: String) {
        val clean = code.filter { it.isDigit() }
        if (clean.length < 8) {
            state = ScanState.Error("رقم الباركود لازم يكون 8 أرقام على الأقل")
            return
        }
        scope.launch {
            state = ScanState.Loading(clean)
            val result = lookupBarcode(clean)
            state = result
            if (result is ScanState.Found) {
                onFound(vm.saveScannedFood(result.food))
            }
        }
    }

    // ---------- 1) تصوير بالكاميرا (Google code scanner — مش محتاج إذن كاميرا) ----------
    fun scanWithCamera() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E
            )
            .build()
        GmsBarcodeScanning.getClient(context, options)
            .startScan()
            .addOnSuccessListener { barcode -> barcode.rawValue?.let { search(it) } }
            .addOnFailureListener {
                state = ScanState.Error("الكاميرا مش متاحة دلوقتي. جرّب ترفع صورة أو تكتب الرقم.")
            }
    }

    // ---------- 2) رفع صورة فيها باركود (ML Kit) ----------
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val image = InputImage.fromFilePath(context, uri)
            BarcodeScanning.getClient().process(image)
                .addOnSuccessListener { list ->
                    val code = list.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                    if (code == null) {
                        state = ScanState.Error("ملقيناش باركود في الصورة دي. جرّب صورة أوضح.")
                    } else {
                        search(code)
                    }
                }
                .addOnFailureListener { state = ScanState.Error("مقدرناش نقرا الصورة") }
        } catch (e: Exception) {
            state = ScanState.Error("مقدرناش نفتح الصورة")
        }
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
        BackTopBar(onBack = onBack, title = "مسح الباركود")

        NutriCard(padding = 22.dp) {
            Box(
                Modifier
                    .size(96.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(HeroGradient, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "صوّر باركود أي منتج",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 21.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink
            )
            Text(
                "وإحنا هنجيبلك السعرات والبروتين والكربوهيدرات والدهون بتاعته.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 16.sp, lineHeight = 24.sp, color = NutriColors.Muted
            )
            Spacer(Modifier.height(18.dp))
            PillButton("صوّر الباركود", onClick = { scanWithCamera() }, icon = Icons.Outlined.CameraAlt)
            Spacer(Modifier.height(10.dp))
            PillButton(
                "ارفع صورة من الموبايل",
                onClick = {
                    pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                container = NutriColors.Chip,
                content = NutriColors.Ink,
                icon = Icons.Outlined.Image
            )
        }

        // ---------- 3) كتابة الرقم ----------
        SectionLabel("أو اكتب رقم الباركود")
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NutriTextField(
                value = manualCode,
                onValueChange = { manualCode = it.filter { c -> c.isDigit() }.take(14) },
                label = "",
                placeholder = "مثال: 3017620422003",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton("دوّر", onClick = { search(manualCode) }, modifier = Modifier.width(90.dp))
        }

        // ---------- النتيجة ----------
        when (val s = state) {
            ScanState.Idle -> {}
            is ScanState.Loading -> {
                NutriCard(padding = 24.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = NutriColors.Accent, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("بندوّر على المنتج...", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = NutriColors.Ink)
                            Text(s.code, fontSize = 14.sp, color = NutriColors.Muted)
                        }
                    }
                }
            }
            is ScanState.Found -> {
                StateMessage(
                    emoji = "✅",
                    title = s.food.name,
                    text = "${s.food.calories} سعرة لكل 100 جم — اتحفظ في \"أكلاتي\"",
                    actionText = "افتح التفاصيل",
                    onAction = { onFound(vm.saveScannedFood(s.food)) }
                )
            }
            is ScanState.NotFound -> {
                StateMessage(
                    emoji = "🔍",
                    title = "ملقيناش المنتج ده",
                    text = "الباركود ${s.code} مش موجود في قاعدة البيانات. تقدر تضيفه يدوي بالسعرات من صفحة ضيف أكلة.",
                    actionText = "ضيفه يدوي",
                    onAction = onBack
                )
            }
            is ScanState.NoInternet -> {
                StateMessage(
                    emoji = "📡",
                    title = "مفيش إنترنت",
                    text = "علشان نجيب بيانات المنتج لازم تكون متصل بالإنترنت. اتأكد من الاتصال وجرّب تاني.",
                    actionText = "جرّب تاني",
                    onAction = { search(s.code) }
                )
            }
            is ScanState.Error -> {
                StateMessage(emoji = "⚠️", title = "حصلت مشكلة", text = s.message)
            }
        }
    }
}
