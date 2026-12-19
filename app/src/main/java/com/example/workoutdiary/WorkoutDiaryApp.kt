package com.example.workoutdiary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.workoutdiary.data.Exercise
import com.example.workoutdiary.data.Workout
import com.example.workoutdiary.data.WorkoutSet
import com.example.workoutdiary.ui.theme.DiaryColors
import com.example.workoutdiary.ui.theme.DiaryDimens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Главный экран: три таблицы (упражнения, тренировки, подходы)
 * с добавлением, редактированием и удалением записей.
 */
@Composable
fun WorkoutDiaryApp(vm: WorkoutViewModel) {
    var tab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DiaryColors.Background)
    ) {
        Text(
            text = "Дневник тренировок",
            color = DiaryColors.Text,
            fontSize = DiaryDimens.TextTitle,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = DiaryDimens.ScreenPadding,
                vertical = DiaryDimens.Spacing
            )
        )

        TabRow(selectedTabIndex = tab) {
            listOf("Упражнения", "Тренировки", "Подходы").forEachIndexed { index, title ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = { Text(title) }
                )
            }
        }

        when (tab) {
            0 -> ExercisesTab(vm)
            1 -> WorkoutsTab(vm, onOpenSets = { tab = 2 })
            2 -> SetsTab(vm)
        }
    }
}

// ---------- Упражнения ----------

@Composable
private fun ExercisesTab(vm: WorkoutViewModel) {
    var dialog by remember { mutableStateOf<Exercise?>(null) }
    var adding by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ActionBar("Упражнений: ${vm.exercises.size}") { adding = true }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DiaryDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)
        ) {
            items(vm.exercises, key = { it.id }) { exercise ->
                RowCard(
                    title = exercise.name,
                    subtitle = exercise.muscleGroup,
                    onEdit = { dialog = exercise },
                    onDelete = { vm.deleteExercise(exercise) }
                )
            }
        }
    }

    if (adding) {
        ExerciseDialog(
            initial = null,
            onDismiss = { adding = false },
            onSave = { name, group ->
                vm.addExercise(name, group)
                adding = false
            }
        )
    }
    dialog?.let { exercise ->
        ExerciseDialog(
            initial = exercise,
            onDismiss = { dialog = null },
            onSave = { name, group ->
                vm.updateExercise(exercise.copy(name = name, muscleGroup = group))
                dialog = null
            }
        )
    }
}

@Composable
private fun ExerciseDialog(
    initial: Exercise?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var group by remember { mutableStateOf(initial?.muscleGroup ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новое упражнение" else "Редактирование") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = group,
                    onValueChange = { group = it },
                    label = { Text("Группа мышц") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, group) }, enabled = name.isNotBlank()) {
                Text("Сохранить")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

// ---------- Тренировки ----------

@Composable
private fun WorkoutsTab(vm: WorkoutViewModel, onOpenSets: () -> Unit) {
    var dialog by remember { mutableStateOf<Workout?>(null) }
    var adding by remember { mutableStateOf(false) }
    val format = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(Modifier.fillMaxSize()) {
        ActionBar("Тренировок: ${vm.workouts.size}") { adding = true }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DiaryDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)
        ) {
            items(vm.workouts, key = { it.id }) { workout ->
                RowCard(
                    title = format.format(Date(workout.date)),
                    subtitle = workout.notes ?: "Без заметок",
                    selected = vm.selectedWorkoutId == workout.id,
                    onSelect = {
                        vm.selectWorkout(workout.id)
                        onOpenSets()
                    },
                    onEdit = { dialog = workout },
                    onDelete = { vm.deleteWorkout(workout.id) }
                )
            }
        }
    }

    if (adding) {
        WorkoutDialog(
            initial = null,
            onDismiss = { adding = false },
            onSave = { notes ->
                vm.addWorkout(notes)
                adding = false
            }
        )
    }
    dialog?.let { workout ->
        WorkoutDialog(
            initial = workout,
            onDismiss = { dialog = null },
            onSave = { notes ->
                vm.updateWorkout(workout.copy(notes = notes.takeIf { it.isNotBlank() }))
                dialog = null
            }
        )
    }
}

