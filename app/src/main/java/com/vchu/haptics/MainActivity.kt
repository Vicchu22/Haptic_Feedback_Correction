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
        l.addView(TextView(this).apply { text = "Punch Haptics\nSet up in order 1 → 4"; textSize = 20f })
        btn("1. Allow phone state (calls)") { requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 1) }
        btn("2. Allow notification access") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
        btn("3. Battery: no restrictions / autostart") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        btn("Test notification buzz") { Haptics.notify(this) }
        btn("Test ring (3 s)") { Haptics.startRing(this); l.postDelayed({ Haptics.stop(this) }, 3000) }
        l.addView(TextView(this).apply {
            text = "\n4. In system Settings turn OFF 'Vibrate when ringing' so you don't get the generic buzz on top."
        })
        setContentView(l)
    }
}
