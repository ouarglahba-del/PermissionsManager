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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.scanner.PermissionCatalog
import com.example.scanner.PermissionGrantState
import com.example.scanner.PermissionLocalization
import com.example.scanner.PermissionSeverity
import com.example.scanner.ResponsibilityAppEntry
import com.example.scanner.ResponsibilityCategory
import com.example.scanner.ResponsibilityGroup
import com.example.scanner.RiskLevel
import com.example.ui.SystemIntents
import com.example.ui.components.AppIconThumbnail
import com.example.ui.components.PermissionGrantStateBadge
import com.example.ui.components.RiskStatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalSecurityColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ResponsibilitiesScreen(
    groups: List<ResponsibilityGroup>,
    showGrantedOnly: Boolean,
    searchQuery: String,
    expandedCategories: Set<ResponsibilityCategory>,
    onToggleGrantedOnly: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleExpandCategory: (ResponsibilityCategory) -> Unit,
    onShowExplanation: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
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
            item(key = "resp_intro_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.respIntroTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = strings.respIntroBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "resp_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text(strings.respSearchPlaceholder) },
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
                            .testTag("resp_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .combinedClickable(
                                    onClick = onToggleGrantedOnly,
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onShowExplanation(
                                            strings.grantedOnlyRespTitle,
                                            strings.grantedOnlyRespBody
                                        )
                                    }
                                )
                                .testTag("resp_granted_only_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    color = if (showGrantedOnly) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (groups.isEmpty()) {
                item(key = "resp_empty") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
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
                                text = strings.respEmptyTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = strings.respEmptyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (showGrantedOnly) {
                                OutlinedButton(
                                    onClick = onToggleGrantedOnly,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(strings.showSpecialAndRequested)
                                }
                            }
                        }
                    }
                }
            } else {
                items(groups, key = { it.category.name }) { group ->
                    ExpandableResponsibilityCard(
                        group = group,
                        showGrantedOnly = showGrantedOnly,
                        isExpanded = group.category in expandedCategories,
                        onToggleExpand = { onToggleExpandCategory(group.category) },
                        onShowExplanation = onShowExplanation
                    )
                }

                if (showGrantedOnly) {
                    item(key = "resp_special_notice") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.respSpecialNoticeTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.respSpecialNoticeBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = onToggleGrantedOnly,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(strings.showSpecialAndRequestedAction)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "resp_bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ExpandableResponsibilityCard(
    group: ResponsibilityGroup,
    showGrantedOnly: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onShowExplanation: (String, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val isCritical = group.category.baseSeverity == PermissionSeverity.CRITICAL
    val hasActiveRiskyApps = group.grantedRiskyCount > 0
    val allGrantedAreSafe = group.grantedCount > 0 && group.grantedRiskyCount == 0
    val categoryPair = PermissionLocalization.responsibilityText(group.category, strings.language)

    val accent = when {
        hasActiveRiskyApps && isCritical -> securityColors.critical
        hasActiveRiskyApps -> securityColors.warning
        allGrantedAreSafe -> securityColors.safe
        isCritical -> securityColors.critical
        else -> securityColors.warning
    }
    val iconContainer = when {
        hasActiveRiskyApps && isCritical -> securityColors.criticalContainer
        hasActiveRiskyApps -> securityColors.warningContainer
        allGrantedAreSafe -> securityColors.safeContainer
        isCritical -> securityColors.criticalContainer
        else -> securityColors.warningContainer
    }
    val onIconContainer = when {
        hasActiveRiskyApps && isCritical -> securityColors.onCriticalContainer
        hasActiveRiskyApps -> securityColors.onWarningContainer
        allGrantedAreSafe -> securityColors.onSafeContainer
        isCritical -> securityColors.onCriticalContainer
        else -> securityColors.onWarningContainer
    }

    val visibleEntries = if (showGrantedOnly) {
        group.entries.filter { it.isGranted }
    } else {
        group.entries
    }

    val verdictSummary = strings.formatResponsibilityVerdict(
        isCritical = isCritical,
        grantedCount = group.grantedCount,
        grantedRiskyCount = group.grantedRiskyCount,
        grantedSafeCount = group.grantedSafeCount,
        unverifiedSpecialCount = group.unverifiedSpecialCount,
        requestedOnlyCount = group.requestedOnlyCount
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                hasActiveRiskyApps -> accent.copy(alpha = 0.5f)
                allGrantedAreSafe -> securityColors.safe.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resp_card_${group.category.name}")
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
                    Surface(
                        color = iconContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = iconForCategory(group.category),
                                contentDescription = null,
                                tint = onIconContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = categoryPair.primary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = categoryPair.secondary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.testTag("resp_expand_${group.category.name}")
                    ) {
                        Icon(
                            imageVector = if (isExpanded) {
                                Icons.Filled.KeyboardArrowUp
                            } else {
                                Icons.Filled.KeyboardArrowDown
                            },
                            contentDescription = if (isExpanded) {
                                "${strings.collapseRespPrefix} ${categoryPair.primary}"
                            } else {
                                "${strings.expandRespPrefix} ${categoryPair.primary}"
                            }
                        )
                    }
                }

                Surface(
                    color = when {
                        hasActiveRiskyApps -> iconContainer.copy(alpha = 0.55f)
                        allGrantedAreSafe -> securityColors.safeContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = verdictSummary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            hasActiveRiskyApps -> onIconContainer
                            allGrantedAreSafe -> securityColors.onSafeContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val natureLabel = if (isCritical) {
                        strings.natureCriticalLabel
                    } else {
                        strings.natureSensitiveLabel
                    }
                    val natureBg = if (isCritical) securityColors.criticalContainer else securityColors.warningContainer
                    val natureFg = if (isCritical) securityColors.onCriticalContainer else securityColors.onWarningContainer

                    Surface(
                        color = natureBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .combinedClickable(
                                onClick = { onShowExplanation(natureLabel, strings.natureExplanation) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onShowExplanation(natureLabel, strings.natureExplanation)
                                }
                            )
                    ) {
                        Text(
                            text = natureLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = natureFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    if (group.grantedRiskyCount > 0) {
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${strings.badgeNeedsReviewPrefix}: ${group.grantedRiskyCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (group.grantedSafeCount > 0) {
                        Surface(
                            color = securityColors.safeContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${strings.badgeEnabledSafePrefix}: ${group.grantedSafeCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = securityColors.onSafeContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (!showGrantedOnly && group.unverifiedSpecialCount > 0) {
                        Surface(
                            color = securityColors.warningContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${strings.badgeNeedsCheckPrefix}: ${group.unverifiedSpecialCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = securityColors.onWarningContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (!showGrantedOnly && group.requestedOnlyCount > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${strings.badgeNotGrantedPrefix}: ${group.requestedOnlyCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    if (visibleEntries.isEmpty()) {
                        Text(
                            text = strings.noActiveAppsForResp,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        visibleEntries.forEach { entry ->
                            ResponsibilityAppRow(
                                entry = entry,
                                category = group.category,
                                onShowExplanation = onShowExplanation
                            )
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
                            .testTag("resp_collapse_bottom_${group.category.name}")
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
                                contentDescription = "${strings.collapseListPrefix} ${categoryPair.primary}",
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResponsibilityAppRow(
    entry: ResponsibilityAppEntry,
    category: ResponsibilityCategory,
    onShowExplanation: (String, String) -> Unit
) {
    val context = LocalContext.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val app = entry.app
    val hasDirectToggle = PermissionCatalog.hasDirectSystemToggle(entry.primaryRawPermission)

    val grantState = when {
        entry.isGranted -> PermissionGrantState.GRANTED
        entry.hasUnverifiedSpecial -> PermissionGrantState.SPECIAL_UNVERIFIED
        else -> PermissionGrantState.NOT_GRANTED
    }

    val accent = if (category.baseSeverity == PermissionSeverity.CRITICAL) {
        securityColors.critical
    } else {
        securityColors.warning
    }

    val rowBg = when (grantState) {
        PermissionGrantState.GRANTED -> {
            if (category.baseSeverity == PermissionSeverity.CRITICAL) {
                securityColors.criticalContainer.copy(alpha = 0.38f)
            } else {
                securityColors.warningContainer.copy(alpha = 0.38f)
            }
        }
        PermissionGrantState.SPECIAL_UNVERIFIED -> securityColors.warningContainer.copy(alpha = 0.25f)
        PermissionGrantState.NOT_GRANTED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }

    Surface(
        color = rowBg,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resp_app_${category.name}_${app.packageName}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppIconThumbnail(
                    icon = app.icon,
                    appName = app.appName,
                    cacheKey = "${category.name}_${app.packageName}",
                    size = 40.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PermissionGrantStateBadge(
                            grantState = grantState,
                            accentColor = accent,
                            onShowExplanation = onShowExplanation
                        )
                        val appSafetyLabel = when (app.riskLevel) {
                            RiskLevel.SAFE -> strings.appSafetySafe
                            RiskLevel.WARNING -> strings.appSafetyWarning
                            RiskLevel.CRITICAL -> strings.appSafetyCritical
                        }
                        val appSafetyExplanation = when (app.riskLevel) {
                            RiskLevel.SAFE -> strings.appSafetySafeExplain
                            RiskLevel.WARNING -> strings.appSafetyWarningExplain
                            RiskLevel.CRITICAL -> strings.appSafetyCriticalExplain
                        }
                        RiskStatusPill(
                            riskLevel = app.riskLevel,
                            labelOverride = appSafetyLabel,
                            onExplain = { onShowExplanation(appSafetyLabel, appSafetyExplanation) }
                        )
                    }
                }
            }

            val permNames = entry.matchedPermissions
                .joinToString(" • ") {
                    val stateLabel = PermissionLocalization.grantStateShortLabel(it.grantState, strings.language)
                    "${it.arabicTitle} ($stateLabel)"
                }
            Text(
                text = permNames,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.isGranted) {
                Button(
                    onClick = {
                        SystemIntents.openDirectPermissionSettings(
                            context = context,
                            packageName = app.packageName,
                            rawPermission = entry.primaryRawPermission
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("resp_revoke_${category.name}_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (hasDirectToggle) {
                            strings.revokeNowButton
                        } else {
                            strings.editPermissionInSettings
                        }
                    )
                }
            } else {
                OutlinedButton(
                    onClick = {
                        SystemIntents.openDirectPermissionSettings(
                            context = context,
                            packageName = app.packageName,
                            rawPermission = entry.primaryRawPermission
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("resp_review_${category.name}_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (entry.hasUnverifiedSpecial && hasDirectToggle) {
                            strings.reviewSpecialButton
                        } else {
                            strings.reviewSettingButton
                        }
                    )
                }
            }
        }
    }
}

private fun iconForCategory(category: ResponsibilityCategory): ImageVector {
    return when (category) {
        ResponsibilityCategory.ACCESSIBILITY -> Icons.Filled.AccessibilityNew
        ResponsibilityCategory.DEVICE_ADMIN -> Icons.Filled.AdminPanelSettings
        ResponsibilityCategory.OVERLAY -> Icons.Filled.Layers
        ResponsibilityCategory.SMS -> Icons.Filled.Sms
        ResponsibilityCategory.NOTIFICATIONS -> Icons.Filled.NotificationsActive
        ResponsibilityCategory.INSTALL_PACKAGES -> Icons.Filled.SystemUpdateAlt
        ResponsibilityCategory.LOCATION -> Icons.Filled.LocationOn
        ResponsibilityCategory.CAMERA_MIC -> Icons.Filled.Videocam
        ResponsibilityCategory.CONTACTS_CALLS -> Icons.Filled.Contacts
        ResponsibilityCategory.STORAGE_FILES -> Icons.Filled.Folder
    }
}
