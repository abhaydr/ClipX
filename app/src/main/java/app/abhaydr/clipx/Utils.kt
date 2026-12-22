package app.abhaydr.clipx

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

class Utils(private val ctx: Context) {
    private val prefs = ClipXPreferences(ctx)

    fun clean(showToast: Boolean, triggerHaptic: Boolean = showToast) {
        val manager = ctx.getSystemService(ClipboardManager::class.java)
        if (manager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                manager.clearPrimaryClip()
                // Fallback for OEM skins (such as Samsung) where clearPrimaryClip may leave data behind.
                if (manager.hasPrimaryClip()) {
                    manager.setPrimaryClip(ClipData.newPlainText("", ""))
                }
            } else {
                manager.setPrimaryClip(ClipData.newPlainText("", ""))
            }
            if (triggerHaptic && prefs.hapticFeedbackEnabled) {
                performHapticFeedback()
            }
            if (showToast) {
                Toast.makeText(ctx, R.string.clipboard_cleaned, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performHapticFeedback() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Vibrator::class.java)
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(15L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(15L)
        }
    }
}
