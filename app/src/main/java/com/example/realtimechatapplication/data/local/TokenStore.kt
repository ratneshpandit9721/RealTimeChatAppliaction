package com.example.realtimechatapplication.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val tokenKey = stringPreferencesKey("token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userEmailKey = stringPreferencesKey("user_email")

    val token: Flow<String?> = context.dataStore.data.map { prefs -> prefs[tokenKey] }
    val userId: Flow<String?> = context.dataStore.data.map { prefs -> prefs[userIdKey] }
    val userName: Flow<String?> = context.dataStore.data.map { prefs -> prefs[userNameKey] }
    val userEmail: Flow<String?> = context.dataStore.data.map { prefs -> prefs[userEmailKey] }

    suspend fun saveToken(value: String) {
        context.dataStore.edit { it[tokenKey] = value }
    }

    suspend fun saveUser(id: String, name: String, email: String) {
        context.dataStore.edit {
            it[userIdKey] = id
            it[userNameKey] = name
            it[userEmailKey] = email
        }
    }

    suspend fun clear() {
        context.dataStore.edit {
            it.remove(tokenKey)
            it.remove(userIdKey)
            it.remove(userNameKey)
            it.remove(userEmailKey)
        }
    }
}

