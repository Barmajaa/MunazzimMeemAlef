package com.barmajaa.munazzimmeemalef

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.barmajaa.munazzimmeemalef.application.ApplicationServices
import com.barmajaa.munazzimmeemalef.data.database.DatabaseManager
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightApplicationDataRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightCompanyRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightIdeaRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightJobRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightNotificationRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightSettingsRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTaskProjectRepository
import com.barmajaa.munazzimmeemalef.data.repository.SqlDelightTimeEntryRepository
import com.barmajaa.munazzimmeemalef.presentation.App
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import java.io.ByteArrayInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.imageio.ImageIO

fun main() {
    application {
        val appIcon = remember { loadAppIcon() }
        val supportsTransparency = remember { supportsWindowTransparency() }
        val databaseManager = remember { DatabaseManager() }
        val companyRepository = remember { SqlDelightCompanyRepository(databaseManager.database) }
        val taskRepository = remember { SqlDelightTaskRepository(databaseManager.database) }
        val taskProjectRepository = remember { SqlDelightTaskProjectRepository(databaseManager.database) }
        val ideaRepository = remember { SqlDelightIdeaRepository(databaseManager.database) }
        val jobRepository = remember { SqlDelightJobRepository(databaseManager.database) }
        val notificationRepository = remember { SqlDelightNotificationRepository(databaseManager.database) }
        val settingsRepository = remember { SqlDelightSettingsRepository(databaseManager.database) }
        val applicationDataRepository = remember { SqlDelightApplicationDataRepository(databaseManager.database) }
        val timeEntryRepository = remember { SqlDelightTimeEntryRepository(databaseManager.database) }
        val services = remember {
            ApplicationServices(
                taskRepository = taskRepository,
                taskProjectRepository = taskProjectRepository,
                ideaRepository = ideaRepository,
                jobRepository = jobRepository,
                companyRepository = companyRepository,
                timeEntryRepository = timeEntryRepository,
                notificationRepository = notificationRepository,
                settingsRepository = settingsRepository,
                applicationDataRepository = applicationDataRepository,
            )
        }
        val windowState = rememberWindowState(
            position = WindowPosition.Aligned(Alignment.Center),
            size = DpSize(AppDimensions.windowDefaultWidth, AppDimensions.windowDefaultHeight),
        )
        var selectedRoute by remember { mutableStateOf(AppRoute.Home) }
        var windowTitle by remember { mutableStateOf(AppLanguage.Arabic.appName) }
        val closeApplication = {
            databaseManager.close()
            exitApplication()
        }
        Window(
            state = windowState,
            onCloseRequest = closeApplication,
            icon = appIcon,
            undecorated = true,
            transparent = supportsTransparency,
            resizable = true,
            title = windowTitle,
            onPreviewKeyEvent = { event ->
                if (event.type != KeyEventType.KeyDown || !event.isCtrlPressed) {
                    false
                } else {
                    val route = when (event.key) {
                        Key.K -> AppRoute.Search
                        else -> {
                            val number = when (event.key) {
                                Key.One -> 1
                                Key.Two -> 2
                                Key.Three -> 3
                                Key.Four -> 4
                                Key.Five -> 5
                                Key.Six -> 6
                                Key.Seven -> 7
                                Key.Eight -> 8
                                Key.Nine -> 9
                                else -> null
                            }
                            number?.let(AppRoute::fromShortcutNumber)
                        }
                    }
                    if (route == null) {
                        false
                    } else {
                        selectedRoute = route
                        true
                    }
                }
            },
        ) {
            val windowChrome = rememberAppWindowChromeState(
                windowState = windowState,
                appIcon = appIcon,
                supportsTransparency = supportsTransparency,
                onCloseRequest = closeApplication,
            )
            App(
                services = services,
                selectedRoute = selectedRoute,
                onRouteSelected = { selectedRoute = it },
                onLanguageChanged = { windowTitle = it.appName },
                windowChrome = windowChrome,
            )
        }
    }
}

private fun loadAppIcon(): BitmapPainter {
    val iconBytes = checkNotNull(
        object {}.javaClass.getResourceAsStream("/MunazzimMeemAlef.ico")?.use { it.readBytes() },
    ) { "MunazzimMeemAlef.ico was not found" }
    val icon = ByteBuffer.wrap(iconBytes).order(ByteOrder.LITTLE_ENDIAN)
    require(iconBytes.size >= 22 && icon.getShort(0) == 0.toShort() && icon.getShort(2) == 1.toShort())
    require(icon.getShort(4).toInt() > 0) { "MunazzimMeemAlef.ico contains no images" }

    val imageSize = icon.getInt(14)
    val imageOffset = icon.getInt(18)
    require(imageSize > 0 && imageOffset >= 22 && imageOffset + imageSize <= iconBytes.size) {
        "MunazzimMeemAlef.ico contains an invalid image entry"
    }
    val image = checkNotNull(
        ImageIO.read(ByteArrayInputStream(iconBytes, imageOffset, imageSize)),
    ) { "MunazzimMeemAlef.ico does not contain a supported image" }
    return BitmapPainter(image.toComposeImageBitmap())
}