package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.QuickExplanation
import com.example.ui.SystemIntents
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AppSandwichDrawerSheet
import com.example.ui.screens.FirstLaunchThemeDialog
import com.example.ui.screens.LanguagePickerDialog
import com.example.ui.screens.ResponsibilitiesScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.ThemeSettingsSheet
import com.example.ui.screens.UpdatesCenterDialog
import com.example.ui.theme.AmanShieldTheme
import com.example.ui.theme.ThemePreferences
import com.example.update.AppUpdateInfo
import com.example.update.GithubReleaseChecker
import com.example.update.UpdateCheckResult

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val themePrefs by viewModel.themePreferences.collectAsStateWithLifecycle(ThemePreferences())
            val layoutDir = if (themePrefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val appStrings = stringsFor(themePrefs.language)

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDir,
                LocalAppStrings provides appStrings
            ) {
                AmanShieldTheme(
                    palette = themePrefs.palette,
                    themeMode = themePrefs.mode
                ) {
                    AmanShieldApp(viewModel = viewModel, themePrefs = themePrefs)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmanShieldApp(
    viewModel: MainViewModel,
    themePrefs: ThemePreferences
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val filterCounts by viewModel.filterCounts.collectAsStateWithLifecycle()
    val showGrantedOnlyInApps by viewModel.showGrantedOnlyInApps.collectAsStateWithLifecycle()
    val selectedPermissionFilter by viewModel.selectedPermissionFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val expandedPackages by viewModel.expandedPackages.collectAsStateWithLifecycle()
    val expandedPermissions by viewModel.expandedPermissions.collectAsStateWithLifecycle()

    val responsibilityGroups by viewModel.responsibilityGroups.collectAsStateWithLifecycle()
    val showGrantedOnlyInResponsibilities by viewModel.showGrantedOnlyInResponsibilities.collectAsStateWithLifecycle()
    val respSearchQuery by viewModel.respSearchQuery.collectAsStateWithLifecycle()
    val expandedResponsibilities by viewModel.expandedResponsibilities.collectAsStateWithLifecycle()

    val activeExplanation by viewModel.activeExplanation.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val updateCheckResult by viewModel.updateCheckResult.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showThemeSheet by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showManualTour by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showUpdatesCenterDialog by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var wasPaused = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> wasPaused = true
                Lifecycle.Event.ON_RESUME -> {
                    if (wasPaused) {
                        wasPaused = false
                        viewModel.startScan()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val availableUpdate = (updateCheckResult as? UpdateCheckResult.UpdateAvailable)?.info

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppSandwichDrawerSheet(
                currentPalette = themePrefs.palette,
                currentLanguage = themePrefs.language,
                updateCheckResult = updateCheckResult,
                isScanning = scannerState.isScanning,
                onOpenUpdates = {
                    scope.launch { drawerState.close() }
                    showUpdatesCenterDialog = true
                },
                onOpenThemeSettings = {
                    scope.launch { drawerState.close() }
                    showThemeSheet = true
                },
                onOpenLanguagePicker = {
                    scope.launch { drawerState.close() }
                    showLanguageDialog = true
                },
                onOpenGuide = {
                    scope.launch { drawerState.close() }
                    showManualTour = true
                },
                onRescan = {
                    scope.launch { drawerState.close() }
                    viewModel.startScan()
                },
                onOpenSupport = {
                    scope.launch { drawerState.close() }
                    showSupportDialog = true
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    AmanShieldTopHeader(
                        isScanning = scannerState.isScanning,
                        hasAvailableUpdate = availableUpdate != null,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onOpenUpdates = { showUpdatesCenterDialog = true },
                        onRefresh = { viewModel.startScan() }
                    )

                    SupportPrayerTopStrip(
                        onClick = { showSupportDialog = true }
                    )

                PrimaryTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == MainTab.APPS,
                        onClick = { viewModel.selectTab(MainTab.APPS) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Apps,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(strings.tabByApps)
                            }
                        },
                        modifier = Modifier.testTag("tab_apps")
                    )
                    Tab(
                        selected = selectedTab == MainTab.RESPONSIBILITIES,
                        onClick = { viewModel.selectTab(MainTab.RESPONSIBILITIES) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(strings.tabByResponsibilities)
                            }
                        },
                        modifier = Modifier.testTag("tab_responsibilities")
                    )
                }

                if (scannerState.isScanning) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val availableBannerUpdate = (updateCheckResult as? UpdateCheckResult.UpdateAvailable)?.info
                if (availableBannerUpdate != null) {
                    UpdateAvailableBanner(
                        info = availableBannerUpdate,
                        onOpenUpdate = { viewModel.openUpdateDialogIfAvailable() }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            MainTab.APPS -> {
                ScannerScreen(
                    scannerState = scannerState,
                    filteredApps = filteredApps,
                    filterCounts = filterCounts,
                    showGrantedOnly = showGrantedOnlyInApps,
                    selectedPermissionFilter = selectedPermissionFilter,
                    searchQuery = searchQuery,
                    expandedPackages = expandedPackages,
                    expandedPermissions = expandedPermissions,
                    onToggleGrantedOnly = viewModel::toggleGrantedOnlyInApps,
                    onPermissionFilterSelected = viewModel::selectPermissionFilter,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onToggleExpandApp = viewModel::toggleAppExpanded,
                    onToggleExpandPermission = viewModel::togglePermissionExpanded,
                    onToggleTrustApp = viewModel::toggleTrustApp,
                    onShowExplanation = viewModel::showExplanation,
                    onScanNow = viewModel::startScan,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            MainTab.RESPONSIBILITIES -> {
                ResponsibilitiesScreen(
                    groups = responsibilityGroups,
                    showGrantedOnly = showGrantedOnlyInResponsibilities,
                    searchQuery = respSearchQuery,
                    expandedCategories = expandedResponsibilities,
                    onToggleGrantedOnly = viewModel::toggleGrantedOnlyInResponsibilities,
                    onSearchQueryChange = viewModel::updateRespSearchQuery,
                    onToggleExpandCategory = viewModel::toggleExpandResponsibility,
                    onShowExplanation = viewModel::showExplanation,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
    }

    val currentExplanation = activeExplanation
    if (currentExplanation != null) {
        QuickExplanationDialog(
            explanation = currentExplanation,
            onDismiss = viewModel::dismissExplanation
        )
    }

    if (themePrefs.isLoaded && !themePrefs.hasSelectedInitialTheme) {
        FirstLaunchThemeDialog(
            currentPalette = themePrefs.palette,
            currentMode = themePrefs.mode,
            currentLanguage = themePrefs.language,
            onSelectPalette = viewModel::setColorPalette,
            onSelectMode = viewModel::setThemeMode,
            onSelectLanguage = viewModel::setLanguage,
            onConfirm = viewModel::completeInitialThemeSelection
        )
    } else if (themePrefs.isLoaded && themePrefs.hasSelectedInitialTheme && (!themePrefs.hasSeenQuickTour || showManualTour)) {
        QuickTourDialog(
            onFinish = {
                showManualTour = false
                if (!themePrefs.hasSeenQuickTour) {
                    viewModel.completeQuickTour()
                }
            }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = themePrefs.language,
            onSelectLanguage = viewModel::setLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeSheet) {
        ThemeSettingsSheet(
            currentPalette = themePrefs.palette,
            currentMode = themePrefs.mode,
            currentLanguage = themePrefs.language,
            updateCheckResult = updateCheckResult,
            onSelectPalette = viewModel::setColorPalette,
            onSelectMode = viewModel::setThemeMode,
            onSelectLanguage = viewModel::setLanguage,
            onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
            onOpenReleasesPage = {
                SystemIntents.openUrlInBrowser(context, GithubReleaseChecker.RELEASES_PAGE_URL)
            },
            onDismiss = { showThemeSheet = false }
        )
    }

    val pendingUpdate = (updateCheckResult as? UpdateCheckResult.UpdateAvailable)?.info
    if (showUpdateDialog && pendingUpdate != null) {
        AppUpdateDialog(
            info = pendingUpdate,
            onUpdateNow = {
                SystemIntents.openUrlInBrowser(context, pendingUpdate.releaseUrl)
            },
            onDismiss = viewModel::dismissUpdateDialog
        )
    }

    if (showUpdatesCenterDialog) {
        UpdatesCenterDialog(
            updateCheckResult = updateCheckResult,
            onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
            onDownloadUpdate = { url ->
                SystemIntents.openUrlInBrowser(context, url)
            },
            onOpenReleasesPage = {
                SystemIntents.openUrlInBrowser(context, GithubReleaseChecker.RELEASES_PAGE_URL)
            },
            onDismiss = { showUpdatesCenterDialog = false }
        )
    }

    if (showSupportDialog) {
        SupportAndPrayerDialog(
            onOpenFacebook = {
                SystemIntents.openUrlInBrowser(context, SUPPORT_FACEBOOK_URL)
            },
            onOpenEmail = {
                val opened = SystemIntents.openEmailComposer(
                    context = context,
                    email = SUPPORT_EMAIL,
                    subject = strings.emailSubject
                )
                if (!opened) {
                    SystemIntents.copyTextToClipboard(context, "Support Email", SUPPORT_EMAIL)
                    scope.launch {
                        snackbarHostState.showSnackbar(strings.emailCopiedFeedback)
                    }
                }
            },
            onDismiss = { showSupportDialog = false }
        )
    }
}

private const val SUPPORT_FACEBOOK_URL = "https://www.facebook.com/thelost.rin"
private const val SUPPORT_EMAIL = "bnkrnhssm@gmail.com"

@Composable
private fun SupportPrayerTopStrip(
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .testTag("support_prayer_top_pill")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.supportTopChipText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.MailOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SupportAndPrayerDialog(
    onOpenFacebook: () -> Unit,
    onOpenEmail: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = strings.supportDialogTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.supportDialogBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenFacebook,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("contact_facebook_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.contactFacebookButton)
                }

                OutlinedButton(
                    onClick = onOpenEmail,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("contact_email_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.contactEmailButton,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("close_support_dialog_button")
                ) {
                    Text(strings.closeButton)
                }
            }
        }
    )
}

@Composable
private fun UpdateAvailableBanner(
    info: AppUpdateInfo,
    onOpenUpdate: () -> Unit
) {
    val strings = LocalAppStrings.current
    val containerColor = if (info.isMandatory) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (info.isMandatory) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_available_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (info.isMandatory) {
                    String.format(strings.mandatoryUpdateTitle, info.latestVersion)
                } else {
                    String.format(strings.updateAvailableTitle, info.latestVersion)
                },
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onOpenUpdate,
                colors = if (info.isMandatory) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("update_banner_button")
            ) {
                Text(strings.updateBannerAction)
            }
        }
    }
}

@Composable
private fun AppUpdateDialog(
    info: AppUpdateInfo,
    onUpdateNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = if (info.isMandatory) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = if (info.isMandatory) {
                    String.format(strings.mandatoryUpdateTitle, info.latestVersion)
                } else {
                    String.format(strings.updateAvailableTitle, info.latestVersion)
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (info.isMandatory) {
                        strings.mandatoryUpdateSubtitle
                    } else {
                        strings.updateAvailableSubtitle
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (info.releaseNotes.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.updateNotesHeader,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = info.releaseNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onUpdateNow,
                    colors = if (info.isMandatory) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("confirm_update_now_button")
                ) {
                    Text(strings.updateNowButton)
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dismiss_update_dialog_button")
                ) {
                    Text(strings.updateLaterButton)
                }
            }
        }
    )
}

@Composable
private fun QuickExplanationDialog(
    explanation: QuickExplanation,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = explanation.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = explanation.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(LocalAppStrings.current.gotItButton)
            }
        }
    )
}

