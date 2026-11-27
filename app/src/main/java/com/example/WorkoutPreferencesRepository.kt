package com.example

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.workoutDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "repindex_preferences",
)

data class PersistedWorkoutState(
    val completedSets: Set<String> = emptySet(),
    val completedCalendarSlots: Set<String> = emptySet(),
    val bodyWeightKg: Float = 60f,
    val checkedGrowthRules: Set<String> = emptySet(),
)

class WorkoutPreferencesRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_SETS = stringSetPreferencesKey("completed_sets")
        val COMPLETED_CALENDAR_SLOTS = stringSetPreferencesKey("completed_calendar_slots")
        val BODY_WEIGHT_KG = floatPreferencesKey("body_weight_kg")
        val CHECKED_GROWTH_RULES = stringSetPreferencesKey("checked_growth_rules")
    }

    val persistedState: Flow<PersistedWorkoutState> = context.workoutDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PersistedWorkoutState(
                completedSets = prefs[Keys.COMPLETED_SETS] ?: emptySet(),
                completedCalendarSlots = prefs[Keys.COMPLETED_CALENDAR_SLOTS] ?: emptySet(),
                bodyWeightKg = (prefs[Keys.BODY_WEIGHT_KG] ?: 60f).coerceIn(35f, 120f),
                checkedGrowthRules = prefs[Keys.CHECKED_GROWTH_RULES] ?: emptySet(),
            )
        }

    suspend fun saveCompletedSets(sets: Set<String>) {
        context.workoutDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_SETS] = sets
        }
    }

    suspend fun saveCalendarSlots(slots: Set<String>) {
        context.workoutDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_CALENDAR_SLOTS] = slots
        }
    }

    suspend fun saveBodyWeightKg(weightKg: Float) {
        context.workoutDataStore.edit { prefs ->
            prefs[Keys.BODY_WEIGHT_KG] = weightKg.coerceIn(35f, 120f)
        }
    }

    suspend fun saveCheckedGrowthRules(rules: Set<String>) {
        context.workoutDataStore.edit { prefs ->
            prefs[Keys.CHECKED_GROWTH_RULES] = rules
        }
    }
}
