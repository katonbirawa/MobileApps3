package com.example.mobileapps3

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Inisialisasi DataStore pada Context
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings_prefs")

class SettingPreferences private constructor(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")

        @Volatile
        private var INSTANCE: SettingPreferences? = null

        fun getInstance(dataStore: DataStore<Preferences>): SettingPreferences {
            return INSTANCE ?: synchronized(this) {
                val instance = SettingPreferences(dataStore)
                INSTANCE = instance
                instance
            }
        }
    }

    // Membaca string URI foto profil secara reaktif
    fun getProfileImageUri(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[PROFILE_IMAGE_URI]
        }
    }

    // Menyimpan string URI foto profil ke DataStore
    suspend fun saveProfileImageUri(uriString: String) {
        dataStore.edit { preferences ->
            preferences[PROFILE_IMAGE_URI] = uriString
        }
    }
}

