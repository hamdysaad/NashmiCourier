package com.mnasat.nashmi.courier.data.datasource.localprefrences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceLocalPreferencesDataSource(val context: Context) {

    val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")
    val REWARDS_LIST = stringSetPreferencesKey("rewards_settings")

    fun getStoredRewards (): Flow<Set<String>> {
         return context.dataStore.data.map {
             it[REWARDS_LIST] ?: emptySet()
         }
    }

    suspend fun saveRewardId(rewardsList : Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[REWARDS_LIST] = rewardsList
        }
    }

}