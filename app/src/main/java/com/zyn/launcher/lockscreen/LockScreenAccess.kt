package com.zyn.launcher.lockscreen

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Process-independent checks for the user-granted lock screen accessibility service. */
object LockScreenAccess {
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

    fun isServiceConnected(service: AccessibilityService?): Boolean = service != null
}
