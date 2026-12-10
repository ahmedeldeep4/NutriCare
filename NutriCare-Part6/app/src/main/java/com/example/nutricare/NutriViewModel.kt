package com.example.nutricare

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import com.example.nutricare.part1_start.AppStorage
import com.example.nutricare.part2_setup.*
import com.example.nutricare.part4_progress.WeightEntry
import com.example.nutricare.part6_account.ReminderSettings
import com.example.nutricare.part6_account.Reminders
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

// ---------------------------------------------------------------
// الـ ViewModel (Practical 4.2): بيانات التطبيق في مكان واحد
// جزء 1: الحسابات (عمل حساب، دخول، خروج)
// جزء 2: استرجاع كلمة السر + بيانات الجسم + حساب السعرات + اليوم وتسجيل الأكل
// ---------------------------------------------------------------
class NutriViewModel(app: Application) : AndroidViewModel(app) {

    private val store = AppStorage(app)

    // ================= الحساب (جزء 1) =================
    var currentEmail by mutableStateOf<String?>(null)
        private set
    val email: String get() = currentEmail ?: ""
    val isLoggedIn: Boolean get() = currentEmail != null
    var userName by mutableStateOf("")
    val firstName: String get() = userName.trim().substringBefore(" ").ifBlank { "بيك" }

    /** بيرجع رسالة خطأ، أو null لو تمام */
    fun signUp(name: String, newEmail: String, password: String): String? {
        val key = newEmail.trim().lowercase()
        if (store.accountExists(key)) return "الإيميل ده متسجل قبل كده. جرّب تسجّل دخول."
        store.saveAccount(key, name.trim(), password)
        store.saveUser(key, JSONObject())   // بيانات فاضية لحساب جديد
        openSession(key)
        return null
    }

    fun login(loginEmail: String, password: String): String? {
        val key = loginEmail.trim().lowercase()
        if (!store.accountExists(key)) return "مفيش حساب بالإيميل ده. اعمل حساب جديد."
        if (!store.checkPassword(key, password)) return "كلمة السر غلط"
        openSession(key)
        return null
    }

    private fun openSession(key: String) {
        currentEmail = key
        store.session = key
        userName = store.accountName(key) ?: key.substringBefore("@")
        loadUserData(store.loadUser(key))   // جزء 2
        selectedDay = ArabicDates.todayKey()
        Reminders.apply(getApplication<Application>(), reminders)   // جزء 6
    }

    fun logout() {
        save()
        Reminders.cancelAll(getApplication<Application>())   // جزء 6
        currentEmail = null
        store.session = null
    }

    // ===============================================================
    // جزء 2: نسيت كلمة السر
    // ===============================================================
    fun accountExists(email: String): Boolean = store.accountExists(email.trim().lowercase())

    fun resetPassword(email: String, new: String): String? {
        val key = email.trim().lowercase()
        val name = store.accountName(key) ?: return "مفيش حساب بالإيميل ده"
        store.saveAccount(key, name, new)
        return null
    }

    // ===============================================================
    // جزء 2: بيانات الجسم
    // ===============================================================
    var isSetupDone by mutableStateOf(false)
        private set
    var gender by mutableStateOf<Gender?>(null)
    var age by mutableIntStateOf(0)
    var heightCm by mutableIntStateOf(0)
    var weightKg by mutableStateOf(0.0)
    var startWeightKg by mutableStateOf(0.0)
    var targetWeightKg by mutableStateOf<Double?>(null)
    var activity by mutableStateOf(ActivityLevel.MODERATE)
    var goal by mutableStateOf(Goal.MAINTAIN)

    /** صورة المستخدم حسب النوع */
    val avatar: String get() = gender?.emoji ?: "🙂"

    fun completeSetup(
        g: Gender, a: Int, h: Int, w: Double,
        act: ActivityLevel, gl: Goal, target: Double?
    ) {
        gender = g; age = a; heightCm = h; weightKg = w; startWeightKg = w
        activity = act; goal = gl
        targetWeightKg = if (gl == Goal.MAINTAIN) null else target
        isSetupDone = true
        // جزء 4: أول تسجيل وزن
        weightLog.removeAll { it.dayKey == ArabicDates.todayKey() }
        weightLog.add(WeightEntry(ArabicDates.todayKey(), w))
        save()
    }

    // ===============================================================
    // جزء 2: الحسابات (معادلة Mifflin-St Jeor)
    // ===============================================================
    val bmr: Double
        get() = 10 * weightKg + 6.25 * heightCm - 5 * age + if (gender == Gender.FEMALE) -161 else 5

