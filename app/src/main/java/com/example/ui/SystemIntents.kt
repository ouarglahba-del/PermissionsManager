package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.scanner.PermissionCatalog
import com.example.scanner.SignalActionType

object SystemIntents {

    fun handleSignalAction(context: Context, packageName: String, actionType: SignalActionType) {
        when (actionType) {
            SignalActionType.ACCESSIBILITY_SETTINGS -> openAccessibilitySettings(context)
            SignalActionType.DEVICE_ADMIN_SETTINGS -> openDeviceAdminSettings(context)
            SignalActionType.NOTIFICATION_LISTENER_SETTINGS -> openNotificationListenerSettings(context)
            SignalActionType.APP_DETAILS_SETTINGS -> openAppDetailsSettings(context, packageName)
        }
    }

    /**
     * Opens the most direct system settings page available for a given permission.
     * Special permissions jump directly to their dedicated toggle screen;
     * standard runtime permissions open the app's App Info screen where "Permissions" is 1 tap away.
     *
     * @return true if Android provides a direct toggle screen for this specific permission,
     *         false if it opened the general App Info page.
     */
    fun openDirectPermissionSettings(
        context: Context,
        packageName: String,
        rawPermission: String
    ): Boolean {
        val packageUri = Uri.fromParts("package", packageName, null)
        return when (rawPermission) {
            PermissionCatalog.PSEUDO_ACCESSIBILITY -> {
                openAccessibilitySettings(context)
                true
            }
            PermissionCatalog.PSEUDO_DEVICE_ADMIN -> {
                openDeviceAdminSettings(context)
                true
            }
            PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER -> {
                openNotificationListenerSettings(context)
                true
            }
            "android.permission.SYSTEM_ALERT_WINDOW" -> {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri)
                if (!tryLaunch(context, intent)) openAppDetailsSettings(context, packageName)
                true
            }
            "android.permission.REQUEST_INSTALL_PACKAGES",
            "android.permission.INSTALL_PACKAGES" -> {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri)
                } else {
                    Intent(Settings.ACTION_SECURITY_SETTINGS)
                }
                if (!tryLaunch(context, intent)) openAppDetailsSettings(context, packageName)
                true
            }
            "android.permission.WRITE_SETTINGS" -> {
                val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri)
                if (!tryLaunch(context, intent)) openAppDetailsSettings(context, packageName)
                true
            }
            "android.permission.MANAGE_EXTERNAL_STORAGE" -> {
                val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, packageUri)
                } else {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
                }
                if (!tryLaunch(context, intent)) openAppDetailsSettings(context, packageName)
                true
            }
            "android.permission.PACKAGE_USAGE_STATS" -> {
                val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                if (!tryLaunch(context, intent)) openAppDetailsSettings(context, packageName)
                true
            }
            else -> {
                openAppDetailsSettings(context, packageName)
                false
            }
        }
    }

    fun openAccessibilitySettings(context: Context) {
        launchSettingsSafely(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openDeviceAdminSettings(context: Context) {
        launchSettingsSafely(context, Intent(Settings.ACTION_SECURITY_SETTINGS))
    }

    fun openNotificationListenerSettings(context: Context) {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
        } else {
            Settings.ACTION_SECURITY_SETTINGS
        }
        launchSettingsSafely(context, Intent(action))
    }

    fun openAppDetailsSettings(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        launchSettingsSafely(context, intent)
    }

    fun openUrlInBrowser(context: Context, url: String): Boolean {
        val trimmed = url.trim()
        val lower = trimmed.lowercase()
        if (!lower.startsWith("https://") && !lower.startsWith("http://")) {
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openEmailComposer(context: Context, email: String, subject: String): Boolean {
        val mailtoUri = Uri.parse("mailto:${Uri.encode(email)}?subject=${Uri.encode(subject)}")
        val sendToIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(sendToIntent) }.isSuccess) {
            return true
        }
        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(fallbackIntent) }.isSuccess
    }

    fun copyTextToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun tryLaunch(context: Context, intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    private fun launchSettingsSafely(context: Context, intent: Intent) {
        if (!tryLaunch(context, intent)) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }
}