@Composable
private fun WorkoutDialog(
    initial: Workout?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новая тренировка" else "Редактирование") },
        text = {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Заметка") },
                singleLine = true
            )
        },
        confirmButton = { TextButton(onClick = { onSave(notes) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

// ---------- Подходы ----------

@Composable
private fun SetsTab(vm: WorkoutViewModel) {
    var dialog by remember { mutableStateOf<WorkoutSet?>(null) }
    var adding by remember { mutableStateOf(false) }
    val selectedWorkout = vm.workouts.firstOrNull { it.id == vm.selectedWorkoutId }

    Column(Modifier.fillMaxSize()) {
        ActionBar(
            text = if (selectedWorkout == null) {
                "Подходов: ${vm.sets.size} · выберите тренировку в диалоге"
            } else {
                "Подходов: ${vm.sets.size}"
            },
            showAdd = vm.workouts.isNotEmpty() && vm.exercises.isNotEmpty(),
            onAdd = { adding = true }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DiaryDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)
        ) {
            items(vm.sets, key = { it.id }) { set ->
                val exerciseName = vm.exercises.firstOrNull { it.id == set.exerciseId }?.name
                    ?: "Упражнение #${set.exerciseId}"
                RowCard(
                    title = exerciseName,
                    subtitle = "${set.weight} кг × ${set.reps}",
                    onEdit = { dialog = set },
                    onDelete = { vm.deleteSet(set) }
                )
            }
        }
    }

    if (adding) {
        SetDialog(
            initial = null,
            workouts = vm.workouts,
            exercises = vm.exercises,
            initialWorkoutId = vm.selectedWorkoutId,
            onDismiss = { adding = false },
            onSave = { workoutId, exerciseId, weight, reps ->
                vm.addSet(workoutId, exerciseId, weight, reps)
                vm.selectWorkout(workoutId)
                adding = false
            }
        )
    }
    dialog?.let { set ->
        SetDialog(
            initial = set,
            workouts = vm.workouts,
            exercises = vm.exercises,
            initialWorkoutId = set.workoutId,
            onDismiss = { dialog = null },
            onSave = { workoutId, exerciseId, weight, reps ->
                vm.updateSet(
                    set.copy(
                        workoutId = workoutId,
                        exerciseId = exerciseId,
                        weight = weight,
                        reps = reps
                    )
                )
                dialog = null
            }
        )
    }
}

@Composable
private fun SetDialog(
    initial: WorkoutSet?,
    workouts: List<Workout>,
    exercises: List<Exercise>,
    initialWorkoutId: Long?,
    onDismiss: () -> Unit,
    onSave: (Long, Long, Double, Int) -> Unit
) {
    var selectedWorkoutId by remember {
        mutableStateOf(initialWorkoutId ?: workouts.firstOrNull()?.id ?: 0L)
    }
    var selectedId by remember {
        mutableStateOf(initial?.exerciseId ?: exercises.firstOrNull()?.id ?: 0L)
    }
    var weight by remember { mutableStateOf((initial?.weight ?: 0.0).toString()) }
    var reps by remember { mutableStateOf((initial?.reps ?: 0).toString()) }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый подход" else "Редактирование") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)) {
                Text("Тренировка", color = DiaryColors.Muted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)) {
                    items(workouts, key = { it.id }) { workout ->
                        ChoiceButton(
                            label = dateFormat.format(Date(workout.date)),
                            selected = selectedWorkoutId == workout.id,
                            onClick = { selectedWorkoutId = workout.id }
                        )
                    }
                }

                Text("Упражнение", color = DiaryColors.Muted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(DiaryDimens.Spacing)) {
                    items(exercises, key = { it.id }) { exercise ->
                        ChoiceButton(
                            label = exercise.name,
                            selected = selectedId == exercise.id,
                            onClick = { selectedId = exercise.id }
                        )
                    }
                }

                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Вес, кг") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Сколько повторений") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedWorkoutId != 0L && selectedId != 0L &&
                        weight.toDoubleOrNull() != null && reps.toIntOrNull() != null,
                onClick = {
                    onSave(
                        selectedWorkoutId,
                        selectedId,
                        weight.toDouble(),
                        reps.toInt()
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun ChoiceButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) DiaryColors.Primary else DiaryColors.Surface,
            contentColor = if (selected) DiaryColors.Surface else DiaryColors.Text
        )
    ) {
        Text(label)
    }
}

// ---------- Общие элементы ----------

@Composable
private fun ActionBar(
    text: String,
    showAdd: Boolean = true,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(DiaryDimens.ScreenPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, color = DiaryColors.Muted, fontSize = DiaryDimens.TextCaption)
        if (showAdd) {
            Button(
                onClick = onAdd,
                modifier = Modifier.height(DiaryDimens.ButtonHeight),
                shape = RoundedCornerShape(DiaryDimens.Corner)
            ) {
                Text("+ Добавить")
            }
        }
    }
}

@Composable
private fun RowCard(
    title: String,
    subtitle: String,
    selected: Boolean = false,
    onSelect: (() -> Unit)? = null,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onSelect != null) Modifier.padding(0.dp) else Modifier),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (selected) DiaryColors.Primary.copy(alpha = 0.12f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DiaryDimens.CardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = if (onSelect != null) Modifier.clickable { onSelect() } else Modifier
            ) {
                Text(text = title, fontWeight = FontWeight.SemiBold, color = DiaryColors.Text)
                Text(text = subtitle, fontSize = DiaryDimens.TextCaption, color = DiaryColors.Muted)
            }
            Row {
                TextButton(onClick = onEdit) { Text("Изм.") }
                TextButton(onClick = onDelete) {
                    Text("Удал.", color = DiaryColors.Delete)
                }
            }
        }
    }
}
