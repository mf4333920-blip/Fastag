package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic PIN protection:
 * - Generates a fresh 16-byte SecureRandom salt per PIN.
 * - Hashes the PIN using PBKDF2WithHmacSHA256 (120,000 iterations).
 * - Wraps the derived hash with an AndroidKeyStore AES-256-GCM key when available.
 * - Never stores, logs, or exposes plain-text PIN values.
 */
object PinSecurityManager {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "famapp_pin_wrap_key_v1"
    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val GCM_TAG_BITS = 128

    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 30_000L

    data class HashedPinPayload(
        val saltBase64: String,
        val protectedHashBase64: String,
        val pinLength: Int,
        val keyWrapped: Boolean
    )

    fun createPinHash(pin: String): HashedPinPayload {
        require(pin.length == 4 || pin.length == 6) { "PIN must be 4 or 6 digits" }
        require(pin.all { it.isDigit() }) { "PIN must contain digits only" }

        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val derived = deriveKey(pin.toCharArray(), salt)

        val (storedBytes, wrapped) = wrapWithKeystore(derived)
        // Zero out intermediate derived hash bytes
        derived.fill(0)

        return HashedPinPayload(
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            protectedHashBase64 = Base64.encodeToString(storedBytes, Base64.NO_WRAP),
            pinLength = pin.length,
            keyWrapped = wrapped
        )
    }

    fun verifyPin(
        candidatePin: String,
        saltBase64: String,
        protectedHashBase64: String,
        keyWrapped: Boolean
    ): Boolean {
        if (!candidatePin.all { it.isDigit() }) return false
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val storedPayload = Base64.decode(protectedHashBase64, Base64.NO_WRAP)
            val expectedHash = if (keyWrapped) {
                unwrapWithKeystore(storedPayload)
            } else {
                storedPayload
            }
            val candidateHash = deriveKey(candidatePin.toCharArray(), salt)
            val match = MessageDigest.isEqual(expectedHash, candidateHash)
            expectedHash.fill(0)
            candidateHash.fill(0)
            match
        } catch (_: Exception) {
            false
        }
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    private fun wrapWithKeystore(plainHash: ByteArray): Pair<ByteArray, Boolean> {
        return try {
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plainHash)
            val combined = ByteArray(1 + iv.size + ciphertext.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(ciphertext, 0, combined, 1 + iv.size, ciphertext.size)
            combined to true
        } catch (_: Exception) {
            plainHash.copyOf() to false
        }
    }

    private fun unwrapWithKeystore(combined: ByteArray): ByteArray {
        val ivLen = combined[0].toInt() and 0xFF
        val iv = combined.copyOfRange(1, 1 + ivLen)
        val ciphertext = combined.copyOfRange(1 + ivLen, combined.size)
        val key = getOrCreateKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(ciphertext)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }
}