@Composable
private fun AmanShieldTopHeader(
    isScanning: Boolean,
    hasAvailableUpdate: Boolean,
    onOpenMenu: () -> Unit,
    onOpenUpdates: () -> Unit,
    onRefresh: () -> Unit
) {
    val strings = LocalAppStrings.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("sandwich_menu_button")
            ) {
                BadgedBox(
                    badge = {
                        if (hasAvailableUpdate) {
                            Badge(containerColor = MaterialTheme.colorScheme.error)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = strings.menuButtonDesc
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Text(
                    text = strings.appTitle,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = strings.offlinePrivacyBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onOpenUpdates,
                modifier = Modifier.testTag("top_updates_button")
            ) {
                BadgedBox(
                    badge = {
                        if (hasAvailableUpdate) {
                            Badge(containerColor = MaterialTheme.colorScheme.error)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = strings.menuUpdatesItem,
                        tint = if (hasAvailableUpdate) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isScanning,
                modifier = Modifier.testTag("refresh_scan_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = strings.refreshScanDesc
                )
            }
        }
    }
}

private data class QuickTourStep(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val tip: String
)

@Composable
private fun QuickTourDialog(onFinish: () -> Unit) {
    val strings = LocalAppStrings.current
    val steps = remember(strings.language) {
        listOf(
            QuickTourStep(
                icon = Icons.Filled.Security,
                title = strings.tourStep1Title,
                description = strings.tourStep1Desc,
                tip = strings.tourStep1Tip
            ),
            QuickTourStep(
                icon = Icons.Filled.FilterList,
                title = strings.tourStep2Title,
                description = strings.tourStep2Desc,
                tip = strings.tourStep2Tip
            ),
            QuickTourStep(
                icon = Icons.Filled.KeyboardArrowDown,
                title = strings.tourStep3Title,
                description = strings.tourStep3Desc,
                tip = strings.tourStep3Tip
            )
        )
    }

    var currentStep by remember { mutableIntStateOf(0) }
    val step = steps[currentStep]

    AlertDialog(
        onDismissRequest = onFinish,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = step.tip,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val active = index == currentStep
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    }
                                )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep -= 1 },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tour_prev_button")
                        ) {
                            Text(strings.tourPrev)
                        }
                    }

                    Button(
                        onClick = {
                            if (currentStep < steps.lastIndex) {
                                currentStep += 1
                            } else {
                                onFinish()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tour_next_button")
                    ) {
                        Text(if (currentStep < steps.lastIndex) strings.tourNext else strings.tourFinish)
                    }
                }

                if (currentStep < steps.lastIndex) {
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tour_skip_button")
                    ) {
                        Text(strings.tourSkip)
                    }
                }
            }
        }
    )
}
