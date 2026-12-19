package com.example.workoutdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutdiary.ui.theme.DiaryTheme

/**
 * Точка входа: экран с таблицами БД и полным CRUD.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiaryTheme {
                val vm: WorkoutViewModel = viewModel()
                WorkoutDiaryApp(vm)
            }
        }
    }
}