    /** السعرات اليومية، متقربة لأقرب 10 */
    val calorieGoal: Int
        get() = if (!isSetupDone) 0 else (((bmr * activity.factor) + goal.calorieChange) / 10).roundToInt() * 10

    val proteinGoal: Int get() = (weightKg * 1.6).roundToInt()
    val fatGoal: Int get() = (calorieGoal * 0.27 / 9).roundToInt()
    val carbsGoal: Int get() = ((calorieGoal - fatGoal * 9 - proteinGoal * 4) / 4.0).roundToInt().coerceAtLeast(0)

    val bmi: Double get() = if (heightCm == 0) 0.0 else weightKg / ((heightCm / 100.0) * (heightCm / 100.0))

    // ===============================================================
    // جزء 2: الأيام والأكل
    // ===============================================================
    val days = mutableStateMapOf<String, DayLog>()
    var selectedDay by mutableStateOf(ArabicDates.todayKey())
        private set
    val isToday: Boolean get() = selectedDay == ArabicDates.todayKey()
    var waterGoal by mutableIntStateOf(8)
    val favorites = mutableStateListOf<Int>()
    val myFoods = mutableStateListOf<Food>()        // أكلات اتضافت يدوي
    private var nextId = System.currentTimeMillis()

    private val currentDay: DayLog get() = days[selectedDay] ?: DayLog()
    val todayLog: List<LoggedFood> get() = currentDay.items
    val waterGlasses: Int get() = currentDay.water

    val eatenCalories: Int get() = todayLog.sumOf { it.calories }
    val remainingCalories: Int get() = (calorieGoal - eatenCalories).coerceAtLeast(0)
    val eatenFat: Int get() = todayLog.sumOf { it.fat }.roundToInt()
    val eatenCarbs: Int get() = todayLog.sumOf { it.carbs }.roundToInt()
    val eatenProtein: Int get() = todayLog.sumOf { it.protein }.roundToInt()
    val goalPercent: Int get() = if (calorieGoal == 0) 0 else eatenCalories * 100 / calorieGoal

    fun mealItems(meal: MealType): List<LoggedFood> = todayLog.filter { it.meal == meal }
    fun mealCalories(meal: MealType): Int = mealItems(meal).sumOf { it.calories }

    fun previousDay() {
        selectedDay = ArabicDates.shiftKey(selectedDay, -1)
    }

    fun nextDay() {
        if (!isToday) selectedDay = ArabicDates.shiftKey(selectedDay, 1)
    }

    fun goToToday() {
        selectedDay = ArabicDates.todayKey()
    }

    private fun updateDay(change: (DayLog) -> DayLog) {
        days[selectedDay] = change(currentDay)
        save()
    }

    // ---------- الأكل ----------
    fun addFood(food: Food, quantity: Double, meal: MealType) {
        updateDay { it.copy(items = it.items + LoggedFood(nextId++, food, quantity, meal)) }
    }

    fun updateFood(itemId: Long, quantity: Double, meal: MealType) {
        updateDay { day ->
            day.copy(items = day.items.map { if (it.id == itemId) it.copy(quantity = quantity, meal = meal) else it })
        }
    }

    fun removeFood(item: LoggedFood) {
        updateDay { day -> day.copy(items = day.items.filter { it.id != item.id }) }
    }

    /** أكلة مش في القايمة: بتتحفظ في "أكلاتي" عشان تتضاف تاني بسهولة */
    fun addCustomFood(name: String, calories: Int, meal: MealType) {
        val food = Food(
            id = 100_000 + myFoods.size + (nextId % 1000).toInt(),
            name = name, emoji = "🍽️", calories = calories,
            unit = "حصة", perText = "للحصة الواحدة", fat = 0, carbs = 0, protein = 0
        )
        myFoods.add(food)
        addFood(food, 1.0, meal)
    }

    fun isFavorite(id: Int): Boolean = id in favorites

    // ---------- المياه ----------
    fun addWater() {
        if (waterGlasses < waterGoal) updateDay { it.copy(water = it.water + 1) }
    }

    fun removeWater() {
        if (waterGlasses > 0) updateDay { it.copy(water = it.water - 1) }
    }

