package com.vchu.haptics

import android.content.Context
import android.media.AudioManager
import android.os.*

object Haptics {
    // ALARM usage is not blocked by the "vibrate when ringing / notification vibration" switches,
    // so we can turn the system ones off and still vibrate.
    private const val USAGE = VibrationAttributes.USAGE_ALARM
    private val h = Handler(Looper.getMainLooper())
    @Volatile private var ringing = false

    fun vib(c: Context) =
        (c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator

    private fun silent(c: Context) =
        (c.getSystemService(Context.AUDIO_SERVICE) as AudioManager).ringerMode == AudioManager.RINGER_MODE_SILENT

    fun play(c: Context, e: VibrationEffect) {
        try { vib(c).vibrate(e, VibrationAttributes.createForUsage(USAGE)) }
        catch (t: Throwable) { AppLog.add(c, "vibrate error: $t") }
    }

    fun predefinedOk(c: Context, id: Int) =
        vib(c).areEffectsSupported(id)[0] == Vibrator.VIBRATION_EFFECT_SUPPORT_YES

    fun primitiveOk(c: Context, id: Int) = vib(c).areAllPrimitivesSupported(id)

    /** Named effects for the test screen. Uses the motor driver's own tuned waveforms. */
    val effects: List<Pair<String, (Context) -> VibrationEffect?>> = listOf(
        "Tick" to { c -> if (predefinedOk(c, VibrationEffect.EFFECT_TICK)) VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK) else null },
        "Click" to { c -> if (predefinedOk(c, VibrationEffect.EFFECT_CLICK)) VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK) else null },
        "Heavy click" to { c -> if (predefinedOk(c, VibrationEffect.EFFECT_HEAVY_CLICK)) VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK) else null },
        "Double click" to { c -> if (predefinedOk(c, VibrationEffect.EFFECT_DOUBLE_CLICK)) VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK) else null },
        "Thud" to { c -> prim(c, VibrationEffect.Composition.PRIMITIVE_THUD) },
        "Spin" to { c -> prim(c, VibrationEffect.Composition.PRIMITIVE_SPIN) },
        "Quick rise" to { c -> prim(c, VibrationEffect.Composition.PRIMITIVE_QUICK_RISE) },
    )

    private fun prim(c: Context, id: Int): VibrationEffect? =
        if (primitiveOk(c, id)) VibrationEffect.startComposition().addPrimitive(id, 1f).compose() else null

    private fun punch(c: Context, vararg order: String): VibrationEffect? =
        order.firstNotNullOfOrNull { n -> effects.first { it.first == n }.second(c) }

    private fun fallback() =
        VibrationEffect.createWaveform(longArrayOf(0, 30, 50, 40), intArrayOf(0, 255, 0, 255), -1)

    /** Heavy hit + light click, repeated about once a second until stop(). */
    fun startRing(c: Context) {
        if (silent(c)) { AppLog.add(c, "ring skipped: ringer silent"); return }
        if (ringing) return
        ringing = true
        AppLog.add(c, "ring started")
        val app = c.applicationContext
        val loop = object : Runnable {
            override fun run() {
                if (!ringing) return
                play(app, punch(app, "Heavy click", "Thud", "Click") ?: fallback())
                h.postDelayed({ if (ringing) play(app, punch(app, "Click", "Tick") ?: fallback()) }, 130)
                h.postDelayed(this, 1100)
            }
        }
        h.post(loop)
    }

    fun stop(c: Context) { AppLog.add(c, "ring stop"); ringing = false; h.removeCallbacksAndMessages(null); vib(c).cancel() }

    fun notify(c: Context) {
        if (silent(c)) { AppLog.add(c, "notify skipped: ringer silent"); return }
        val app = c.applicationContext
        AppLog.add(c, "notify buzz")
        play(app, punch(app, "Double click", "Click", "Thud") ?: fallback())
    }
}
