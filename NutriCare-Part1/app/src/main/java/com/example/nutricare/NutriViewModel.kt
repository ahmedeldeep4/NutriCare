package com.example.nutricare

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.nutricare.part1_start.AppStorage
import org.json.JSONObject

// ---------------------------------------------------------------
// الـ ViewModel (Practical 4.2): بيانات التطبيق في مكان واحد
// جزء 1: الحسابات بس (عمل حساب، دخول، خروج)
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

    init {
        // لو كان داخل قبل كده، يفضل داخل
        store.session?.let { saved ->
            if (store.accountExists(saved)) openSession(saved)
        }
    }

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
    }

    fun logout() {
        currentEmail = null
        store.session = null
    }
}
