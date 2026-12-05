package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "meet_workspaces")
data class MeetWorkspaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val courseCode: String,
    val startDateIso: String,
    val updatedAtMillis: Long,
    val workspaceJson: String
)

@Dao
interface MeetWorkspaceDao {
    @Query("SELECT * FROM meet_workspaces ORDER BY updatedAtMillis DESC")
    fun observeAllMeets(): Flow<List<MeetWorkspaceEntity>>

    @Query("SELECT * FROM meet_workspaces WHERE id = :id LIMIT 1")
    suspend fun getMeetById(id: String): MeetWorkspaceEntity?

    @Query("SELECT COUNT(*) FROM meet_workspaces")
    suspend fun getMeetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeet(entity: MeetWorkspaceEntity)

    @Query("DELETE FROM meet_workspaces WHERE id = :id")
    suspend fun deleteMeetById(id: String)

    @Query("DELETE FROM meet_workspaces")
    suspend fun deleteAllMeets()
}

@Database(entities = [MeetWorkspaceEntity::class], version = 2, exportSchema = false)
abstract class AquaDeskDatabase : RoomDatabase() {
    abstract fun meetWorkspaceDao(): MeetWorkspaceDao

    companion object {
        @Volatile
        private var INSTANCE: AquaDeskDatabase? = null

        fun getInstance(context: Context): AquaDeskDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AquaDeskDatabase::class.java,
                    "aquadesk_meets.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
