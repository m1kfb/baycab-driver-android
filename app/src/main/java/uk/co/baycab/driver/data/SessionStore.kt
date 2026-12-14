package uk.co.baycab.driver.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "baycab_driver_session")

class SessionStore(private val context: Context) {
    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = longPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val DRIVER_PROFILE_ID = longPreferencesKey("driver_profile_id")
        val IS_ONLINE = booleanPreferencesKey("is_online")
    }

    val session: Flow<PersistedSession> = context.dataStore.data.map { prefs ->
        PersistedSession(
            token = prefs[Keys.TOKEN],
            userId = prefs[Keys.USER_ID],
            userName = prefs[Keys.USER_NAME],
            userEmail = prefs[Keys.USER_EMAIL],
            driverProfileId = prefs[Keys.DRIVER_PROFILE_ID],
            isOnline = prefs[Keys.IS_ONLINE] ?: false,
        )
    }

    suspend fun saveAuth(
        token: String,
        userId: Long,
        userName: String,
        userEmail: String,
        driverProfileId: Long?,
        isOnline: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_EMAIL] = userEmail
            if (driverProfileId != null) {
                prefs[Keys.DRIVER_PROFILE_ID] = driverProfileId
            } else {
                prefs.remove(Keys.DRIVER_PROFILE_ID)
            }
            prefs[Keys.IS_ONLINE] = isOnline
        }
    }

    suspend fun setOnline(isOnline: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ONLINE] = isOnline
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}

data class PersistedSession(
    val token: String?,
    val userId: Long?,
    val userName: String?,
    val userEmail: String?,
    val driverProfileId: Long?,
    val isOnline: Boolean,
) {
    val isLoggedIn: Boolean get() = !token.isNullOrBlank()
}