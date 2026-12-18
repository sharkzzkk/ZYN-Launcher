package com.zyn.launcher.lockscreen

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/** Process-independent checks for the user-granted lock screen accessibility service. */
object LockScreenAccess {
    fun component(context: Context): ComponentName =
        ComponentName(context, LockScreenWindowService::class.java)

    fun isEnabled(context: Context): Boolean {
        val expected = component(context).flattenToString()
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    fun openSettings(context: Context) {
        context.startActivity(android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun isServiceConnected(service: AccessibilityService?): Boolean = service != null
}
