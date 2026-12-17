package com.example.entreno.data

import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey val id: Int,
    val name: String,
    val exercises: String,
)

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY id")
    fun observeRoutines(): Flow<List<Routine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(routine: Routine)

    @Delete
    suspend fun delete(routine: Routine)
}

@Database(
    entities = [Routine::class, User::class, WorkoutSession::class, WorkoutSet::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class EntrenoDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun userDao(): UserDao
    abstract fun workoutDao(): WorkoutDao
}