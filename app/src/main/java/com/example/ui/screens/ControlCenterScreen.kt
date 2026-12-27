package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IDroidUiState
import com.example.data.NetworkTransport
import com.example.ui.components.GlassCard
import com.example.ui.theme.Amber400
import com.example.ui.theme.IDroidTheme
import com.example.ui.theme.Indigo400
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint400
import com.example.ui.theme.Sapphire500
import kotlin.math.roundToInt

@Composable
fun ControlCenterScreen(
    uiState: IDroidUiState,
    onToggleTorch: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleTimer: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenWireless: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenCamera: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val palette = IDroidTheme.palette
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = stringResource(R.string.control_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.control_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Top Row: Connectivity 2x2 + Dual Real Sliders (Brightness & Volume)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Connectivity Cluster
                GlassCard(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(196.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val isWifi = uiState.device.network == NetworkTransport.WIFI
                        val isMobile = uiState.device.network == NetworkTransport.CELLULAR
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ConnectivityDot(
                                icon = if (isWifi) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                label = stringResource(R.string.control_wifi),
                                active = isWifi,
                                activeColor = Sapphire500,
                                tag = "cc_wifi_btn",
                                onClick = onOpenWifi,
                            )
                            ConnectivityDot(
                                icon = Icons.Rounded.Bluetooth,
                                label = stringResource(R.string.control_bluetooth),
                                active = false,
                                activeColor = Sapphire500,
                                tag = "cc_bt_btn",
                                onClick = onOpenBluetooth,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ConnectivityDot(
                                icon = Icons.Rounded.CellTower,
                                label = stringResource(R.string.control_mobile),
                                active = isMobile,
                                activeColor = Mint400,
                                tag = "cc_mobile_btn",
                                onClick = onOpenWireless,
                            )
                            ConnectivityDot(
                                icon = Icons.Rounded.AirplanemodeActive,
                                label = stringResource(R.string.control_airplane),
                                active = false,
                                activeColor = Amber400,
                                tag = "cc_airplane_btn",
                                onClick = onOpenAirplane,
                            )
                        }
                    }
                }

                // Vertical Brightness & Volume Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(196.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VerticalGlassSlider(
                        value = uiState.windowBrightness,
                        onValueChange = onBrightnessChange,
                        icon = Icons.Rounded.BrightnessHigh,
                        iconDesc = stringResource(R.string.cd_brightness_icon),
                        percentLabel = "${(uiState.windowBrightness * 100f).roundToInt()}%",
                        fillColor = Color.White,
                        iconTint = Color(0xFF1F2937),
                        tag = "cc_brightness_slider",
                        modifier = Modifier.weight(1f),
                    )
                    VerticalGlassSlider(
                        value = uiState.mediaVolumeFraction,
                        onValueChange = onVolumeChange,
                        icon = if (uiState.mediaVolumePercent == 0) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        iconDesc = stringResource(R.string.cd_volume_icon),
                        percentLabel = "${uiState.mediaVolumePercent}%",
                        fillColor = Sapphire500,
                        iconTint = Color.White,
                        tag = "cc_volume_slider",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Network Status Summary Strip
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val (statusIcon, statusText, statusColor) = when (uiState.device.network) {
                            NetworkTransport.WIFI -> Triple(
                                Icons.Rounded.Wifi,
                                "${stringResource(R.string.control_wifi)} • ${stringResource(R.string.control_connected)}",
                                palette.success,
                            )
                            NetworkTransport.CELLULAR -> Triple(
                                Icons.Rounded.CellTower,
                                "${stringResource(R.string.control_mobile_data)} • ${stringResource(R.string.control_connected)}",
                                palette.info,
                            )
                            NetworkTransport.OTHER -> Triple(
                                Icons.Rounded.Wifi,
                                stringResource(R.string.control_connected),
                                palette.info,
                            )
                            NetworkTransport.OFFLINE -> Triple(
                                Icons.Rounded.WifiOff,
                                stringResource(R.string.control_offline),
                                palette.warning,
                            )
                        }
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "${uiState.device.display.refreshRateHz.roundToInt()}Hz",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                        color = palette.info,
                    )
                }
            }
        }

        // Focus & Torch Wide Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ControlActionCard(
                    icon = Icons.Rounded.DoNotDisturbOn,
                    title = stringResource(R.string.control_focus),
                    subtitle = stringResource(if (uiState.focusModeEnabled) R.string.label_active else R.string.label_inactive),
                    active = uiState.focusModeEnabled,
                    activeColor = Indigo400,
                    tag = "cc_focus_tile",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFocus()
                    },
                    modifier = Modifier.weight(1f),
                )
                ControlActionCard(
                    icon = if (uiState.torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    title = stringResource(R.string.control_flashlight),
                    subtitle = stringResource(if (uiState.torchEnabled) R.string.label_enabled else R.string.label_disabled),
                    active = uiState.torchEnabled,
                    activeColor = Amber400,
                    tag = "cc_torch_tile",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleTorch()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Tools Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.control_tools_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ControlToolTile(
                        icon = Icons.Rounded.Speed,
                        label = stringResource(R.string.control_display_hz),
                        accent = Sapphire500,
                        tag = "cc_display_tile",
                        onClick = onOpenDisplay,
                        modifier = Modifier.weight(1f),
                    )
                    ControlToolTile(
                        icon = Icons.Rounded.BatterySaver,
                        label = stringResource(R.string.control_battery_saver),
                        accent = Mint400,
                        tag = "cc_battery_tile",
                        onClick = onOpenBattery,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ControlToolTile(
                        icon = Icons.Rounded.Timer,
                        label = stringResource(R.string.home_timer_card),
                        accent = Amber400,
                        tag = "cc_timer_tile",
                        onClick = onToggleTimer,
                        modifier = Modifier.weight(1f),
                    )
                    ControlToolTile(
                        icon = Icons.Rounded.CameraAlt,
                        label = stringResource(R.string.app_camera),
                        accent = Indigo400,
                        tag = "cc_camera_tile",
                        onClick = onOpenCamera,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectivityDot(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit,
) {
    val palette = IDroidTheme.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(tag),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else palette.subtleTrack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: ImageVector,
    iconDesc: String,
    percentLabel: String,
    fillColor: Color,
    iconTint: Color,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val palette = IDroidTheme.palette
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    val clamped = value.coerceIn(0f, 1f)
    val latestValue = androidx.compose.runtime.rememberUpdatedState(clamped)
    val latestOnChange = androidx.compose.runtime.rememberUpdatedState(onValueChange)

    GlassCard(
        modifier = modifier
            .fillMaxHeight()
            .semantics { contentDescription = iconDesc }
            .testTag(tag),
        shape = RoundedCornerShape(26.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val next = (1f - (offset.y / trackHeightPx)).coerceIn(0f, 1f)
                        latestOnChange.value(next)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / trackHeightPx
                        latestOnChange.value((latestValue.value + delta).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            // Dynamic vertical fill bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(clamped.coerceAtLeast(0.04f))
                    .background(fillColor.copy(alpha = if (palette.isDark) 0.9f else 0.95f)),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0x66060B18),
                ) {
                    Text(
                        text = percentLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (clamped > 0.25f) Color.Transparent else palette.subtleTrack.copy(alpha = 0.85f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconDesc,
                        tint = if (clamped > 0.25f) iconTint else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier
            .heightIn(min = 82.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        accentBorder = if (active) activeColor else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (active) activeColor else IDroidTheme.palette.subtleTrack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (active) Color(0xFF0A0F1A) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ControlToolTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
