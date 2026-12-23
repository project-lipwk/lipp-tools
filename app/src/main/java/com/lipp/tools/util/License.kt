package com.lipp.tools.util

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

object License {
    // Semua admin key di sini — tambah kalo mau banyak admin
    private val ADMIN_KEYS = listOf(
        "LIPP-DEV-LIPP-TOOLS"
    )

    private val encoded = listOf(
        "TElQUC1URVNULTEyMzQtQUJDRA==",   // LIPP-TEST-1234-ABCD
        "TElQUC1QUk8tMjAyNi05OTk5",       // LIPP-PRO-2026-9999
        "TElQUC1MSVBYLUdBTkctMDAwMQ==",   // LIPP-LIPX-GANG-0001
        "TElQUC1ERVYtMDAwMC0wMDAw"        // LIPP-DEV-0000-0000
    )

    private fun decode(s: String): String =
        String(Base64.decode(s, Base64.DEFAULT)).uppercase()

    fun isAdmin(key: String): Boolean {
        val k = key.trim().uppercase()
        return ADMIN_KEYS.any { it.uppercase() == k }
    }

    fun isValid(ctx: Context, key: String): Boolean {
        val k = key.trim().uppercase()
        if (isAdmin(k)) return true
        val list = encoded.map { decode(it) }
        if (k in list) return true
        val prefs = Prefs(ctx)
        return k in prefs.generatedKeys
    }

    fun generateKey(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        fun block() = (1..4).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
        return "LIPP-${block()}-${block()}-${block()}"
    }

    fun addGeneratedKey(ctx: Context, key: String) {
        val prefs = Prefs(ctx)
        val cur = prefs.generatedKeys.toMutableSet()
        cur.add(key.trim().uppercase())
        prefs.generatedKeys = cur
    }

    fun removeGeneratedKey(ctx: Context, key: String) {
        val prefs = Prefs(ctx)
        val cur = prefs.generatedKeys.toMutableSet()
        cur.remove(key.trim().uppercase())
        prefs.generatedKeys = cur
    }

    fun deviceId(ctx: Context): String {
        val id = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        val md = MessageDigest.getInstance("SHA-256")
        val h = md.digest(id.toByteArray())
        return h.take(8).joinToString("") { "%02x".format(it) }.uppercase()
    }
}
