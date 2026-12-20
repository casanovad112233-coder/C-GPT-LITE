package com.cgptlite.app.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class BackendConnection(val baseUrl: String, val bearerToken: String)

/** Keeps the backend token encrypted at rest with a key held by Android Keystore. */
class BackendConnectionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("cgpt_backend_connection", Context.MODE_PRIVATE)

    fun savedBaseUrl() = prefs.getString(KEY_URL, "") ?: ""
    fun hasToken() = !prefs.getString(KEY_TOKEN, null).isNullOrBlank()

    fun current(): BackendConnection? {
        val url = savedBaseUrl()
        val encrypted = prefs.getString(KEY_TOKEN, null) ?: return null
        if (url.isBlank()) return null
        return BackendConnection(url, decrypt(encrypted))
    }

    fun save(rawUrl: String, rawToken: String) {
        val url = validateBaseUrl(rawUrl)
        val token = rawToken.trim().ifEmpty { current()?.bearerToken.orEmpty() }
        require(token.length >= 20) { "Enter a backend bearer token of at least 20 characters." }
        check(prefs.edit().putString(KEY_URL, url).putString(KEY_TOKEN, encrypt(token)).commit()) {
            "Could not save the backend connection securely."
        }
    }

    fun clear() {
        check(prefs.edit().clear().commit()) { "Could not clear the saved backend connection." }
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (keys.containsAlias(KEY_ALIAS)) keys.deleteEntry(KEY_ALIAS)
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String {
        val bytes = Base64.decode(value, Base64.NO_WRAP)
        require(bytes.size > IV_SIZE) { "Saved token is damaged. Re-enter it in AI Hub." }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, IV_SIZE)))
        return String(cipher.doFinal(bytes.copyOfRange(IV_SIZE, bytes.size)), Charsets.UTF_8)
    }

    private fun key(): SecretKey {
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keys.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }

    companion object {
        private const val KEY_ALIAS = "cgptlite.backend.token.v1"
        private const val KEY_URL = "base_url"
        private const val KEY_TOKEN = "encrypted_bearer_token"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12

        fun validateBaseUrl(raw: String): String {
            val url = raw.trim().trimEnd('/')
            val uri = runCatching { URI(url) }.getOrElse { throw IllegalArgumentException("Enter a valid HTTPS backend URL.") }
            require(uri.scheme.equals("https", true) && !uri.host.isNullOrBlank()) {
                "The backend URL must use HTTPS and include a host."
            }
            require(uri.userInfo == null && uri.query == null && uri.fragment == null) {
                "Do not include credentials, query parameters, or fragments in the backend URL."
            }
            return url
        }
    }
}
