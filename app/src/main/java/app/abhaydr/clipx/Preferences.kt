package app.abhaydr.clipx

import android.content.Context
import android.content.SharedPreferences

enum class AutoCleanDelay(val seconds: Long, val labelRes: Int) {
    IMMEDIATE(0L, R.string.delay_immediate),
    SECONDS_30(30L, R.string.delay_30s),
    MINUTE_1(60L, R.string.delay_1m),
    MINUTES_5(300L, R.string.delay_5m);

    companion object {
        fun fromSeconds(seconds: Long): AutoCleanDelay =
            entries.firstOrNull { it.seconds == seconds } ?: IMMEDIATE
    }
}

class ClipXPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var hapticFeedbackEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTIC_FEEDBACK, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTIC_FEEDBACK, value).apply()

    var autoCleanDelay: AutoCleanDelay
        get() = AutoCleanDelay.fromSeconds(prefs.getLong(KEY_AUTO_CLEAN_DELAY, 0L))
        set(value) = prefs.edit().putLong(KEY_AUTO_CLEAN_DELAY, value.seconds).apply()

    private companion object {
        const val PREFS_NAME = "clipx_prefs"
        const val KEY_HAPTIC_FEEDBACK = "haptic_feedback"
        const val KEY_AUTO_CLEAN_DELAY = "auto_clean_delay_seconds"
    }
}
