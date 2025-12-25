package com.atb.smartattendance.worker

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.atb.smartattendance.MainActivity
import com.atb.smartattendance.SmartAttendanceApp
import com.atb.smartattendance.data.database.AppDatabase
import com.atb.smartattendance.domain.calculator.AttendanceCalculator
import com.atb.smartattendance.domain.model.AttendanceStatus
import java.util.concurrent.TimeUnit

/**
 * Periodic worker for checking attendance and sending alerts.
 * Runs daily to check for low attendance situations.
 */
class AlertWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        val database = AppDatabase.getDatabase(applicationContext)
        val subjects = database.subjectDao().getAllSubjects()
        
        // Collect the flow to get the current list
        subjects.collect { subjectList ->
            val criticalSubjects = subjectList.filter { subject ->
                val status = AttendanceCalculator.getStatus(
                    subject.attendancePercent,
                    subject.minAttendancePercent
                )
                status == AttendanceStatus.CRITICAL
            }
            
            if (criticalSubjects.isNotEmpty()) {
                sendAlertNotification(criticalSubjects.size)
            }
            
            // Check for subjects close to danger
            val warningSubjects = subjectList.filter { subject ->
                val status = AttendanceCalculator.getStatus(
                    subject.attendancePercent,
                    subject.minAttendancePercent
                )
                status == AttendanceStatus.WARNING
            }
            
            if (warningSubjects.isNotEmpty()) {
                sendWarningNotification(warningSubjects.map { it.name })
            }
        }
        
        return Result.success()
    }
    
    private fun sendAlertNotification(criticalCount: Int) {
        val intent = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(applicationContext, SmartAttendanceApp.CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Attendance Alert")
            .setContentText("$criticalCount subject${if (criticalCount > 1) "s" else ""} below minimum attendance!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(ALERT_NOTIFICATION_ID, notification)
    }
    
    private fun sendWarningNotification(subjectNames: List<String>) {
        if (subjectNames.isEmpty()) return
        
        val intent = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val text = if (subjectNames.size == 1) {
            "${subjectNames[0]} is close to minimum. Avoid bunking!"
        } else {
            "${subjectNames.size} subjects are close to minimum. Be careful!"
        }
        
        val notification = NotificationCompat.Builder(applicationContext, SmartAttendanceApp.CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⚡ Attendance Warning")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(WARNING_NOTIFICATION_ID, notification)
    }
    
    companion object {
        private const val ALERT_NOTIFICATION_ID = 1001
        private const val WARNING_NOTIFICATION_ID = 1002
        const val WORK_NAME = "attendance_alert_check"
        
        /**
         * Schedule periodic attendance checks.
         * Runs once daily to check for low attendance subjects.
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()
            
            val request = PeriodicWorkRequestBuilder<AlertWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS) // Start checking after 1 hour
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }
        
        /**
         * Cancel scheduled alert checks.
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
