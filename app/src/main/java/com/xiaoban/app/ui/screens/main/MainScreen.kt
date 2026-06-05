package com.xiaoban.app.ui.screens.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.xiaoban.app.ui.navigation.BottomNavItem
import com.xiaoban.app.ui.navigation.Route
import com.xiaoban.app.ui.screens.chat.ChatScreen
import com.xiaoban.app.ui.screens.mood.MoodCalendarScreen
import com.xiaoban.app.ui.screens.pet.PetHomeScreen
import com.xiaoban.app.ui.screens.profile.MyScreen

/**
 * 主界面容器，承载四个底部 Tab。
 */
@Composable
fun MainScreen(
    onOpenAiSettings: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    onOpenDataManage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = BottomNavItem.items()
    var selectedRoute by rememberSaveable { mutableStateOf(Route.PetHome.path) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                items.forEach { item ->
                    val selected = item.route == selectedRoute
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedRoute = item.route },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedRoute) {
            Route.PetHome.path -> {
                PetHomeScreen(
                    onOpenChat = { selectedRoute = Route.ChatList.path },
                    onOpenMood = { selectedRoute = Route.MoodCalendar.path },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            Route.ChatList.path -> {
                ChatScreen(
                    conversationId = "default_conversation",
                    onBack = { selectedRoute = Route.PetHome.path },
                    onOpenSettings = onOpenAiSettings,
                    showBackButton = false,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            Route.MoodCalendar.path -> {
                MoodCalendarScreen(
                    onBack = { selectedRoute = Route.PetHome.path },
                    onSaved = { selectedRoute = Route.PetHome.path },
                    showBackButton = false,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            Route.Profile.path -> {
                MyScreen(
                    onOpenAiSettings = onOpenAiSettings,
                    onOpenReminderSettings = onOpenReminderSettings,
                    onOpenDataManage = onOpenDataManage,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}
