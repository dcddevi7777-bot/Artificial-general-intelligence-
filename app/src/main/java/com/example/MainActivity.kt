package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.NexusTab
import com.example.ui.NexusViewModel
import com.example.ui.SubScreen
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.NexusBottomBar
import com.example.ui.components.NexusNavRail
import com.example.ui.components.NexusTopBar
import com.example.ui.screens.ChatHistoryScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolWorkspaceScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.NexusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge display and render Compose UI
        enableEdgeToEdge()
        setContent {
            NexusApp()
        }
    }
}

@Composable
fun NexusApp(viewModel: NexusViewModel = viewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val subScreen by viewModel.subScreen.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val toolState by viewModel.toolState.collectAsStateWithLifecycle()
    val attachedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()

    val isSecondaryScreen = subScreen !is SubScreen.None
    val topBarTitle = when (val sub = subScreen) {
        is SubScreen.Settings -> stringResource(R.string.settings_title)
        is SubScreen.ChatHistory -> stringResource(R.string.history_title)
        is SubScreen.ToolWorkspace -> sub.tool.title
        SubScreen.None -> if (currentTab == NexusTab.CHAT) stringResource(R.string.chat_title) else null
    }

    // Return from secondary tabs back to Home when system Back is pressed
    BackHandler(enabled = !isSecondaryScreen && currentTab != NexusTab.HOME) {
        viewModel.navigateBack()
    }

    NexusTheme(themeMode = themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Box(modifier = Modifier.fillMaxSize()) {
                CosmicBackdrop()

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useNavRail && !isSecondaryScreen) {
                            NexusBottomBar(
                                currentTab = currentTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && !isSecondaryScreen) {
                            NexusNavRail(
                                currentTab = currentTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NexusTopBar(
                                showBack = isSecondaryScreen,
                                titleOverride = topBarTitle,
                                showPremiumPill = !isSecondaryScreen && currentTab == NexusTab.HOME,
                                showChatActions = !isSecondaryScreen && currentTab == NexusTab.CHAT,
                                onBack = { viewModel.navigateBack() },
                                onSettings = viewModel::openSettings,
                                onPremium = { viewModel.selectTab(NexusTab.PREMIUM) },
                                onNewChat = viewModel::startNewChat,
                                onHistory = viewModel::openChatHistory
                            )

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                when (val sub = subScreen) {
                                    is SubScreen.Settings -> SettingsScreen(
                                        themeMode = themeMode,
                                        sessionCount = sessions.size,
                                        onSelectTheme = viewModel::setThemeMode,
                                        onOpenChatHistory = viewModel::openChatHistory,
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    is SubScreen.ChatHistory -> ChatHistoryScreen(
                                        sessions = sessions,
                                        onSelectSession = viewModel::openSession,
                                        onDeleteSession = viewModel::deleteSession,
                                        onClearAll = viewModel::clearAllHistory,
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    is SubScreen.ToolWorkspace -> ToolWorkspaceScreen(
                                        tool = sub.tool,
                                        generationState = toolState,
                                        onRunTool = { mode, input -> viewModel.runTool(sub.tool, mode, input) },
                                        onContinueInChat = { input, output ->
                                            viewModel.continueToolInChat(sub.tool.title, input, output)
                                        },
                                        onDismissError = viewModel::clearToolError,
                                        onBack = { viewModel.navigateBack() }
                                    )

                                    SubScreen.None -> when (currentTab) {
                                        NexusTab.HOME -> HomeScreen(
                                            recentSession = sessions.firstOrNull(),
                                            onStartChat = { viewModel.selectTab(NexusTab.CHAT) },
                                            onOpenTools = { viewModel.selectTab(NexusTab.TOOLS) },
                                            onOpenPremium = { viewModel.selectTab(NexusTab.PREMIUM) },
                                            onResumeSession = viewModel::openSession,
                                            onQuickPrompt = viewModel::launchPromptInChat
                                        )

                                        NexusTab.CHAT -> ChatScreen(
                                            messages = messages,
                                            generationState = chatState,
                                            attachedImageUri = attachedImageUri,
                                            onAttachImage = viewModel::attachImage,
                                            onSendMessage = viewModel::sendChatMessage,
                                            onDismissError = viewModel::dismissChatError
                                        )

                                        NexusTab.TOOLS -> ToolsScreen(
                                            onSelectTool = viewModel::openToolWorkspace
                                        )

                                        NexusTab.PREMIUM -> PremiumScreen()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
