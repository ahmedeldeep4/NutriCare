package com.example.nutricare.part1_start

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * حفظ البيانات على الموبايل باستخدام SharedPreferences (زي الكراسة).
 * البيانات بتتحفظ كـ JSON نص عادي.
 *
 *  - accounts       : الحسابات (الإيميل ← الاسم وكلمة السر)
 *  - session        : الإيميل اللي داخل دلوقتي
 *  - data_<email>   : كل بيانات المستخدم ده
 */
class AppStorage(context: Context) {
    private val prefs = context.getSharedPreferences("nutricare", Context.MODE_PRIVATE)

    // ---------- إعدادات عامة ----------
    var session: String?
        get() = prefs.getString("session", null)
        set(value) = prefs.edit().putString("session", value).apply()

    // ---------- الحسابات ----------
    private fun accounts(): JSONObject = JSONObject(prefs.getString("accounts", "{}") ?: "{}")

    fun accountExists(email: String): Boolean = accounts().has(email)

    fun accountName(email: String): String? = accounts().optJSONObject(email)?.optString("name")

    /** كلمة السر مش بتتحفظ زي ما هي: بنحفظ الـ SHA-256 بتاعها */
    private fun hash(password: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun checkPassword(email: String, password: String): Boolean {
        val saved = accounts().optJSONObject(email)?.optString("password") ?: return false
        // "saved == password" عشان الحسابات القديمة اللي اتعملت قبل التشفير
        return saved == hash(password) || saved == password
    }

    fun saveAccount(email: String, name: String, password: String) {
        val all = accounts()
        all.put(email, JSONObject().put("name", name).put("password", hash(password)))
        prefs.edit().putString("accounts", all.toString()).apply()
    }

    /** تغيير الاسم مع الاحتفاظ بكلمة السر */
    fun renameAccount(email: String, newName: String) {
        val all = accounts()
        val acc = all.optJSONObject(email) ?: return
        acc.put("name", newName)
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
