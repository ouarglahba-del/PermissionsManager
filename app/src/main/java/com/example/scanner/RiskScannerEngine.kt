package com.example.scanner

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.example.ui.i18n.AppLanguage

class RiskScannerEngine(private val context: Context) {

    private val officialStorePackages = setOf(
        "com.android.vending",                  // Google Play Store
        "com.sec.android.app.samsungapps",      // Samsung Galaxy Store
        "com.huawei.appmarket",                 // Huawei AppGallery
        "com.xiaomi.market",                    // Xiaomi GetApps
        "com.oppo.market",                      // OPPO App Market
        "com.heytap.market",                    // HeyTap / Realme / OnePlus
        "com.vivo.appstore",                    // Vivo App Store
        "com.amazon.venezia"                    // Amazon Appstore
    )

    private val builtInWhitelistPackages = setOf(
        "com.google.android.marvin.talkback",
        "com.samsung.android.accessibility.talkback",
        "com.android.talkback",
        "com.google.android.accessibility.switchaccess",
        "com.google.android.apps.accessibility.voiceaccess",
        "com.google.android.gms",
        "com.android.vending",
        "com.google.android.googlequicksearchbox",
        "com.google.android.inputmethod.latin",
        "com.samsung.android.honeyboard",
        "com.whatsapp"
    )

    private val whitelistedPrefixes = listOf(
        "com.google.android.",
        "com.android.",
        "com.samsung.android.",
        "com.sec.android.",
        "com.miui.",
        "com.xiaomi.",
        "com.huawei.",
        "com.oppo.",
        "com.coloros."
    )

