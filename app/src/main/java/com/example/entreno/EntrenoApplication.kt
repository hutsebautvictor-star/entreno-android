package com.example.entreno

import android.app.Application
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.entreno.data.EntrenoDatabase
import com.example.entreno.data.RoutineRepository

class EntrenoApplication : Application() {
    val routineRepository by lazy {
        val database = Room.databaseBuilder(this, EntrenoDatabase::class.java, "entreno.db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    // Room only inserts these examples when creating the demo database.
                    db.execSQL(
                        "INSERT INTO routines (id, name, exercises) VALUES (?, ?, ?)",
                        arrayOf<Any>(1, "Tren superior", "Press de banca · Remo con mancuerna"),
                    )
                    db.execSQL(
                        "INSERT INTO routines (id, name, exercises) VALUES (?, ?, ?)",
                        arrayOf<Any>(2, "Pierna", "Sentadilla · Prensa"),
                    )
                }
            })
            .build()
        RoutineRepository(database.routineDao())
    }
}
