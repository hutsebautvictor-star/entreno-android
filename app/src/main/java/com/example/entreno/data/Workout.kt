package com.example.entreno.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// Los nombres se guardan tal como eran al entrenar, aunque se edite la rutina.
@Entity(tableName = "sessions", indices = [Index("userId")])
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Int,
    val routineId: Int,
    val routineName: String,
    val finishedAt: Long,
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [ForeignKey(
        entity = WorkoutSession::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("sessionId")],
)
data class WorkoutSet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long = 0,
    val exerciseId: String,
    val exerciseName: String,
    val weightKg: Double,
    val reps: Int,
)

data class Workout(
    @Embedded val session: WorkoutSession,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val sets: List<WorkoutSet>,
)

@Dao
abstract class WorkoutDao {
    @Transaction
    @Query("SELECT * FROM sessions WHERE userId = :userId ORDER BY finishedAt, id")
    abstract fun observeWorkouts(userId: Int): Flow<List<Workout>>

    @Insert
    protected abstract suspend fun insertSession(session: WorkoutSession): Long

    @Insert
    protected abstract suspend fun insertSets(sets: List<WorkoutSet>)

    @Transaction
    open suspend fun save(session: WorkoutSession, sets: List<WorkoutSet>) {
        val sessionId = insertSession(session)
        insertSets(sets.map { it.copy(id = 0, sessionId = sessionId) })
    }
}
