package com.vchu.haptics

import android.content.Context
import android.media.AudioManager
import android.os.*

object Haptics {
    private fun vib(c: Context) =
        (c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator

    private fun silent(c: Context) =
        (c.getSystemService(Context.AUDIO_SERVICE) as AudioManager).ringerMode == AudioManager.RINGER_MODE_SILENT

    private fun play(c: Context, e: VibrationEffect, usage: Int) {
        vib(c).vibrate(e, VibrationAttributes.createForUsage(usage))
    }

    /** Repeating sharp triple-tap, loops until cancel(). Linear motors love short full-amplitude pulses. */
    fun startRing(c: Context) {
        if (silent(c)) return
        val t = longArrayOf(0, 35, 70, 35, 70, 60, 700)
        val a = intArrayOf(0, 255, 0, 255, 0, 255, 0)
        play(c, VibrationEffect.createWaveform(t, a, 0), VibrationAttributes.USAGE_RINGTONE)
    }

    fun stop(c: Context) = vib(c).cancel()

    /** Notification: click + thud via haptic primitives if supported, else a short double pulse. */
    fun notify(c: Context) {
        if (silent(c)) return
        val v = vib(c)
        val e = if (v.areAllPrimitivesSupported(
                VibrationEffect.Composition.PRIMITIVE_CLICK, VibrationEffect.Composition.PRIMITIVE_THUD)) {
            VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.8f, 60)
                .compose()
        } else VibrationEffect.createWaveform(longArrayOf(0, 30, 60, 40), intArrayOf(0, 255, 0, 255), -1)
        play(c, e, VibrationAttributes.USAGE_NOTIFICATION)
    }
}
