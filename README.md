# Workout Diary (БД тренировок)

Новый чистый Android-проект с кодом базы данных тренировок на **Room**.

## Расположение

```
C:\Users\Егор\Documents\Проект по умолчанию\WorkoutDiary
```

Открыть: Android Studio → **File → Open…** → папка `WorkoutDiary`. Запуск: **Shift + F10**.

## Код

```
app/src/main/java/com/example/workoutdiary/
├── MainActivity.kt          — инициализация БД и пример запросов в корутине
└── data/
    ├── AppDatabase.kt       — сущности Exercise/Workout/WorkoutSet, DAO, RoomDatabase
    └── WorkoutRepository.kt — единая точка доступа к SQL-запросам
```

MainActivity создаёт базу `workout_diary.db`, заполняет упражнения и добавляет
тестовую тренировку с двумя подходами. Интерфейса пока нет — `setContentView`
не вызывается (как в исходном коде задания).

Версии: AGP 9.5.1, Gradle 9.6.0, KSP 2.2.10-2.0.2, Room 2.7.2, minSdk 26.
Сборка проверена: `BUILD SUCCESSFUL`.
