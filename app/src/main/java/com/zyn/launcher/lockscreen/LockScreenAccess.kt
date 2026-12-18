package com.zyn.launcher.lockscreen

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** Process-independent checks and OEM setup routes for the visual lock screen. */
object LockScreenAccess {
    private const val XIAOMI_SECURITY_PACKAGE = "com.miui.securitycenter"
    private const val MIUI_APP_PERMISSION_ACTION = "miui.intent.action.APP_PERM_EDITOR"
    private const val MIUI_AUTO_START_ACTION = "miui.intent.action.OP_AUTO_START"

    fun component(context: Context): ComponentName =
        ComponentName(context, LockScreenWindowService::class.java)

    fun isEnabled(context: Context): Boolean {
        val expected = component(context)
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabled.split(':').any { flattened ->
            ComponentName.unflattenFromString(flattened) == expected
        }
    }

    fun isXiaomiDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        return listOf(manufacturer, brand).any { value ->
            value.contains("xiaomi") || value.contains("redmi") || value.contains("poco")
        }
    }

    /**
     * Try Android's service-specific details page first. It is system-protected on AOSP builds,
     * so third-party apps must gracefully fall back to the public accessibility settings page.
     */
    fun openSettings(context: Context) {
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val details = Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS")
            .putExtra(Intent.EXTRA_COMPONENT_NAME, component(context).flattenToString())
            .addFlags(flags)
        try {
            context.startActivity(details)
            return
        } catch (_: ActivityNotFoundException) {
            // This Android build does not expose the service-specific settings activity.
        } catch (_: SecurityException) {
            // AOSP protects the direct details action for system callers.
        } catch (_: RuntimeException) {
            // OEM settings apps sometimes reject the non-public action.
        }

        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(flags))
    }

    /**
     * MIUI/HyperOS keeps lock-screen and background pop-up permissions in its app permission
     * editor. Try known editor activities used by public Xiaomi integrations, then App info.
     */
    fun openXiaomiOtherPermissions(context: Context) {
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val packageName = context.packageName
        val editorActivities = listOf(
            "com.miui.permcenter.permissions.AppPermissionsEditorActivity",
            "com.miui.permcenter.permissions.PermissionsEditorActivity",
        )
        for (activity in editorActivities) {
            val intent = Intent(MIUI_APP_PERMISSION_ACTION).apply {
                component = ComponentName(XIAOMI_SECURITY_PACKAGE, activity)
                putExtra("extra_pkgname", packageName)
                addFlags(flags)
            }
            if (tryStart(context, intent)) return
        }

        val actionIntent = Intent(MIUI_APP_PERMISSION_ACTION).apply {
            setPackage(XIAOMI_SECURITY_PACKAGE)
            putExtra("extra_pkgname", packageName)
            addFlags(flags)
        }
        if (tryStart(context, actionIntent)) return
        openAppInfo(context)
    }

    /** Open the Xiaomi/Redmi/POCO background autostart list, with a ROM-version fallback. */
    fun openXiaomiAutoStart(context: Context) {
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val componentIntent = Intent().apply {
            component = ComponentName(
                XIAOMI_SECURITY_PACKAGE,
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            )
            addFlags(flags)
        }
        if (tryStart(context, componentIntent)) return

        val actionIntent = Intent(MIUI_AUTO_START_ACTION).apply {
            setPackage(XIAOMI_SECURITY_PACKAGE)
            addFlags(flags)
        }
        if (tryStart(context, actionIntent)) return
        openAppInfo(context)
    }

    /** App info exposes HyperOS battery restrictions and pause-if-unused controls. */
    fun openAppInfo(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun tryStart(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    } catch (_: RuntimeException) {
        false
    }

    fun isServiceConnected(service: AccessibilityService?): Boolean = service != null
}