    // ===============================================================
    // جزء 2: الحفظ والتحميل
    // ===============================================================
    private fun save() {
        val key = currentEmail ?: return
        val json = store.loadUser(key)   // نحافظ على أي بيانات تانية متحفظة
            .put("setupDone", isSetupDone)
            .put("gender", gender?.name ?: "")
            .put("age", age).put("height", heightCm)
            .put("weight", weightKg).put("startWeight", startWeightKg)
            .put("targetWeight", targetWeightKg ?: -1.0)
            .put("activity", activity.name).put("goal", goal.name)
            .put("waterGoal", waterGoal)
            .put("favorites", JSONArray(favorites.toList()))
            .put("myFoods", JSONArray().apply { myFoods.forEach { put(it.toJson()) } })
            .put("days", JSONObject().apply { days.forEach { (k, v) -> put(k, v.toJson()) } })
        // جزء 4
        json.put("weights", JSONArray().apply {
            weightLog.forEach { put(JSONObject().put("day", it.dayKey).put("kg", it.kg)) }
        })
        // جزء 6
        json.put("reminders", JSONObject()
            .put("meals", reminders.meals)
            .put("mealTimes", JSONArray(reminders.mealTimes))
            .put("water", reminders.water)
            .put("waterEvery", reminders.waterEveryHours)
            .put("weight", reminders.weight)
            .put("weightDay", reminders.weightDay)
        )
        store.saveUser(key, json)
    }

    private fun loadUserData(o: JSONObject) {
        isSetupDone = o.optBoolean("setupDone", false)
        gender = runCatching { Gender.valueOf(o.optString("gender")) }.getOrNull()
        age = o.optInt("age")
        heightCm = o.optInt("height")
        weightKg = o.optDouble("weight", 0.0)
        startWeightKg = o.optDouble("startWeight", weightKg)
        targetWeightKg = o.optDouble("targetWeight", -1.0).takeIf { it > 0 }
        activity = runCatching { ActivityLevel.valueOf(o.optString("activity")) }.getOrDefault(ActivityLevel.MODERATE)
        goal = runCatching { Goal.valueOf(o.optString("goal")) }.getOrDefault(Goal.MAINTAIN)
        waterGoal = o.optInt("waterGoal", 8)

        favorites.clear()
        favorites.addAll(o.optJSONArray("favorites").mapJson { o.getJSONArray("favorites").getInt(it) })

        myFoods.clear()
        val foodsArr = o.optJSONArray("myFoods")
        myFoods.addAll(foodsArr.mapJson { foodFromJson(foodsArr!!.getJSONObject(it)) })

        days.clear()
        o.optJSONObject("days")?.let { d ->
            d.keys().forEach { k -> days[k] = dayLogFromJson(d.getJSONObject(k)) }
        }

        // جزء 4
        weightLog.clear()
        val wArr = o.optJSONArray("weights")
        weightLog.addAll(wArr.mapJson {
            val w = wArr!!.getJSONObject(it)
            WeightEntry(w.optString("day"), w.optDouble("kg"))
        })

        // جزء 6
        val r = o.optJSONObject("reminders")
        reminders = if (r == null) ReminderSettings() else ReminderSettings(
            meals = r.optBoolean("meals", true),
            mealTimes = r.optJSONArray("mealTimes").mapJson { r.getJSONArray("mealTimes").getInt(it) }
                .takeIf { it.size == 3 } ?: ReminderSettings().mealTimes,
            water = r.optBoolean("water", true),
            waterEveryHours = r.optInt("waterEvery", 2),
            weight = r.optBoolean("weight", false),
            weightDay = r.optInt("weightDay", java.util.Calendar.FRIDAY)
        )
    }

    // ===============================================================
    // جزء 3: تفاصيل الأكلة والمفضلة والباركود
    // ===============================================================
    /** أكلة جاية من الباركود: بنحفظها (أو نرجّع اللي اتحفظت قبل كده بنفس الباركود) */
    fun saveScannedFood(food: Food): Food {
        myFoods.find { it.barcode.isNotEmpty() && it.barcode == food.barcode }?.let { return it }
        val saved = food.copy(id = 200_000 + myFoods.size + (nextId % 1000).toInt())
        myFoods.add(saved)
        save()
        return saved
    }

    fun findFood(id: Int): Food? = FoodCatalog.byId(id) ?: myFoods.find { it.id == id }

