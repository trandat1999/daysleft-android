package com.datnuclear.daysleft.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.datnuclear.daysleft.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val onboardingKey = booleanPreferencesKey("onboarding_done")
    private val proKey = booleanPreferencesKey("is_pro")
    private val debugProKey = booleanPreferencesKey("debug_pro")

    val onboardingDone: Flow<Boolean> = context.settingsDataStore.data.map { it[onboardingKey] == true }

    val storePro: Flow<Boolean> = context.settingsDataStore.data.map { it[proKey] == true }

    /** Debug builds can pretend to be Pro. Release builds ignore the override. */
    val isPro: Flow<Boolean> = combine(
        context.settingsDataStore.data.map { it[proKey] == true },
        context.settingsDataStore.data.map { it[debugProKey] == true },
    ) { purchased, debugOverride ->
        purchased || (BuildConfig.DEBUG && debugOverride)
    }

    suspend fun setOnboardingDone() {
        context.settingsDataStore.edit { it[onboardingKey] = true }
    }

    suspend fun setStorePro(pro: Boolean) {
        context.settingsDataStore.edit { it[proKey] = pro }
    }

    suspend fun setDebugPro(pro: Boolean) {
        context.settingsDataStore.edit { it[debugProKey] = pro }
    }
}
