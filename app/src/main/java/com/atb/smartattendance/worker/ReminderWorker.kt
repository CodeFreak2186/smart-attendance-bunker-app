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
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Worker for sending class reminder notifications.
 * Scheduled via WorkManager to run before class times.
 */
class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        val subjectName = inputData.getString(KEY_SUBJECT_NAME) ?: "Class"
        val startTime = inputData.getString(KEY_START_TIME) ?: ""
        val room = inputData.getString(KEY_ROOM) ?: ""
        
        sendNotification(subjectName, startTime, room)
        
        return Result.success()
    }
    
    private fun sendNotification(subjectName: String, time: String, room: String) {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(applicationContext, SmartAttendanceApp.CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Upcoming Class: $subjectName")
            .setContentText("Starts at $time${if (room.isNotEmpty()) " in $room" else ""}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    companion object {
        const val KEY_SUBJECT_NAME = "subject_name"
        const val KEY_START_TIME = "start_time"
        const val KEY_ROOM = "room"
        
        /**
         * Schedule a reminder for a class.
         */
        fun scheduleReminder(
            context: Context,
            subjectName: String,
            startTime: String,
            room: String?,
            dayOfWeek: Int,
            reminderMinutes: Int = 15
        ) {
            val data = workDataOf(
                KEY_SUBJECT_NAME to subjectName,
                KEY_START_TIME to startTime,
                KEY_ROOM to (room ?: "")
            )
            
            // Calculate delay until reminder time
            val delay = calculateDelayUntil(dayOfWeek, startTime, reminderMinutes)
            
            if (delay > 0) {
                val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInputData(data)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .addTag("reminder_$subjectName")
                    .build()
                
                WorkManager.getInstance(context).enqueue(request)
            }
        }
        
        private fun calculateDelayUntil(dayOfWeek: Int, time: String, minutesBefore: Int): Long {
            val parts = time.split(":")
            if (parts.size != 2) return -1
            
            val hour = parts[0].toIntOrNull() ?: return -1
            val minute = parts[1].toIntOrNull() ?: return -1
            
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, dayOfWeek + 1) // Calendar uses 1-indexed
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute - minutesBefore)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            
            // If the time has passed this week, schedule for next week
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(Calendar.WEEK_OF_YEAR, 1)
            }
            
            return target.timeInMillis - now.timeInMillis
        }
    }
}
