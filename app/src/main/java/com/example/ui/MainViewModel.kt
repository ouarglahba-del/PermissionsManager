package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SecurityDatabase
import com.example.data.local.SecurityRepository
import com.example.scanner.PermissionCatalog
import com.example.scanner.PermissionFilter
import com.example.scanner.ResponsibilityCategory
import com.example.scanner.ResponsibilityGroup
import com.example.scanner.RiskLevel
import com.example.scanner.RiskScannerEngine
import com.example.scanner.ScanResultSummary
import com.example.scanner.ScannedAppInfo
import com.example.BuildConfig
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.AppColorPalette
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemePreferencesRepository
import com.example.update.GithubReleaseChecker
import com.example.update.UpdateCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    APPS,
    RESPONSIBILITIES
}

data class QuickExplanation(
    val title: String,
    val body: String
)

data class ScannerScreenUiState(
    val isScanning: Boolean = true,
    val summary: ScanResultSummary? = null,
    val errorMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SecurityRepository = SecurityRepository(
        dao = SecurityDatabase.getInstance(application).securityDao(),
        scannerEngine = RiskScannerEngine(application)
    )

    private val themeRepository = ThemePreferencesRepository(application)

    val themePreferences: StateFlow<ThemePreferences> = themeRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreferences())

    private val _selectedTab = MutableStateFlow(MainTab.APPS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _scannerState = MutableStateFlow(ScannerScreenUiState(isScanning = true))
    val scannerState: StateFlow<ScannerScreenUiState> = _scannerState.asStateFlow()

    private val _showGrantedOnlyInApps = MutableStateFlow(true)
    val showGrantedOnlyInApps: StateFlow<Boolean> = _showGrantedOnlyInApps.asStateFlow()

    private val _selectedPermissionFilter = MutableStateFlow(PermissionFilter.ALL)
    val selectedPermissionFilter: StateFlow<PermissionFilter> = _selectedPermissionFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _expandedPackages = MutableStateFlow<Set<String>>(emptySet())
    val expandedPackages: StateFlow<Set<String>> = _expandedPackages.asStateFlow()

    private val _expandedPermissions = MutableStateFlow<Set<String>>(emptySet())
    val expandedPermissions: StateFlow<Set<String>> = _expandedPermissions.asStateFlow()

    private val _showGrantedOnlyInResponsibilities = MutableStateFlow(true)
    val showGrantedOnlyInResponsibilities: StateFlow<Boolean> = _showGrantedOnlyInResponsibilities.asStateFlow()

    private val _respSearchQuery = MutableStateFlow("")
    val respSearchQuery: StateFlow<String> = _respSearchQuery.asStateFlow()

    private val _expandedResponsibilities = MutableStateFlow<Set<ResponsibilityCategory>>(emptySet())
    val expandedResponsibilities: StateFlow<Set<ResponsibilityCategory>> = _expandedResponsibilities.asStateFlow()

    private val _activeExplanation = MutableStateFlow<QuickExplanation?>(null)
    val activeExplanation: StateFlow<QuickExplanation?> = _activeExplanation.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _updateCheckResult = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateCheckResult: StateFlow<UpdateCheckResult> = _updateCheckResult.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    val filterCounts: StateFlow<Map<PermissionFilter, Int>> = combine(
        _scannerState,
        _showGrantedOnlyInApps
    ) { state, grantedOnly ->
        val apps = state.summary?.apps.orEmpty()
        PermissionFilter.entries.associateWith { filter ->
            apps.count { app ->
                val activeSet = if (grantedOnly) app.matchingGrantedFilters else app.matchingFilters
                filter in activeSet
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val filteredApps: StateFlow<List<ScannedAppInfo>> = combine(
        _scannerState,
        _showGrantedOnlyInApps,
        _selectedPermissionFilter,
        _searchQuery
    ) { state, grantedOnly, permissionFilter, query ->
        val apps = state.summary?.apps.orEmpty()
        val trimmedQuery = query.trim().lowercase()
        apps.filter { app ->
            val activeSet = if (grantedOnly) app.matchingGrantedFilters else app.matchingFilters
            val matchesPermission = permissionFilter in activeSet
            val matchesQuery = trimmedQuery.isEmpty() ||
                app.appName.lowercase().contains(trimmedQuery) ||
                app.packageName.lowercase().contains(trimmedQuery) ||
                app.translatedPermissions.any {
                    it.arabicTitle.lowercase().contains(trimmedQuery) ||
                        it.rawName.lowercase().contains(trimmedQuery)
                }
            matchesPermission && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val responsibilityGroups: StateFlow<List<ResponsibilityGroup>> = combine(
        _scannerState,
        _showGrantedOnlyInResponsibilities,
        _respSearchQuery
    ) { state, grantedOnly, query ->
        val apps = state.summary?.apps.orEmpty()
        val groups = PermissionCatalog.buildResponsibilityGroups(apps)
        val trimmed = query.trim().lowercase()

        groups.mapNotNull { group ->
            val queryMatchesCategory = trimmed.isNotEmpty() && (
                group.category.arabicTitle.lowercase().contains(trimmed) ||
                    group.category.arabicSubtitle.lowercase().contains(trimmed)
                )

            val filteredEntries = group.entries.filter { entry ->
                val matchesGranted = !grantedOnly || entry.isGranted
                val matchesQuery = trimmed.isEmpty() ||
                    queryMatchesCategory ||
                    entry.app.appName.lowercase().contains(trimmed) ||
                    entry.matchedPermissions.any { it.arabicTitle.lowercase().contains(trimmed) }
                matchesGranted && matchesQuery
            }

            if (grantedOnly && filteredEntries.isEmpty()) {
                null
            } else if (trimmed.isNotEmpty() && !queryMatchesCategory && filteredEntries.isEmpty()) {
                null
            } else {
                val visibleGranted = filteredEntries.filter { it.isGranted }
                group.copy(
                    entries = filteredEntries,
                    grantedCount = visibleGranted.size,
                    grantedRiskyCount = visibleGranted.count { it.app.riskLevel != RiskLevel.SAFE },
                    grantedSafeCount = visibleGranted.count { it.app.riskLevel == RiskLevel.SAFE },
                    unverifiedSpecialCount = filteredEntries.count { !it.isGranted && it.hasUnverifiedSpecial },
                    requestedOnlyCount = filteredEntries.count { !it.isGranted && !it.hasUnverifiedSpecial }
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var activeLanguage: AppLanguage = AppLanguage.ARABIC

    init {
        viewModelScope.launch {
            themeRepository.preferencesFlow
                .filter { it.isLoaded }
                .map { it.language }
                .distinctUntilChanged()
                .collect { lang ->
                    activeLanguage = lang
                    startScan(lang)
                }
        }
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean = true) {
        viewModelScope.launch {
            _updateCheckResult.value = UpdateCheckResult.Checking
            val info = GithubReleaseChecker.fetchLatestRelease(BuildConfig.VERSION_NAME)
            val strings = stringsFor(activeLanguage)
            when {
                info != null && info.isUpdateAvailable -> {
                    _updateCheckResult.value = UpdateCheckResult.UpdateAvailable(info)
                    _showUpdateDialog.value = true
                }
                info != null -> {
                    _updateCheckResult.value = UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
                    if (manual) {
                        _feedbackMessage.value = String.format(strings.upToDateFeedback, BuildConfig.VERSION_NAME)
                    }
                }
                else -> {
                    _updateCheckResult.value = if (manual) UpdateCheckResult.Unavailable else UpdateCheckResult.Idle
                    if (manual) {
                        _feedbackMessage.value = strings.updateCheckOfflineFeedback
                    }
                }
            }
        }
    }

    fun openUpdateDialogIfAvailable() {
        if (_updateCheckResult.value is UpdateCheckResult.UpdateAvailable) {
            _showUpdateDialog.value = true
        }
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun startScan(languageOverride: AppLanguage = activeLanguage) {
        viewModelScope.launch {
            val previous = _scannerState.value
            _scannerState.value = previous.copy(isScanning = true, errorMessage = null)
            runCatching {
                repository.runFullDeviceScan(languageOverride)
            }.onSuccess { summary ->
                _scannerState.value = ScannerScreenUiState(
                    isScanning = false,
                    summary = summary,
                    errorMessage = null
                )
                if (previous.summary == null) {
                    _expandedPackages.value = summary.apps
                        .filter { it.riskLevel == RiskLevel.CRITICAL }
                        .map { it.packageName }
                        .toSet()

                    val firstActiveCategory = PermissionCatalog.buildResponsibilityGroups(summary.apps)
                        .firstOrNull { it.grantedCount > 0 }
                        ?.category
                    if (firstActiveCategory != null) {
                        _expandedResponsibilities.value = setOf(firstActiveCategory)
                    }
                }
            }.onFailure { err ->
                _scannerState.value = previous.copy(
                    isScanning = false,
                    errorMessage = err.localizedMessage ?: stringsFor(languageOverride).scanErrorFallback
                )
            }
        }
    }

    fun toggleGrantedOnlyInApps() {
        _showGrantedOnlyInApps.value = !_showGrantedOnlyInApps.value
    }

    fun selectPermissionFilter(filter: PermissionFilter) {
        _selectedPermissionFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleAppExpanded(packageName: String) {
        val current = _expandedPackages.value
        _expandedPackages.value = if (packageName in current) {
            current - packageName
        } else {
            current + packageName
        }
    }

    fun togglePermissionExpanded(packageName: String, rawPermission: String) {
        val key = "$packageName::$rawPermission"
        val current = _expandedPermissions.value
        _expandedPermissions.value = if (key in current) {
            current - key
        } else {
            current + key
        }
    }

    fun toggleGrantedOnlyInResponsibilities() {
        _showGrantedOnlyInResponsibilities.value = !_showGrantedOnlyInResponsibilities.value
    }

    fun updateRespSearchQuery(query: String) {
        _respSearchQuery.value = query
    }

    fun toggleExpandResponsibility(category: ResponsibilityCategory) {
        val current = _expandedResponsibilities.value
        _expandedResponsibilities.value = if (category in current) {
            current - category
        } else {
            current + category
        }
    }

    fun showExplanation(title: String, body: String) {
        _activeExplanation.value = QuickExplanation(title = title, body = body)
    }

    fun dismissExplanation() {
        _activeExplanation.value = null
    }

    fun toggleTrustApp(app: ScannedAppInfo) {
        viewModelScope.launch {
            val strings = stringsFor(activeLanguage)
            if (app.isUserTrusted) {
                repository.removeAppTrust(app.packageName)
                _feedbackMessage.value = String.format(strings.removedFromTrustedFeedback, app.appName)
            } else {
                repository.markAppTrusted(app.packageName, app.appName)
                _feedbackMessage.value = String.format(strings.addedToTrustedFeedback, app.appName)
            }
            startScan(activeLanguage)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            activeLanguage = language
            themeRepository.setLanguage(language)
        }
    }

    fun setColorPalette(palette: AppColorPalette) {
        viewModelScope.launch {
            themeRepository.setPalette(palette)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            themeRepository.setMode(mode)
        }
    }

    fun completeInitialThemeSelection() {
        viewModelScope.launch {
            themeRepository.markInitialThemeCompleted()
        }
    }

    fun completeQuickTour() {
        viewModelScope.launch {
            themeRepository.markQuickTourCompleted()
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
