package com.example.nutricare.part2_setup

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

// ---------------------------------------------------------------
// الموديلز: بيانات الجسم + الأكل والأيام (جزء 2)
// ---------------------------------------------------------------

// ---------------------------------------------------------------
// الموديلز (Data models)
// ---------------------------------------------------------------

enum class Gender(val label: String, val emoji: String) {
    MALE("ذكر", "🧔"),
    FEMALE("أنثى", "👩")
}

enum class ActivityLevel(val label: String, val emoji: String, val factor: Double) {
    SEDENTARY("قليل الحركة", "🛋️", 1.2),
    LIGHT("خفيف", "🚶", 1.375),
    MODERATE("متوسط", "🏃", 1.55),
    HIGH("عالي", "🏋️", 1.725)
}

enum class Goal(val label: String, val longLabel: String, val emoji: String, val calorieChange: Int) {
    LOSE("أخس", "خسارة الوزن", "📉", -500),
    MAINTAIN("أحافظ", "حفاظ على الوزن", "⚖️", 0),
    GAIN("أضخم", "زيادة الوزن", "💪", 300)
}

enum class MealType(val label: String, val emoji: String) {
    BREAKFAST("فطار", "🌅"),
    LUNCH("غدا", "☀️"),
    DINNER("عشا", "🌙"),
    SNACKS("سناكس", "🧁")
}

data class Food(
    val id: Int,
    val name: String,
    val emoji: String,
    val calories: Int,
    val unit: String,          // الوحدة: طبق، رغيف، 100 جم ...
    val perText: String,       // "للطبق الواحد"
    val fat: Int,              // جرام
    val carbs: Int,            // جرام
    val protein: Int,          // جرام
    val keywords: String = "", // كلمات بحث إضافية (إنجليزي أو أسماء تانية)
    val barcode: String = ""
)

data class LoggedFood(
    val id: Long,
    val food: Food,
    val quantity: Double,
    val meal: MealType
) {
    val calories: Int get() = (food.calories * quantity).roundToInt()
    val fat: Double get() = food.fat * quantity
    val carbs: Double get() = food.carbs * quantity
    val protein: Double get() = food.protein * quantity
}

/** يوم واحد: الأكل اللي اتسجل + أكواب المياه */
data class DayLog(
    val items: List<LoggedFood> = emptyList(),
    val water: Int = 0
)

// ---------------------------------------------------------------
// قايمة الأكلات المصرية
// ---------------------------------------------------------------
object FoodCatalog {
    val foods = listOf(
        Food(1, "طبق فول", "🫘", 250, "طبق", "للطبق الواحد", 9, 30, 13, "ful foul fava beans فول مدمس"),
        Food(2, "طعمية (3)", "🧆", 200, "حصة", "للحصة الواحدة", 11, 18, 7, "taameya falafel فلافل"),
        Food(3, "بيضة مسلوقة", "🥚", 78, "بيضة", "للبيضة الواحدة", 5, 1, 6, "egg boiled بيض"),
        Food(4, "طبق كشري", "🍛", 500, "طبق", "للطبق الواحد", 10, 88, 14, "koshari koshary kushari"),
        Food(5, "عيش بلدي", "🍞", 200, "رغيف", "للرغيف الواحد", 1, 40, 7, "bread aish baladi خبز"),
        Food(6, "فراخ مشوية", "🍗", 280, "ربع", "للربع الواحد", 15, 0, 35, "chicken grilled دجاج فراخ"),
        Food(7, "طبق أرز", "🍚", 220, "طبق", "للطبق الواحد", 1, 48, 4, "rice رز"),
        Food(8, "زبادي", "🥛", 120, "علبة", "للعلبة الواحدة", 6, 9, 8, "yogurt yoghurt laban"),
        Food(9, "تمر (3)", "🌴", 70, "حصة", "للحصة الواحدة", 0, 18, 1, "dates tamr بلح"),
        Food(10, "شاورما فراخ", "🌯", 450, "ساندوتش", "للساندوتش الواحد", 18, 40, 28, "shawarma chicken sandwich")
    )

    fun byId(id: Int): Food? = foods.find { it.id == id }
}

// ---------------------------------------------------------------
// البحث بالعربي
// ---------------------------------------------------------------
private val tashkeel = Regex("[\\u064B-\\u0652\\u0640]")   // التشكيل والتطويل

/**
 * بيوحّد شكل الحروف عشان البحث يلاقي الكلمة مهما اتكتبت:
 * أ إ آ → ا ، ة → ه ، ى → ي ، ومن غير تشكيل.
 */
fun String.normalizeArabic(): String =
    lowercase(Locale.ROOT)
        .replace(tashkeel, "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ؤ', 'و').replace('ئ', 'ي')
        .trim()

/** كل كلمة في البحث لازم تبقى موجودة في الاسم أو الكلمات الإضافية ("الفول" = "فول") */
fun Food.matches(query: String): Boolean {
    val words = query.normalizeArabic().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return true
    val haystack = "$name $keywords".normalizeArabic()
    return words.all { word ->
        val w = if (word.startsWith("ال") && word.length > 3) word.removePrefix("ال") else word
        haystack.contains(w)
    }
}

// ---------------------------------------------------------------
// التواريخ
// ---------------------------------------------------------------
object ArabicDates {
    private val days = listOf("الأحد", "الاتنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
    private val shortDays = listOf("أحد", "اتنين", "تلات", "أربعاء", "خميس", "جمعة", "سبت")
    private val months = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    val dayNames: List<String> get() = days

    fun daysAgo(n: Int): Calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -n) }

    /** مفتاح اليوم للحفظ: 2026-11-24 */
    fun key(c: Calendar): String = keyFormat.format(c.time)
    fun todayKey(): String = key(Calendar.getInstance())
    fun keyDaysAgo(n: Int): String = key(daysAgo(n))

    fun fromKey(key: String): Calendar = Calendar.getInstance().apply {
        time = keyFormat.parse(key) ?: time
    }

    fun shiftKey(key: String, days: Int): String =
        key(fromKey(key).apply { add(Calendar.DAY_OF_YEAR, days) })

    /** مثال: الثلاثاء، 24 نوفمبر */
    fun fullDate(c: Calendar): String =
        "${days[c.get(Calendar.DAY_OF_WEEK) - 1]}، ${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]}"

    /** مثال: 24 نوفمبر */
    fun dayMonth(c: Calendar): String = "${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]}"

    /** مثال: تلات */
    fun shortDay(c: Calendar): String = shortDays[c.get(Calendar.DAY_OF_WEEK) - 1]

    /** 9:00 ص */
    fun time(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        val h12 = if (h % 12 == 0) 12 else h % 12
        return String.format(Locale.US, "%d:%02d %s", h12, m, if (h < 12) "ص" else "م")
    }
}

/** بيشيل الـ .0 من الأرقام: 75.0 -> "75" و 75.4 -> "75.4" */
fun Double.clean(): String =
    if (this % 1.0 == 0.0) this.toInt().toString() else String.format(Locale.US, "%.1f", this)
