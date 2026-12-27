package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.IDroidUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricRing
import com.example.ui.components.formatTimer
import com.example.ui.theme.Amber400
import com.example.ui.theme.Coral400
import com.example.ui.theme.IDroidTheme
import com.example.ui.theme.Indigo400
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint400
import com.example.ui.theme.Sapphire400
import com.example.ui.theme.Sapphire500
import kotlin.math.roundToInt

private data class QuickShortcut(
    val icon: ImageVector,
    val labelRes: Int,
    val tint: Color,
    val tag: String,
    val onClick: () -> Unit,
)

@Composable
fun HomeScreen(
    uiState: IDroidUiState,
    onRefresh: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenDialer: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenSound: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val palette = IDroidTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_idroid_aurora)
    } else {
        null
    }

    val shortcuts = listOf(
        QuickShortcut(Icons.Rounded.CameraAlt, R.string.app_camera, Sapphire400, "shortcut_camera", onOpenCamera),
        QuickShortcut(Icons.Rounded.Call, R.string.app_phone, Mint400, "shortcut_phone", onOpenDialer),
        QuickShortcut(Icons.Rounded.Message, R.string.app_messages, Indigo400, "shortcut_messages", onOpenMessages),
        QuickShortcut(Icons.Rounded.Language, R.string.app_browser, Amber400, "shortcut_browser", onOpenBrowser),
        QuickShortcut(Icons.Rounded.Alarm, R.string.app_clock, Coral400, "shortcut_clock", onOpenClock),
        QuickShortcut(Icons.Rounded.DisplaySettings, R.string.app_display, Sapphire500, "shortcut_display", onOpenDisplay),
        QuickShortcut(Icons.Rounded.VolumeUp, R.string.app_sound, Mint400, "shortcut_sound", onOpenSound),
        QuickShortcut(Icons.Rounded.Settings, R.string.app_settings, Indigo400, "shortcut_settings", onOpenSettings),
    )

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
        // Hero Glass Clock Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF0A142B),
                shadowElevation = 6.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_idroid_aurora,
                        contentDescription = stringResource(R.string.cd_aurora_wallpaper),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x55060B18), Color(0xB8060B18)),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x40FFFFFF),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Smartphone,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (uiState.device.isInfinixSmart8Pro) {
                                            "Infinix Smart 8 Pro"
                                        } else {
                                            uiState.device.model.ifBlank { "Android" }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x45060B18),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.device.battery.isCharging) {
                                            Icons.Rounded.BatteryChargingFull
                                        } else {
                                            Icons.Rounded.BatteryStd
                                        },
                                        contentDescription = null,
                                        tint = if (uiState.device.battery.isCharging) Mint400 else Color.White,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "${uiState.device.battery.percent}%",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = stringResource(uiState.greetingRes),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFD5E3FF),
                            )
                            Text(
                                text = uiState.clockTime,
                                style = MaterialTheme.typography.displayLarge,
                                color = Color.White,
                                maxLines = 1,
                            )
                            Text(
                                text = uiState.clockDate,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xCCFFFFFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Live Telemetry Rings Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.home_status_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FilledTonalIconButton(
                            onClick = onRefresh,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier.testTag("home_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.label_refresh_now),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        val battery = uiState.device.battery
                        val storage = uiState.device.storage
                        val memory = uiState.device.memory

                        MetricRing(
                            progress = battery.percent / 100f,
                            valueText = "${battery.percent}%",
                            label = stringResource(R.string.home_battery),
                            color = when {
                                battery.isCharging -> Mint400
                                battery.percent <= 20 -> Coral400
                                else -> Sapphire400
                            },
                        )
                        MetricRing(
                            progress = storage.usedFraction,
                            valueText = "${(storage.usedFraction * 100f).roundToInt()}%",
                            label = stringResource(R.string.home_storage),
                            color = Indigo400,
                        )
                        MetricRing(
                            progress = memory.usedFraction,
                            valueText = "${(memory.usedFraction * 100f).roundToInt()}%",
                            label = stringResource(R.string.home_memory),
                            color = Amber400,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${uiState.device.display.refreshRateHz.roundToInt()}Hz • ${uiState.device.display.widthPx}×${uiState.device.display.heightPx}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (uiState.device.battery.isCharging) {
                                stringResource(R.string.home_charging)
                            } else {
                                stringResource(R.string.home_discharging)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.device.battery.isCharging) palette.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Quick Apps Squircle Grid
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.home_quick_apps),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                    shortcuts.chunked(4).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            rowItems.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable(onClick = item.onClick)
                                        .padding(vertical = 8.dp)
                                        .testTag(item.tag),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(item.tint.copy(alpha = if (palette.isDark) 0.22f else 0.14f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = stringResource(item.labelRes),
                                            tint = item.tint,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (rowIndex == 0) Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // Quick Timer Pill Deck
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Amber400.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = Amber400,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatTimer(uiState.timerSeconds),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                if (uiState.timerRunning) R.string.home_timer_running else R.string.home_timer_idle,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (uiState.timerSeconds > 0) {
                        FilledTonalIconButton(
                            onClick = onResetTimer,
                            modifier = Modifier.testTag("home_timer_reset"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.home_reset),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    FilledTonalIconButton(
                        onClick = onToggleTimer,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (uiState.timerRunning) Amber400 else MaterialTheme.colorScheme.primary,
                            contentColor = if (uiState.timerRunning) Color(0xFF1F1600) else Color.White,
                        ),
                        modifier = Modifier.testTag("home_timer_toggle"),
                    ) {
                        Icon(
                            imageVector = if (uiState.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (uiState.timerRunning) R.string.home_pause else R.string.home_start,
                            ),
                        )
                    }
                }
            }
        }
    }
}
