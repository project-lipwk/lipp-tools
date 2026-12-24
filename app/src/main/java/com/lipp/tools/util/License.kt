package com.lipp.tools.util

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import android.util.Base64

enum class KeyRole { MEMBER, ADMIN, OWNER, DEVELOPER }

data class KeyData(
    val key: String,
    val role: KeyRole,
    val expiresAt: Long,
    val owner: String,
    val id: String
)

object License {
    private val DEVELOPER_KEYS = listOf("LIPPX-DEV-NOVAX")

    private val encoded = listOf(
        "TElQUC1URVNULTEyMzQtQUJDRA==",
        "TElQUC1QUk8tMjAyNi05OTk5",
        "TElQUC1MSVBYLUdBTkctMDAwMQ==",
        "TElQUC1ERVYtMDAwMC0wMDAw"
    )

    private fun decode(s: String): String =
        String(Base64.decode(s, Base64.DEFAULT)).uppercase()

    fun isDeveloper(key: String): Boolean {
        val k = key.trim().uppercase()
        return DEVELOPER_KEYS.any { it.uppercase() == k }
    }

    fun isAdmin(key: String): Boolean = isDeveloper(key)

    private fun parseGenerated(entry: String): KeyData? {
        val parts = entry.split("|")
        if (parts.size < 3) return null
        val key = parts[0].uppercase()
        val role = when (parts[1].uppercase()) {
            "DEVELOPER" -> KeyRole.DEVELOPER
            "OWNER" -> KeyRole.OWNER
            "ADMIN" -> KeyRole.ADMIN
            else -> KeyRole.MEMBER
        }
        val exp = parts[2].toLongOrNull() ?: Long.MAX_VALUE
        val owner = if (parts.size >= 4) parts[3].uppercase() else "UNKNOWN"
        val id = if (parts.size >= 5) parts[4].uppercase() else ""
        return KeyData(key, role, exp, owner, id)
    }

    fun allGenerated(ctx: Context): List<KeyData> =
        Prefs(ctx).generatedKeys.mapNotNull { parseGenerated(it) }

    // Cuma DEVELOPER yang bisa lihat semua. OWNER & ADMIN cuma lihat milik sendiri.
    fun allGeneratedByOwner(ctx: Context, ownerKey: String): List<KeyData> {
        val owner = ownerKey.trim().uppercase()
        if (isDeveloper(owner)) return allGenerated(ctx)
        return allGenerated(ctx).filter { it.owner == owner }
    }

    fun lookup(ctx: Context, key: String): KeyData? {
        val k = key.trim().uppercase()
        if (DEVELOPER_KEYS.any { it.uppercase() == k }) return KeyData(k, KeyRole.DEVELOPER, Long.MAX_VALUE, k, "DEV00000")
        if (k in encoded.map { decode(it) }) return KeyData(k, KeyRole.MEMBER, Long.MAX_VALUE, "HARDCODED", "OLD00000")
        verifyHmacKey(k)?.let { return it }
        return allGenerated(ctx).firstOrNull { it.key == k }
    }

    fun isValid(ctx: Context, key: String): Boolean {
        val data = lookup(ctx, key) ?: return false
        return System.currentTimeMillis() <= data.expiresAt
    }

    fun isAdminByCtx(ctx: Context, key: String): Boolean {
        val role = lookup(ctx, key)?.role ?: return false
        return role != KeyRole.MEMBER
    }

    fun roleOf(ctx: Context, key: String): KeyRole? = lookup(ctx, key)?.role
    fun expiryOf(ctx: Context, key: String): Long? = lookup(ctx, key)?.expiresAt

    fun daysRemaining(expiresAt: Long): Int? {
        if (expiresAt == Long.MAX_VALUE) return null
        val diff = expiresAt - System.currentTimeMillis()
        if (diff <= 0) return 0
        return (diff / (24 * 60 * 60 * 1000L)).toInt()
    }

