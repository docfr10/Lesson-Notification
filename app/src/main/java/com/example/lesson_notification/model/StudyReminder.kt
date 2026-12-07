package com.example.lesson_notification.model

data class StudyReminder(
    val id: Int,
    val title: String,
    val shortText: String,
    val fullText: String
)

// Примеры уведомлений
val sampleReminders = listOf(
    StudyReminder(
        id = 101,
        title = "Лабораторная по Kotlin",
        shortText = "Сдать задачи по коллекциям до пятницы 18:00",
        fullText = "Проверьте работу filter и map, убедитесь, " +
                "что обработаны все nullable-значения через оператор Элвиса (?:), и загрузите ссылку на GitHub."
    ),
    StudyReminder(
        id = 102,
        title = "Практика по Jetpack Compose",
        shortText = "Подготовить экран с навигацией и состояниями",
        fullText = "Необходимо вынести состояние из экранов наверх (State Hoisting), " +
                "настроить переходы в NavHost и проверить сохранение данных при повороте экрана."
    ),
    StudyReminder(
        id = 103,
        title = "Контрольная точка семестра",
        shortText = "Защита итогового мини-проекта",
        fullText = "На защите нужно продемонстрировать работу приложения на эмуляторе или " +
                "физическом устройстве: переходы между экранами, работу с Intent и системными уведомлениями."
    )
)