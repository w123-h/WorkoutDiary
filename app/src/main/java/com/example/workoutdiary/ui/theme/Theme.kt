package com.example.workoutdiary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Светлая тема дневника тренировок. */
@Composable
fun DiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = DiaryColors.Primary,
            background = DiaryColors.Background,
            surface = DiaryColors.Surface,
            onSurface = DiaryColors.Text
        ),
        content = content
    )
}
