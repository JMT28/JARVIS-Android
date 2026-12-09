
package com.jarvis.assistant.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "jarvis_settings"
)

class UserPreferencesRepository(
    private val context: Context
) {
    private companion object {
        val ADDRESS_FORM = stringPreferencesKey("address_form")
    }

    val addressForm: Flow<String> =
        context.dataStore.data.map { preferences ->
            preferences[ADDRESS_FORM] ?: "senhor"
        }

    suspend fun saveAddressForm(value: String) {
        context.dataStore.edit { preferences ->
            preferences[ADDRESS_FORM] = value
        }
    }
}
