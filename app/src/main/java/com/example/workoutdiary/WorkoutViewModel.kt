package com.example.workoutdiary

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutdiary.data.AppDatabase
import com.example.workoutdiary.data.Exercise
import com.example.workoutdiary.data.Workout
import com.example.workoutdiary.data.WorkoutRepository
import com.example.workoutdiary.data.WorkoutSet
import kotlinx.coroutines.launch

/**
 * Состояние экрана и CRUD-операции с базой тренировок.
 */
class WorkoutViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = WorkoutRepository(AppDatabase.getInstance(app.applicationContext))

    var exercises by mutableStateOf<List<Exercise>>(emptyList())
        private set
    var workouts by mutableStateOf<List<Workout>>(emptyList())
        private set
    var sets by mutableStateOf<List<WorkoutSet>>(emptyList())
        private set
    var selectedWorkoutId by mutableStateOf<Long?>(null)
        private set

    init {
        viewModelScope.launch {
            repository.seedExercises()
            refresh()
        }
    }

    fun refresh() = viewModelScope.launch {
        exercises = repository.getAllExercises()
        workouts = repository.getAllWorkouts()
        sets = selectedWorkoutId?.let { repository.getWorkoutSets(it) } ?: emptyList()
    }

    fun selectWorkout(id: Long) {
        selectedWorkoutId = id
        viewModelScope.launch { sets = repository.getWorkoutSets(id) }
    }

    fun addExercise(name: String, muscleGroup: String) = viewModelScope.launch {
        repository.addExercise(name.trim(), muscleGroup.trim())
        refresh()
    }

    fun updateExercise(exercise: Exercise) = viewModelScope.launch {
        repository.updateExercise(exercise)
        refresh()
    }

    fun deleteExercise(exercise: Exercise) = viewModelScope.launch {
        repository.deleteExercise(exercise)
        refresh()
    }

    fun addWorkout(notes: String?) = viewModelScope.launch {
        repository.createWorkout(System.currentTimeMillis(), notes?.trim().takeUnless { it.isNullOrBlank() })
        refresh()
    }

    fun updateWorkout(workout: Workout) = viewModelScope.launch {
        repository.updateWorkout(workout)
        refresh()
    }

    fun deleteWorkout(id: Long) = viewModelScope.launch {
        repository.deleteWorkout(id)
        if (selectedWorkoutId == id) selectedWorkoutId = null
        refresh()
    }

    fun addSet(workoutId: Long, exerciseId: Long, weight: Double, reps: Int) = viewModelScope.launch {
        repository.addSet(workoutId, exerciseId, weight, reps)
        refresh()
    }

    fun updateSet(set: WorkoutSet) = viewModelScope.launch {
        repository.updateSet(set)
        refresh()
    }

    fun deleteSet(set: WorkoutSet) = viewModelScope.launch {
        repository.deleteSet(set)
        refresh()
    }
}