    @Suppress("DEPRECATION")
    fun scanInstalledApps(
        userTrustedPackages: Set<String>,
        language: AppLanguage = AppLanguage.ARABIC
    ): ScanResultSummary {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager

        val enabledAccessibilityPkgs = getEnabledAccessibilityPackages()
        val installedAccessibilityPkgs = getInstalledAccessibilityPackages()
        val activeDeviceAdminPkgs = getActiveDeviceAdminPackages()
        val enabledNotifListenerPkgs = getEnabledNotificationListenerPackages()

        val discoveredPackages = discoverVisiblePackages(
            pm = pm,
            enabledAccessibilityPkgs = enabledAccessibilityPkgs + installedAccessibilityPkgs,
            activeDeviceAdminPkgs = activeDeviceAdminPkgs,
            enabledNotifListenerPkgs = enabledNotifListenerPkgs
        )

        val scannedList = mutableListOf<ScannedAppInfo>()

        for (pkg in discoveredPackages) {
            if (pkg == selfPkg) continue

            val appInfo = runCatching {
                pm.getApplicationInfo(pkg, 0)
            }.getOrNull() ?: continue

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            val hasAccessibility = pkg in enabledAccessibilityPkgs
            val hasDeviceAdmin = pkg in activeDeviceAdminPkgs
            val hasNotifListener = pkg in enabledNotifListenerPkgs

            if (isSystem && !isUpdatedSystem && !hasAccessibility && !hasDeviceAdmin && !hasNotifListener) {
                continue
            }

            val pkgInfo = runCatching {
                pm.getPackageInfo(
                    pkg,
                    PackageManager.GET_PERMISSIONS or PackageManager.GET_RECEIVERS or PackageManager.GET_SERVICES
                )
            }.getOrElse {
                runCatching { pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS) }.getOrNull()
            } ?: continue

            val appName = runCatching {
                pm.getApplicationLabel(appInfo).toString().trim().ifEmpty { pkg }
            }.getOrDefault(pkg)

            val icon = runCatching { pm.getApplicationIcon(appInfo) }.getOrNull()
            val installerPkg = resolveInstallerPackage(pm, pkg)
            val installOrigin = classifyInstallOrigin(isSystem, isUpdatedSystem, installerPkg)

            val rawPermissions = pkgInfo.requestedPermissions?.toList().orEmpty()
            val flags = pkgInfo.requestedPermissionsFlags

            val hasAccessibilityDeclared = hasAccessibility ||
                pkg in installedAccessibilityPkgs ||
                PermissionCatalog.PSEUDO_ACCESSIBILITY in rawPermissions ||
                pkgInfo.services?.any { it.permission == PermissionCatalog.PSEUDO_ACCESSIBILITY } == true
            val hasDeviceAdminDeclared = hasDeviceAdmin ||
                PermissionCatalog.PSEUDO_DEVICE_ADMIN in rawPermissions ||
                pkgInfo.receivers?.any { it.permission == PermissionCatalog.PSEUDO_DEVICE_ADMIN } == true
            val hasNotifListenerDeclared = hasNotifListener ||
                PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER in rawPermissions ||
                pkgInfo.services?.any { it.permission == PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER } == true

            val grantStates = rawPermissions.mapIndexed { index, rawPerm ->
                val flagGranted = flags != null &&
                    index < flags.size &&
                    (flags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0

                resolveGrantState(
                    appOpsManager = appOpsManager,
                    uid = appInfo.uid,
                    packageName = pkg,
                    rawPermission = rawPerm,
                    flagGranted = flagGranted
                )
            }

            val translatedPermissions = PermissionCatalog.buildAppPermissions(
                requestedPermissions = rawPermissions,
                grantStates = grantStates,
                hasAccessibilityEnabled = hasAccessibility,
                hasDeviceAdminEnabled = hasDeviceAdmin,
                hasNotificationListenerEnabled = hasNotifListener,
                hasAccessibilityDeclared = hasAccessibilityDeclared,
                hasDeviceAdminDeclared = hasDeviceAdminDeclared,
                hasNotificationListenerDeclared = hasNotifListenerDeclared,
                language = language
            )

            val overlayState = translatedPermissions.firstOrNull {
                it.rawName == "android.permission.SYSTEM_ALERT_WINDOW"
            }?.grantState
            val hasOverlay = overlayState != null
            val hasOverlayGranted = overlayState == PermissionGrantState.GRANTED

            val hasSms = translatedPermissions.any {
                (it.rawName == "android.permission.RECEIVE_SMS" ||
                    it.rawName == "android.permission.READ_SMS" ||
                    it.rawName == "android.permission.SEND_SMS") &&
                    it.isGranted
            }
            val hasSmsDeclared = "android.permission.RECEIVE_SMS" in rawPermissions ||
                "android.permission.READ_SMS" in rawPermissions ||
                "android.permission.SEND_SMS" in rawPermissions

            val installState = translatedPermissions.firstOrNull {
                it.rawName == "android.permission.REQUEST_INSTALL_PACKAGES"
            }?.grantState
            val hasInstallPackages = installState != null

            val hasBackgroundLocation = translatedPermissions.any {
                it.rawName == "android.permission.ACCESS_BACKGROUND_LOCATION" && it.isGranted
            }
            val hasCameraOrMic = "android.permission.CAMERA" in rawPermissions ||
                "android.permission.RECORD_AUDIO" in rawPermissions

            val isBuiltInWhitelisted = isSystemWhitelisted(pkg, isSystem, installOrigin)
            val isUserTrusted = pkg in userTrustedPackages
            val isWhitelisted = isBuiltInWhitelisted || isUserTrusted

            val hasHomoglyph = HomoglyphNormalizer.containsHomoglyphAttack(appName)
            val matchesProtectedName = HomoglyphNormalizer.matchesProtectedSystemOrBankName(appName)
            val isImpersonating = !isSystem && installOrigin != InstallOrigin.OFFICIAL_STORE &&
                (hasHomoglyph || matchesProtectedName)
            val isStreamingLure = !isSystem && HomoglyphNormalizer.matchesStreamingLureName(appName)

            val evaluation = evaluateRisk(
                language = language,
                installOrigin = installOrigin,
                isWhitelisted = isWhitelisted,
                isUserTrusted = isUserTrusted,
                hasAccessibility = hasAccessibility,
                hasAccessibilityDeclared = hasAccessibilityDeclared,
                hasDeviceAdmin = hasDeviceAdmin,
                hasNotifListener = hasNotifListener,
                hasOverlay = hasOverlay,
                hasOverlayGranted = hasOverlayGranted,
                hasSms = hasSms,
                hasSmsDeclared = hasSmsDeclared,
                hasInstallPackages = hasInstallPackages,
                hasBackgroundLocation = hasBackgroundLocation,
                hasCameraOrMic = hasCameraOrMic,
                hasHomoglyph = hasHomoglyph,
                isImpersonating = isImpersonating,
                isStreamingLure = isStreamingLure
            )
            val signals = evaluation.signals
            val score = evaluation.riskScore
            val riskLevel = evaluation.riskLevel
            val primarySummary = evaluation.primarySummary

            val topPermissionLabels = translatedPermissions
                .filter { it.severity != PermissionSeverity.NORMAL }
                .ifEmpty { translatedPermissions }
                .take(4)
                .map { it.arabicTitle }

            val matchingAllFilters = PermissionCatalog.computeMatchingFilters(
                permissions = translatedPermissions,
                riskLevel = riskLevel,
                installOrigin = installOrigin,
                hasAccessibilityEnabled = hasAccessibility,
                hasDeviceAdminEnabled = hasDeviceAdmin,
                hasNotificationListenerEnabled = hasNotifListener,
                onlyGranted = false
            )

            val matchingGrantedFilters = PermissionCatalog.computeMatchingFilters(
                permissions = translatedPermissions,
                riskLevel = riskLevel,
                installOrigin = installOrigin,
                hasAccessibilityEnabled = hasAccessibility,
                hasDeviceAdminEnabled = hasDeviceAdmin,
                hasNotificationListenerEnabled = hasNotifListener,
                onlyGranted = true
            )

            scannedList += ScannedAppInfo(
                packageName = pkg,
                appName = appName,
                versionName = pkgInfo.versionName ?: "1.0",
                icon = icon,
                installOrigin = installOrigin,
                isSystemApp = isSystem,
                isWhitelisted = isWhitelisted,
                isUserTrusted = isUserTrusted,
                hasAccessibilityEnabled = hasAccessibility,
                hasDeviceAdminEnabled = hasDeviceAdmin,
                hasNotificationListenerEnabled = hasNotifListener,
                riskScore = if (isWhitelisted) 0 else score.coerceAtMost(100),
                riskLevel = riskLevel,
                primarySummary = primarySummary,
                signals = signals.sortedByDescending { it.weight },
                translatedPermissions = translatedPermissions,
                topPermissionLabels = topPermissionLabels,
                matchingFilters = matchingAllFilters,
                matchingGrantedFilters = matchingGrantedFilters
            )
        }

        val sorted = scannedList.sortedWith(
            compareBy<ScannedAppInfo> {
                when (it.riskLevel) {
                    RiskLevel.CRITICAL -> 0
                    RiskLevel.WARNING -> 1
                    RiskLevel.SAFE -> 2
                }
            }.thenByDescending { it.riskScore }
                .thenByDescending { it.translatedPermissions.count { p -> p.isGranted && p.severity != PermissionSeverity.NORMAL } }
                .thenBy { it.appName }
        )

        return ScanResultSummary(
            apps = sorted,
            criticalCount = sorted.count { it.riskLevel == RiskLevel.CRITICAL },
            warningCount = sorted.count { it.riskLevel == RiskLevel.WARNING },
            safeCount = sorted.count { it.riskLevel == RiskLevel.SAFE },
            scannedAtMillis = System.currentTimeMillis()
        )
    }

