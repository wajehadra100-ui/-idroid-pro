package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.IDroidTab
import com.example.data.IDroidUiState
import com.example.ui.IDroidViewModel
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.MagicRingIsland
import com.example.ui.screens.ControlCenterScreen
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslandStudioScreen
import com.example.ui.theme.IDroidAppTheme
import com.example.ui.theme.IDroidTheme

class MainActivity : ComponentActivity() {

    private val viewModel: IDroidViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            // Apply live window brightness from the Control Center brightness slider
            LaunchedEffect(uiState.windowBrightness) {
                val attrs = window.attributes
                attrs.screenBrightness = uiState.windowBrightness.coerceIn(0.08f, 1f)
                window.attributes = attrs
            }

            // Show transient user feedback messages
            LaunchedEffect(Unit) {
                viewModel.messages.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            // Back gesture navigates back to Home tab when on secondary tabs
            BackHandler(enabled = uiState.selectedTab != IDroidTab.HOME) {
                viewModel.selectTab(IDroidTab.HOME)
            }

            IDroidAppTheme(themeMode = uiState.themeMode) {
                IDroidRootShell(
                    uiState = uiState,
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                )
            }
        }
    }
}

private fun tabIcon(tab: IDroidTab, selected: Boolean): ImageVector = when (tab) {
    IDroidTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    IDroidTab.CONTROL -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
    IDroidTab.ISLAND -> if (selected) Icons.Rounded.Sensors else Icons.Outlined.Sensors
    IDroidTab.DEVICE -> if (selected) Icons.Rounded.Smartphone else Icons.Outlined.Smartphone
}

@Composable
private fun IDroidRootShell(
    uiState: IDroidUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: IDroidViewModel,
) {
    val palette = IDroidTheme.palette
    val lifecycleOwner = LocalLifecycleOwner.current
    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDeviceSnapshot()
    }

    // Refresh device & launcher status whenever returning from system Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDeviceSnapshot()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestSetDefaultLauncher: () -> Unit = {
        val roleIntent = viewModel.systemManager.createHomeRoleIntent()
        if (roleIntent != null && !uiState.device.isDefaultLauncher) {
            try {
                homeRoleLauncher.launch(roleIntent)
            } catch (_: Exception) {
                viewModel.runSystemAction(viewModel.systemManager::openHomeSettings)
            }
        } else {
            viewModel.runSystemAction(viewModel.systemManager::openHomeSettings)
        }
    }

    AuroraBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = palette.navBarSurface,
                            tonalElevation = 8.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            IDroidTab.entries.forEach { tab ->
                                val selected = uiState.selectedTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(text = stringResource(tab.labelRes), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { scaffoldPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = palette.navBarSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .windowInsetsPadding(WindowInsets.navigationBars),
                        ) {
                            IDroidTab.entries.forEach { tab ->
                                val selected = uiState.selectedTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(text = stringResource(tab.labelRes), maxLines = 1) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Top Magic Ring / Dynamic Island overlay (hidden on Island Studio where live preview lives)
                        AnimatedVisibility(
                            visible = uiState.islandConfig.enabled && uiState.selectedTab != IDroidTab.ISLAND,
                            enter = fadeIn() + slideInVertically { -it },
                            exit = fadeOut() + slideOutVertically { -it },
                        ) {
                            MagicRingIsland(
                                config = uiState.islandConfig,
                                expanded = uiState.islandExpanded,
                                eventMode = uiState.islandEventMode,
                                battery = uiState.device.battery,
                                timerSeconds = uiState.timerSeconds,
                                onClick = viewModel::toggleIslandExpanded,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            val innerPadding = PaddingValues(
                                top = 0.dp,
                                bottom = scaffoldPadding.calculateBottomPadding(),
                            )

                            AnimatedContent(
                                targetState = uiState.selectedTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content",
                            ) { tab ->
                                when (tab) {
                                    IDroidTab.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onRefresh = viewModel::refreshDeviceSnapshot,
                                        onToggleTimer = viewModel::toggleTimer,
                                        onResetTimer = viewModel::resetTimer,
                                        onOpenCamera = { viewModel.runSystemAction(viewModel.systemManager::openCamera) },
                                        onOpenDialer = { viewModel.runSystemAction(viewModel.systemManager::openDialer) },
                                        onOpenMessages = { viewModel.runSystemAction(viewModel.systemManager::openMessages) },
                                        onOpenBrowser = { viewModel.runSystemAction(viewModel.systemManager::openBrowser) },
                                        onOpenClock = { viewModel.runSystemAction(viewModel.systemManager::openClock) },
                                        onOpenSettings = { viewModel.runSystemAction(viewModel.systemManager::openSystemSettings) },
                                        onOpenDisplay = { viewModel.runSystemAction(viewModel.systemManager::openDisplaySettings) },
                                        onOpenSound = { viewModel.runSystemAction(viewModel.systemManager::openSoundSettings) },
                                        contentPadding = innerPadding,
                                    )

                                    IDroidTab.CONTROL -> ControlCenterScreen(
                                        uiState = uiState,
                                        onToggleTorch = viewModel::toggleTorch,
                                        onToggleFocus = viewModel::toggleFocusMode,
                                        onToggleTimer = viewModel::toggleTimer,
                                        onBrightnessChange = viewModel::updateWindowBrightness,
                                        onVolumeChange = viewModel::updateMediaVolume,
                                        onOpenWifi = { viewModel.runSystemAction(viewModel.systemManager::openWifiSettings) },
                                        onOpenBluetooth = { viewModel.runSystemAction(viewModel.systemManager::openBluetoothSettings) },
                                        onOpenWireless = { viewModel.runSystemAction(viewModel.systemManager::openWirelessSettings) },
                                        onOpenAirplane = { viewModel.runSystemAction(viewModel.systemManager::openAirplaneSettings) },
                                        onOpenDisplay = { viewModel.runSystemAction(viewModel.systemManager::openDisplaySettings) },
                                        onOpenBattery = { viewModel.runSystemAction(viewModel.systemManager::openBatterySettings) },
                                        onOpenCamera = { viewModel.runSystemAction(viewModel.systemManager::openCamera) },
                                        contentPadding = innerPadding,
                                    )

                                    IDroidTab.ISLAND -> IslandStudioScreen(
                                        uiState = uiState,
                                        onToggleEnabled = viewModel::setIslandEnabled,
                                        onToggleExpanded = viewModel::toggleIslandExpanded,
                                        onApplyPreset = viewModel::applyIslandPreset,
                                        onWidthChange = { viewModel.updateIslandDimensions(widthDp = it) },
                                        onHeightChange = { viewModel.updateIslandDimensions(heightDp = it) },
                                        onOffsetChange = { viewModel.updateIslandDimensions(topOffsetDp = it) },
                                        onAccentChange = { viewModel.updateIslandDimensions(accent = it) },
                                        onSelectEventMode = viewModel::setIslandEventMode,
                                        contentPadding = innerPadding,
                                    )

                                    IDroidTab.DEVICE -> DeviceScreen(
                                        uiState = uiState,
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onOpenDisplaySettings = { viewModel.runSystemAction(viewModel.systemManager::openDisplaySettings) },
                                        onOpenBatterySettings = { viewModel.runSystemAction(viewModel.systemManager::openBatterySettings) },
                                        onOpenHomeSettings = { viewModel.runSystemAction(viewModel.systemManager::openHomeSettings) },
                                        onRequestSetDefaultLauncher = requestSetDefaultLauncher,
                                        onOpenIslandTab = { viewModel.selectTab(IDroidTab.ISLAND) },
                                        contentPadding = innerPadding,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
