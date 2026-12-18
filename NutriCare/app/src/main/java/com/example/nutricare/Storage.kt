package com.example.nutricare

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * حفظ البيانات على الموبايل باستخدام SharedPreferences (زي الكراسة).
 * البيانات بتتحفظ كـ JSON نص عادي.
 *
 * تسجيل الدخول وكلمات السر بقوا على Firebase (AuthService)،
 * فهنا بنحفظ بس:
 *  - accounts       : اسم كل مستخدم (الإيميل ← الاسم)
 *  - data_<email>   : كل بيانات المستخدم ده (الأكل والوزن والإعدادات)
 */
class AppStorage(context: Context) {
    private val prefs = context.getSharedPreferences("nutricare", Context.MODE_PRIVATE)

    // ---------- الأسماء ----------
    private fun accounts(): JSONObject = JSONObject(prefs.getString("accounts", "{}") ?: "{}")

    fun accountName(email: String): String? =
        accounts().optJSONObject(email)?.optString("name")?.takeIf { it.isNotBlank() }

    fun saveName(email: String, name: String) {
        val all = accounts()
        all.put(email, JSONObject().put("name", name))
        prefs.edit().putString("accounts", all.toString()).apply()
    }

    fun deleteAccount(email: String) {
        val all = accounts()
        all.remove(email)
        prefs.edit().putString("accounts", all.toString()).remove("data_$email").apply()
    }

    // ---------- بيانات المستخدم ----------
    fun loadUser(email: String): JSONObject =
        JSONObject(prefs.getString("data_$email", "{}") ?: "{}")

    fun saveUser(email: String, data: JSONObject) {
        prefs.edit().putString("data_$email", data.toString()).apply()
    }
}

// ===============================================================
// تحويل الموديلز من وإلى JSON
// ===============================================================

fun Food.toJson(): JSONObject = JSONObject()
    .put("id", id).put("name", name).put("emoji", emoji).put("calories", calories)
    .put("unit", unit).put("perText", perText)
    .put("fat", fat).put("carbs", carbs).put("protein", protein)
    .put("keywords", keywords).put("barcode", barcode)

fun foodFromJson(o: JSONObject): Food = Food(
    id = o.optInt("id"),
    name = o.optString("name"),
    emoji = o.optString("emoji", "🍽️"),
    calories = o.optInt("calories"),
    unit = o.optString("unit", "حصة"),
    perText = o.optString("perText", "للحصة الواحدة"),
    fat = o.optInt("fat"),
    carbs = o.optInt("carbs"),
    protein = o.optInt("protein"),
    keywords = o.optString("keywords"),
    barcode = o.optString("barcode")
)

fun LoggedFood.toJson(): JSONObject = JSONObject()
    .put("id", id).put("food", food.toJson()).put("quantity", quantity).put("meal", meal.name)

fun loggedFoodFromJson(o: JSONObject): LoggedFood = LoggedFood(
    id = o.optLong("id"),
    food = foodFromJson(o.optJSONObject("food") ?: JSONObject()),
    quantity = o.optDouble("quantity", 1.0),
    meal = runCatching { MealType.valueOf(o.optString("meal")) }.getOrDefault(MealType.SNACKS)
)

fun DayLog.toJson(): JSONObject = JSONObject()
    .put("water", water)
    .put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })

fun dayLogFromJson(o: JSONObject): DayLog {
    val arr = o.optJSONArray("items") ?: JSONArray()
    return DayLog(
        items = (0 until arr.length()).map { loggedFoodFromJson(arr.getJSONObject(it)) },
        water = o.optInt("water")
    )
}

/** JSONArray → List */
inline fun <T> JSONArray?.mapJson(transform: (Int) -> T): List<T> =
    if (this == null) emptyList() else (0 until length()).map(transform)
