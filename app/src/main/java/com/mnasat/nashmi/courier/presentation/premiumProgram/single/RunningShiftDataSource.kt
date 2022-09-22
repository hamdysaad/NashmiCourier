package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RunningShiftDataSource @Inject constructor(
    @ApplicationContext val context: Context
) {

    val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "runningShift")
    private val NEXT_SHIFT_KEY = stringPreferencesKey("runningShift")

    fun read(): Flow<String> {
        return context.dataStore.data.map {
            it[NEXT_SHIFT_KEY] ?: ""
        }
    }

    fun save(runningShift: RunningShift?) {
        CoroutineScope(Dispatchers.IO).launch {
            context.dataStore.edit { preferences ->
                preferences[NEXT_SHIFT_KEY] = Gson().toJson(runningShift)
            }
        }
    }

}