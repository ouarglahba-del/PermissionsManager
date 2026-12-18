package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.scanner.InstallOrigin
import com.example.scanner.PermissionCatalog
import com.example.scanner.PermissionFilter
import com.example.scanner.PermissionGrantState
import com.example.scanner.PermissionLocalization
import com.example.scanner.PermissionSeverity
import com.example.scanner.ResponsibilityCategory
import com.example.scanner.RiskLevel
import com.example.scanner.RiskScannerEngine
import com.example.scanner.ScannedAppInfo
import com.example.scanner.TranslatedPermission
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import com.example.update.GithubReleaseChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `risk scanner engine runs without errors`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = RiskScannerEngine(context)
        val result = engine.scanInstalledApps(emptySet())
        assertNotNull(result)
        assertTrue(result.scannedAtMillis > 0L)
    }

    @Test
    fun `permission catalog orders critical granted permissions first and distinguishes unverified special`() {
        val permissions = PermissionCatalog.buildAppPermissions(
            requestedPermissions = listOf(
                "android.permission.INTERNET",
                "android.permission.CAMERA",
                "android.permission.READ_SMS",
                "android.permission.SYSTEM_ALERT_WINDOW"
            ),
            grantStates = listOf(
                PermissionGrantState.GRANTED,
                PermissionGrantState.NOT_GRANTED,
                PermissionGrantState.GRANTED,
                PermissionGrantState.SPECIAL_UNVERIFIED
            ),
            hasAccessibilityEnabled = true,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false
        )

        assertEquals(PermissionSeverity.CRITICAL, permissions.first().severity)
        assertEquals(PermissionGrantState.GRANTED, permissions.first().grantState)
        assertEquals(PermissionSeverity.NORMAL, permissions.last().severity)
        assertTrue(permissions.any { it.rawName == PermissionCatalog.PSEUDO_ACCESSIBILITY && it.isGranted })

        assertTrue(PermissionCatalog.hasDirectSystemToggle("android.permission.SYSTEM_ALERT_WINDOW"))
        assertTrue(PermissionCatalog.hasDirectSystemToggle("android.permission.REQUEST_INSTALL_PACKAGES"))
        assertFalse(PermissionCatalog.hasDirectSystemToggle("android.permission.CAMERA"))

        val grantedOnlyFilters = PermissionCatalog.computeMatchingFilters(
            permissions = permissions,
            riskLevel = RiskLevel.CRITICAL,
            installOrigin = InstallOrigin.SIDELOADED_APK,
            hasAccessibilityEnabled = true,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            onlyGranted = true
        )

        assertTrue(PermissionFilter.RISKY_ONLY in grantedOnlyFilters)
        assertTrue(PermissionFilter.ACCESSIBILITY in grantedOnlyFilters)
        assertTrue(PermissionFilter.SMS in grantedOnlyFilters)
        assertFalse(PermissionFilter.OVERLAY in grantedOnlyFilters)
        assertFalse(PermissionFilter.CAMERA_MIC in grantedOnlyFilters)
    }

    @Test
    fun `responsibility groups put granted and riskiest apps first`() {
        fun mockApp(
            pkg: String,
            name: String,
            riskLevel: RiskLevel,
            riskScore: Int,
            smsState: PermissionGrantState
        ): ScannedAppInfo {
            val perms = PermissionCatalog.buildAppPermissions(
                requestedPermissions = listOf("android.permission.READ_SMS"),
                grantStates = listOf(smsState),
                hasAccessibilityEnabled = false,
                hasDeviceAdminEnabled = false,
                hasNotificationListenerEnabled = false
            )
            return ScannedAppInfo(
                packageName = pkg,
                appName = name,
                versionName = "1.0",
                icon = null,
                installOrigin = InstallOrigin.SIDELOADED_APK,
                isSystemApp = false,
                isWhitelisted = false,
                isUserTrusted = false,
                hasAccessibilityEnabled = false,
                hasDeviceAdminEnabled = false,
                hasNotificationListenerEnabled = false,
                riskScore = riskScore,
                riskLevel = riskLevel,
                primarySummary = "",
                signals = emptyList(),
                translatedPermissions = perms,
                topPermissionLabels = emptyList(),
                matchingFilters = setOf(PermissionFilter.ALL, PermissionFilter.SMS)
            )
        }

        val ungrantedCritical = mockApp("com.a", "حرج غير مفعل", RiskLevel.CRITICAL, 90, PermissionGrantState.NOT_GRANTED)
        val grantedSafe = mockApp("com.b", "آمن مفعل", RiskLevel.SAFE, 10, PermissionGrantState.GRANTED)
        val grantedCritical = mockApp("com.c", "حرج مفعل", RiskLevel.CRITICAL, 85, PermissionGrantState.GRANTED)

        val groups = PermissionCatalog.buildResponsibilityGroups(
            listOf(ungrantedCritical, grantedSafe, grantedCritical)
        )
        val smsGroup = groups.first { it.category == ResponsibilityCategory.SMS }

        assertEquals(2, smsGroup.grantedCount)
        assertEquals(1, smsGroup.grantedRiskyCount)
        assertEquals(1, smsGroup.grantedSafeCount)
        assertEquals(1, smsGroup.requestedOnlyCount)
        assertEquals(
            listOf("com.c", "com.b", "com.a"),
            smsGroup.entries.map { it.app.packageName }
        )

        val cameraOnlySafe = ScannedAppInfo(
            packageName = "com.cam.safe",
            appName = "كاميرا آمنة",
            versionName = "1.0",
            icon = null,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isSystemApp = false,
            isWhitelisted = true,
            isUserTrusted = false,
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            riskScore = 0,
            riskLevel = RiskLevel.SAFE,
            primarySummary = "",
            signals = emptyList(),
            translatedPermissions = PermissionCatalog.buildAppPermissions(
                requestedPermissions = listOf("android.permission.CAMERA"),
                grantStates = listOf(PermissionGrantState.GRANTED),
                hasAccessibilityEnabled = false,
                hasDeviceAdminEnabled = false,
                hasNotificationListenerEnabled = false
            ),
            topPermissionLabels = emptyList(),
            matchingFilters = setOf(PermissionFilter.ALL, PermissionFilter.CAMERA_MIC)
        )
        val overlayRisky = ScannedAppInfo(
            packageName = "com.overlay.risky",
            appName = "تطبيق متطفل",
            versionName = "1.0",
            icon = null,
            installOrigin = InstallOrigin.SIDELOADED_APK,
            isSystemApp = false,
            isWhitelisted = false,
            isUserTrusted = false,
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            riskScore = 70,
            riskLevel = RiskLevel.CRITICAL,
            primarySummary = "",
            signals = emptyList(),
            translatedPermissions = PermissionCatalog.buildAppPermissions(
                requestedPermissions = listOf("android.permission.SYSTEM_ALERT_WINDOW"),
                grantStates = listOf(PermissionGrantState.GRANTED),
                hasAccessibilityEnabled = false,
                hasDeviceAdminEnabled = false,
                hasNotificationListenerEnabled = false
            ),
            topPermissionLabels = emptyList(),
            matchingFilters = setOf(PermissionFilter.ALL, PermissionFilter.OVERLAY)
        )

        val rankedGroups = PermissionCatalog.buildResponsibilityGroups(listOf(cameraOnlySafe, overlayRisky))
        assertEquals(ResponsibilityCategory.OVERLAY, rankedGroups.first().category)
        assertEquals(1, rankedGroups.first().grantedRiskyCount)
        assertEquals(0, rankedGroups.first().grantedSafeCount)
        val camGroup = rankedGroups.first { it.category == ResponsibilityCategory.CAMERA_MIC }
        assertEquals(0, camGroup.grantedRiskyCount)
        assertEquals(1, camGroup.grantedSafeCount)
    }

    @Test
    fun `trilingual localization switches strings, permissions, and RTL direction cleanly`() {
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.FRENCH.isRtl)

        val enStrings = stringsFor(AppLanguage.ENGLISH)
        val frStrings = stringsFor(AppLanguage.FRENCH)

        assertEquals("By Apps", enStrings.tabByApps)
        assertEquals("Par applis", frStrings.tabByApps)

        val overlayEn = PermissionCatalog.translate(
            "android.permission.SYSTEM_ALERT_WINDOW",
            PermissionGrantState.SPECIAL_UNVERIFIED,
            AppLanguage.ENGLISH
        )
        val overlayFr = PermissionCatalog.translate(
            "android.permission.SYSTEM_ALERT_WINDOW",
            PermissionGrantState.SPECIAL_UNVERIFIED,
            AppLanguage.FRENCH
        )

        assertEquals("Display Over Other Apps", overlayEn.arabicTitle)
        assertEquals("Superposition d'écran", overlayFr.arabicTitle)
        assertEquals("Check manually", PermissionLocalization.grantStateShortLabel(overlayEn.grantState, AppLanguage.ENGLISH))
        assertEquals("Vérifier", PermissionLocalization.grantStateShortLabel(overlayFr.grantState, AppLanguage.FRENCH))
    }

    @Test
    fun `ungranted device admin declaration is hidden in granted-only mode and visible when ungranted included`() {
        val perms = PermissionCatalog.buildAppPermissions(
            requestedPermissions = emptyList(),
            grantStates = emptyList(),
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            hasAccessibilityDeclared = false,
            hasDeviceAdminDeclared = true,
            hasNotificationListenerDeclared = false
        )

        val adminPerm = perms.firstOrNull { it.rawName == PermissionCatalog.PSEUDO_DEVICE_ADMIN }
        assertNotNull(adminPerm)
        assertEquals(PermissionGrantState.NOT_GRANTED, adminPerm!!.grantState)

        val grantedOnlyFilters = PermissionCatalog.computeMatchingFilters(
            permissions = perms,
            riskLevel = RiskLevel.SAFE,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            onlyGranted = true
        )
        assertFalse(PermissionFilter.DEVICE_ADMIN in grantedOnlyFilters)

        val allFilters = PermissionCatalog.computeMatchingFilters(
            permissions = perms,
            riskLevel = RiskLevel.SAFE,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            onlyGranted = false
        )
        assertTrue(PermissionFilter.DEVICE_ADMIN in allFilters)
    }

    @Test
    fun `granted device admin classifies app as critical even from official store`() {
        val grantedOfficial = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = false,
            hasDeviceAdmin = true
        )
        assertEquals(RiskLevel.CRITICAL, grantedOfficial.riskLevel)
        assertTrue(grantedOfficial.riskScore >= 70)
        assertTrue(grantedOfficial.primarySummary.contains("مدير الهاتف"))

        val grantedSideloaded = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.SIDELOADED_APK,
            isWhitelisted = false,
            hasDeviceAdmin = true
        )
        assertEquals(RiskLevel.CRITICAL, grantedSideloaded.riskLevel)

        val ungrantedOfficial = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = false,
            hasDeviceAdmin = false
        )
        assertEquals(RiskLevel.SAFE, ungrantedOfficial.riskLevel)

        val whitelistedAdmin = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = true,
            isUserTrusted = true,
            hasDeviceAdmin = true
        )
        assertEquals(RiskLevel.SAFE, whitelistedAdmin.riskLevel)
    }

    @Test
    fun `granted accessibility is critical highest risk and placed first everywhere`() {
        val accessibilityOfficial = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = false,
            hasAccessibility = true
        )
        val deviceAdminOfficial = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = false,
            hasDeviceAdmin = true
        )
        assertEquals(RiskLevel.CRITICAL, accessibilityOfficial.riskLevel)
        assertTrue(accessibilityOfficial.riskScore >= 80)
        assertTrue(accessibilityOfficial.riskScore > deviceAdminOfficial.riskScore)
        assertTrue(accessibilityOfficial.primarySummary.contains("ثقة تامة"))
        assertTrue(accessibilityOfficial.primarySummary.contains("عن بُعد"))
        assertTrue(accessibilityOfficial.signals.first().simpleExplanation.contains("ثقة تامة"))

        val orderedPerms = PermissionCatalog.buildAppPermissions(
            requestedPermissions = listOf(
                "android.permission.RECEIVE_SMS",
                "android.permission.READ_SMS",
                "android.permission.SYSTEM_ALERT_WINDOW"
            ),
            grantStates = listOf(
                PermissionGrantState.GRANTED,
                PermissionGrantState.GRANTED,
                PermissionGrantState.GRANTED
            ),
            hasAccessibilityEnabled = true,
            hasDeviceAdminEnabled = true,
            hasNotificationListenerEnabled = true
        )
        assertEquals(PermissionCatalog.PSEUDO_ACCESSIBILITY, orderedPerms.first().rawName)
        assertEquals(PermissionCatalog.PSEUDO_DEVICE_ADMIN, orderedPerms[1].rawName)

        fun riskyApp(pkg: String, perms: List<TranslatedPermission>, score: Int, access: Boolean) = ScannedAppInfo(
            packageName = pkg,
            appName = pkg,
            versionName = "1.0",
            icon = null,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isSystemApp = false,
            isWhitelisted = false,
            isUserTrusted = false,
            hasAccessibilityEnabled = access,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            riskScore = score,
            riskLevel = RiskLevel.CRITICAL,
            primarySummary = "",
            signals = emptyList(),
            translatedPermissions = perms,
            topPermissionLabels = emptyList(),
            matchingFilters = setOf(PermissionFilter.ALL, PermissionFilter.RISKY_ONLY)
        )

        val accessApp = riskyApp(
            pkg = "com.remote.helper",
            perms = PermissionCatalog.buildAppPermissions(emptyList(), emptyList(), true, false, false),
            score = 80,
            access = true
        )
        val overlay1 = riskyApp(
            pkg = "com.overlay.one",
            perms = PermissionCatalog.buildAppPermissions(
                listOf("android.permission.SYSTEM_ALERT_WINDOW"),
                listOf(PermissionGrantState.GRANTED),
                false, false, false
            ),
            score = 70,
            access = false
        )
        val overlay2 = overlay1.copy(packageName = "com.overlay.two", appName = "com.overlay.two")

        val groups = PermissionCatalog.buildResponsibilityGroups(listOf(overlay1, overlay2, accessApp))
        assertEquals(ResponsibilityCategory.ACCESSIBILITY, groups.first().category)
    }

    @Test
    fun `app is renamed to permissions scanner and github release parser detects optional and mandatory updates`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("فحص الصلاحيات", context.getString(R.string.app_name))
        assertEquals("فحص الصلاحيات", stringsFor(AppLanguage.ARABIC).appTitle)
        assertEquals("Permissions Scanner", stringsFor(AppLanguage.ENGLISH).appTitle)
        assertEquals("Contrôle des accès", stringsFor(AppLanguage.FRENCH).appTitle)
        assertEquals("التحديثات والإصدار", stringsFor(AppLanguage.ARABIC).menuUpdatesItem)
        assertEquals("Updates & Version", stringsFor(AppLanguage.ENGLISH).menuUpdatesItem)
        assertEquals("1.1", BuildConfig.VERSION_NAME)
        assertEquals(2, BuildConfig.VERSION_CODE)
        assertEquals(
            "https://github.com/ouarglahba-del/PermissionsManager/releases",
            GithubReleaseChecker.RELEASES_PAGE_URL
        )

        assertTrue(GithubReleaseChecker.isNewerVersion("v1.1", "1.0"))
        assertTrue(GithubReleaseChecker.isNewerVersion("1.0.1", "1.0"))
        assertFalse(GithubReleaseChecker.isNewerVersion("v1.0", "1.0"))
        assertFalse(GithubReleaseChecker.isNewerVersion("0.9", "1.0"))

        val mandatoryJson = """
            {
              "tag_name": "v1.2",
              "name": "الإصدار 1.2 [إلزامي]",
              "body": "تحديث أمني مهم لتحسين كشف الصلاحيات.",
              "html_url": "https://github.com/ouarglahba-del/PermissionsManager/releases/tag/v1.2",
              "draft": false
            }
        """.trimIndent()

        val mandatory = GithubReleaseChecker.parseGithubReleaseJson(mandatoryJson, "1.0")
        assertNotNull(mandatory)
        assertTrue(mandatory!!.isUpdateAvailable)
        assertTrue(mandatory.isMandatory)
        assertEquals("1.2", mandatory.latestVersion)
        assertEquals(
            "https://github.com/ouarglahba-del/PermissionsManager/releases/tag/v1.2",
            mandatory.releaseUrl
        )

        val sameVersionJson = """
            {
              "tag_name": "v1.0",
              "name": "Initial release",
              "body": "First version",
              "draft": false
            }
        """.trimIndent()
        val same = GithubReleaseChecker.parseGithubReleaseJson(sameVersionJson, "1.0")
        assertNotNull(same)
        assertFalse(same!!.isUpdateAvailable)
        assertFalse(same.isMandatory)

        assertTrue(stringsFor(AppLanguage.ARABIC).supportDialogTitle.contains("لا تنسونا وأهلنا"))
        assertTrue(stringsFor(AppLanguage.ARABIC).contactEmailButton.contains("bnkrnhssm@gmail.com"))
        assertTrue(stringsFor(AppLanguage.ENGLISH).contactEmailButton.contains("bnkrnhssm@gmail.com"))
        assertTrue(stringsFor(AppLanguage.FRENCH).contactEmailButton.contains("bnkrnhssm@gmail.com"))

        val arStrings = stringsFor(AppLanguage.ARABIC)
        assertEquals("خطير جداً", arStrings.riskCriticalPill)
        assertEquals("آمن", arStrings.riskSafePill)
        assertEquals("خطير جداً", arStrings.appSafetyCritical)
        assertEquals("آمن", arStrings.appSafetySafe)
        assertEquals(
            "فلترة حسب الصلاحيات الممنوحة فعلياً للتطبيقات",
            arStrings.grantedOnlyLabel
        )
        assertEquals(
            "فلترة حسب الصلاحيات التي سمحت بها والتي لم تسمح بها",
            arStrings.allPermissionsToggleLabel
        )

        assertEquals(PermissionFilter.RISKY_ONLY, PermissionFilter.entries.first())
        assertEquals("الخطرة", PermissionFilter.RISKY_ONLY.label)

        val ungrantedAccessibilityRisk = RiskScannerEngine.evaluateRisk(
            language = AppLanguage.ARABIC,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            isWhitelisted = false,
            hasAccessibility = false,
            hasAccessibilityDeclared = true
        )
        assertEquals(RiskLevel.WARNING, ungrantedAccessibilityRisk.riskLevel)
        assertTrue(ungrantedAccessibilityRisk.signals.any { it.id == "accessibility_declared" })

        val ungrantedAccPerms = PermissionCatalog.buildAppPermissions(
            requestedPermissions = emptyList(),
            grantStates = emptyList(),
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            hasAccessibilityDeclared = true
        )
        val ungrantedAccAllFilters = PermissionCatalog.computeMatchingFilters(
            permissions = ungrantedAccPerms,
            riskLevel = ungrantedAccessibilityRisk.riskLevel,
            installOrigin = InstallOrigin.OFFICIAL_STORE,
            hasAccessibilityEnabled = false,
            hasDeviceAdminEnabled = false,
            hasNotificationListenerEnabled = false,
            onlyGranted = false
        )
        assertTrue(PermissionFilter.RISKY_ONLY in ungrantedAccAllFilters)
        assertTrue(PermissionFilter.ACCESSIBILITY in ungrantedAccAllFilters)

        assertEquals(
            "https://raw.githubusercontent.com/ouarglahba-del/PermissionsManager/main/update.json",
            GithubReleaseChecker.UPDATE_CONFIG_URL
        )

        val configJson = """
            {
              "latest_version": "1.2",
              "mandatory": true,
              "title": "تحديث مهم",
              "notes": "تحسينات أمنية مهمة",
              "download_url": "https://github.com/ouarglahba-del/PermissionsManager/releases/tag/v1.2"
            }
        """.trimIndent()
        val parsedConfig = GithubReleaseChecker.parseUpdateConfigJson(configJson, "1.0")
        assertNotNull(parsedConfig)
        assertTrue(parsedConfig!!.isUpdateAvailable)
        assertTrue(parsedConfig.isMandatory)
        assertEquals("1.2", parsedConfig.latestVersion)
        assertEquals(
            "https://github.com/ouarglahba-del/PermissionsManager/releases/tag/v1.2",
            parsedConfig.releaseUrl
        )

        val unsafeConfigJson = """
            {
              "latest_version": "1.1",
              "mandatory": false,
              "download_url": "javascript:alert(1)"
            }
        """.trimIndent()
        val parsedSafeFallback = GithubReleaseChecker.parseUpdateConfigJson(unsafeConfigJson, "1.0")
        assertNotNull(parsedSafeFallback)
        assertEquals(GithubReleaseChecker.RELEASES_PAGE_URL, parsedSafeFallback!!.releaseUrl)
    }
}
