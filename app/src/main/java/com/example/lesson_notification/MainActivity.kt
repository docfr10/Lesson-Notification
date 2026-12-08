package com.example.lesson_notification

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import com.example.lesson_notification.ui.AppNavHost
import com.example.lesson_notification.ui.theme.LessonNotificationTheme
import com.example.lesson_notification.util.NotificationHelper

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Создание каналов уведомлений при запуске приложения
        NotificationHelper.createNotificationChannel(context = this)

        setContent {
            LessonNotificationTheme() {
                AppNavHost()
            }
        }
    }
}