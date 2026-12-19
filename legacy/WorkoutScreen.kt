package com.example.workoutdiary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutdiary.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ==================== VIEWMODEL ====================

class WorkoutViewModel(private val repository: WorkoutRepository) : ViewModel() {

    val workouts: StateFlow<List<Workout>> = repository.getAllWorkoutsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exercises: StateFlow<List<Exercise>> = repository.getAllExercisesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedWorkout = MutableStateFlow<Workout?>(null)
    val selectedWorkout: StateFlow<Workout?> = _selectedWorkout

    val setsForSelected: StateFlow<List<WorkoutSet>> = _selectedWorkout
        .flatMapLatest { w ->
            if (w == null) flowOf(emptyList())
            else repository.getSetsFlow(w.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectWorkout(w: Workout?) { _selectedWorkout.value = w }

    fun addWorkout(date: Long, notes: String?) = viewModelScope.launch {
        repository.createWorkout(date, notes)
    }

    fun updateWorkout(w: Workout) = viewModelScope.launch {
        repository.updateWorkout(w)
    }

    fun deleteWorkout(id: Long) = viewModelScope.launch {
        repository.deleteWorkout(id)
        if (_selectedWorkout.value?.id == id) _selectedWorkout.value = null
    }

    fun addSet(workoutId: Long, exerciseId: Long, weight: Double, reps: Int) =
        viewModelScope.launch {
            repository.addSet(workoutId, exerciseId, weight, reps)
        }

    fun deleteSet(set: WorkoutSet) = viewModelScope.launch {
        repository.deleteSet(set)
    }
}

// ==================== ЭКРАН ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(viewModel: WorkoutViewModel) {
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val selected by viewModel.selectedWorkout.collectAsStateWithLifecycle()

    var showAddWorkoutDialog by remember { mutableStateOf(false) }
    var showAddSetDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<Workout?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Дневник тренировок") }) },
        floatingActionButton = {
            if (selected == null) {
                ExtendedFloatingActionButton(
                    onClick = { showAddWorkoutDialog = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Тренировка") }
                )
            } else {
                ExtendedFloatingActionButton(
                    onClick = { showAddSetDialog = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Подход") }
                )
            }
        }
    ) { padding ->
        Row(Modifier.padding(padding).fillMaxSize()) {
            // Левая колонка — список тренировок
            Column(Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
                Text("Тренировки", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(workouts, key = { it.id }) { w ->
                        WorkoutRow(
                            workout = w,
                            isSelected = selected?.id == w.id,
                            onClick = { viewModel.selectWorkout(w) },
                            onEdit = { editingWorkout = w },
                            onDelete = { viewModel.deleteWorkout(w.id) }
                        )
                    }
                }
            }

            // Правая колонка — подходы выбранной тренировки
            if (selected != null) {
                VerticalDivider()
                Column(Modifier.weight(1.2f).fillMaxHeight().padding(8.dp)) {
                    Text("Подходы", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Тренировка: ${formatDate(selected!!.date)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    selected!!.notes?.let {
                        Text("📝 $it", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(8.dp))

                    val sets by viewModel.setsForSelected.collectAsStateWithLifecycle()
                    val exerciseMap = exercises.associateBy { it.id }

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(sets, key = { it.id }) { s ->
                            SetRow(
                                set = s,
                                exerciseName = exerciseMap[s.exerciseId]?.name ?: "?",
                                onDelete = { viewModel.deleteSet(s) }
                            )
                        }
                    }
                }
            }
        }
    }

    // ===== Диалоги =====

    if (showAddWorkoutDialog) {
        EditWorkoutDialog(
            initial = null,
            onDismiss = { showAddWorkoutDialog = false },
            onConfirm = { date, notes ->
                viewModel.addWorkout(date, notes)
                showAddWorkoutDialog = false
            }
        )
    }

    editingWorkout?.let { w ->
        EditWorkoutDialog(
            initial = w,
            onDismiss = { editingWorkout = null },
            onConfirm = { date, notes ->
                viewModel.updateWorkout(w.copy(date = date, notes = notes))
                editingWorkout = null
            }
        )
    }

    if (showAddSetDialog && selected != null && exercises.isNotEmpty()) {
        AddSetDialog(
            exercises = exercises,
            onDismiss = { showAddSetDialog = false },
            onConfirm = { exerciseId, weight, reps ->
                viewModel.addSet(selected!!.id, exerciseId, weight, reps)
                showAddSetDialog = false
            }
        )
    }
}

// ==================== КОМПОНЕНТЫ ====================

@Composable
private fun WorkoutRow(
    workout: Workout,
    isSelected: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(formatDate(workout.date), fontWeight = FontWeight.Bold)
                workout.notes?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Изменить") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Удалить") }
        }
    }
}

@Composable
private fun SetRow(set: WorkoutSet, exerciseName: String, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(exerciseName, fontWeight = FontWeight.Medium)
                Text(
                    "${set.weight} кг × ${set.reps} повт.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Удалить") }
        }
    }
}

@Composable
private fun EditWorkoutDialog(
    initial: Workout?,
    onDismiss: () -> Unit,
    onConfirm: (date: Long, notes: String?) -> Unit
) {
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var dateMillis by remember { mutableStateOf(initial?.date ?: System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая тренировка" else "Изменить тренировку") },
        text = {
            Column {
                OutlinedTextField(
                    value = formatDate(dateMillis),
                    onValueChange = { /* для простоты не редактируем дату вводом */ },
                    label = { Text("Дата") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = { dateMillis = System.currentTimeMillis() }) {
                    Text("Сегодня")
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметка (необязательно)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(dateMillis, notes.ifBlank { null })
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSetDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onConfirm: (exerciseId: Long, weight: Double, reps: Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf(exercises.first()) }
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый подход") },
        text = {
            Column {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = "${selectedExercise.name} (${selectedExercise.muscleGroup})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Упражнение") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        exercises.forEach { e ->
                            DropdownMenuItem(
                                text = { Text("${e.name} (${e.muscleGroup})") },
                                onClick = {
                                    selectedExercise = e
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Вес, кг") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it.filter { c -> c.isDigit() } },
                    label = { Text("Повторения") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = weight.toDoubleOrNull() != null && reps.toIntOrNull() != null,
                onClick = {
                    onConfirm(
                        selectedExercise.id,
                        weight.toDouble(),
                        reps.toInt()
                    )
                }
            ) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

// ==================== УТИЛИТЫ ====================

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(millis))