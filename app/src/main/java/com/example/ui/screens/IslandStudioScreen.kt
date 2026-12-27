package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.IDroidUiState
import com.example.data.IslandAccent
import com.example.data.IslandConfig
import com.example.data.IslandEventMode
import com.example.ui.components.GlassCard
import com.example.ui.components.MagicRingIsland
import com.example.ui.theme.IDroidTheme
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslandStudioScreen(
    uiState: IDroidUiState,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleExpanded: () -> Unit,
    onApplyPreset: (IslandConfig, String) -> Unit,
    onWidthChange: (Float) -> Unit,
    onHeightChange: (Float) -> Unit,
    onOffsetChange: (Float) -> Unit,
    onAccentChange: (IslandAccent) -> Unit,
    onSelectEventMode: (IslandEventMode) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val config = uiState.islandConfig
    val palette = IDroidTheme.palette
    val presetInfinixLabel = stringResource(R.string.island_preset_infinix)
    val presetCompactLabel = stringResource(R.string.island_preset_compact)
    val presetWideLabel = stringResource(R.string.island_preset_wide)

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
                    text = stringResource(R.string.island_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.island_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Interactive Top-Bezel Preview Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                strong = true,
                accentBorder = config.accent.color.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = config.accent.color.copy(alpha = 0.16f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sensors,
                                    contentDescription = null,
                                    tint = config.accent.color,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(R.string.island_preview_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = config.accent.color,
                                )
                            }
                        }
                        Text(
                            text = "${config.widthDp.roundToInt()}×${config.heightDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (palette.isDark) Color(0xFF0A1020) else Color(0xFFE0E9F8)),
                    ) {
                        MagicRingIsland(
                            config = config,
                            expanded = uiState.islandExpanded,
                            eventMode = uiState.islandEventMode,
                            battery = uiState.device.battery,
                            timerSeconds = uiState.timerSeconds,
                            onClick = onToggleExpanded,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.island_tap_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Enable switch & Preset Chips
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.island_enable),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = onToggleEnabled,
                            modifier = Modifier.testTag("island_enable_switch"),
                        )
                    }
                    Text(
                        text = stringResource(R.string.island_presets),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = config.presetKey == "infinix",
                            onClick = { onApplyPreset(IslandConfig.INFINIX_SMART_8_PRO, presetInfinixLabel) },
                            label = { Text(presetInfinixLabel) },
                            modifier = Modifier.testTag("preset_infinix"),
                        )
                        FilterChip(
                            selected = config.presetKey == "compact",
                            onClick = { onApplyPreset(IslandConfig.COMPACT, presetCompactLabel) },
                            label = { Text(presetCompactLabel) },
                            modifier = Modifier.testTag("preset_compact"),
                        )
                        FilterChip(
                            selected = config.presetKey == "wide",
                            onClick = { onApplyPreset(IslandConfig.WIDE, presetWideLabel) },
                            label = { Text(presetWideLabel) },
                            modifier = Modifier.testTag("preset_wide"),
                        )
                    }
                }
            }
        }

        // Calibration Sliders
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CalibrationSlider(
                        label = stringResource(R.string.island_width),
                        valueText = "${config.widthDp.roundToInt()} dp",
                        value = config.widthDp,
                        range = 88f..210f,
                        accent = config.accent.color,
                        tag = "slider_island_width",
                        onValueChange = onWidthChange,
                    )
                    CalibrationSlider(
                        label = stringResource(R.string.island_height),
                        valueText = "${config.heightDp.roundToInt()} dp",
                        value = config.heightDp,
                        range = 26f..48f,
                        accent = config.accent.color,
                        tag = "slider_island_height",
                        onValueChange = onHeightChange,
                    )
                    CalibrationSlider(
                        label = stringResource(R.string.island_offset),
                        valueText = "${config.topOffsetDp.roundToInt()} dp",
                        value = config.topOffsetDp,
                        range = 0f..32f,
                        accent = config.accent.color,
                        tag = "slider_island_offset",
                        onValueChange = onOffsetChange,
                    )
                    Text(
                        text = stringResource(R.string.island_accent),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IslandAccent.entries.forEach { accent ->
                            val selected = config.accent == accent
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onAccentChange(accent) }
                                        .semantics { contentDescription = accent.labelAr }
                                        .testTag("accent_${accent.key}"),
                                    shape = CircleShape,
                                    color = accent.color.copy(alpha = if (selected) 1f else 0.72f),
                                    border = if (selected) BorderStroke(3.dp, Color.White) else null,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF0A0F1A),
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = accent.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Event Preview Buttons
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.island_test_events),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IslandEventMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.islandEventMode == mode,
                                onClick = { onSelectEventMode(mode) },
                                label = { Text(stringResource(mode.labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = config.accent.color.copy(alpha = 0.25f),
                                ),
                                modifier = Modifier.testTag("event_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalibrationSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    tag: String,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = accent,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}
