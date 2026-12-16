package com.example.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.util.SimpleJson
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object SakinaSecurity {
    private const val PREFS_FILE = "sakina_secure_prefs"
    private const val KEY_DB_PASSPHRASE = "secure_db_passphrase_b64"
    private const val KEY_PIN_HASH = "secure_pin_pbkdf2_v2"
    private const val KEY_PIN_SALT = "secure_pin_salt_v2"
    private const val KEY_LEGACY_PIN_HASH = "pin_hash"
    private const val KEY_FAILED_ATTEMPTS = "pin_failed_attempts"
    private const val KEY_LOCKOUT_UNTIL = "pin_lockout_until_ms"

    private const val BACKUP_FORMAT = "sakina_encrypted_backup_v1"
    private const val BACKUP_PBKDF2_ITERATIONS = 100_000
    private const val B64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private fun getSecurePrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getOrCreateDbPassphrase(context: Context): ByteArray {
        val prefs = getSecurePrefs(context)
        val existingB64 = prefs.getString(KEY_DB_PASSPHRASE, null)
        if (existingB64 != null) {
            return decodeBase64(existingB64)
        }
        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val newB64 = encodeBase64(randomBytes)
        prefs.edit().putString(KEY_DB_PASSPHRASE, newB64).apply()
        return randomBytes
    }

    fun hashPinPbkdf2(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 65536, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return encodeBase64(hash)
    }

    fun generateSalt(bytes: Int = 16): ByteArray {
        val salt = ByteArray(bytes)
        SecureRandom().nextBytes(salt)
        return salt
    }

    fun savePin(context: Context, pin: String) {
        val salt = generateSalt()
        val hash = hashPinPbkdf2(pin, salt)
        val prefs = getSecurePrefs(context)
        prefs.edit()
            .putString(KEY_PIN_HASH, hash)
            .putString(KEY_PIN_SALT, encodeBase64(salt))
            .remove(KEY_LEGACY_PIN_HASH)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
    }

    fun verifyPin(context: Context, inputPin: String): Pair<Boolean, Long> {
        val prefs = getSecurePrefs(context)
        val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        val now = System.currentTimeMillis()
        if (now < lockoutUntil) {
            return false to (lockoutUntil - now)
        }

        val storedHash = prefs.getString(KEY_PIN_HASH, null)
        val storedSaltB64 = prefs.getString(KEY_PIN_SALT, null)

        if (storedHash != null && storedSaltB64 != null) {
            val salt = decodeBase64(storedSaltB64)
            val inputHash = hashPinPbkdf2(inputPin, salt)
            if (inputHash == storedHash) {
                prefs.edit().putInt(KEY_FAILED_ATTEMPTS, 0).putLong(KEY_LOCKOUT_UNTIL, 0L).apply()
                return true to 0L
            }
        } else {
            val legacySha256 = prefs.getString(KEY_LEGACY_PIN_HASH, null)
            if (legacySha256 != null) {
                val inputSha = com.example.data.SakinaRepository.sha256(inputPin.trim())
                if (inputSha == legacySha256) {
                    savePin(context, inputPin)
                    return true to 0L
                }
            }
        }

        val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
        var newLockout = 0L
        if (attempts >= 5) {
            val penaltySec = (1L shl (attempts - 5).coerceAtMost(6)) * 30L
            newLockout = now + penaltySec * 1000L
        }
        prefs.edit()
            .putInt(KEY_FAILED_ATTEMPTS, attempts)
            .putLong(KEY_LOCKOUT_UNTIL, newLockout)
            .apply()

        return false to (newLockout - now).coerceAtLeast(0L)
    }

    fun clearPin(context: Context) {
        val prefs = getSecurePrefs(context)
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .remove(KEY_LEGACY_PIN_HASH)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
    }

    private fun deriveAesKeyFromPassword(password: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        return SecretKeySpec(derived, "AES")
    }

    /**
     * Encrypts [plainJson] using PBKDF2WithHmacSHA256 + AES-256-GCM without embedding keys.
     */
    fun encryptBackupWithPassword(plainJson: String, password: String): String {
        require(password.isNotEmpty()) { "Password must not be empty" }
        val salt = generateSalt(16)
        val iv = generateSalt(12)
        val keySpec = deriveAesKeyFromPassword(password, salt, BACKUP_PBKDF2_ITERATIONS)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))

        return SimpleJson.stringifyFlatObject(
            listOf(
                "format" to BACKUP_FORMAT,
                "kdf" to "PBKDF2WithHmacSHA256",
                "iterations" to BACKUP_PBKDF2_ITERATIONS,
                "salt" to encodeBase64(salt),
                "iv" to encodeBase64(iv),
                "ciphertext" to encodeBase64(ciphertext)
            )
        )
    }

    fun isEncryptedBackupEnvelope(rawContent: String): Boolean {
        return runCatching {
            SimpleJson.parseObject(rawContent).optStr("format") == BACKUP_FORMAT
        }.getOrDefault(false)
    }

    fun decryptBackupWithPassword(envelopeJson: String, password: String): String? {
        if (password.isEmpty()) return null
        return runCatching {
            val obj = SimpleJson.parseObject(envelopeJson)
            if (obj.optStr("format") != BACKUP_FORMAT) return null
            val iterations = obj.optInt("iterations", BACKUP_PBKDF2_ITERATIONS).coerceAtLeast(1000)
            val salt = decodeBase64(obj.str("salt"))
            val iv = decodeBase64(obj.str("iv"))
            val ciphertext = decodeBase64(obj.str("ciphertext"))
            val keySpec = deriveAesKeyFromPassword(password, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrNull()
    }

    internal fun encodeBase64(data: ByteArray): String {
        val out = StringBuilder((data.size + 2) / 3 * 4)
        var i = 0
        while (i < data.size) {
            val b0 = data[i].toInt() and 0xFF
            val b1 = if (i + 1 < data.size) data[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < data.size) data[i + 2].toInt() and 0xFF else 0
            out.append(B64_ALPHABET[b0 shr 2])
            out.append(B64_ALPHABET[((b0 and 0x03) shl 4) or (b1 shr 4)])
            out.append(if (i + 1 < data.size) B64_ALPHABET[((b1 and 0x0F) shl 2) or (b2 shr 6)] else '=')
            out.append(if (i + 2 < data.size) B64_ALPHABET[b2 and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    internal fun decodeBase64(encoded: String): ByteArray {
        val clean = encoded.trim()
        val out = ByteArrayOutputStream(clean.length * 3 / 4)
        var i = 0
        while (i + 3 < clean.length) {
            val c0 = B64_ALPHABET.indexOf(clean[i])
            val c1 = B64_ALPHABET.indexOf(clean[i + 1])
            val c2 = if (clean[i + 2] == '=') 0 else B64_ALPHABET.indexOf(clean[i + 2])
            val c3 = if (clean[i + 3] == '=') 0 else B64_ALPHABET.indexOf(clean[i + 3])
            if (c0 < 0 || c1 < 0 || (clean[i + 2] != '=' && c2 < 0) || (clean[i + 3] != '=' && c3 < 0)) {
                throw IllegalArgumentException("Invalid Base64")
            }
            out.write((c0 shl 2) or (c1 shr 4))
            if (clean[i + 2] != '=') out.write(((c1 and 0x0F) shl 4) or (c2 shr 2))
            if (clean[i + 3] != '=') out.write(((c2 and 0x03) shl 6) or c3)
            i += 4
        }
        return out.toByteArray()
    }
}
