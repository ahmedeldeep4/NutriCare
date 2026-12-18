package com.example.nutricare

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

// ---------------------------------------------------------------
// الـ ViewModel: كل بيانات التطبيق في مكان واحد (زي Practical 4.2)
// تسجيل الدخول على Firebase (AuthService)،
// وباقي البيانات بتتحفظ على الموبايل (AppStorage)
// ---------------------------------------------------------------
class NutriViewModel(app: Application) : AndroidViewModel(app) {

    private val store = AppStorage(app)

    // ================= الحساب =================
    var currentEmail by mutableStateOf<String?>(null)
        private set
    val email: String get() = currentEmail ?: ""
    val isLoggedIn: Boolean get() = currentEmail != null
    var userName by mutableStateOf("")

    /** true وإحنا مستنيين رد Firebase (عشان نقفل الزرار ونكتب "استنى…") */
    var authBusy by mutableStateOf(false)
        private set

    // ================= بيانات الجسم =================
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
    val firstName: String get() = userName.trim().substringBefore(" ").ifBlank { "بيك" }

    // ================= الأيام =================
    val days = mutableStateMapOf<String, DayLog>()
    var selectedDay by mutableStateOf(ArabicDates.todayKey())
        private set
    val isToday: Boolean get() = selectedDay == ArabicDates.todayKey()
    var waterGoal by mutableIntStateOf(8)

    // ================= الأكل =================
    val favorites = mutableStateListOf<Int>()
    val myFoods = mutableStateListOf<Food>()        // أكلات اتضافت يدوي أو بالباركود
    val weightLog = mutableStateListOf<WeightEntry>()
    private var nextId = System.currentTimeMillis()

    // ================= الإعدادات =================
    var reminders by mutableStateOf(ReminderSettings())
        private set

    init {
        // لو المستخدم داخل قبل كده، Firebase بيفتكره
        AuthService.currentUser?.let { user ->
            user.email?.let { openSession(it.lowercase(), user.displayName) }
        }
    }

    // ===============================================================
    // الحسابات
    // ===============================================================

    // كل الدوال دي بتكلم Firebase وبترجع النتيجة في onResult:
    // null لو تمام، أو رسالة الخطأ.

    fun signUp(name: String, newEmail: String, password: String, onResult: (String?) -> Unit) {
        val key = newEmail.trim().lowercase()
        authBusy = true
        AuthService.signUp(name.trim(), key, password) { error ->
            authBusy = false
            if (error == null) {
                store.saveName(key, name.trim())
                store.saveUser(key, JSONObject())   // بيانات فاضية لحساب جديد
                openSession(key, name.trim())
            }
            onResult(error)
        }
    }

    fun login(loginEmail: String, password: String, onResult: (String?) -> Unit) {
        val key = loginEmail.trim().lowercase()
        authBusy = true
        AuthService.login(key, password) { error ->
            authBusy = false
            if (error == null) openSession(key, AuthService.currentUser?.displayName)
            onResult(error)
        }
    }

    /** الاسم: من Firebase، ولو مش موجود من الموبايل، ولو مش موجود من الإيميل */
    private fun openSession(key: String, serverName: String?) {
        currentEmail = key
        userName = serverName?.takeIf { it.isNotBlank() }
            ?: store.accountName(key)
            ?: key.substringBefore("@")
        loadUserData(store.loadUser(key))
        selectedDay = ArabicDates.todayKey()
        Reminders.apply(getApplication<Application>(), reminders)
    }

    fun logout() {
        save()
        Reminders.cancelAll(getApplication<Application>())
        AuthService.logout()
        currentEmail = null
    }

    fun changePassword(old: String, new: String, onResult: (String?) -> Unit) {
        authBusy = true
        AuthService.changePassword(old, new) { error ->
            authBusy = false
            onResult(error)
        }
    }

    /** نسيت كلمة السر: Firebase بيبعت رابط على الإيميل */
    fun sendPasswordReset(email: String, onResult: (String?) -> Unit) {
        authBusy = true
        AuthService.sendPasswordReset(email.trim().lowercase()) { error ->
            authBusy = false
            onResult(error)
        }
    }

