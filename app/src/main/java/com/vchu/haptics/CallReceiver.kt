package com.vchu.haptics

import android.content.*
import android.telephony.TelephonyManager

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val st = i.getStringExtra(TelephonyManager.EXTRA_STATE)
        AppLog.add(c, "phone state: $st")
        when (st) {
            TelephonyManager.EXTRA_STATE_RINGING -> Haptics.startRing(c)
            TelephonyManager.EXTRA_STATE_OFFHOOK, TelephonyManager.EXTRA_STATE_IDLE -> Haptics.stop(c)
        }
    }
}
