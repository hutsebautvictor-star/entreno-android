package com.example.entreno

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.entreno.data.EntrenoDatabase
import com.example.entreno.data.RoutineRepository
import com.example.entreno.data.UserRepository
import com.example.entreno.data.SettingsRepository
import com.example.entreno.data.WorkoutRepository
import com.example.entreno.data.sampleRoutines
import com.example.entreno.reminders.ReminderScheduler

class EntrenoApplication : Application() {

    private val database by lazy {
        Room.databaseBuilder(this, EntrenoDatabase::class.java, "entreno.db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    for (routine in sampleRoutines) {
                        db.execSQL(
                            "INSERT INTO routines (id, name, exercises) VALUES (?, ?, ?)",
                            arrayOf<Any>(routine.id, routine.name, routine.exercises),
                        )
                    }
                }
            })
            .build()
    }

    val routineRepository by lazy { RoutineRepository(database.routineDao()) }
    val workoutRepository by lazy { WorkoutRepository(database.workoutDao()) }
    val userRepository by lazy {
        UserRepository(database.userDao(), getSharedPreferences("session", MODE_PRIVATE), filesDir)
    }
    val settingsRepository by lazy {
        SettingsRepository(getSharedPreferences("settings", MODE_PRIVATE))
    }
    val reminderScheduler by lazy { ReminderScheduler(this) }
}
