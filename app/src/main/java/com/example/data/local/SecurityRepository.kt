package com.example.data.local

import com.example.scanner.RiskScannerEngine
import com.example.scanner.ScanResultSummary
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SecurityRepository(
    private val dao: SecurityDao,
    private val scannerEngine: RiskScannerEngine
) {
    val trustedApps: Flow<List<TrustedAppEntity>> = dao.observeTrustedApps()

    suspend fun runFullDeviceScan(language: AppLanguage = AppLanguage.ARABIC): ScanResultSummary =
        withContext(Dispatchers.IO) {
            val trustedPackages = dao.getTrustedPackageNames().toSet()
            scannerEngine.scanInstalledApps(trustedPackages, language)
        }

    suspend fun markAppTrusted(packageName: String, appName: String) {
        dao.trustApp(TrustedAppEntity(packageName = packageName, appName = appName))
    }

    suspend fun removeAppTrust(packageName: String) {
        dao.untrustApp(packageName)
    }
}
