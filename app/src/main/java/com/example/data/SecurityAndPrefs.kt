package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.msomajiDataStore: DataStore<Preferences> by preferencesDataStore(name = "msomaji_prefs")

object PasswordHasher {
    private val random = SecureRandom()

    fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        random.nextBytes(salt)
        val saltHex = salt.joinToString("") { "%02x".format(it) }
        val digest = sha256("$saltHex:$password")
        return "$saltHex$$digest"
    }

    fun verifyPassword(password: String, stored: String): Boolean {
        val parts = stored.split("$")
        if (parts.size != 2) return false
        val expected = sha256("${parts[0]}:$password")
        return expected.equals(parts[1], ignoreCase = true)
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

class SessionPreferences(private val context: Context) {
    private val KEY_USER_ID = longPreferencesKey("logged_in_user_id")
    private val KEY_PHP_SERVER_URL = stringPreferencesKey("php_server_url")

    val currentUserId: Flow<Long?> = context.msomajiDataStore.data.map { prefs ->
        val id = prefs[KEY_USER_ID] ?: -1L
        if (id > 0L) id else null
    }

    val phpServerUrl: Flow<String> = context.msomajiDataStore.data.map { prefs ->
        prefs[KEY_PHP_SERVER_URL] ?: ""
    }

    suspend fun setCurrentUserId(userId: Long?) {
        context.msomajiDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(KEY_USER_ID)
            } else {
                prefs[KEY_USER_ID] = userId
            }
        }
    }

    suspend fun setPhpServerUrl(url: String) {
        context.msomajiDataStore.edit { prefs ->
            prefs[KEY_PHP_SERVER_URL] = url.trim().trimEnd('/')
        }
    }
}
