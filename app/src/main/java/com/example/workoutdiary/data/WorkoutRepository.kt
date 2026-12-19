package com.example.workoutdiary.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Единая точка доступа к SQL-запросам.
 * Activity/ViewModel работают только через этот класс.
 */
class WorkoutRepository(db: AppDatabase) {

    private val exerciseDao = db.exerciseDao()
    private val workoutDao = db.workoutDao()
    private val setDao = db.workoutSetDao()

    // ---------- Exercises ----------

    suspend fun seedExercises() = withContext(Dispatchers.IO) {
        if (exerciseDao.getAll().isEmpty()) {
            exerciseDao.insertAll(
                listOf(
                    Exercise(name = "Жим лёжа", muscleGroup = "Грудь"),
                    Exercise(name = "Приседания", muscleGroup = "Ноги"),
                    Exercise(name = "Становая тяга", muscleGroup = "Спина")
                )
            )
        }
    }

    suspend fun addExercise(name: String, muscleGroup: String): Long =
        withContext(Dispatchers.IO) { exerciseDao.insert(Exercise(name = name, muscleGroup = muscleGroup)) }

    suspend fun getAllExercises(): List<Exercise> =
        withContext(Dispatchers.IO) { exerciseDao.getAll() }

    suspend fun getExercisesByGroup(group: String): List<Exercise> =
        withContext(Dispatchers.IO) { exerciseDao.getByMuscleGroup(group) }

    suspend fun updateExercise(exercise: Exercise) =
        withContext(Dispatchers.IO) { exerciseDao.update(exercise) }

    suspend fun deleteExercise(exercise: Exercise) =
        withContext(Dispatchers.IO) { exerciseDao.delete(exercise) }

    // ---------- Workouts ----------

    suspend fun createWorkout(date: Long, notes: String? = null): Long =
        withContext(Dispatchers.IO) { workoutDao.insert(Workout(date = date, notes = notes)) }

    suspend fun updateWorkout(workout: Workout) =
        withContext(Dispatchers.IO) { workoutDao.update(workout) }

    suspend fun deleteWorkout(id: Long) =
        withContext(Dispatchers.IO) { workoutDao.deleteById(id) }   // сеты удалятся каскадно

    suspend fun getAllWorkouts(): List<Workout> =
        withContext(Dispatchers.IO) { workoutDao.getAll() }

    suspend fun getWorkoutById(id: Long): Workout? =
        withContext(Dispatchers.IO) { workoutDao.getById(id) }

    suspend fun getWorkoutsByDateRange(from: Long, to: Long): List<Workout> =
        withContext(Dispatchers.IO) { workoutDao.getByDateRange(from, to) }

    // ---------- Workout Sets ----------

    suspend fun addSet(workoutId: Long, exerciseId: Long, weight: Double, reps: Int): Long =
        withContext(Dispatchers.IO) {
            setDao.insert(
                WorkoutSet(workoutId = workoutId, exerciseId = exerciseId, weight = weight, reps = reps)
            )
        }

    suspend fun addSets(sets: List<WorkoutSet>) =
        withContext(Dispatchers.IO) { setDao.insertAll(sets) }

    suspend fun getWorkoutSets(workoutId: Long): List<WorkoutSet> =
        withContext(Dispatchers.IO) { setDao.getByWorkout(workoutId) }

    suspend fun getSetsForExercise(workoutId: Long, exerciseId: Long): List<WorkoutSet> =
        withContext(Dispatchers.IO) { setDao.getByWorkoutAndExercise(workoutId, exerciseId) }

    suspend fun updateSet(set: WorkoutSet) =
        withContext(Dispatchers.IO) { setDao.update(set) }

    suspend fun deleteSet(set: WorkoutSet) =
        withContext(Dispatchers.IO) { setDao.delete(set) }
}
