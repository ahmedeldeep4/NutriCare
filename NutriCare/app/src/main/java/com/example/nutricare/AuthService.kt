package com.example.nutricare

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest

// ---------------------------------------------------------------
// الباك إند: تسجيل الدخول بـ Firebase Authentication
//
// الحسابات وكلمات السر بتتحفظ على سيرفرات Firebase، مش على الموبايل.
// كل الطلبات بتروح للإنترنت وبترجع بعد شوية (Asynchronous)،
// فكل دالة بتاخد onResult: بيرجع null لو تمام، أو رسالة الخطأ بالعربي.
// ---------------------------------------------------------------
object AuthService {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    /** المستخدم اللي داخل دلوقتي (Firebase بيفتكره حتى لو قفلت التطبيق) */
    val currentUser: FirebaseUser? get() = auth.currentUser

    /** عمل حساب جديد + حفظ الاسم في الحساب */
    fun signUp(name: String, email: String, password: String, onResult: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                result.user?.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(name).build()
                )
                onResult(null)
            }
            .addOnFailureListener { onResult(errorMessage(it)) }
    }

    /** تسجيل الدخول */
    fun login(email: String, password: String, onResult: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(errorMessage(it)) }
    }

    /** نسيت كلمة السر: Firebase بيبعت إيميل فيه رابط لتغيير كلمة السر */
    fun sendPasswordReset(email: String, onResult: (String?) -> Unit) {
        auth.setLanguageCode("ar")   // الإيميل يوصل بالعربي
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(errorMessage(it)) }
    }

    /** تغيير كلمة السر: لازم نتأكد من كلمة السر الحالية الأول (reauthenticate) */
    fun changePassword(oldPassword: String, newPassword: String, onResult: (String?) -> Unit) {
        val user = auth.currentUser
        val email = user?.email
        if (user == null || email == null) {
            onResult("لازم تسجّل دخول الأول")
            return
        }
        user.reauthenticate(EmailAuthProvider.getCredential(email, oldPassword))
            .addOnSuccessListener {
                user.updatePassword(newPassword)
                    .addOnSuccessListener { onResult(null) }
                    .addOnFailureListener { onResult(errorMessage(it)) }
            }
            .addOnFailureListener {
                onResult(
                    if (it is FirebaseAuthInvalidCredentialsException) "كلمة السر الحالية غلط"
                    else errorMessage(it)
                )
            }
    }

    /** تغيير الاسم في الحساب */
    fun updateName(name: String) {
        auth.currentUser?.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name).build()
        )
    }

    /** حذف الحساب من Firebase نهائياً */
    fun deleteAccount(onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult("لازم تسجّل دخول الأول")
            return
        }
        user.delete()
            .addOnSuccessListener { onResult(null) }
            .addOnFailureListener { onResult(errorMessage(it)) }
    }

    fun logout() = auth.signOut()

    /** تحويل أخطاء Firebase لرسايل عربي مفهومة */
    private fun errorMessage(e: Exception): String = when (e) {
        is FirebaseNetworkException -> "مفيش إنترنت. اتأكد إنك متصل وجرّب تاني."
        is FirebaseTooManyRequestsException -> "محاولات كتير. استنى شوية وجرّب تاني."
        is FirebaseAuthUserCollisionException -> "الإيميل ده متسجل قبل كده. جرّب تسجّل دخول."
        // لازم قبل InvalidCredentials لأنه نوع منه
        is FirebaseAuthWeakPasswordException -> "كلمة السر ضعيفة. استخدم 8 حروف على الأقل."
        is FirebaseAuthInvalidUserException -> "مفيش حساب بالإيميل ده. اعمل حساب جديد."
        is FirebaseAuthInvalidCredentialsException -> "الإيميل أو كلمة السر غلط"
        is FirebaseAuthRecentLoginRequiredException ->
            "عشان أمان حسابك: اخرج وادخل تاني، وبعدين جرّب على طول."
        else -> "حصلت مشكلة. جرّب تاني."
    }
}
