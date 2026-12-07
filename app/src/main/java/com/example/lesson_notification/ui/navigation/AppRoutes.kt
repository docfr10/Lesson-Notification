package com.example.lesson_notification.ui.navigation

import kotlinx.serialization.Serializable

// Базовый адрес для Deep Link (по нему уведомление будет открывать экран конкретного дедлайна)
const val REMINDER_DEEP_LINK_BASE = "app://lesson.notifications/reminder"

@Serializable
data object HomeRoute

@Serializable
data class ReminderDetailsRoute(val reminderId: Int)