    fun formatRemaining(expiresAt: Long): String {
        if (expiresAt == Long.MAX_VALUE) return "Permanen"
        val diff = expiresAt - System.currentTimeMillis()
        if (diff <= 0) return "EXPIRED"
        val days = diff / 86_400_000L
        if (days >= 1) return "$days day"
        val totalSec = diff / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    // Generate ID acak 8 digit angka
    private fun generateId(): String {
        val rnd = SecureRandom()
        val sb = StringBuilder()
        for (i in 1..8) sb.append(rnd.nextInt(10))
        return sb.toString()
    }

    // Generate:
    //   MEMBER    -> LIPPX-XXXX-XXXX-XXXX
    //   ADMIN     -> LIPPX-ADMIN-XXXX-XXXX
    //   OWNER     -> LIPPX-OWNER-XXXX-XXXX
    //   DEVELOPER -> LIPPX-DEV-XXXX-XXXX
    private const val SECRET = "lippx-hmac-2026-secret"

    private fun hmac(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET.toByteArray(), "HmacSHA256"))
        return mac.doFinal(payload.toByteArray()).joinToString("") { "%02x".format(it) }.take(8).uppercase()
    }

    fun verifyHmacKey(key: String): KeyData? {
        val parts = key.trim().uppercase().split("-")
        if (parts.size != 4 || parts[0] != "LIPPX") return null
        val roleStr = when (parts[1]) {
            "MEM" -> "MEMBER"
            "ADM" -> "ADMIN"
            "OWN" -> "OWNER"
            "DEV" -> "DEVELOPER"
            else -> return null
        }
        val exp = parts[2].toLongOrNull() ?: return null
        if (hmac("$roleStr:$exp") != parts[3]) return null
        if (exp != 0L && System.currentTimeMillis() > exp) return null
        return KeyData(key, KeyRole.valueOf(roleStr), if (exp == 0L) Long.MAX_VALUE else exp, "HMAC", "")
    }

    fun makeHmacKey(role: KeyRole, durationDays: Int?): String {
        val exp = if (durationDays == null) 0L else System.currentTimeMillis() + durationDays.toLong() * 86_400_000L
        val roleShort = when (role) {
            KeyRole.MEMBER -> "MEM"
            KeyRole.ADMIN -> "ADM"
            KeyRole.OWNER -> "OWN"
            KeyRole.DEVELOPER -> "DEV"
        }
        return "LIPPX-$roleShort-$exp-${hmac("${role.name}:$exp")}"
    }

    fun generateKey(role: KeyRole, durationDays: Int?, ownerKey: String): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = SecureRandom()
        fun block() = (1..4).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
        val key = when (role) {
            KeyRole.ADMIN -> "LIPPX-ADMIN-${block()}-${block()}"
            KeyRole.OWNER -> "LIPPX-OWNER-${block()}-${block()}"
            KeyRole.DEVELOPER -> "LIPPX-DEV-${block()}-${block()}"
            KeyRole.MEMBER -> "LIPPX-${block()}-${block()}-${block()}"
        }
        val expires = if (durationDays == null) Long.MAX_VALUE
            else System.currentTimeMillis() + durationDays.toLong() * 24 * 60 * 60 * 1000L
        val owner = ownerKey.trim().uppercase()
        val id = generateId()
        return makeHmacKey(role, durationDays)
    }

    fun canGenerate(self: KeyRole, target: KeyRole): Boolean {
        return when (self) {
            KeyRole.DEVELOPER -> target != KeyRole.DEVELOPER
            KeyRole.OWNER -> target == KeyRole.MEMBER || target == KeyRole.ADMIN
            KeyRole.ADMIN -> target == KeyRole.MEMBER
            KeyRole.MEMBER -> false
        }
    }

    fun addGeneratedKey(ctx: Context, entry: String) {
        val prefs = Prefs(ctx)
        val cur = prefs.generatedKeys.toMutableSet()
        cur.add(entry)
        prefs.generatedKeys = cur
    }

    fun removeGeneratedKey(ctx: Context, entry: String) {
        val prefs = Prefs(ctx)
        val cur = prefs.generatedKeys.toMutableSet()
        cur.remove(entry)
        prefs.generatedKeys = cur
    }

    fun deviceId(ctx: Context): String {
        val id = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        val md = MessageDigest.getInstance("SHA-256")
        val h = md.digest(id.toByteArray())
        return h.take(8).joinToString("") { "%02x".format(it) }.uppercase()
    }
}
