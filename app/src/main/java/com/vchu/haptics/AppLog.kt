package com.vchu.haptics

import android.content.Context
import java.text.SimpleDateFormat
import java.util.*

object AppLog {
    fun add(c: Context, msg: String) {
        val sp = c.applicationContext.getSharedPreferences("log", Context.MODE_PRIVATE)
        val t = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val old = sp.getString("l", "")!!.lines().filter { it.isNotBlank() }.takeLast(24)
        sp.edit().putString("l", (old + "$t $msg").joinToString("\n")).apply()
    }
    fun read(c: Context) = c.getSharedPreferences("log", Context.MODE_PRIVATE).getString("l", "")!!.ifBlank { "(empty)" }
    fun clear(c: Context) = c.getSharedPreferences("log", Context.MODE_PRIVATE).edit().clear().apply()
}
