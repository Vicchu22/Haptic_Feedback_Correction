package com.vchu.haptics

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48) }
        fun btn(t: String, f: () -> Unit) = l.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        l.addView(TextView(this).apply { text = "Punch Haptics"; textSize = 20f })
        btn("1. Allow phone state (calls)") { requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 1) }
        btn("2. Allow notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        btn("3. Battery: no restrictions / autostart") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        l.addView(TextView(this).apply { text = "\nEffect tests (greyed = not supported on this phone):" })
        Haptics.effects.forEach { (name, make) ->
            val e = make(this)
            l.addView(Button(this).apply {
                text = name; isEnabled = e != null
                setOnClickListener { Haptics.play(this@MainActivity, make(this@MainActivity)!!) }
            })
        }
        btn("3b. Stop battery optimization") {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
        }
        btn("Test notification buzz") { Haptics.notify(this) }
        btn("Test ring (4 s)") { Haptics.startRing(this); l.postDelayed({ Haptics.stop(this) }, 4000) }
        val logV = TextView(this).apply { textSize = 12f; setTextIsSelectable(true) }
        fun refresh() { logV.text = AppLog.read(this) }
        btn("Refresh event log") { refresh() }
        btn("Clear log") { AppLog.clear(this); refresh() }
        l.addView(logV); refresh()
        setContentView(ScrollView(this).apply { addView(l) })
    }
}
