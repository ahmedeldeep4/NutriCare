package com.example.nutricare.part6_account

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.nutricare.MainActivity
import com.example.nutricare.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** إعدادات التذكيرات */
data class ReminderSettings(
    val meals: Boolean = true,
    val mealTimes: List<Int> = listOf(9 * 60, 14 * 60, 20 * 60),  // بالدقايق من نص الليل
    val water: Boolean = true,
    val waterEveryHours: Int = 2,
    val weight: Boolean = false,
    val weightDay: Int = Calendar.FRIDAY
)

// ---------------------------------------------------------------
// الـ Worker: بيطلع الإشعار (WorkManager زي Practical 4.5)
// ---------------------------------------------------------------
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString("title") ?: "NutriCare"
        val text = inputData.getString("text") ?: ""
        val quiet = inputData.getBoolean("quietAtNight", false)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        // تذكير المياه مايشتغلش بالليل
        if (!(quiet && (hour < 8 || hour >= 23))) {
            Reminders.show(applicationContext, title.hashCode(), title, text)
        }
        return Result.success()
    }
}

object Reminders {
    private const val CHANNEL_ID = "reminders"

    private val mealTexts = listOf(
        "🌅 وقت الفطار" to "متنساش تسجّل فطارك في NutriCare",
        "☀️ وقت الغدا" to "سجّل غداك عشان تعرف فاضلك كام سعرة",
        "🌙 وقت العشا" to "سجّل عشاك وشوف يومك خلص على إيه"
    )

    fun show(context: Context, id: Int, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "التذكيرات", NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    /** بيلغي كل التذكيرات ويرجع يجدولها حسب الإعدادات */
    fun apply(context: Context, s: ReminderSettings) {
        val wm = WorkManager.getInstance(context)

        // ---- الوجبات: 3 تذكيرات كل يوم ----
        s.mealTimes.forEachIndexed { i, minutes ->
            val name = "meal_$i"
            if (s.meals) {
                val (title, text) = mealTexts[i]
                val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                    .setInitialDelay(delayUntil(minutes), TimeUnit.MILLISECONDS)
                    .setInputData(workDataOf("title" to title, "text" to text))
                    .build()
                wm.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request)
            } else {
                wm.cancelUniqueWork(name)
            }
        }

        // ---- المياه: كل كام ساعة ----
        if (s.water) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(s.waterEveryHours.toLong(), TimeUnit.HOURS)
                .setInitialDelay(s.waterEveryHours.toLong(), TimeUnit.HOURS)
                .setInputData(
                    workDataOf(
                        "title" to "💧 اشرب مياه",
                        "text" to "كوباية مياه دلوقتي تفرق معاك",
                        "quietAtNight" to true
                    )
                )
                .build()
            wm.enqueueUniquePeriodicWork("water", ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request)
        } else {
            wm.cancelUniqueWork("water")
        }

        // ---- الوزن: مرة في الأسبوع الساعة 9 الصبح ----
        if (s.weight) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(delayUntil(9 * 60, s.weightDay), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("title" to "⚖️ وقت الوزن", "text" to "اوزن نفسك وسجّل وزنك في NutriCare"))
                .build()
            wm.enqueueUniquePeriodicWork("weight", ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request)
        } else {
            wm.cancelUniqueWork("weight")
        }
    }

    fun cancelAll(context: Context) {
        val wm = WorkManager.getInstance(context)
        listOf("meal_0", "meal_1", "meal_2", "water", "weight").forEach { wm.cancelUniqueWork(it) }
    }

    /** الوقت المتبقي (بالملي ثانية) لحد الساعة دي (ولو اتحدد يوم، لحد اليوم ده) */
    private fun delayUntil(minutesOfDay: Int, dayOfWeek: Int? = null): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minutesOfDay / 60)
            set(Calendar.MINUTE, minutesOfDay % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (dayOfWeek != null) {
            while (target.get(Calendar.DAY_OF_WEEK) != dayOfWeek || !target.after(now)) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
        } else if (!target.after(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }
}

/** بيطلب إذن الإشعارات (أندرويد 13 وأحدث) لو مش متاخد */
@Composable
fun rememberNotificationPermissionRequest(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    return remember(launcher) {
        {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
