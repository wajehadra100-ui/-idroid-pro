package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatteryTelemetry
import com.example.data.IslandConfig
import com.example.data.IslandEventMode
import com.example.ui.theme.Amber400
import com.example.ui.theme.IDroidTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint400

@Composable
fun MagicRingIsland(
    config: IslandConfig,
    expanded: Boolean,
    eventMode: IslandEventMode,
    battery: BatteryTelemetry,
    timerSeconds: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = IDroidTheme.palette
    val haptic = LocalHapticFeedback.current
    val ringDesc = stringResource(R.string.cd_magic_ring)

    val targetWidth by animateDpAsState(
        targetValue = if (expanded) 316.dp else config.widthDp.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "island_width",
    )
    val targetHeight by animateDpAsState(
        targetValue = if (expanded) 78.dp else config.heightDp.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "island_height",
    )
    val targetCorner by animateDpAsState(
        targetValue = if (expanded) 28.dp else 99.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "island_corner",
    )

    val glowColor by animateColorAsState(
        targetValue = when (eventMode) {
            IslandEventMode.CHARGING -> Mint400
            IslandEventMode.CALL -> Mint400
            IslandEventMode.TIMER -> Amber400
            IslandEventMode.NOTICE -> config.accent.color
            IslandEventMode.IDLE -> if (expanded) config.accent.color else config.accent.color.copy(alpha = 0.55f)
        },
        label = "island_glow",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = config.topOffsetDp.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 96.dp, max = 336.dp)
                .width(targetWidth)
                .height(targetHeight.coerceAtLeast(30.dp))
                .clip(RoundedCornerShape(targetCorner))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = glowColor),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    },
                )
                .semantics { contentDescription = ringDesc }
                .testTag("magic_ring_pill"),
            shape = RoundedCornerShape(targetCorner),
            color = palette.islandSurface,
            border = BorderStroke(
                width = if (expanded || eventMode != IslandEventMode.IDLE) 1.5.dp else 1.dp,
                color = glowColor,
            ),
            shadowElevation = if (expanded) 12.dp else 4.dp,
        ) {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "island_content",
            ) { isExpanded ->
                if (!isExpanded) {
                    CompactIslandContent(
                        eventMode = eventMode,
                        battery = battery,
                        timerSeconds = timerSeconds,
                        accent = glowColor,
                        contentColor = palette.islandContent,
                    )
                } else {
                    ExpandedIslandContent(
                        eventMode = eventMode,
                        battery = battery,
                        timerSeconds = timerSeconds,
                        accent = glowColor,
                        contentColor = palette.islandContent,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactIslandContent(
    eventMode: IslandEventMode,
    battery: BatteryTelemetry,
    timerSeconds: Int,
    accent: Color,
    contentColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        when (eventMode) {
            IslandEventMode.CHARGING -> Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            IslandEventMode.TIMER -> Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            IslandEventMode.CALL -> Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            IslandEventMode.NOTICE -> Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp),
            )
            IslandEventMode.IDLE -> Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }

        // Subtle punch-hole lens dot matching Infinix Smart 8 Pro center camera
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A2233)),
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B4170))
                    .align(Alignment.Center),
            )
        }

        Text(
            text = when (eventMode) {
                IslandEventMode.TIMER -> formatTimer(timerSeconds)
                else -> "${battery.percent}%"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = if (eventMode == IslandEventMode.IDLE) contentColor.copy(alpha = 0.85f) else accent,
            maxLines = 1,
        )
    }
}

@Composable
private fun ExpandedIslandContent(
    eventMode: IslandEventMode,
    battery: BatteryTelemetry,
    timerSeconds: Int,
    accent: Color,
    contentColor: Color,
) {
    val (icon, title, subtitle, badge) = when (eventMode) {
        IslandEventMode.CHARGING -> Quad(
            Icons.Rounded.BatteryChargingFull,
            stringResource(R.string.home_charging),
            if (battery.chargeSourceLabel.isNotEmpty()) battery.chargeSourceLabel else "Infinix Smart 8 Pro",
            "${battery.percent}%",
        )
        IslandEventMode.TIMER -> Quad(
            Icons.Rounded.Timer,
            stringResource(R.string.home_timer_card),
            stringResource(R.string.home_timer_running),
            formatTimer(timerSeconds),
        )
        IslandEventMode.CALL -> Quad(
            Icons.Rounded.Call,
            stringResource(R.string.island_event_call_sample),
            "Magic Ring — iDroid",
            "00:12",
        )
        IslandEventMode.NOTICE -> Quad(
            Icons.Rounded.NotificationsActive,
            stringResource(R.string.island_event_notice_sample),
            "iDroid Pro",
            "90Hz",
        )
        IslandEventMode.IDLE -> Quad(
            if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
            if (battery.isCharging) stringResource(R.string.home_charging) else stringResource(R.string.label_infinix_profile),
            stringResource(R.string.island_tap_hint),
            "${battery.percent}%",
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accent.copy(alpha = 0.18f),
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                maxLines = 1,
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
