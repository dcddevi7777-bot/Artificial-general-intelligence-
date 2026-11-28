package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChatSessionEntity
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.NexusEmblem
import com.example.ui.theme.LocalNexusPalette

private val HomeStarterPrompts = listOf(
    "Tell me about black holes",
    "Help me study biology",
    "Brainstorm 5 app ideas",
    "Write a crisp bio"
)

@Composable
fun HomeScreen(
    recentSession: ChatSessionEntity?,
    onStartChat: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenPremium: () -> Unit,
    onResumeSession: (Long) -> Unit,
    onQuickPrompt: (String) -> Unit
) {
    val palette = LocalNexusPalette.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Cosmic Card
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = palette.panel.copy(alpha = 0.92f)),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            palette.primaryGlow.copy(alpha = 0.55f),
                            palette.secondaryGlow.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.primaryGlow.copy(alpha = 0.25f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.16f),
                                radius = size.width * 0.55f
                            ),
                            radius = size.width * 0.55f,
                            center = Offset(size.width * 0.88f, size.height * 0.16f)
                        )
                    }

                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            NexusEmblem(size = 46.dp)
                            Column {
                                Text(
                                    text = buildAnnotatedString {
                                        append("AI Nexus ")
                                        withStyle(SpanStyle(color = palette.secondaryGlow)) {
                                            append("X")
                                        }
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.home_headline),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.secondaryGlow
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.card.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.home_tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        GradientPrimaryButton(
                            text = stringResource(R.string.home_start_chatting),
                            onClick = onStartChat,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_start_chat_button")
                        )
                    }
                }
            }

            // Quick Access Section
            Text(
                text = stringResource(R.string.home_quick_access),
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondaryGlow
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessTile(
                    title = stringResource(R.string.chat_title),
                    subtitle = "Ask anything",
                    icon = Icons.Default.ChatBubble,
                    accent = palette.secondaryGlow,
                    onClick = onStartChat,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_tile_chat")
                )
                QuickAccessTile(
                    title = stringResource(R.string.tools_title),
                    subtitle = "6 AI workflows",
                    icon = Icons.Default.Build,
                    accent = palette.primaryGlow,
                    onClick = onOpenTools,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_tile_tools")
                )
            }

            // Quick Prompts
            Text(
                text = stringResource(R.string.home_try_prompt),
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondaryGlow
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStarterPrompts.forEachIndexed { index, prompt ->
                    Surface(
                        onClick = { onQuickPrompt(prompt) },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.panel,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.testTag("starter_prompt_$index")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = palette.primaryGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }

            // Resume Last Conversation (if any exists)
            if (recentSession != null) {
                Card(
                    onClick = { onResumeSession(recentSession.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.panel),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_recent_chat_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.primaryGlow.copy(alpha = 0.16f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = palette.primaryGlow
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Continue: ${recentSession.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (recentSession.previewText.isNotBlank()) {
                                Text(
                                    text = recentSession.previewText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = palette.secondaryGlow
                        )
                    }
                }
            }

            // Free Plan Status Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.panel),
                border = BorderStroke(1.dp, palette.tealAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = palette.goldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_free_plan),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.tealAccent
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.home_free_plan_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenPremium,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("home_explore_premium_button")
                    ) {
                        Text(
                            text = stringResource(R.string.nav_premium),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalNexusPalette.current
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = palette.panel),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }
    }
}
