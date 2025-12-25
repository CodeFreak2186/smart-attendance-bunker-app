package com.atb.smartattendance

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.atb.smartattendance.data.database.AppDatabase

/**
 * Application class for Smart Attendance app.
 * Initializes the database and notification channels.
 */
class SmartAttendanceApp : Application() {

    // Lazy initialization of database
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // Channel for class reminders
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Class Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming classes"
                enableVibration(true)
            }

            // Channel for attendance alerts
            val alertChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Attendance Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts for low attendance and warnings"
            }

            notificationManager.createNotificationChannel(reminderChannel)
            notificationManager.createNotificationChannel(alertChannel)
        }
    }

    companion object {
        const val CHANNEL_REMINDERS = "class_reminders"
        const val CHANNEL_ALERTS = "attendance_alerts"
    }
}
