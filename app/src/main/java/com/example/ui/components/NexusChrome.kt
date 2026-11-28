package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NexusTab
import com.example.ui.theme.LocalNexusPalette

@Composable
fun CosmicBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalNexusPalette.current
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(palette.ink)
    ) {
        val alphaMultiplier = if (palette.isDark) 1f else 0.35f
        // Top-right neon purple nebula
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.primaryGlow.copy(alpha = 0.22f * alphaMultiplier),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.maxDimension * 0.55f
            ),
            radius = size.maxDimension * 0.55f,
            center = Offset(size.width * 0.85f, size.height * 0.12f)
        )
        // Mid-left electric cyan nebula
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.secondaryGlow.copy(alpha = 0.14f * alphaMultiplier),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.15f, size.height * 0.48f),
                radius = size.maxDimension * 0.45f
            ),
            radius = size.maxDimension * 0.45f,
            center = Offset(size.width * 0.15f, size.height * 0.48f)
        )
        // Subtle cosmic horizon wave
        val wavePath = Path().apply {
            moveTo(0f, size.height * 0.28f)
            cubicTo(
                size.width * 0.32f, size.height * 0.22f,
                size.width * 0.68f, size.height * 0.36f,
                size.width, size.height * 0.25f
            )
        }
        drawPath(
            path = wavePath,
            brush = Brush.horizontalGradient(
                listOf(
                    palette.primaryGlow.copy(alpha = 0.18f * alphaMultiplier),
                    palette.secondaryGlow.copy(alpha = 0.22f * alphaMultiplier)
                )
            ),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun NexusEmblem(
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalNexusPalette.current
    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.primaryGlow.copy(alpha = 0.35f),
                    palette.secondaryGlow.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        drawCircle(
            brush = Brush.linearGradient(
                listOf(palette.primaryGlow, palette.secondaryGlow)
            ),
            radius = radius * 0.78f,
            center = center,
            style = Stroke(width = radius * 0.13f)
        )

        // Four-point nexus star in the center
        val starR = radius * 0.42f
        val innerR = radius * 0.14f
        val starPath = Path().apply {
            moveTo(center.x, center.y - starR)
            lineTo(center.x + innerR, center.y - innerR)
            lineTo(center.x + starR, center.y)
            lineTo(center.x + innerR, center.y + innerR)
            lineTo(center.x, center.y + starR)
            lineTo(center.x - innerR, center.y + innerR)
            lineTo(center.x - starR, center.y)
            lineTo(center.x - innerR, center.y - innerR)
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.linearGradient(
                listOf(palette.secondaryGlow, palette.primaryGlow)
            )
        )
    }
}

@Composable
fun NexusTopBar(
    showBack: Boolean,
    titleOverride: String? = null,
    showPremiumPill: Boolean = false,
    showChatActions: Boolean = false,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    onPremium: () -> Unit,
    onNewChat: () -> Unit,
    onHistory: () -> Unit
) {
    val palette = LocalNexusPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("top_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = palette.textPrimary
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = titleOverride ?: stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
        } else {
            NexusEmblem(size = 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleOverride ?: stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondaryGlow
                )
            }
        }

        if (showChatActions) {
            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("new_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AddComment,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    tint = palette.secondaryGlow
                )
            }
            IconButton(
                onClick = onHistory,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("chat_history_button")
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = stringResource(R.string.cd_chat_history),
                    tint = palette.textMuted
                )
            }
        }

        if (showPremiumPill) {
            Surface(
                onClick = onPremium,
                shape = CircleShape,
                color = palette.card,
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("top_premium_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = stringResource(R.string.nav_premium),
                        tint = palette.goldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.nav_premium),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldAccent
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
        }

        if (!showBack) {
            IconButton(
                onClick = onSettings,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = palette.textMuted
                )
            }
        }
    }
}

@Composable
fun NexusBottomBar(
    currentTab: NexusTab,
    onSelectTab: (NexusTab) -> Unit
) {
    val palette = LocalNexusPalette.current
    NavigationBar(
        containerColor = palette.panel.copy(alpha = 0.96f),
        contentColor = palette.textPrimary,
        windowInsets = WindowInsets.navigationBars,
        tonalElevation = 6.dp
    ) {
        NexusTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (tab == NexusTab.PREMIUM) palette.goldAccent else palette.secondaryGlow,
                    selectedTextColor = if (tab == NexusTab.PREMIUM) palette.goldAccent else palette.secondaryGlow,
                    indicatorColor = palette.primaryGlow.copy(alpha = 0.20f),
                    unselectedIconColor = palette.textMuted,
                    unselectedTextColor = palette.textMuted
                )
            )
        }
    }
}

@Composable
fun NexusNavRail(
    currentTab: NexusTab,
    onSelectTab: (NexusTab) -> Unit
) {
    val palette = LocalNexusPalette.current
    NavigationRail(
        containerColor = palette.panel.copy(alpha = 0.96f),
        contentColor = palette.textPrimary
    ) {
        Spacer(Modifier.height(16.dp))
        NexusTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (tab == NexusTab.PREMIUM) palette.goldAccent else palette.secondaryGlow,
                    selectedTextColor = if (tab == NexusTab.PREMIUM) palette.goldAccent else palette.secondaryGlow,
                    indicatorColor = palette.primaryGlow.copy(alpha = 0.20f),
                    unselectedIconColor = palette.textMuted,
                    unselectedTextColor = palette.textMuted
                )
            )
        }
    }
}

private fun tabIcon(tab: NexusTab, selected: Boolean) = when (tab) {
    NexusTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    NexusTab.CHAT -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
    NexusTab.TOOLS -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
    NexusTab.PREMIUM -> if (selected) Icons.Filled.Star else Icons.Outlined.StarOutline
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val palette = LocalNexusPalette.current
    val gradient = Brush.horizontalGradient(
        colors = listOf(palette.primaryGlow, palette.secondaryGlow)
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = palette.card
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) gradient else Brush.horizontalGradient(listOf(palette.card, palette.card)))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) Color.White else palette.textMuted
            )
        }
    }
}
