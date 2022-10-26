package com.mnasat.nashmi.courier.data.datasource.localprefrences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class FinanceLocalPreferencesDataSource @Inject constructor(
    @ApplicationContext val context: Context
) {

    val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
    val REWARDS_LIST = stringSetPreferencesKey("rewards_settings")

    fun getStoredRewards(): Flow<Set<String>> {
        return context.dataStore.data.map {
            Timber.e("flow List " + it[REWARDS_LIST])
            it[REWARDS_LIST] ?: emptySet()
        }
    }

    suspend fun saveRewardId(rewardsList: Set<String>) {
        context.dataStore.edit { preferences ->
            Timber.e("flow List $rewardsList")
            Timber.e("flow List before " + preferences[REWARDS_LIST])
            preferences[REWARDS_LIST] = rewardsList
            Timber.e("flow List after " + preferences[REWARDS_LIST])

        }
    }

}