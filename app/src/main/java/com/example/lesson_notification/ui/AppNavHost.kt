package com.example.lesson_notification.ui

import android.Manifest
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.example.lesson_notification.model.sampleReminders
import com.example.lesson_notification.ui.navigation.HomeRoute
import com.example.lesson_notification.ui.navigation.REMINDER_DEEP_LINK_BASE
import com.example.lesson_notification.ui.navigation.ReminderDetailsRoute
import com.example.lesson_notification.ui.screens.HomeScreen
import com.example.lesson_notification.ui.screens.ReminderDetailsScreen
import com.example.lesson_notification.util.BitmapLoader
import com.example.lesson_notification.util.NotificationHelper
import com.example.lesson_notification.util.NotificationHelper.hasNotificationPermission

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isDetails = backStackEntry?.destination?.hasRoute<ReminderDetailsRoute>() == true

    // Состояние выданного разрешения (пока заглушка false — оживим на Лайв-шаге 1)
    var hasPermission = remember { NotificationHelper.hasNotificationPermission(context) }

    // Перепроверка разрешения при возврате пользователя в приложение
    // Проверка того, какой сейчас жизненный цикл активности и выполнение кода
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = NotificationHelper.hasNotificationPermission(context)
    }

    // Запрос разрешения через систему контрактов — для вызова проверки разрешения
    val permissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) {
            hasPermission = it
        }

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
                        // Кнопка, которая будет нажиматься при вызове разрешения
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    onOpenSettingsClick = {
                        // Кнопка, которая будет переводить пользователя в настройки системы
                        NotificationHelper.openAppNotificationSettings(context)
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
                        if (!hasNotificationPermission(context))
                            NotificationHelper.showNotification(context, reminder)
                    },
                    onSendActionNotificationClick = { reminder ->
                        if (!hasNotificationPermission(context))
                            NotificationHelper.showUrgentNotification(context, reminder)
                    }
                )
            }

            composable<ReminderDetailsRoute>(
                deepLinks = listOf(
                    navDeepLink<ReminderDetailsRoute>(
                        basePath = REMINDER_DEEP_LINK_BASE
                    )
                )
            ) { entry ->
                val route = entry.toRoute<ReminderDetailsRoute>()
                val reminder = sampleReminders.find { it.id == route.reminderId }
                ReminderDetailsScreen(reminder = reminder)
            }
        }
    }
}