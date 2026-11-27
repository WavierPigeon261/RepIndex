package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class RepIndexUiState(
    val selectedTab: AppTab = AppTab.PLAN_MOVES,
    val selectedExerciseForSheet: Exercise? = null,
    val jargonQuery: String = "",
    val expandedJargonIds: Set<String> = setOf("reps", "sets"),
    val bodyWeightKg: Float = 60f,
    val weightInputText: String = "60",
    val selectedFoodFilter: FoodFilter = FoodFilter.ALL,
    val checkedGrowthRules: Set<String> = emptySet(),
    val completedSets: Set<String> = emptySet(),
    val completedCalendarSlots: Set<String> = emptySet(),
    val timerTotalSeconds: Int = 60,
    val timerRemainingSeconds: Int = 60,
    val isTimerRunning: Boolean = false,
    val timerFinishedAlert: Boolean = false,
) {
    val dailyProteinGrams: Int
        get() = WorkoutData.calculateDailyProtein(bodyWeightKg)

    val perMealProteinGrams: Int
        get() = WorkoutData.calculatePerMealProtein(dailyProteinGrams)

    val completedSetsCount: Int
        get() = completedSets.size

    val currentStreak: Int
        get() = WorkoutData.calculateCurrentStreak(completedCalendarSlots)

    val filteredJargonTerms: List<JargonTerm>
        get() {
            val q = jargonQuery.trim().lowercase()
            if (q.isEmpty()) return WorkoutData.jargonTerms
            return WorkoutData.jargonTerms.filter { item ->
                item.term.lowercase().contains(q) ||
                    item.shortTag.lowercase().contains(q) ||
                    item.explanation.lowercase().contains(q) ||
                    item.example.lowercase().contains(q)
            }
        }

    val filteredFoods: List<FoodExample>
        get() = WorkoutData.filterFoods(selectedFoodFilter)
}