    fun deleteAccount(onResult: (String?) -> Unit) {
        val key = currentEmail ?: return
        authBusy = true
        AuthService.deleteAccount { error ->
            authBusy = false
            if (error == null) {
                Reminders.cancelAll(getApplication<Application>())
                store.deleteAccount(key)
                currentEmail = null
            }
            onResult(error)
        }
    }

    // ===============================================================
    // بيانات الجسم
    // ===============================================================

    fun completeSetup(
        g: Gender, a: Int, h: Int, w: Double,
        act: ActivityLevel, gl: Goal, target: Double?
    ) {
        gender = g; age = a; heightCm = h; weightKg = w; startWeightKg = w
        activity = act; goal = gl
        targetWeightKg = if (gl == Goal.MAINTAIN) null else target
        isSetupDone = true
        weightLog.removeAll { it.dayKey == ArabicDates.todayKey() }
        weightLog.add(WeightEntry(ArabicDates.todayKey(), w))
        save()
    }

    fun updateProfile(
        name: String, g: Gender, a: Int, h: Int, w: Double,
        act: ActivityLevel, gl: Goal, target: Double?
    ) {
        userName = name.trim()
        currentEmail?.let { store.saveName(it, userName) }
        AuthService.updateName(userName)
        gender = g; age = a; heightCm = h; activity = act; goal = gl
        targetWeightKg = if (gl == Goal.MAINTAIN) null else target
        if (w != weightKg) logWeight(w) else save()
    }

    // ===============================================================
    // الحسابات (معادلة Mifflin-St Jeor)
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
    // اليوم المختار
    // ===============================================================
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

    /** أكلة جاية من الباركود: بنحفظها (أو نرجّع اللي اتحفظت قبل كده بنفس الباركود) */
    fun saveScannedFood(food: Food): Food {
        myFoods.find { it.barcode.isNotEmpty() && it.barcode == food.barcode }?.let { return it }
        val saved = food.copy(id = 200_000 + myFoods.size + (nextId % 1000).toInt())
        myFoods.add(saved)
        save()
        return saved
    }

    fun findFood(id: Int): Food? = FoodCatalog.byId(id) ?: myFoods.find { it.id == id }

    fun isFavorite(id: Int): Boolean = id in favorites

    fun toggleFavorite(id: Int) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
        save()
    }

    // ---------- المياه ----------
    fun addWater() {
        if (waterGlasses < waterGoal) updateDay { it.copy(water = it.water + 1) }
    }

    fun removeWater() {
        if (waterGlasses > 0) updateDay { it.copy(water = it.water - 1) }
    }

    fun changeWaterGoal(goal: Int) {
        waterGoal = goal
        save()
    }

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

    // ===============================================================
    // الإعدادات
    // ===============================================================
    fun updateReminders(newSettings: ReminderSettings) {
        reminders = newSettings
        save()
        Reminders.apply(getApplication<Application>(), newSettings)
    }


    // ===============================================================
    // الحفظ والتحميل
    // ===============================================================
    private fun save() {
        val key = currentEmail ?: return
        val json = JSONObject()
            .put("setupDone", isSetupDone)
            .put("gender", gender?.name ?: "")
            .put("age", age).put("height", heightCm)
            .put("weight", weightKg).put("startWeight", startWeightKg)
            .put("targetWeight", targetWeightKg ?: -1.0)
            .put("activity", activity.name).put("goal", goal.name)
            .put("waterGoal", waterGoal)
            .put("favorites", JSONArray(favorites.toList()))
            .put("myFoods", JSONArray().apply { myFoods.forEach { put(it.toJson()) } })
            .put("weights", JSONArray().apply {
                weightLog.forEach { put(JSONObject().put("day", it.dayKey).put("kg", it.kg)) }
            })
            .put("days", JSONObject().apply { days.forEach { (k, v) -> put(k, v.toJson()) } })
            .put("reminders", JSONObject()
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

        weightLog.clear()
        val wArr = o.optJSONArray("weights")
        weightLog.addAll(wArr.mapJson {
            val w = wArr!!.getJSONObject(it)
            WeightEntry(w.optString("day"), w.optDouble("kg"))
        })

        days.clear()
        o.optJSONObject("days")?.let { d ->
            d.keys().forEach { k -> days[k] = dayLogFromJson(d.getJSONObject(k)) }
        }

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
}
