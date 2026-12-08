package com.example.lesson_notification.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

// Класс для приема уведомлений и действиями над ними
class NotificationReceiver : BroadcastReceiver() {
    companion object {
        const val NOTIFICATION = "NOTIFICATION"
        const val TITLE = "TITLE"
    }

    // Метод приема сообщений и запуска кода
    override fun onReceive(p0: Context?, p1: Intent?) {
        val notificationId = p1?.getIntExtra(NOTIFICATION, -1)
        val title = p1?.getStringExtra(TITLE)

        // Закрытие уведомления по нажатию на кнопку "Выполнено"
        NotificationManagerCompat.from(p0!!).cancel(notificationId!!)
    }
}