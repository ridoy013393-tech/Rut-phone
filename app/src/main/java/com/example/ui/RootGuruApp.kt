package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.MainTab
import com.example.data.RootGuideRepository
import com.example.ui.screens.BrandsScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.RootGuruTheme
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(
        tab = MainTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    NavDestination(
        tab = MainTab.GUIDE,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
    ),
    NavDestination(
        tab = MainTab.BRANDS,
        labelRes = R.string.nav_brands,
        selectedIcon = Icons.Rounded.Devices,
        unselectedIcon = Icons.Outlined.Devices,
    ),
    NavDestination(
        tab = MainTab.TOOLS,
        labelRes = R.string.nav_tools,
        selectedIcon = Icons.Rounded.Terminal,
        unselectedIcon = Icons.Outlined.Terminal,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RootGuruApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val guideSteps = remember(state.report) {
        RootGuideRepository.buildGuideSteps(state.report)
    }
    val completedCount = guideSteps.count { it.id in state.completedStepIds }

    val copiedMsg = stringResource(R.string.copied_snackbar)
    val settingsErrorMsg = stringResource(R.string.settings_open_error)

    val showToast: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("RootGuru", text))
        showToast(copiedMsg)
    }

    val shareText: (String) -> Unit = { text ->
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "RootGuru ডিভাইস রিপোর্ট")
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, "রিপোর্ট শেয়ার করুন"))
        }.onFailure {
            showToast(settingsErrorMsg)
        }
    }

    val openSettingsAction: (String) -> Unit = { primaryAction ->
        val opened = runCatching {
            context.startActivity(Intent(primaryAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
        if (!opened) {
            val fallbackOpened = runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.isSuccess
            if (!fallbackOpened) {
                showToast(settingsErrorMsg)
            }
        }
    }

    if (state.selectedTab != MainTab.HOME) {
        BackHandler {
            viewModel.selectTab(MainTab.HOME)
        }
    }

    RootGuruTheme(darkTheme = state.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = stringResource(R.string.app_logo_desc),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.app_name),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = viewModel::toggleTheme,
                                modifier = Modifier.testTag("theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = stringResource(R.string.theme_toggle_desc),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = state.selectedTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${dest.tab.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            navDestinations.forEach { dest ->
                                val selected = state.selectedTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                        )
                                    },
                                    modifier = Modifier.testTag("rail_${dest.tab.route}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Crossfade(
                        targetState = state.selectedTab,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                report = state.report,
                                isScanning = state.isScanning,
                                completedCount = completedCount,
                                totalSteps = guideSteps.size,
                                onRescan = { viewModel.runDeviceScan(initial = false) },
                                onOpenGuide = { viewModel.selectTab(MainTab.GUIDE) },
                                onOpenBrands = { viewModel.selectTab(MainTab.BRANDS) },
                                onCopyReport = copyToClipboard,
                                onShareReport = shareText,
                                onOpenDeveloperOptions = {
                                    openSettingsAction(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                },
                            )

                            MainTab.GUIDE -> GuideScreen(
                                steps = guideSteps,
                                completedIds = state.completedStepIds,
                                expandedStepId = state.expandedStepId,
                                onToggleComplete = viewModel::toggleStepCompleted,
                                onToggleExpand = viewModel::toggleStepExpanded,
                                onResetProgress = viewModel::resetProgress,
                                onCopyCommand = copyToClipboard,
                                onOpenDeveloperOptions = {
                                    openSettingsAction(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                },
                                onOpenAboutPhone = {
                                    openSettingsAction(Settings.ACTION_DEVICE_INFO_SETTINGS)
                                },
                            )

                            MainTab.BRANDS -> BrandsScreen(
                                brands = RootGuideRepository.brandGuides,
                                matchedBrandKey = state.report?.matchedBrandKey.orEmpty(),
                                searchQuery = state.brandQuery,
                                expandedBrandId = state.expandedBrandId,
                                onSearchChange = viewModel::updateBrandQuery,
                                onToggleExpand = viewModel::toggleBrandExpanded,
                                onCopyCommand = copyToClipboard,
                            )

                            MainTab.TOOLS -> ToolsScreen(
                                commands = RootGuideRepository.commands,
                                selectedCategory = state.selectedCommandCategory,
                                onSelectCategory = viewModel::selectCommandCategory,
                                onCopyCommand = copyToClipboard,
                                onOpenDeveloperOptions = {
                                    openSettingsAction(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                                },
                                onOpenAboutPhone = {
                                    openSettingsAction(Settings.ACTION_DEVICE_INFO_SETTINGS)
                                },
                                onCopyReport = {
                                    state.report?.let { copyToClipboard(it.toPlainTextReport()) }
                                },
                                onShareReport = {
                                    state.report?.let { shareText(it.toPlainTextReport()) }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
