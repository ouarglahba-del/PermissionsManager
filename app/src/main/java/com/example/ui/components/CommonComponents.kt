package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.scanner.InstallOrigin
import com.example.scanner.PermissionGrantState
import com.example.scanner.PermissionLocalization
import com.example.scanner.PermissionSeverity
import com.example.scanner.RiskLevel
import com.example.scanner.SignalActionType
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.LocalSecurityColors

@Composable
fun AppIconThumbnail(
    icon: Drawable?,
    appName: String,
    cacheKey: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(cacheKey, icon) {
        icon?.let { drawable ->
            runCatching {
                val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                    drawable.bitmap
                } else {
                    val w = drawable.intrinsicWidth.coerceIn(48, 128)
                    val h = drawable.intrinsicHeight.coerceIn(48, 128)
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { target ->
                        val canvas = Canvas(target)
                        drawable.setBounds(0, 0, canvas.width, canvas.height)
                        drawable.draw(canvas)
                    }
                }
                bmp.asImageBitmap()
            }.getOrNull()
        }
    }

    val strings = LocalAppStrings.current
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = "${strings.iconPrefix} $appName",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "${strings.iconPrefix} $appName",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RiskStatusPill(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier,
    labelOverride: String? = null,
    onExplain: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val (bg, fg, label, icon) = when (riskLevel) {
        RiskLevel.CRITICAL -> Quad(
            securityColors.criticalContainer,
            securityColors.onCriticalContainer,
            strings.riskCriticalPill,
            Icons.Filled.Dangerous
        )
        RiskLevel.WARNING -> Quad(
            securityColors.warningContainer,
            securityColors.onWarningContainer,
            strings.riskWarningPill,
            Icons.Filled.Warning
        )
        RiskLevel.SAFE -> Quad(
            securityColors.safeContainer,
            securityColors.onSafeContainer,
            strings.riskSafePill,
            Icons.Filled.CheckCircle
        )
    }

    val pillModifier = if (onExplain != null) {
        modifier
            .clip(RoundedCornerShape(50))
            .combinedClickable(
                onClick = onExplain,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onExplain()
                }
            )
    } else {
        modifier
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = pillModifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = labelOverride ?: label,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}

@Composable
fun InstallOriginBadge(
    origin: InstallOrigin,
    modifier: Modifier = Modifier
) {
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val isSideloaded = origin == InstallOrigin.SIDELOADED_APK
    val container = if (isSideloaded) {
        securityColors.warningContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isSideloaded) {
        securityColors.onWarningContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = container,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = PermissionLocalization.installOriginLabel(origin, strings.language),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun PermissionTagChip(
    label: String,
    severity: PermissionSeverity,
    modifier: Modifier = Modifier
) {
    val securityColors = LocalSecurityColors.current
    val (bg, fg) = when (severity) {
        PermissionSeverity.CRITICAL -> securityColors.criticalContainer to securityColors.onCriticalContainer
        PermissionSeverity.SENSITIVE -> securityColors.warningContainer to securityColors.onWarningContainer
        PermissionSeverity.NORMAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PermissionGrantStateBadge(
    grantState: PermissionGrantState,
    accentColor: Color,
    onShowExplanation: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val securityColors = LocalSecurityColors.current
    val strings = LocalAppStrings.current
    val labelText = PermissionLocalization.grantStateShortLabel(grantState, strings.language)
    val explanationText = PermissionLocalization.grantStateExplanation(grantState, strings.language)

    val (bg, fg, bold) = when (grantState) {
        PermissionGrantState.GRANTED -> Triple(
            accentColor.copy(alpha = 0.16f),
            accentColor,
            true
        )
        PermissionGrantState.SPECIAL_UNVERIFIED -> Triple(
            securityColors.warningContainer,
            securityColors.onWarningContainer,
            false
        )
        PermissionGrantState.NOT_GRANTED -> Triple(
            MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            false
        )
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .combinedClickable(
                onClick = { onShowExplanation(labelText, explanationText) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onShowExplanation(labelText, explanationText)
                }
            )
    ) {
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

fun actionLabelForSignal(
    actionType: SignalActionType,
    language: AppLanguage = AppLanguage.ARABIC
): String {
    return stringsFor(language).signalActionLabel(actionType)
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
