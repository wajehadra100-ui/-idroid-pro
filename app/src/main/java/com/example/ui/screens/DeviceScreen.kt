package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.IDroidUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.Amber400
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.IDroidTheme
import com.example.ui.theme.Indigo400
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.Mint400
import com.example.ui.theme.Sapphire400
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceScreen(
    uiState: IDroidUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRequestSetDefaultLauncher: () -> Unit,
    onOpenIslandTab: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val device = uiState.device
    val palette = IDroidTheme.palette
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_device_hero)
    } else {
        null
    }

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
                    text = stringResource(R.string.device_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.device_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF091124),
                shadowElevation = 6.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_device_hero,
                        contentDescription = stringResource(R.string.cd_device_banner),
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
                                    colors = listOf(Color(0x33060B18), Color(0xCC060B18)),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(20.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Mint400.copy(alpha = 0.22f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (device.isInfinixSmart8Pro) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Mint400,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = stringResource(
                                        if (device.isInfinixSmart8Pro) {
                                            R.string.device_profile_match
                                        } else {
                                            R.string.device_profile_compatible
                                        },
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Mint400,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${device.brand} ${device.model}".trim().ifBlank { "Android Device" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = "Android ${device.androidVersion} • API ${device.sdkInt}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = Color(0xCCFFFFFF),
                        )
                    }
                }
            }
        }

        // Default Home Launcher & Install Guide Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                strong = true,
                accentBorder = if (device.isDefaultLauncher) Mint400 else Sapphire400.copy(alpha = 0.65f),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (device.isDefaultLauncher) {
                                        Mint400.copy(alpha = 0.2f)
                                    } else {
                                        Sapphire400.copy(alpha = 0.2f)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (device.isDefaultLauncher) Icons.Rounded.Verified else Icons.Rounded.Home,
                                contentDescription = null,
                                tint = if (device.isDefaultLauncher) Mint400 else Sapphire400,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.launcher_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(
                                    if (device.isDefaultLauncher) {
                                        R.string.launcher_status_active
                                    } else {
                                        R.string.launcher_status_inactive
                                    },
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (device.isDefaultLauncher) palette.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.launcher_install_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.launcher_safe_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onRequestSetDefaultLauncher,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("set_default_launcher_btn"),
                        ) {
                            Text(
                                text = stringResource(
                                    if (device.isDefaultLauncher) {
                                        R.string.launcher_manage_btn
                                    } else {
                                        R.string.launcher_set_default_btn
                                    },
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Theme Mode Switcher
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.theme_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = uiState.themeMode == AppThemeMode.DARK,
                            onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                            label = { Text(stringResource(R.string.theme_dark)) },
                            modifier = Modifier.testTag("theme_dark_chip"),
                        )
                        FilterChip(
                            selected = uiState.themeMode == AppThemeMode.LIGHT,
                            onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                            label = { Text(stringResource(R.string.theme_light)) },
                            modifier = Modifier.testTag("theme_light_chip"),
                        )
                        FilterChip(
                            selected = uiState.themeMode == AppThemeMode.SYSTEM,
                            onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                            label = { Text(stringResource(R.string.theme_system)) },
                            modifier = Modifier.testTag("theme_system_chip"),
                        )
                    }
                }
            }
        }

        // Real Hardware Specs Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.device_specs_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    SpecRow(stringResource(R.string.device_spec_manufacturer), device.manufacturer.ifBlank { "—" })
                    SpecRow(stringResource(R.string.device_spec_model), device.model.ifBlank { "—" })
                    SpecRow(stringResource(R.string.device_spec_android), "Android ${device.androidVersion} (API ${device.sdkInt})")
                    SpecRow(stringResource(R.string.device_spec_hardware), "${device.hardware.ifBlank { "—" }} • ${device.primaryAbi}")
                    SpecRow(
                        stringResource(R.string.device_spec_display),
                        "${device.display.widthPx} × ${device.display.heightPx} (${device.display.densityDpi} dpi)",
                    )
                    SpecRow(
                        stringResource(R.string.device_spec_refresh),
                        "${device.display.refreshRateHz.roundToInt()} Hz (أقصى: ${device.display.maxSupportedHz.roundToInt()} Hz)",
                    )
                    SpecRow(
                        stringResource(R.string.device_spec_temp),
                        String.format(Locale.US, "%.1f °C", device.battery.temperatureCelsius),
                    )
                    SpecRow(
                        stringResource(R.string.device_spec_voltage),
                        "${device.battery.voltageMv} mV",
                    )
                    SpecRow(
                        stringResource(R.string.device_spec_health),
                        stringResource(if (device.battery.isHealthGood) R.string.device_health_good else R.string.device_health_other),
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    ResourceBar(
                        icon = Icons.Rounded.Memory,
                        label = stringResource(R.string.home_memory),
                        detail = String.format(Locale.US, "%.1f / %.1f GB", device.memory.usedGb, device.memory.totalGb),
                        progress = device.memory.usedFraction,
                        color = Amber400,
                    )
                    ResourceBar(
                        icon = Icons.Rounded.Storage,
                        label = stringResource(R.string.home_storage),
                        detail = String.format(Locale.US, "%.1f / %.1f GB", device.storage.usedGb, device.storage.totalGb),
                        progress = device.storage.usedFraction,
                        color = Indigo400,
                    )
                }
            }
        }

        // Optimization Guide for Infinix Smart 8 Pro
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.device_tips_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                TipCard(
                    icon = Icons.Rounded.Speed,
                    accent = Sapphire400,
                    title = stringResource(R.string.tip_90hz_title),
                    desc = stringResource(R.string.tip_90hz_desc),
                    buttonLabel = stringResource(R.string.label_open_settings),
                    tag = "tip_90hz_btn",
                    onClick = onOpenDisplaySettings,
                )
                TipCard(
                    icon = Icons.Rounded.Sensors,
                    accent = Mint400,
                    title = stringResource(R.string.tip_magic_ring_title),
                    desc = stringResource(R.string.tip_magic_ring_desc),
                    buttonLabel = stringResource(R.string.nav_island),
                    tag = "tip_island_btn",
                    onClick = onOpenIslandTab,
                )
                TipCard(
                    icon = Icons.Rounded.BatterySaver,
                    accent = Amber400,
                    title = stringResource(R.string.tip_battery_title),
                    desc = stringResource(R.string.tip_battery_desc),
                    buttonLabel = stringResource(R.string.label_open_settings),
                    tag = "tip_battery_btn",
                    onClick = onOpenBatterySettings,
                )
                TipCard(
                    icon = Icons.Rounded.Home,
                    accent = Indigo400,
                    title = stringResource(R.string.tip_launcher_title),
                    desc = stringResource(R.string.tip_launcher_desc),
                    buttonLabel = stringResource(R.string.label_open_settings),
                    tag = "tip_home_btn",
                    onClick = onOpenHomeSettings,
                )
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ResourceBar(
    icon: ImageVector,
    label: String,
    detail: String,
    progress: Float,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = IDroidTheme.palette.subtleTrack,
        )
    }
}

@Composable
private fun TipCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    desc: String,
    buttonLabel: String,
    tag: String,
    onClick: () -> Unit,
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.testTag(tag),
            ) {
                Text(text = buttonLabel)
            }
        }
    }
}
