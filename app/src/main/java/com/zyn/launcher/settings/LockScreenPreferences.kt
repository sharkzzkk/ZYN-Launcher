package com.zyn.launcher.settings

/** Visual-only lock screen preferences. Android's secure keyguard remains authoritative. */
data class LockScreenPreferences(
    val enabled: Boolean = false,
    val showDate: Boolean = true,
    val showHint: Boolean = true,
    val dimAmount: Float = 0.18f,
) {
    fun sanitized(): LockScreenPreferences = copy(dimAmount = dimAmount.coerceIn(0f, 0.65f))
}
