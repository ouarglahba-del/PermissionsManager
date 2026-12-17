package com.example.scanner

import android.graphics.drawable.Drawable

enum class RiskLevel {
    CRITICAL,
    WARNING,
    SAFE
}

enum class InstallOrigin(val arabicLabel: String) {
    OFFICIAL_STORE("المتجر الرسمي"),
    SIDELOADED_APK("تثبيت من خارج المتجر"),
    SYSTEM("تطبيق نظام"),
    UNKNOWN("مصدر غير معروف")
}

enum class SignalActionType {
    ACCESSIBILITY_SETTINGS,
    DEVICE_ADMIN_SETTINGS,
    NOTIFICATION_LISTENER_SETTINGS,
    APP_DETAILS_SETTINGS
}

data class RiskSignal(
    val id: String,
    val title: String,
    val simpleExplanation: String,
    val weight: Int,
    val actionType: SignalActionType
)

data class ScannedAppInfo(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val icon: Drawable?,
    val installOrigin: InstallOrigin,
    val isSystemApp: Boolean,
    val isWhitelisted: Boolean,
    val isUserTrusted: Boolean,
    val hasAccessibilityEnabled: Boolean,
    val hasDeviceAdminEnabled: Boolean,
    val hasNotificationListenerEnabled: Boolean,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val primarySummary: String,
    val signals: List<RiskSignal>,
    val translatedPermissions: List<TranslatedPermission>,
    val topPermissionLabels: List<String>,
    val matchingFilters: Set<PermissionFilter>,
    val matchingGrantedFilters: Set<PermissionFilter> = matchingFilters
)

data class ScanResultSummary(
    val apps: List<ScannedAppInfo>,
    val criticalCount: Int,
    val warningCount: Int,
    val safeCount: Int,
    val scannedAtMillis: Long
)
