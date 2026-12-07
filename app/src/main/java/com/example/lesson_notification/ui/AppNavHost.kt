package com.example.lesson_notification.ui

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lesson_notification.model.sampleReminders
import com.example.lesson_notification.ui.navigation.HomeRoute
import com.example.lesson_notification.ui.navigation.ReminderDetailsRoute
import com.example.lesson_notification.ui.screens.HomeScreen
import com.example.lesson_notification.ui.screens.ReminderDetailsScreen
import com.example.lesson_notification.util.BitmapLoader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isDetails = backStackEntry?.destination?.hasRoute<ReminderDetailsRoute>() == true

    // Состояние выданного разрешения (пока заглушка false — оживим на Лайв-шаге 1)
    var hasPermission by remember { mutableStateOf(false) }

    // Храним строковый Uri выбранного фото в rememberSaveable (переживает поворот экрана),
    // а сам Bitmap декодируем через remember
    var selectedPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedBitmap = remember(selectedPhotoUri) {
        selectedPhotoUri?.let { BitmapLoader.loadFromUri(context, Uri.parse(it)) }
    }

    // TODO (Лайв-шаг 1): Добавить rememberLauncherForActivityResult для RequestPermission
    // TODO (Лайв-шаг 3): Добавить rememberLauncherForActivityResult для PickVisualMedia

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (isDetails) "Экран дедлайна" else "Уведомления и Контракты")
                },
                navigationIcon = {
                    if (isDetails) {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    hasNotificationPermission = hasPermission,
                    selectedBitmap = selectedBitmap,
                    reminders = sampleReminders,
                    onRequestPermissionClick = {
                        // TODO (Лайв-шаг 1): Запустить системный диалог разрешения POST_NOTIFICATIONS
                        Toast.makeText(context, "Лайв-шаг 1: Запрос разрешения", Toast.LENGTH_SHORT)
                            .show()
                    },
                    onOpenSettingsClick = {
                        // TODO (Лайв-шаг 1): Открыть системные настройки уведомлений приложения
                        Toast.makeText(context, "Лайв-шаг 1: Настройки", Toast.LENGTH_SHORT).show()
                    },
                    onPickPhotoClick = {
                        // TODO (Лайв-шаг 3): Открыть системный Photo Picker
                        Toast.makeText(context, "Лайв-шаг 3: Выбор фото", Toast.LENGTH_SHORT).show()
                    },
                    onSendPhotoNotificationClick = {
                        // TODO (Лайв-шаг 3): Отправить BigPicture уведомление
                        Toast.makeText(context, "Лайв-шаг 3: Фото-уведомление", Toast.LENGTH_SHORT)
                            .show()
                    },
                    onReminderCardClick = { id ->
                        navController.navigate(ReminderDetailsRoute(reminderId = id))
                    },
                    onSendBigTextNotificationClick = { reminder ->
                        // TODO (Лайв-шаг 2 и 4): Отправить BigText уведомление с DeepLink
                        Toast.makeText(context, "Лайв-шаг 2: ${reminder.title}", Toast.LENGTH_SHORT)
                            .show()
                    },
                    onSendActionNotificationClick = { reminder ->
                        // TODO (Лайв-шаг 5): Отправить срочное уведомление с кнопкой действия
                        Toast.makeText(context, "Лайв-шаг 5: ${reminder.title}", Toast.LENGTH_SHORT)
                            .show()
                    }
                )
            }

            // TODO (Лайв-шаг 4): Добавить параметр deepLinks = listOf(navDeepLink<ReminderDetailsRoute>(...))
            composable<ReminderDetailsRoute> { entry ->
                val route = entry.toRoute<ReminderDetailsRoute>()
                val reminder = sampleReminders.find { it.id == route.reminderId }
                ReminderDetailsScreen(reminder = reminder)
            }
        }
    }
}