    fun toggleFavorite(id: Int) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
        save()
    }

    // ===============================================================
    // جزء 4: الوزن والأسبوع والإنجازات
    // ===============================================================
    val weightLog = mutableStateListOf<WeightEntry>()

    // ---------- الوزن ----------
    fun logWeight(kg: Double) {
        val today = ArabicDates.todayKey()
        weightLog.removeAll { it.dayKey == today }
        weightLog.add(WeightEntry(today, kg))
        weightKg = kg
        save()
    }

    val kgLost: Double get() = (startWeightKg - weightKg).coerceAtLeast(0.0)

    /** فاضل كام كيلو للوزن المستهدف */
    val kgToTarget: Double? get() = targetWeightKg?.let { kotlin.math.abs(weightKg - it) }

    /** نسبة الوصول للهدف من 0 لـ 1 */
    val targetProgress: Float
        get() {
            val target = targetWeightKg ?: return 0f
            val total = kotlin.math.abs(startWeightKg - target)
            if (total == 0.0) return 1f
            return (kotlin.math.abs(startWeightKg - weightKg) / total).toFloat().coerceIn(0f, 1f)
        }

    // ---------- الأسبوع والإنجازات ----------
    /** سعرات آخر 7 أيام (آخر عنصر = النهارده) */
    val weekCalories: List<Int>
        get() = (6 downTo 0).map { n -> days[ArabicDates.keyDaysAgo(n)]?.items?.sumOf { it.calories } ?: 0 }

    /** المتوسط على الأيام اللي فيها أكل بس */
    val weekAverage: Int
        get() = weekCalories.filter { it > 0 }.let { if (it.isEmpty()) 0 else it.average().roundToInt() }

    val totalMealsLogged: Int get() = days.values.sumOf { it.items.size }

    /** كام يوم ورا بعض سجّل فيهم أكل */
    val streakDays: Int
        get() {
            var n = if (days[ArabicDates.todayKey()]?.items.isNullOrEmpty()) 1 else 0
            var count = 0
            while (!days[ArabicDates.keyDaysAgo(n)]?.items.isNullOrEmpty()) {
                count++
                n++
            }
            return count
        }

    val bmiLabel: String
        get() = when {
            bmi < 18.5 -> "نحيف"
            bmi < 25 -> "طبيعي"
            bmi < 30 -> "زيادة وزن"
            else -> "سمنة"
        }

    val bmiAdvice: String
        get() = when {
            bmi < 18.5 -> "أقل من الطبيعي شوية. زوّد سعراتك بأكل مغذي وهتلاحظ الفرق."
            bmi < 25 -> "وزنك في المعدل الطبيعي. كمّل كده!"
            bmi < 30 -> "أعلى من الطبيعي بشوية. حافظ على هدفك اليومي وهتلاحظ الفرق."
            else -> "أعلى من الطبيعي. ابدأ بهدف خسارة وزن واستشير دكتور."
        }

    // ===============================================================
    // جزء 5: تعديل البيانات وهدف المياه
    // ===============================================================
    fun updateProfile(
        name: String, g: Gender, a: Int, h: Int, w: Double,
        act: ActivityLevel, gl: Goal, target: Double?
    ) {
        userName = name.trim()
        currentEmail?.let { store.renameAccount(it, userName) }
        gender = g; age = a; heightCm = h; activity = act; goal = gl
        targetWeightKg = if (gl == Goal.MAINTAIN) null else target
        if (w != weightKg) logWeight(w) else save()
    }

    fun changeWaterGoal(goal: Int) {
        waterGoal = goal
        save()
    }

    // ===============================================================
    // جزء 6: كلمة السر وحذف الحساب والتذكيرات
    // ===============================================================
    var reminders by mutableStateOf(ReminderSettings())
        private set

    fun changePassword(old: String, new: String): String? {
        val key = currentEmail ?: return "لازم تسجّل دخول الأول"
        if (!store.checkPassword(key, old)) return "كلمة السر الحالية غلط"
        store.saveAccount(key, userName, new)
        return null
    }

    fun deleteAccount() {
        val key = currentEmail ?: return
        Reminders.cancelAll(getApplication<Application>())
        store.deleteAccount(key)
        currentEmail = null
        store.session = null
    }

    fun updateReminders(newSettings: ReminderSettings) {
        reminders = newSettings
        save()
        Reminders.apply(getApplication<Application>(), newSettings)
    }

    // لازم ييجي في الآخر: بعد ما كل الـ properties تتعرّف
    init {
        // لو كان داخل قبل كده، يفضل داخل
        store.session?.let { saved ->
            if (store.accountExists(saved)) openSession(saved)
        }
    }
}
