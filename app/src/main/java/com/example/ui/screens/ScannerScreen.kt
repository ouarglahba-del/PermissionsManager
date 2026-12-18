package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.scanner.PermissionCatalog
import com.example.scanner.PermissionFilter
import com.example.scanner.PermissionLocalization
import com.example.scanner.PermissionSeverity
import com.example.scanner.RiskLevel
import com.example.scanner.ScanResultSummary
import com.example.scanner.ScannedAppInfo
import com.example.scanner.SignalActionType
import com.example.scanner.TranslatedPermission
import com.example.ui.ScannerScreenUiState
import com.example.ui.SystemIntents
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.InstallOriginBadge
import com.example.ui.components.PermissionGrantStateBadge
import com.example.ui.components.PermissionTagChip
import com.example.ui.components.RiskStatusPill
import com.example.ui.components.actionLabelForSignal
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSecurityColors

@Composable
fun ScannerScreen(
    scannerState: ScannerScreenUiState,
    filteredApps: List<ScannedAppInfo>,
    filterCounts: Map<PermissionFilter, Int>,
    showGrantedOnly: Boolean,
    selectedPermissionFilter: PermissionFilter,
    searchQuery: String,
    expandedPackages: Set<String>,
    expandedPermissions: Set<String>,
    onToggleGrantedOnly: () -> Unit,
    onPermissionFilterSelected: (PermissionFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleExpandApp: (String) -> Unit,
    onToggleExpandPermission: (String, String) -> Unit,
    onToggleTrustApp: (ScannedAppInfo) -> Unit,
    onShowExplanation: (String, String) -> Unit,
    onScanNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = scannerState.summary
    val strings = LocalAppStrings.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (scannerState.errorMessage != null) {
                item(key = "error_banner") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = scannerState.errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (summary != null) {
                item(key = "summary_card") {
                    ScanVerdictBanner(
                        summary = summary,
                        isScanning = scannerState.isScanning,
                        onScanNow = onScanNow,
                        onSelectRisky = { onPermissionFilterSelected(PermissionFilter.RISKY_ONLY) },
                        onSelectAll = { onPermissionFilterSelected(PermissionFilter.ALL) }
                    )
                }
            }

            item(key = "permission_filter_section") {
                PermissionFilterSection(
                    showGrantedOnly = showGrantedOnly,
                    selectedFilter = selectedPermissionFilter,
                    filterCounts = filterCounts,
                    searchQuery = searchQuery,
                    onToggleGrantedOnly = onToggleGrantedOnly,
                    onFilterSelected = onPermissionFilterSelected,
                    onSearchQueryChange = onSearchQueryChange,
                    onShowExplanation = onShowExplanation
                )
            }

            item(key = "results_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerText = if (selectedPermissionFilter == PermissionFilter.ALL) {
                        "${strings.appsAndResponsibilitiesHeader} (${filteredApps.size})"
                    } else {
                        "${PermissionLocalization.filterLabel(selectedPermissionFilter, strings.language)} (${filteredApps.size})"
                    }
                    Text(
                        text = headerText,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (selectedPermissionFilter != PermissionFilter.ALL || searchQuery.isNotBlank() || !showGrantedOnly) {
                        TextButton(
                            onClick = {
                                if (!showGrantedOnly) onToggleGrantedOnly()
                                onPermissionFilterSelected(PermissionFilter.ALL)
                                onSearchQueryChange("")
                            },
                            modifier = Modifier.testTag("reset_filters_button")
                        ) {
                            Text(strings.resetToDefault)
                        }
                    }
                }
            }

            if (filteredApps.isEmpty() && !scannerState.isScanning) {
                item(key = "empty_state") {
                    EmptyFilterCard(
                        selectedFilter = selectedPermissionFilter,
                        showGrantedOnly = showGrantedOnly,
                        onShowAllIncludingUngranted = {
                            if (showGrantedOnly) onToggleGrantedOnly()
                        },
                        onReset = {
                            onPermissionFilterSelected(PermissionFilter.ALL)
                            onSearchQueryChange("")
                        }
                    )
                }
            } else {
                items(filteredApps, key = { it.packageName }) { app ->
                    ExpandableAppPermissionCard(
                        app = app,
                        showGrantedOnly = showGrantedOnly,
                        isExpanded = app.packageName in expandedPackages,
                        expandedPermissions = expandedPermissions,
                        onToggleExpand = { onToggleExpandApp(app.packageName) },
                        onToggleExpandPermission = { rawName ->
                            onToggleExpandPermission(app.packageName, rawName)
                        },
                        onToggleTrust = { onToggleTrustApp(app) },
                        onShowExplanation = onShowExplanation
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScanVerdictBanner(
    summary: ScanResultSummary,
    isScanning: Boolean,
    onScanNow: () -> Unit,
    onSelectRisky: () -> Unit,
    onSelectAll: () -> Unit
) {
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val hasCritical = summary.criticalCount > 0
    val hasWarning = summary.warningCount > 0

    val containerColor = when {
        hasCritical -> securityColors.criticalContainer
        hasWarning -> securityColors.warningContainer
        else -> securityColors.safeContainer
    }
    val contentColor = when {
        hasCritical -> securityColors.onCriticalContainer
        hasWarning -> securityColors.onWarningContainer
        else -> securityColors.onSafeContainer
    }
    val accentColor = when {
        hasCritical -> securityColors.critical
        hasWarning -> securityColors.warning
        else -> securityColors.safe
    }
    val icon = when {
        hasCritical -> Icons.Filled.Dangerous
        hasWarning -> Icons.Filled.Warning
        else -> Icons.Filled.CheckCircle
    }
    val title = when {
        hasCritical -> strings.verdictCriticalTitle
        hasWarning -> strings.verdictWarningTitle
        else -> strings.verdictSafeTitle
    }
    val subtitle = when {
        hasCritical -> strings.verdictCriticalSubtitle
        hasWarning -> strings.verdictWarningSubtitle
        else -> strings.verdictSafeSubtitle
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = contentColor
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.9f)
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricChip(
                    label = "${strings.metricRiskyPrefix}: ${summary.criticalCount}",
                    bg = securityColors.critical.copy(alpha = 0.14f),
                    fg = securityColors.onCriticalContainer,
                    onClick = onSelectRisky
                )
                MetricChip(
                    label = "${strings.metricReviewPrefix}: ${summary.warningCount}",
                    bg = securityColors.warning.copy(alpha = 0.14f),
                    fg = securityColors.onWarningContainer,
                    onClick = onSelectRisky
                )
                MetricChip(
                    label = "${strings.metricScannedPrefix}: ${summary.apps.size}",
                    bg = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    fg = MaterialTheme.colorScheme.onSurface,
                    onClick = onSelectAll
                )
            }

            Button(
                onClick = onScanNow,
                enabled = !isScanning,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("scan_now_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isScanning) strings.scanningInProgress else strings.scanNow,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun MetricChip(
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PermissionFilterSection(
    showGrantedOnly: Boolean,
    selectedFilter: PermissionFilter,
    filterCounts: Map<PermissionFilter, Int>,
    searchQuery: String,
    onToggleGrantedOnly: () -> Unit,
    onFilterSelected: (PermissionFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onShowExplanation: (String, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val strings = LocalAppStrings.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text(strings.appsSearchPlaceholder) },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = strings.clearSearchDesc)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("app_search_input")
        )

        Surface(
            color = if (showGrantedOnly) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (showGrantedOnly) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    onClick = onToggleGrantedOnly,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onShowExplanation(
                            strings.grantedOnlyAppsTitle,
                            strings.grantedOnlyAppsBody
                        )
                    }
                )
                .testTag("apps_granted_only_chip")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (showGrantedOnly) Icons.Filled.Check else Icons.Filled.FilterAlt,
                    contentDescription = null,
                    tint = if (showGrantedOnly) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (showGrantedOnly) {
                        strings.grantedOnlyLabel
                    } else {
                        strings.allPermissionsToggleLabel
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (showGrantedOnly) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.FilterList,
                    contentDescription = null,
                    tint = if (showGrantedOnly) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FilterList,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.choosePermissionFilterPrompt,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = strings.longPressHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(PermissionFilter.entries, key = { it.name }) { filter ->
                val count = filterCounts[filter] ?: 0
                val selected = filter == selectedFilter
                val filterTitle = PermissionLocalization.filterLabel(filter, strings.language)
                val filterExplain = PermissionLocalization.filterExplanation(filter, strings.language)
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onFilterSelected(filter) },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onShowExplanation(filterTitle, filterExplain)
                            }
                        )
                        .testTag("permission_filter_${filter.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "$filterTitle ($count)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandableAppPermissionCard(
    app: ScannedAppInfo,
    showGrantedOnly: Boolean,
    isExpanded: Boolean,
    expandedPermissions: Set<String>,
    onToggleExpand: () -> Unit,
    onToggleExpandPermission: (String) -> Unit,
    onToggleTrust: () -> Unit,
    onShowExplanation: (String, String) -> Unit
) {
    val context = LocalContext.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current

    val borderColor = when (app.riskLevel) {
        RiskLevel.CRITICAL -> securityColors.critical.copy(alpha = 0.45f)
        RiskLevel.WARNING -> securityColors.warning.copy(alpha = 0.35f)
        RiskLevel.SAFE -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    }

    val grantedCount = app.translatedPermissions.count { it.isGranted }
    val ungrantedCount = app.translatedPermissions.size - grantedCount

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_card_${app.packageName}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppIconThumbnail(
                        icon = app.icon,
                        appName = app.appName,
                        cacheKey = app.packageName
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RiskStatusPill(riskLevel = app.riskLevel)
                            InstallOriginBadge(origin = app.installOrigin)
                        }
                    }

                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.testTag("expand_arrow_${app.packageName}")
                    ) {
                        Icon(
                            imageVector = if (isExpanded) {
                                Icons.Filled.KeyboardArrowUp
                            } else {
                                Icons.Filled.KeyboardArrowDown
                            },
                            contentDescription = if (isExpanded) {
                                "${strings.closeDetailsPrefix} ${app.appName}"
                            } else {
                                "${strings.openDetailsPrefix} ${app.appName}"
                            }
                        )
                    }
                }

                val sourceList = if (showGrantedOnly) {
                    app.translatedPermissions.filter { it.isGranted }.ifEmpty { app.translatedPermissions }
                } else {
                    app.translatedPermissions
                }
                val previewPermissions = sourceList.take(4)

                if (previewPermissions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        previewPermissions.forEach { perm ->
                            PermissionTagChip(
                                label = perm.arabicTitle,
                                severity = perm.severity
                            )
                        }
                        if (sourceList.size > previewPermissions.size) {
                            val remaining = sourceList.size - previewPermissions.size
                            PermissionTagChip(
                                label = String.format(strings.moreCountFormat, remaining),
                                severity = PermissionSeverity.NORMAL
                            )
                        }
                    }
                } else {
                    Text(
                        text = strings.noSensitiveGranted,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.whyThisRating,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = app.primarySummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            app.signals.forEach { signal ->
                                Text(
                                    text = "• ${signal.title}: ${signal.simpleExplanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { SystemIntents.openAppDetailsSettings(context, app.packageName) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("edit_permissions_${app.packageName}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.openAppSettingsOrUninstall)
                        }
                        Text(
                            text = strings.permissionsHintAfterOpen,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val extraHookActions = app.signals
                            .map { it.actionType }
                            .filter { it != SignalActionType.APP_DETAILS_SETTINGS }
                            .distinct()

                        if (extraHookActions.isNotEmpty() || !app.isWhitelisted || app.isUserTrusted) {
                            Spacer(modifier = Modifier.height(2.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                extraHookActions.forEach { actionType ->
                                    OutlinedButton(
                                        onClick = {
                                            SystemIntents.handleSignalAction(context, app.packageName, actionType)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(actionLabelForSignal(actionType, strings.language))
                                    }
                                }

                                OutlinedButton(
                                    onClick = onToggleTrust,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("trust_toggle_${app.packageName}")
                                ) {
                                    Icon(
                                        imageVector = if (app.isUserTrusted) {
                                            Icons.Filled.LockOpen
                                        } else {
                                            Icons.Filled.VerifiedUser
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (app.isUserTrusted) {
                                            strings.removeFromTrusted
                                        } else {
                                            strings.iTrustThisApp
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = String.format(strings.permissionsHeading, grantedCount, ungrantedCount),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.permissionsSubHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (app.translatedPermissions.isEmpty()) {
                            Text(
                                text = strings.noRecordedPermissions,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            app.translatedPermissions.forEach { perm ->
                                val permKey = "${app.packageName}::${perm.rawName}"
                                PermissionAccordionRow(
                                    packageName = app.packageName,
                                    permission = perm,
                                    isExpanded = permKey in expandedPermissions,
                                    onToggleExpand = { onToggleExpandPermission(perm.rawName) },
                                    onShowExplanation = onShowExplanation
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleExpand)
                            .testTag("collapse_bottom_${app.packageName}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = "${strings.collapseListPrefix} ${app.appName}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.collapseListLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PermissionAccordionRow(
    packageName: String,
    permission: TranslatedPermission,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onShowExplanation: (String, String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val (bg, accent, severityLabel) = when (permission.severity) {
        PermissionSeverity.CRITICAL -> Triple(
            securityColors.criticalContainer.copy(alpha = 0.45f),
            securityColors.critical,
            strings.sevCritical
        )
        PermissionSeverity.SENSITIVE -> Triple(
            securityColors.warningContainer.copy(alpha = 0.45f),
            securityColors.warning,
            strings.sevSensitive
        )
        PermissionSeverity.NORMAL -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            strings.sevNormal
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onToggleExpand,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val grantExplain = PermissionLocalization.grantStateExplanation(
                                permission.grantState,
                                strings.language
                            )
                            onShowExplanation(
                                permission.arabicTitle,
                                "${permission.arabicDescription}\n\n${strings.statusPrefix} $grantExplain"
                            )
                        }
                    )
                    .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = severityLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = permission.arabicTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                PermissionGrantStateBadge(
                    grantState = permission.grantState,
                    accentColor = accent,
                    onShowExplanation = onShowExplanation
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleExpand)
                        .testTag("perm_arrow_${packageName}_${permission.rawName}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Filled.KeyboardArrowUp
                        } else {
                            Icons.Filled.KeyboardArrowDown
                        },
                        contentDescription = if (isExpanded) {
                            "${strings.collapsePermPrefix} ${permission.arabicTitle}"
                        } else {
                            "${strings.expandPermPrefix} ${permission.arabicTitle}"
                        },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = permission.arabicDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val hasDirectToggle = PermissionCatalog.hasDirectSystemToggle(permission.rawName)
                    OutlinedButton(
                        onClick = {
                            SystemIntents.openDirectPermissionSettings(
                                context = context,
                                packageName = packageName,
                                rawPermission = permission.rawName
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("edit_single_perm_${packageName}_${permission.rawName}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (hasDirectToggle) {
                                strings.goToDisablePermissionDirectly
                            } else {
                                strings.editPermissionInSettings
                            }
                        )
                    }

                    Text(
                        text = if (hasDirectToggle) {
                            strings.directToggleHint
                        } else {
                            String.format(strings.appSettingsToggleHint, permission.arabicTitle)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFilterCard(
    selectedFilter: PermissionFilter,
    showGrantedOnly: Boolean,
    onShowAllIncludingUngranted: () -> Unit,
    onReset: () -> Unit
) {
    val strings = LocalAppStrings.current
    val filterTitle = PermissionLocalization.filterLabel(selectedFilter, strings.language)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (showGrantedOnly) {
                    String.format(strings.emptyGrantedFilterTitle, filterTitle)
                } else {
                    String.format(strings.emptyAllFilterTitle, filterTitle)
                },
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = if (showGrantedOnly) {
                    strings.emptyGrantedFilterBody
                } else {
                    strings.emptyAllFilterBody
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showGrantedOnly) {
                OutlinedButton(
                    onClick = onShowAllIncludingUngranted,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.showRequestedAppsToo)
                }
            }
            TextButton(onClick = onReset) {
                Text(strings.showAllApps)
            }
        }
    }
}