    /**
     * Resolves accurate grant state:
     * - Special AppOps permissions (like SYSTEM_ALERT_WINDOW, REQUEST_INSTALL_PACKAGES, WRITE_SETTINGS)
     *   report misleading REQUESTED_PERMISSION_GRANTED flags in PackageManager even when toggled OFF in AppOps.
     * - We attempt AppOpsManager check first; if Android restricts inspecting other apps' AppOps
     *   (SecurityException), we report SPECIAL_UNVERIFIED instead of falsely claiming GRANTED.
     */
    @Suppress("DEPRECATION")
    private fun resolveGrantState(
        appOpsManager: AppOpsManager?,
        uid: Int,
        packageName: String,
        rawPermission: String,
        flagGranted: Boolean
    ): PermissionGrantState {
        val opStr = appOpForPermission(rawPermission)
        if (opStr != null) {
            if (!flagGranted) return PermissionGrantState.NOT_GRANTED
            if (appOpsManager != null) {
                val mode = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        appOpsManager.unsafeCheckOpNoThrow(opStr, uid, packageName)
                    } else {
                        appOpsManager.checkOpNoThrow(opStr, uid, packageName)
                    }
                }.getOrNull()

                if (mode != null) {
                    return when (mode) {
                        AppOpsManager.MODE_ALLOWED -> PermissionGrantState.GRANTED
                        AppOpsManager.MODE_IGNORED, AppOpsManager.MODE_ERRORED -> PermissionGrantState.NOT_GRANTED
                        else -> PermissionGrantState.SPECIAL_UNVERIFIED
                    }
                }
            }
            return PermissionGrantState.SPECIAL_UNVERIFIED
        }

        return if (flagGranted) {
            PermissionGrantState.GRANTED
        } else {
            PermissionGrantState.NOT_GRANTED
        }
    }

    private fun appOpForPermission(rawPermission: String): String? {
        return when (rawPermission) {
            "android.permission.SYSTEM_ALERT_WINDOW" -> AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW
            "android.permission.WRITE_SETTINGS" -> AppOpsManager.OPSTR_WRITE_SETTINGS
            "android.permission.PACKAGE_USAGE_STATS" -> AppOpsManager.OPSTR_GET_USAGE_STATS
            "android.permission.REQUEST_INSTALL_PACKAGES",
            "android.permission.INSTALL_PACKAGES" -> "android:request_install_packages"
            "android.permission.MANAGE_EXTERNAL_STORAGE" -> "android:manage_external_storage"
            else -> null
        }
    }

    @Suppress("DEPRECATION")
    private fun discoverVisiblePackages(
        pm: PackageManager,
        enabledAccessibilityPkgs: Set<String>,
        activeDeviceAdminPkgs: Set<String>,
        enabledNotifListenerPkgs: Set<String>
    ): Set<String> {
        val packages = linkedSetOf<String>()

        runCatching {
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            }
            resolved.forEach { info ->
                info.activityInfo?.packageName?.let { packages += it }
            }
        }

        runCatching {
            pm.getInstalledApplications(0).forEach { packages += it.packageName }
        }
        packages += enabledAccessibilityPkgs
        packages += activeDeviceAdminPkgs
        packages += enabledNotifListenerPkgs

        return packages
    }

    companion object {
        internal data class RiskEvaluation(
            val riskLevel: RiskLevel,
            val riskScore: Int,
            val primarySummary: String,
            val signals: List<RiskSignal>
        )

        internal fun evaluateRisk(
            language: AppLanguage = AppLanguage.ARABIC,
            installOrigin: InstallOrigin,
            isWhitelisted: Boolean,
            isUserTrusted: Boolean = false,
            hasAccessibility: Boolean = false,
            hasAccessibilityDeclared: Boolean = false,
            hasDeviceAdmin: Boolean = false,
            hasNotifListener: Boolean = false,
            hasOverlay: Boolean = false,
            hasOverlayGranted: Boolean = false,
            hasSms: Boolean = false,
            hasSmsDeclared: Boolean = false,
            hasInstallPackages: Boolean = false,
            hasBackgroundLocation: Boolean = false,
            hasCameraOrMic: Boolean = false,
            hasHomoglyph: Boolean = false,
            isImpersonating: Boolean = false,
            isStreamingLure: Boolean = false
        ): RiskEvaluation {
            val signals = mutableListOf<RiskSignal>()
            var score = 0

            if (hasAccessibility && !isWhitelisted) {
                score += 80
                signals += localizedSignal(
                    id = "accessibility_enabled",
                    weight = 80,
                    actionType = SignalActionType.ACCESSIBILITY_SETTINGS,
                    language = language
                )
            } else if (hasAccessibilityDeclared && !isWhitelisted) {
                score += 35
                signals += localizedSignal(
                    id = "accessibility_declared",
                    weight = 35,
                    actionType = SignalActionType.ACCESSIBILITY_SETTINGS,
                    language = language
                )
            }

            if (hasDeviceAdmin && !isWhitelisted) {
                score += 70
                signals += localizedSignal(
                    id = "device_admin",
                    weight = 70,
                    actionType = SignalActionType.DEVICE_ADMIN_SETTINGS,
                    language = language
                )
            }

            if (hasNotifListener && !isWhitelisted) {
                score += 35
                signals += localizedSignal(
                    id = "notification_listener",
                    weight = 35,
                    actionType = SignalActionType.NOTIFICATION_LISTENER_SETTINGS,
                    language = language
                )
            }

            if (installOrigin == InstallOrigin.SIDELOADED_APK && !isWhitelisted) {
                score += 20
                signals += localizedSignal(
                    id = "sideloaded_apk",
                    weight = 20,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if (isImpersonating && !isWhitelisted) {
                score += 35
                signals += localizedSignal(
                    id = if (hasHomoglyph) "system_impersonation_homoglyph" else "system_impersonation_name",
                    weight = 35,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if ((hasOverlayGranted || (hasOverlay && installOrigin == InstallOrigin.SIDELOADED_APK)) && !isWhitelisted) {
                val weight = if (hasOverlayGranted) 20 else 10
                score += weight
                signals += localizedSignal(
                    id = if (hasOverlayGranted) "overlay_window_granted" else "overlay_window_requested",
                    weight = weight,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if ((hasSms || (hasSmsDeclared && installOrigin == InstallOrigin.SIDELOADED_APK)) && !isWhitelisted) {
                val weight = if (hasSms) 20 else 10
                score += weight
                signals += localizedSignal(
                    id = if (hasSms) "sms_read_granted" else "sms_read_requested",
                    weight = weight,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if (hasInstallPackages && installOrigin == InstallOrigin.SIDELOADED_APK && !isWhitelisted) {
                score += 12
                signals += localizedSignal(
                    id = "install_packages",
                    weight = 12,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if (hasBackgroundLocation && !isWhitelisted) {
                score += 10
                signals += localizedSignal(
                    id = "background_location",
                    weight = 10,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            if (isStreamingLure && (hasAccessibility || hasOverlay || hasInstallPackages || hasCameraOrMic) && !isWhitelisted) {
                score += 20
                signals += localizedSignal(
                    id = "streaming_lure_combo",
                    weight = 20,
                    actionType = SignalActionType.APP_DETAILS_SETTINGS,
                    language = language
                )
            }

            val redAlertCombo = !isWhitelisted && (
                hasAccessibility ||
                    hasDeviceAdmin ||
                    score >= 65
                )

            val riskLevel = when {
                isWhitelisted -> RiskLevel.SAFE
                redAlertCombo -> RiskLevel.CRITICAL
                score >= 25 || (signals.isNotEmpty() && (hasAccessibility || hasAccessibilityDeclared || hasDeviceAdmin || hasNotifListener || isImpersonating)) -> RiskLevel.WARNING
                else -> RiskLevel.SAFE
            }

            val primarySummary = buildLocalizedSummary(
                language = language,
                riskLevel = riskLevel,
                isUserTrusted = isUserTrusted,
                isWhitelisted = isWhitelisted,
                installOrigin = installOrigin,
                hasAccessibility = hasAccessibility,
                hasAccessibilityDeclared = hasAccessibilityDeclared,
                hasDeviceAdmin = hasDeviceAdmin,
                hasNotifListener = hasNotifListener,
                isImpersonating = isImpersonating,
                isStreamingLure = isStreamingLure,
                hasOverlay = hasOverlayGranted,
                hasSms = hasSms
            )

            return RiskEvaluation(
                riskLevel = riskLevel,
                riskScore = if (isWhitelisted) 0 else score.coerceAtMost(100),
                primarySummary = primarySummary,
                signals = signals.sortedByDescending { it.weight }
            )
        }

        private fun localizedSignal(
            id: String,
            weight: Int,
            actionType: SignalActionType,
            language: AppLanguage
        ): RiskSignal {
            val (title, body) = when (id) {
                "accessibility_enabled" -> when (language) {
                    AppLanguage.ARABIC -> "خطر جداً: يمتلك صلاحية التحكم بشاشة الهاتف" to "تتيح هذه الصلاحية للتطبيق قراءة كل ما يظهر على شاشتك، الضغط على الأزرار، والتحكم بالهاتف عن بُعد نيابةً عنك وسرقة حساباتك. هذا التطبيق خطر جداً ما لم تكن على ثقة تامة به."
                    AppLanguage.ENGLISH -> "Very dangerous: holds Phone Screen Control" to "Allows reading everything on your screen, tapping buttons, and controlling your phone remotely to steal accounts. Very dangerous unless you completely trust this app."
                    AppLanguage.FRENCH -> "Très dangereux : contrôle de l'écran actif" to "Permet de lire tout l'écran, d'appuyer sur les boutons et de contrôler le téléphone à distance. Très dangereux sauf confiance totale dans cette appli."
                }
                "accessibility_declared" -> when (language) {
                    AppLanguage.ARABIC -> "يطلب صلاحية التحكم بالشاشة عن بُعد (غير مفعّلة حالياً)" to "هذا التطبيق يتضمن صلاحية التحكم بالشاشة؛ ورغم أنها غير ممنوحة له الآن، إلا أنها تتيح قراءة شاشتك والتحكم بالهاتف عن بُعد إذا سمحتَ له بها. خطر جداً ما لم تكن على ثقة تامة بالتطبيق."
                    AppLanguage.ENGLISH -> "Requests Phone Screen Control (not active now)" to "Declares Phone Screen Control access. Although not granted right now, allowing it lets the app read your screen and control your phone remotely. Very dangerous unless completely trusted."
                    AppLanguage.FRENCH -> "Demande le contrôle de l'écran (inactif)" to "Déclare le contrôle de l'écran. Bien qu'inactif actuellement, l'activer permet de lire l'écran et contrôler l'appareil à distance."
                }
                "device_admin" -> when (language) {
                    AppLanguage.ARABIC -> "يمتلك صلاحية مدير الهاتف" to "يصعب حذف هذا التطبيق لأن لديه صلاحيات إدارية متقدمة على هاتفك."
                    AppLanguage.ENGLISH -> "Holds Device Admin control" to "Harder to uninstall because it has elevated device admin rights."
                    AppLanguage.FRENCH -> "Administrateur de l'appareil" to "Difficile à supprimer car il possède des droits administrateur."
                }
                "notification_listener" -> when (language) {
                    AppLanguage.ARABIC -> "يقرأ جميع إشعارات الهاتف" to "يستطيع التقاط رموز التحقق السرية والرسائل الواردة في الإشعارات."
                    AppLanguage.ENGLISH -> "Reads all phone notifications" to "Can capture private OTP verification codes and incoming alerts."
                    AppLanguage.FRENCH -> "Lit toutes les notifications" to "Peut capter les codes secrets et messages reçus."
                }
                "sideloaded_apk" -> when (language) {
                    AppLanguage.ARABIC -> "مثبّت من خارج المتجر الرسمي" to "لم يمر هذا التطبيق بفحص الأمان في المتجر الرسمي وقد يكون ملفاً معدّلاً."
                    AppLanguage.ENGLISH -> "Installed outside official store" to "Did not go through official store safety checks and may be modified."
                    AppLanguage.FRENCH -> "Installé hors boutique officielle" to "N'a pas passé les contrôles de sécurité d'une boutique officielle."
                }
                "system_impersonation_homoglyph" -> when (language) {
                    AppLanguage.ARABIC -> "اسم التطبيق يستخدم حروفاً خادعة لانتحال اسم معروف" to "تتنكر بعض التطبيقات الخبيثة بأسماء مثل تحديث النظام أو خدمات الدفع لتضليل المستخدم."
                    AppLanguage.ENGLISH -> "Name uses deceptive look-alike letters" to "Some malicious apps mimic system updates or payment services to trick users."
                    AppLanguage.FRENCH -> "Nom utilisant des caractères trompeurs" to "Certaines applis malveillantes imitent des noms officiels pour tromper."
                }
                "system_impersonation_name" -> when (language) {
                    AppLanguage.ARABIC -> "اسم التطبيق يشبه تطبيقات النظام أو الخدمات المالية" to "تتنكر بعض التطبيقات الخبيثة بأسماء مثل تحديث النظام أو خدمات الدفع لتضليل المستخدم."
                    AppLanguage.ENGLISH -> "Name resembles system or payment apps" to "Some malicious apps mimic system updates or payment services to trick users."
                    AppLanguage.FRENCH -> "Nom similaire aux applis système ou bancaires" to "Certaines applis imitent des services système ou financiers."
                }
                "overlay_window_granted" -> when (language) {
                    AppLanguage.ARABIC -> "مسموح له بالظهور فوق التطبيقات" to "يمكنه عرض شاشة دخول مزيفة فوق التطبيقات البنكية لسرقة كلمة المرور."
                    AppLanguage.ENGLISH -> "Allowed to display over other apps" to "Can show fake login overlays above banking apps to steal passwords."
                    AppLanguage.FRENCH -> "Autorisé à se superposer aux applis" to "Peut afficher un faux écran sur vos applis bancaires."
                }
                "overlay_window_requested" -> when (language) {
                    AppLanguage.ARABIC -> "يطلب الظهور فوق التطبيقات الأخرى" to "يمكنه عرض شاشة دخول مزيفة فوق التطبيقات البنكية لسرقة كلمة المرور."
                    AppLanguage.ENGLISH -> "Requests display over other apps" to "Requests permission to draw overlays above other apps."
                    AppLanguage.FRENCH -> "Demande la superposition d'écran" to "Demande à afficher des fenêtres par-dessus d'autres applis."
                }
                "sms_read_granted" -> when (language) {
                    AppLanguage.ARABIC -> "مسموح له بقراءة الرسائل القصيرة (SMS)" to "قد يستغل هذه الصلاحية لقراءة رموز التأكيد البنكية المرسلة لهاتفك."
                    AppLanguage.ENGLISH -> "Allowed to read SMS messages" to "Can read incoming SMS messages including bank confirmation codes."
                    AppLanguage.FRENCH -> "Autorisé à lire les SMS" to "Peut lire vos SMS dont les codes de validation bancaires."
                }
                "sms_read_requested" -> when (language) {
                    AppLanguage.ARABIC -> "يطلب صلاحية الرسائل القصيرة (SMS)" to "قد يستغل هذه الصلاحية لقراءة رموز التأكيد البنكية المرسلة لهاتفك."
                    AppLanguage.ENGLISH -> "Requests SMS permission" to "Requests access to read or receive text messages."
                    AppLanguage.FRENCH -> "Demande l'accès aux SMS" to "Demande à lire ou recevoir vos messages SMS."
                }
                "install_packages" -> when (language) {
                    AppLanguage.ARABIC -> "يطلب تثبيت تطبيقات أخرى" to "تُستخدم هذه الصلاحية أحياناً لتنزيل برامج ضارة إضافية."
                    AppLanguage.ENGLISH -> "Requests installing extra apps" to "Sometimes used to sideload additional unwanted apps."
                    AppLanguage.FRENCH -> "Demande à installer d'autres applis" to "Parfois utilisé pour installer des programmes supplémentaires."
                }
                "background_location" -> when (language) {
                    AppLanguage.ARABIC -> "مسموح له بتتبع الموقع في الخلفية" to "يرصد موقعك الجغرافي حتى عندما لا تستخدم التطبيق."
                    AppLanguage.ENGLISH -> "Background location tracking active" to "Monitors your physical location even when the app is closed."
                    AppLanguage.FRENCH -> "Suivi de position en arrière-plan" to "Suit votre position même quand l'appli est fermée."
                }
                else -> when (language) {
                    AppLanguage.ARABIC -> "تطبيق بث/أفلام يطلب صلاحيات حساسة" to "تطبيقات البث والأفلام لا تحتاج أبداً لصلاحيات التحكم بالشاشة أو تثبيت تطبيقات."
                    AppLanguage.ENGLISH -> "Streaming app requesting sensitive access" to "Video/streaming apps never need screen control or app-install access."
                    AppLanguage.FRENCH -> "Appli streaming demandant des accès sensibles" to "Une appli vidéo n'a jamais besoin du contrôle d'écran ou d'installation."
                }
            }
            return RiskSignal(
                id = id,
                title = title,
                simpleExplanation = body,
                weight = weight,
                actionType = actionType
            )
        }

        private fun buildLocalizedSummary(
            language: AppLanguage,
            riskLevel: RiskLevel,
            isUserTrusted: Boolean,
            isWhitelisted: Boolean,
            installOrigin: InstallOrigin,
            hasAccessibility: Boolean,
            hasAccessibilityDeclared: Boolean,
            hasDeviceAdmin: Boolean,
            hasNotifListener: Boolean,
            isImpersonating: Boolean,
            isStreamingLure: Boolean,
            hasOverlay: Boolean,
            hasSms: Boolean
        ): String {
            if (isUserTrusted) {
                return when (language) {
                    AppLanguage.ARABIC -> "أضفت هذا التطبيق إلى قائمتك الموثوقة."
                    AppLanguage.ENGLISH -> "You marked this app as trusted."
                    AppLanguage.FRENCH -> "Vous avez ajouté cette appli à vos applis fiables."
                }
            }
            if (isWhitelisted) {
                return when (language) {
                    AppLanguage.ARABIC -> "تطبيق نظام أو تطبيق موثوق."
                    AppLanguage.ENGLISH -> "System or trusted reputable app."
                    AppLanguage.FRENCH -> "Appli système ou reconnue fiable."
                }
            }

            return when (language) {
                AppLanguage.ARABIC -> when (riskLevel) {
                    RiskLevel.CRITICAL -> when {
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility && isImpersonating ->
                            "خطر مرتفع جداً: تطبيق خارجي ينتحل اسماً رسمياً ويملك التحكم بشاشتك عن بُعد؛ خطر جداً إن لم تكن على ثقة تامة به."
                        isStreamingLure && hasAccessibility ->
                            "خطر مرتفع جداً: تطبيق بث يمتلك التحكم بالشاشة عن بُعد (احتيال شائع)؛ خطر جداً إن لم تكن على ثقة تامة به."
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility ->
                            "خطر مرتفع جداً: تطبيق من خارج المتجر يتحكم بشاشتك وهاتفك عن بُعد؛ خطر جداً إن لم تكن على ثقة تامة به."
                        hasAccessibility ->
                            "خطر مرتفع جداً: يتيح التحكم بالشاشة والهاتف عن بُعد (قراءة الشاشة والضغط نيابةً عنك)؛ خطر جداً إن لم تكن على ثقة تامة به."
                        hasDeviceAdmin && installOrigin == InstallOrigin.SIDELOADED_APK ->
                            "خطر مرتفع: تطبيق خارجي يمتلك صلاحية مدير الهاتف ويصعب حذفه."
                        hasDeviceAdmin ->
                            "خطر مرتفع: يمتلك هذا التطبيق صلاحية مدير الهاتف ويمكنه قفل جهازك أو منع حذفه."
                        else ->
                            "خطر مرتفع: يجمع هذا التطبيق عدة صلاحيات حساسة قد تهدد حساباتك."
                    }
                    RiskLevel.WARNING -> when {
                        hasAccessibility -> "تنبيه: هذا التطبيق يمتلك صلاحية التحكم بالشاشة؛ تأكد أنك فعّلتها له عن قصد."
                        hasAccessibilityDeclared -> "تنبيه: يطلب صلاحية التحكم بالشاشة عن بُعد (غير ممنوحة الآن)؛ لا تسمح بها إلا إذا كنت على ثقة تامة بالتطبيق."
                        hasDeviceAdmin -> "تنبيه: هذا التطبيق مفعّل كمدير للهاتف؛ عطّل الصلاحية إن لم تكن تستخدمها."
                        hasNotifListener -> "تنبيه: يقرأ إشعاراتك ويمكنه رؤية رموز التحقق السرية الواردة."
                        isImpersonating -> "تنبيه: يحمل اسماً يشبه تطبيقات النظام أو الخدمات المالية وهو من خارج المتجر."
                        isStreamingLure -> "تنبيه: تطبيق بث يطلب صلاحيات حساسة غير مبررة."
                        hasOverlay && hasSms -> "تنبيه: مسموح له بالظهور فوق التطبيقات وقراءة الرسائل القصيرة معاً."
                        installOrigin == InstallOrigin.SIDELOADED_APK -> "مثبّت من خارج المتجر الرسمي ويطلب صلاحيات تستحق المراجعة."
                        else -> "يحتوي على صلاحيات حساسة تستحق المراجعة."
                    }
                    RiskLevel.SAFE -> when (installOrigin) {
                        InstallOrigin.SIDELOADED_APK -> "مثبّت من خارج المتجر، لكنه لا يملك صلاحيات تحكم خطرة حالياً."
                        InstallOrigin.OFFICIAL_STORE -> "مثبّت من متجر رسمي ولا يظهر مؤشرات خطر."
                        else -> "لا توجد إشارات خطورة نشطة على هذا التطبيق."
                    }
                }
                AppLanguage.ENGLISH -> when (riskLevel) {
                    RiskLevel.CRITICAL -> when {
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility && isImpersonating ->
                            "Very high risk: outside-store app imitating an official name with remote screen control; very dangerous unless completely trusted."
                        isStreamingLure && hasAccessibility ->
                            "Very high risk: streaming app holding Screen Control (common fraud); very dangerous unless completely trusted."
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility ->
                            "Very high risk: sideloaded app able to read and remotely control your screen; very dangerous unless completely trusted."
                        hasAccessibility ->
                            "Very high risk: allows reading your screen, tapping buttons, and remote control; very dangerous unless you completely trust this app."
                        hasDeviceAdmin && installOrigin == InstallOrigin.SIDELOADED_APK ->
                            "High risk: sideloaded app with Device Admin access that resists uninstall."
                        hasDeviceAdmin ->
                            "High risk: this app holds Device Admin rights and can lock your phone or resist uninstall."
                        else ->
                            "High risk: combines several sensitive permissions that require your attention."
                    }
                    RiskLevel.WARNING -> when {
                        hasAccessibility -> "Notice: holds Screen Control access; ensure you turned it on intentionally."
                        hasAccessibilityDeclared -> "Notice: requests remote Screen Control (not granted now); only allow if you completely trust this app."
                        hasDeviceAdmin -> "Notice: active Device Admin; disable if you don't actively need it."
                        hasNotifListener -> "Notice: reads notifications and can see incoming verification codes."
                        isImpersonating -> "Notice: outside-store app whose name mimics system or financial apps."
                        isStreamingLure -> "Notice: streaming app requesting unusual sensitive permissions."
                        hasOverlay && hasSms -> "Notice: allowed to display over apps and read SMS together."
                        installOrigin == InstallOrigin.SIDELOADED_APK -> "Installed outside official store and requests permissions worth checking."
                        else -> "Holds sensitive permissions worth reviewing."
                    }
                    RiskLevel.SAFE -> when (installOrigin) {
                        InstallOrigin.SIDELOADED_APK -> "Installed outside store, but currently holds no dangerous control access."
                        InstallOrigin.OFFICIAL_STORE -> "Installed from an official store with no active risk signals."
                        else -> "No active risk signals found for this app."
                    }
                }
                AppLanguage.FRENCH -> when (riskLevel) {
                    RiskLevel.CRITICAL -> when {
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility && isImpersonating ->
                            "Risque très élevé : appli hors boutique imitant un nom officiel avec contrôle d'écran ; très dangereux sauf confiance totale."
                        isStreamingLure && hasAccessibility ->
                            "Risque très élevé : appli streaming ayant le contrôle d'écran ; très dangereux sauf confiance totale."
                        installOrigin == InstallOrigin.SIDELOADED_APK && hasAccessibility ->
                            "Risque très élevé : appli hors boutique contrôlant votre écran à distance ; très dangereux sauf confiance totale."
                        hasAccessibility ->
                            "Risque très élevé : permet de lire l'écran, d'appuyer à votre place et de contrôler à distance ; très dangereux sauf confiance totale."
                        hasDeviceAdmin && installOrigin == InstallOrigin.SIDELOADED_APK ->
                            "Risque élevé : appli hors boutique administrateur difficile à désinstaller."
                        hasDeviceAdmin ->
                            "Risque élevé : cette appli possède les droits administrateur et peut verrouiller l'appareil ou bloquer sa suppression."
                        else ->
                            "Risque élevé : combine plusieurs accès sensibles nécessitant votre attention."
                    }
                    RiskLevel.WARNING -> when {
                        hasAccessibility -> "Attention : contrôle d'écran actif ; vérifiez que c'est volontaire."
                        hasAccessibilityDeclared -> "Attention : demande le contrôle de l'écran (non accordé) ; n'autorisez qu'en cas de confiance totale."
                        hasDeviceAdmin -> "Attention : administrateur actif ; désactivez si inutile."
                        hasNotifListener -> "Attention : lit vos notifications et codes secrets entrants."
                        isImpersonating -> "Attention : appli hors boutique au nom proche d'un service officiel."
                        isStreamingLure -> "Attention : appli vidéo demandant des accès sensibles inhabituels."
                        hasOverlay && hasSms -> "Attention : superposition d'écran et lecture SMS actives ensemble."
                        installOrigin == InstallOrigin.SIDELOADED_APK -> "Installée hors boutique et demande des accès à vérifier."
                        else -> "Contient des accès sensibles à vérifier."
                    }
                    RiskLevel.SAFE -> when (installOrigin) {
                        InstallOrigin.SIDELOADED_APK -> "Installée hors boutique, mais sans accès de contrôle critique actif."
                        InstallOrigin.OFFICIAL_STORE -> "Installée depuis une boutique officielle sans signal de risque."
                        else -> "Aucun signal de risque actif détecté."
                    }
                }
            }
        }
    }

    private fun getEnabledAccessibilityPackages(): Set<String> {
        return try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
                ?: return emptySet()
            val list = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            list.mapNotNull { it.resolveInfo?.serviceInfo?.packageName }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledAccessibilityPackages(): Set<String> {
        val packages = linkedSetOf<String>()
        runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            am?.installedAccessibilityServiceList?.forEach { info ->
                info.resolveInfo?.serviceInfo?.packageName?.let { packages += it }
            }
        }
        runCatching {
            val pm = context.packageManager
            val intent = Intent("android.accessibilityservice.AccessibilityService")
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                pm.queryIntentServices(intent, PackageManager.MATCH_ALL)
            }
            resolved.forEach { info ->
                info.serviceInfo?.packageName?.let { packages += it }
            }
        }
        return packages
    }

    private fun getActiveDeviceAdminPackages(): Set<String> {
        return try {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
                ?: return emptySet()
            val admins: List<ComponentName> = dpm.activeAdmins.orEmpty()
            admins.map { it.packageName }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun getEnabledNotificationListenerPackages(): Set<String> {
        return try {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return emptySet()
            flat.split(":")
                .mapNotNull { ComponentName.unflattenFromString(it)?.packageName }
                .toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveInstallerPackage(pm: PackageManager, packageName: String): String? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(packageName).installingPackageName
            } else {
                pm.getInstallerPackageName(packageName)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun classifyInstallOrigin(
        isSystem: Boolean,
        isUpdatedSystem: Boolean,
        installerPkg: String?
    ): InstallOrigin {
        if (isSystem && !isUpdatedSystem) return InstallOrigin.SYSTEM
        if (installerPkg != null && installerPkg in officialStorePackages) {
            return InstallOrigin.OFFICIAL_STORE
        }
        if (installerPkg == null ||
            installerPkg == "com.google.android.packageinstaller" ||
            installerPkg == "com.android.packageinstaller" ||
            installerPkg == "com.android.shell" ||
            installerPkg == "com.whatsapp" ||
            installerPkg == "org.telegram.messenger" ||
            installerPkg == "com.android.chrome"
        ) {
            return if (isSystem) InstallOrigin.SYSTEM else InstallOrigin.SIDELOADED_APK
        }
        return InstallOrigin.UNKNOWN
    }

    private fun isSystemWhitelisted(
        packageName: String,
        isSystem: Boolean,
        origin: InstallOrigin
    ): Boolean {
        if (packageName in builtInWhitelistPackages) return true
        if (isSystem && whitelistedPrefixes.any { packageName.startsWith(it) }) return true
        if (origin == InstallOrigin.OFFICIAL_STORE &&
            (packageName.startsWith("com.google.android.") || packageName.startsWith("com.samsung.android."))
        ) {
            return true
        }
        return false
    }
}
