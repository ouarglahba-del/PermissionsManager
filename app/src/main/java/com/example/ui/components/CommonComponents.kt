package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.luminance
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
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val style = when (riskLevel) {
        RiskLevel.CRITICAL -> PillStyle(
            bg = if (isDark) Color(0xFFDC2626) else securityColors.critical,
            fg = Color.White,
            borderColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFF7F1D1D),
            label = strings.riskCriticalPill,
            icon = Icons.Filled.Dangerous
        )
        RiskLevel.WARNING -> PillStyle(
            bg = securityColors.warningContainer,
            fg = securityColors.onWarningContainer,
            borderColor = securityColors.warning.copy(alpha = 0.55f),
            label = strings.riskWarningPill,
            icon = Icons.Filled.Warning
        )
        RiskLevel.SAFE -> PillStyle(
            bg = if (isDark) Color(0xFF065F46) else Color(0xFFD1FAE5),
            fg = if (isDark) Color(0xFFECFDF5) else Color(0xFF064E3B),
            borderColor = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
            label = strings.riskSafePill,
            icon = Icons.Filled.VerifiedUser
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
        color = style.bg,
        border = BorderStroke(1.25.dp, style.borderColor),
        shape = RoundedCornerShape(50),
        modifier = pillModifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.fg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = labelOverride ?: style.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (riskLevel == RiskLevel.CRITICAL) FontWeight.ExtraBold else FontWeight.Bold,
                color = style.fg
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

private data class PillStyle(
    val bg: Color,
    val fg: Color,
    val borderColor: Color,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