sealed interface TrackerFeedbackEvent {
    data object TimerCompleted : TrackerFeedbackEvent
    data class ShowMessage(val messageResId: Int) : TrackerFeedbackEvent
}

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(RepIndexUiState())
    val uiState: StateFlow<RepIndexUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TrackerFeedbackEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<TrackerFeedbackEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.persistedState.collect { persisted ->
                _uiState.update { current ->
                    current.copy(
                        completedSets = persisted.completedSets,
                        completedCalendarSlots = persisted.completedCalendarSlots,
                        bodyWeightKg = persisted.bodyWeightKg,
                        weightInputText = persisted.bodyWeightKg.roundToInt().toString(),
                        checkedGrowthRules = persisted.checkedGrowthRules,
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openExerciseSheet(exercise: Exercise) {
        _uiState.update { it.copy(selectedExerciseForSheet = exercise) }
    }

    fun closeExerciseSheet() {
        _uiState.update { it.copy(selectedExerciseForSheet = null) }
    }

    fun updateJargonQuery(query: String) {
        _uiState.update { it.copy(jargonQuery = query) }
    }

    fun toggleJargonExpanded(termId: String) {
        _uiState.update { current ->
            val updated = if (termId in current.expandedJargonIds) {
                current.expandedJargonIds - termId
            } else {
                current.expandedJargonIds + termId
            }
            current.copy(expandedJargonIds = updated)
        }
    }

    fun updateWeightFromSlider(weightKg: Float) {
        val clamped = weightKg.roundToInt().coerceIn(35, 120).toFloat()
        _uiState.update {
            it.copy(
                bodyWeightKg = clamped,
                weightInputText = clamped.roundToInt().toString(),
            )
        }
        viewModelScope.launch {
            repository.saveBodyWeightKg(clamped)
        }
    }

    fun updateWeightFromText(rawText: String) {
        val digitsOnly = rawText.filter { it.isDigit() }.take(3)
        val parsed = digitsOnly.toIntOrNull()
        if (parsed != null) {
            val clamped = parsed.coerceIn(35, 120).toFloat()
            _uiState.update {
                it.copy(
                    weightInputText = digitsOnly,
                    bodyWeightKg = clamped,
                )
            }
            if (parsed in 35..120) {
                viewModelScope.launch {
                    repository.saveBodyWeightKg(clamped)
                }
            }
        } else {
            _uiState.update { it.copy(weightInputText = digitsOnly) }
        }
    }

    fun commitWeightTextIfNeeded() {
        val current = _uiState.value
        val parsed = current.weightInputText.toIntOrNull()
        val finalWeight = (parsed ?: current.bodyWeightKg.roundToInt()).coerceIn(35, 120).toFloat()
        _uiState.update {
            it.copy(
                bodyWeightKg = finalWeight,
                weightInputText = finalWeight.roundToInt().toString(),
            )
        }
        viewModelScope.launch {
            repository.saveBodyWeightKg(finalWeight)
        }
    }

    fun selectFoodFilter(filter: FoodFilter) {
        _uiState.update { it.copy(selectedFoodFilter = filter) }
    }

    fun toggleGrowthRule(ruleId: String) {
        val updated = _uiState.value.checkedGrowthRules.let { current ->
            if (ruleId in current) current - ruleId else current + ruleId
        }
        _uiState.update { it.copy(checkedGrowthRules = updated) }
        viewModelScope.launch {
            repository.saveCheckedGrowthRules(updated)
        }
    }

    fun toggleSetCompletion(exerciseId: String, setNumber: Int) {
        val key = WorkoutData.setKey(exerciseId, setNumber)
        val updated = _uiState.value.completedSets.let { current ->
            if (key in current) current - key else current + key
        }
        _uiState.update { it.copy(completedSets = updated) }
        viewModelScope.launch {
            repository.saveCompletedSets(updated)
        }
    }

    fun resetSessionSets() {
        _uiState.update { it.copy(completedSets = emptySet()) }
        viewModelScope.launch {
            repository.saveCompletedSets(emptySet())
        }
    }

    fun finishAndLogWorkout() {
        val currentSlots = _uiState.value.completedCalendarSlots
        val nextSlot = WorkoutData.nextOpenCalendarSlot(currentSlots)
        if (nextSlot == null) {
            _events.tryEmit(TrackerFeedbackEvent.ShowMessage(R.string.snackbar_calendar_full))
            return
        }
        val updatedSlots = currentSlots + nextSlot
        _uiState.update {
            it.copy(
                completedCalendarSlots = updatedSlots,
                completedSets = emptySet(),
            )
        }
        viewModelScope.launch {
            repository.saveCalendarSlots(updatedSlots)
            repository.saveCompletedSets(emptySet())
            _events.emit(TrackerFeedbackEvent.ShowMessage(R.string.snackbar_workout_logged))
        }
    }

    fun toggleCalendarSlot(week: Int, session: Int) {
        val key = WorkoutData.calendarSlotKey(week, session)
        val updated = _uiState.value.completedCalendarSlots.let { current ->
            if (key in current) current - key else current + key
        }
        _uiState.update { it.copy(completedCalendarSlots = updated) }
        viewModelScope.launch {
            repository.saveCalendarSlots(updated)
        }
    }

    fun selectTimerPreset(seconds: Int) {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timerTotalSeconds = seconds,
                timerRemainingSeconds = seconds,
                isTimerRunning = false,
                timerFinishedAlert = false,
            )
        }
    }

    fun startSixtySecondRest() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timerTotalSeconds = 60,
                timerRemainingSeconds = 60,
                isTimerRunning = true,
                timerFinishedAlert = false,
            )
        }
        launchCountdownLoop()
    }

    fun toggleTimerStartPause() {
        val current = _uiState.value
        if (current.isTimerRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(isTimerRunning = false) }
        } else {
            val startFrom = if (current.timerRemainingSeconds <= 0) {
                current.timerTotalSeconds
            } else {
                current.timerRemainingSeconds
            }
            _uiState.update {
                it.copy(
                    timerRemainingSeconds = startFrom,
                    isTimerRunning = true,
                    timerFinishedAlert = false,
                )
            }
            launchCountdownLoop()
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timerRemainingSeconds = it.timerTotalSeconds,
                isTimerRunning = false,
                timerFinishedAlert = false,
            )
        }
    }

    private fun launchCountdownLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val remaining = _uiState.value.timerRemainingSeconds
                if (remaining <= 1) {
                    _uiState.update {
                        it.copy(
                            timerRemainingSeconds = 0,
                            isTimerRunning = false,
                            timerFinishedAlert = true,
                        )
                    }
                    _events.emit(TrackerFeedbackEvent.TimerCompleted)
                    break
                } else {
                    _uiState.update {
                        it.copy(timerRemainingSeconds = remaining - 1)
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
