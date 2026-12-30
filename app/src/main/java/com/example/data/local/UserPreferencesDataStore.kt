package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ComplainantTier
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sapuDataStore: DataStore<Preferences> by preferencesDataStore(name = "sapu_user_prefs")

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE = stringPreferencesKey("phone")
        val KELURAHAN = stringPreferencesKey("kelurahan")
        val ADDRESS_DETAIL = stringPreferencesKey("address_detail")
        val NIK_OPTIONAL = stringPreferencesKey("nik_optional")
        val TIER = stringPreferencesKey("tier")
        val GAS_URL = stringPreferencesKey("gas_url")
        val SLIDE_AUTO_MODE = booleanPreferencesKey("slide_auto_mode")
        val LAST_SLIDE_INDEX = intPreferencesKey("last_slide_index")
    }

    val userProfileFlow: Flow<UserProfile> = context.sapuDataStore.data.map { prefs ->
        UserProfile(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            fullName = prefs[Keys.FULL_NAME] ?: "",
            phone = prefs[Keys.PHONE] ?: "",
            kelurahan = prefs[Keys.KELURAHAN] ?: "",
            addressDetail = prefs[Keys.ADDRESS_DETAIL] ?: "",
            nikOptional = prefs[Keys.NIK_OPTIONAL] ?: "",
            tier = ComplainantTier.fromGasCode(prefs[Keys.TIER]),
            gasUrl = com.example.util.SapuConstants.DEFAULT_GAS_URL,
            slideAutoMode = prefs[Keys.SLIDE_AUTO_MODE] ?: true,
            lastSlideIndex = prefs[Keys.LAST_SLIDE_INDEX] ?: 0
        )
    }

    suspend fun saveLoginProfile(
        fullName: String,
        phone: String,
        kelurahan: String,
        addressDetail: String,
        nikOptional: String,
        tier: ComplainantTier
    ) {
        context.sapuDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.FULL_NAME] = fullName.trim()
            prefs[Keys.PHONE] = phone.trim()
            prefs[Keys.KELURAHAN] = kelurahan.trim()
            prefs[Keys.ADDRESS_DETAIL] = addressDetail.trim()
            prefs[Keys.NIK_OPTIONAL] = nikOptional.trim()
            prefs[Keys.TIER] = tier.gasCode
        }
    }

    suspend fun updateTier(tier: ComplainantTier) {
        context.sapuDataStore.edit { prefs ->
            prefs[Keys.TIER] = tier.gasCode
        }
    }

    suspend fun updateGasUrl(url: String) {
        context.sapuDataStore.edit { prefs ->
            prefs[Keys.GAS_URL] = url.trim()
        }
    }

    suspend fun updateSlideMode(autoMode: Boolean, slideIndex: Int) {
        context.sapuDataStore.edit { prefs ->
            prefs[Keys.SLIDE_AUTO_MODE] = autoMode
            prefs[Keys.LAST_SLIDE_INDEX] = slideIndex
        }
    }

    suspend fun logout() {
        context.sapuDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.FULL_NAME] = ""
            prefs[Keys.PHONE] = ""
            prefs[Keys.KELURAHAN] = ""
            prefs[Keys.ADDRESS_DETAIL] = ""
            prefs[Keys.NIK_OPTIONAL] = ""
        }
    }
}
