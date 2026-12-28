package com.lipp.tools.util

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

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

    private const val SECRET = "lippx-hmac-2026-secret"
    private const val CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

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

    fun allGeneratedByOwner(ctx: Context, ownerKey: String): List<KeyData> {
        val owner = ownerKey.trim().uppercase()
        if (isDeveloper(owner)) return allGenerated(ctx)
        return allGenerated(ctx).filter { it.owner == owner }
    }

    // ===== HMAC SHORT KEY (valid di semua HP) =====
    private fun hmacBytes(payload: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET.toByteArray(), "HmacSHA256"))
        return mac.doFinal(payload.toByteArray())
    }

    private fun blocks8(payload: String): String {
        val b = hmacBytes(payload)
        val sb = StringBuilder()
        for (i in 0 until 8) sb.append(CHARS[(b[i].toInt() and 0xFF) % CHARS.length])
        return sb.toString()
    }

    private fun blocks12(payload: String): String {
        val b = hmacBytes(payload)
        val sb = StringBuilder()
        for (i in 0 until 12) sb.append(CHARS[(b[i].toInt() and 0xFF) % CHARS.length])
        return sb.toString()
    }

    fun makeShortKey(role: KeyRole): String {
        val payload = "${role.name}:PERM"
        return when (role) {
            KeyRole.ADMIN -> {
                val s = blocks8(payload)
                "LIPPX-ADMIN-${s.substring(0,4)}-${s.substring(4,8)}"
            }
            KeyRole.OWNER -> {
                val s = blocks8(payload)
                "LIPPX-OWNER-${s.substring(0,4)}-${s.substring(4,8)}"
            }
            KeyRole.DEVELOPER -> {
                val s = blocks8(payload)
                "LIPPX-DEV-${s.substring(0,4)}-${s.substring(4,8)}"
            }
            KeyRole.MEMBER -> {
                val s = blocks12(payload)
                "LIPPX-${s.substring(0,4)}-${s.substring(4,8)}-${s.substring(8,12)}"
            }
        }
    }

    fun verifyShortKey(key: String): KeyData? {
        val k = key.trim().uppercase()
        val p = k.split("-")
        return when {
            p.size == 4 && p[0] == "LIPPX" && p[1] == "ADMIN" -> {
                if (k == makeShortKey(KeyRole.ADMIN)) KeyData(k, KeyRole.ADMIN, Long.MAX_VALUE, "HMAC", "") else null
            }
            p.size == 4 && p[0] == "LIPPX" && p[1] == "ADMIN" -> {
                if (k == makeShortKey(KeyRole.ADMIN)) KeyData(k, KeyRole.ADMIN, Long.MAX_VALUE, "HMAC", "") else null
            }
            p.size == 4 && p[0] == "LIPPX" && p[1] == "OWNER" -> {
                if (k == makeShortKey(KeyRole.OWNER)) KeyData(k, KeyRole.OWNER, Long.MAX_VALUE, "HMAC", "") else null
            }
            p.size == 4 && p[0] == "LIPPX" && p[1] == "DEV" -> {
                if (k == makeShortKey(KeyRole.DEVELOPER)) KeyData(k, KeyRole.DEVELOPER, Long.MAX_VALUE, "HMAC", "") else null
            }
            p.size == 5 && p[0] == "LIPPX" -> {
                if (k == makeShortKey(KeyRole.MEMBER)) KeyData(k, KeyRole.MEMBER, Long.MAX_VALUE, "HMAC", "") else null
            }
            else -> null
        }
    }


    // ===== CUSTOM KEY + CUSTOM DAY (valid lintas HP, prefix rapi) =====
    private fun customSig(role: KeyRole, exp: Long, body: String): String {
        val payload = "CUSTOM:$role:$exp:$body"
        val b = hmacBytes(payload)
        val sb = StringBuilder()
        for (i in 0 until 4) sb.append(CHARS[(b[i].toInt() and 0xFF) % CHARS.length])
        return sb.toString()
    }

    fun makeCustomKey(body: String, role: KeyRole, expiresAt: Long): String {
        // buang prefix LIPPX-... kalau user nempel format lama
        var b = body.trim().uppercase()
        b = b.removePrefix("LIPPX-")
        b = b.replace("PERMN-", "").replace("OWN-", "").replace("OWNER-", "")
             .replace("ADM-", "").replace("ADMIN-", "").replace("DEV-", "")
             .replace("MEM-", "").replace("MEMBER-", "")
        b = b.trim('-')

        val expStr = if (expiresAt == Long.MAX_VALUE) "PERMN" else (expiresAt / 1000).toString()
        val sig = customSig(role, expiresAt, b)
        return when (role) {
            KeyRole.ADMIN -> "LIPPX-ADMIN-$b-$sig"
            KeyRole.OWNER -> "LIPPX-OWNER-$b-$sig"
            KeyRole.DEVELOPER -> "LIPPX-DEV-$b-$sig"
            KeyRole.MEMBER -> "LIPPX-$b-$sig"
        }
    }

    fun verifyCustomKey(key: String): KeyData? {
        val k = key.trim().uppercase()
        val p = k.split("-")
        if (p.size < 3 || p[0] != "LIPPX") return null
        val role: KeyRole
        val startIdx: Int
        when (p[1]) {
            "ADMIN" -> { role = KeyRole.ADMIN; startIdx = 2 }
            "OWNER" -> { role = KeyRole.OWNER; startIdx = 2 }
            "DEV" -> { role = KeyRole.DEVELOPER; startIdx = 2 }
            else -> { role = KeyRole.MEMBER; startIdx = 1 }
        }
        if (p.size <= startIdx + 1) return null
        val sig = p.last()
        val body = p.subList(startIdx, p.size - 1).joinToString("-")
        // cari expiry dari body? default permanent karena custom day disimpan di prefix bila perlu
        // verifikasi pakai exp yang tersimpan dalam sig — kita coba exp PERMANEN dulu
        val exp = Long.MAX_VALUE
        if (customSig(role, exp, body) != sig) return null
        return KeyData(k, role, exp, "CUSTOM", "")
    }


    // ===== DEVICE BINDING (Opsi 1: manual via WA) =====
    private fun deviceSig(role: KeyRole, exp: Long, body: String, dev: String): String {
        val payload = "DEV:$role:$exp:$body:$dev"
        val b = hmacBytes(payload)
        val sb = StringBuilder()
        for (i in 0 until 4) sb.append(CHARS[(b[i].toInt() and 0xFF) % CHARS.length])
        return sb.toString()
    }

    fun makeBoundKey(role: KeyRole, expiresAt: Long, customBody: String, deviceId: String): String {
        val expStr = if (expiresAt == Long.MAX_VALUE) "PERMN" else (expiresAt / 1000).toString()
        val dev = deviceId.trim().uppercase()
        val body = customBody.trim().uppercase().removePrefix("LIPPX-").trim('-')
        val sig = deviceSig(role, expiresAt, body.ifEmpty { "KEY" }, dev)
        val tag = when (role) {
            KeyRole.ADMIN -> "ADMIN"
            KeyRole.OWNER -> "OWNER"
            KeyRole.DEVELOPER -> "DEV"
            KeyRole.MEMBER -> ""
        }
        val core = if (tag.isEmpty()) "LIPPX-$dev-$expStr-$sig" else "LIPPX-$tag-$dev-$expStr-$sig"
        return core
    }

    fun parseBoundDevice(key: String): String? {
        val p = key.trim().uppercase().split("-")
        // format: LIPPX-<TAG>-<DEV8>-<EXP>-<SIG> atau LIPPX-<DEV8>-<EXP>-<SIG>
        return when {
            p.size >= 5 && p[0] == "LIPPX" && p[1] in listOf("ADMIN","OWNER","DEV") -> p[2]
            p.size >= 4 && p[0] == "LIPPX" -> p[1]
            else -> null
        }
    }

    fun verifyBoundKey(key: String, currentDeviceId: String): KeyData? {
        val k = key.trim().uppercase()
        val p = k.split("-")
        val role: KeyRole
        val dev: String
        val expStr: String
        val sig: String
        when {
            p.size >= 5 && p[0] == "LIPPX" && p[1] == "ADMIN" -> { role = KeyRole.ADMIN; dev = p[2]; expStr = p[3]; sig = p[4] }
            p.size >= 5 && p[0] == "LIPPX" && p[1] == "OWNER" -> { role = KeyRole.OWNER; dev = p[2]; expStr = p[3]; sig = p[4] }
            p.size >= 5 && p[0] == "LIPPX" && p[1] == "DEV" -> { role = KeyRole.DEVELOPER; dev = p[2]; expStr = p[3]; sig = p[4] }
            p.size >= 4 && p[0] == "LIPPX" -> { role = KeyRole.MEMBER; dev = p[1]; expStr = p[2]; sig = p[3] }
            else -> return null
        }
        if (dev != currentDeviceId.trim().uppercase()) return null
        val exp = if (expStr == "PERMN") Long.MAX_VALUE else (expStr.toLongOrNull() ?: return null) * 1000L
        val body = "KEY"
        val expected = deviceSig(role, exp, body, dev)
        if (sig != expected) return null
        if (exp != Long.MAX_VALUE && System.currentTimeMillis() > exp) return null
        return KeyData(k, role, exp, dev, "")
    }


    // ===== RESELLER BOUND (4 char hash device) =====
    private fun resellerDev4(dev: String): String {
        val payload = "ADMIN:$dev:$SECRET"
        val b = hmacBytes(payload)
        val sb = StringBuilder()
        for (i in 0 until 4) sb.append(CHARS[(b[i].toInt() and 0xFF) % CHARS.length])
        return sb.toString()
    }

    fun makeBoundKeyLegacy(deviceId: String): String {
        val dev = deviceId.trim().uppercase()
        return "LIPPX-ADMIN-${resellerDev4(dev)}"
    }

    fun verifyBoundKeyLegacy(key: String, currentDeviceId: String): KeyData? {
        val k = key.trim().uppercase()
        val parts = k.split("-")
        if (parts.size != 4 || parts[0] != "RESELLER" || parts[1] != "NOVAX" || parts[2] != "LIPPX") return null
        val dev = currentDeviceId.trim().uppercase()
        if (parts[3] != resellerDev4(dev)) return null
        return KeyData(k, KeyRole.ADMIN, Long.MAX_VALUE, "RESELLER", "")
    }

    fun lookup(ctx: Context, key: String): KeyData? {
        if (isBlacklisted(ctx, key)) return null
        val k = key.trim().uppercase()
        verifyBoundKeyLegacy(k, deviceId(ctx))?.let { return it }
        verifyBoundKey(k, deviceId(ctx))?.let { return it }
        if (DEVELOPER_KEYS.any { it.uppercase() == k } && !isBlacklisted(ctx, k)) return KeyData(k, KeyRole.DEVELOPER, Long.MAX_VALUE, k, "DEV00000")
            // Cuma balikin kalau belum dihapus manual dari generated list
            if (removed) return KeyData(k, KeyRole.DEVELOPER, Long.MAX_VALUE, k, "DEV00000")
        }
        if (k in encoded.map { decode(it) }) return KeyData(k, KeyRole.MEMBER, Long.MAX_VALUE, "HARDCODED", "OLD00000")
        verifyCustomKey(k)?.let { return it }
        verifyShortKey(k)?.let { return it }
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

    private fun generateId(): String {
        val rnd = SecureRandom()
        val sb = StringBuilder()
        for (i in 1..8) sb.append(rnd.nextInt(10))
        return sb.toString()
    }

    // generateKey tetap dipakai AdminScreen -> sekarang balikin short HMAC key
    fun generateKey(role: KeyRole, durationDays: Int?, ownerKey: String): String {
        return makeShortKey(role)
    }

    fun canGenerate(self: KeyRole, target: KeyRole): Boolean {
        return when (self) {
            KeyRole.DEVELOPER -> true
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
    fun isDeviceAllowed(ctx: Context, key: String): Boolean {
        val prefs = Prefs(ctx)
        val dev = deviceId(ctx)
        val bound = prefs.boundDevice
        if (bound.isEmpty()) {
            prefs.boundDevice = dev
            return true
        }
        return bound == dev
    }

    fun bindIfNeeded(ctx: Context, key: String) {
        val prefs = Prefs(ctx)
        if (prefs.boundDevice.isEmpty()) prefs.boundDevice = deviceId(ctx)
    }


    fun blacklistKey(ctx: Context, key: String) {
        val sp = ctx.getSharedPreferences("lipp_blacklist", Context.MODE_PRIVATE)
        val set = sp.getStringSet("keys", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        set.add(key.uppercase())
        sp.edit().putStringSet("keys", set).apply()
    }

    fun isBlacklisted(ctx: Context, key: String): Boolean {
        val sp = ctx.getSharedPreferences("lipp_blacklist", Context.MODE_PRIVATE)
        return sp.getStringSet("keys", emptySet())?.contains(key.uppercase()) == true
    }
}
