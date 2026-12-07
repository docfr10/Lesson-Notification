package com.example.lesson_notification.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.lesson_notification.model.StudyReminder

@Composable
fun HomeScreen(
    hasNotificationPermission: Boolean,
    selectedBitmap: Bitmap?,
    reminders: List<StudyReminder>,
    onRequestPermissionClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onPickPhotoClick: () -> Unit,
    onSendPhotoNotificationClick: () -> Unit,
    onReminderCardClick: (Int) -> Unit,
    onSendBigTextNotificationClick: (StudyReminder) -> Unit,
    onSendActionNotificationClick: (StudyReminder) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Блок 1: Статус разрешения POST_NOTIFICATIONS
        item {
            PermissionStatusCard(
                hasPermission = hasNotificationPermission,
                onRequestPermissionClick = onRequestPermissionClick,
                onOpenSettingsClick = onOpenSettingsClick
            )
        }

        // Блок 2: Photo Picker + Уведомление с картинкой (BigPictureStyle)
        item {
            PhotoPickerCard(
                selectedBitmap = selectedBitmap,
                onPickPhotoClick = onPickPhotoClick,
                onSendPhotoNotificationClick = onSendPhotoNotificationClick
            )
        }

        // Заголовок списка дедлайнов
        item {
            Text(
                text = "Учебные напоминания (BigText, DeepLink и Кнопки):",
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Блок 3: Карточки дедлайнов
        items(items = reminders, key = { it.id }) { reminder ->
            ReminderCard(
                reminder = reminder,
                onCardClick = { onReminderCardClick(reminder.id) },
                onSendBigTextClick = { onSendBigTextNotificationClick(reminder) },
                onSendActionClick = { onSendActionNotificationClick(reminder) }
            )
        }
    }
}

@Composable
private fun PermissionStatusCard(
    hasPermission: Boolean,
    onRequestPermissionClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (hasPermission) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (hasPermission) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null
                )
                Text(
                    text = if (hasPermission) {
                        "Разрешение на уведомления выдано"
                    } else {
                        "Разрешение POST_NOTIFICATIONS не выдано"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (!hasPermission) {
                Button(
                    onClick = onRequestPermissionClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Text(" Запросить разрешение")
                }
            }

            OutlinedButton(
                onClick = onOpenSettingsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Text(" Настройки уведомлений приложения")
            }
        }
    }
}

@Composable
private fun PhotoPickerCard(
    selectedBitmap: Bitmap?,
    onPickPhotoClick: () -> Unit,
    onSendPhotoNotificationClick: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Системный Photo Picker (без разрешений)",
                style = MaterialTheme.typography.titleMedium
            )

            if (selectedBitmap != null) {
                Image(
                    bitmap = selectedBitmap.asImageBitmap(),
                    contentDescription = "Выбранное фото",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Text(
                    text = "Фотография ещё не выбрана",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = onPickPhotoClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" Выбрать фото из галереи")
            }

            Button(
                onClick = onSendPhotoNotificationClick,
                enabled = selectedBitmap != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Text(" Уведомление с этой картинкой")
            }
        }
    }
}

@Composable
private fun ReminderCard(
    reminder: StudyReminder,
    onCardClick: () -> Unit,
    onSendBigTextClick: () -> Unit,
    onSendActionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = reminder.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = reminder.shortText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Button(
                onClick = onSendBigTextClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Обычное + DeepLink на этот экран")
            }

            OutlinedButton(
                onClick = onSendActionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Срочное с кнопкой «Выполнено»")
            }
        }
    }
}

// Экран деталей, который открывается как из списка, так и по клику на уведомление (Deep Link)
@Composable
fun ReminderDetailsScreen(
    reminder: StudyReminder?,
    modifier: Modifier = Modifier
) {
    if (reminder == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Напоминание не найдено")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Детали напоминания #${reminder.id}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = reminder.title, style = MaterialTheme.typography.headlineSmall)
        Text(text = reminder.shortText, style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
        Text(text = reminder.fullText, style = MaterialTheme.typography.bodyLarge)
    }
}