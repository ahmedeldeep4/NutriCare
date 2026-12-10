package com.example.nutricare.part2_setup

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// ---------------------------------------------------------------
// تحويل الأكل والأيام من وإلى JSON (جزء 2)
// ---------------------------------------------------------------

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
