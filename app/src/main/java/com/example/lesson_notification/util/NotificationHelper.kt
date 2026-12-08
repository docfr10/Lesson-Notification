package com.example.lesson_notification.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.lesson_notification.R
import com.example.lesson_notification.model.StudyReminder

// Объект для проверки наличия разрешения на уведомления
object NotificationHelper {
    // Создание названия канала для уведомлений
    const val CHANNEL_REMINDERS_ID = "REMINDERS"
    const val CHANNEL_URGENT_ID = "URGENT"

    // Регистрация каналов в системе
    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannel(context: Context) {
        // Канал с дефолтными уведомлениями — иконка в статус баре
        val defaultChannel = NotificationChannel(
            CHANNEL_REMINDERS_ID, "Уведомления",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Плановые уведомления" }

        // Канал с уведомлениями важными — всплывающее окно
        val highChannel = NotificationChannel(
            CHANNEL_URGENT_ID, "Дедлайны",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Уведомления о дедлайнах" }

        // Создаем каналы при помощи системного менеджера создания каналов
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(defaultChannel)
        manager.createNotificationChannel(highChannel)
    }

    // Сборка и отправка уведомлений
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showNotification(context: Context, reminder: StudyReminder) {
        // Проверка выданного разрешения на уведомления
        if (!hasNotificationPermission(context)) return

        // Создание и кастомизация уведомления
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Иконка уведомления
            .setContentTitle(reminder.title) // Заголовок уведомления
            .setContentText(reminder.shortText) // Текст уведомления
            // Открытие пользователю большего текста уведомления
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.fullText))
            .setAutoCancel(true) // Автоматическое закрытие уведомления при нажатии на него
            .build()

        // Отправка уведомления
        NotificationManagerCompat.from(context).notify(reminder.id, notification)
    }

    // Проверка на то, выдано ли разрешение на уведомление
    fun hasNotificationPermission(context: Context): Boolean {
        // Проверка на версию Андройда, если она 13 и новее, то запрашиваем разрешение
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat
                .checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    // Открытие системного экрана настроек и переводить в раздел "Разрешения"
    @RequiresApi(Build.VERSION_CODES.O)
    fun openAppNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        context.startActivity(intent)
    }
}