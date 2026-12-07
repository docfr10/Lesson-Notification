package com.example.lesson_notification

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lesson_notification.ui.AppNavHost
import com.example.lesson_notification.ui.theme.LessonNotificationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // TODO (Лайв-шаг 2): Создать каналы уведомлений при старте приложения

        setContent {
            LessonNotificationTheme() {
                AppNavHost()
            }
        }
    }
}