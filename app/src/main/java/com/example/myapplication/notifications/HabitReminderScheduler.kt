
package com.example.myapplication.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object HabitReminderScheduler {

    fun schedule(
        context: Context,
        habitId: Int,
        habitTitle: String,
        delayMinutes: Long
    ) {
        android.util.Log.d(
            "HABIT_REMINDER",
            "Планирование: $habitTitle, ID: $habitId, задержка: $delayMinutes минут"
        )

        val data = Data.Builder()
            .putString("habitTitle", habitTitle)
            .build()

        val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInputData(data)
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "habit_reminder_$habitId",
            androidx.work.ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, habitId: Int) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("habit_reminder_$habitId")
    }
}
