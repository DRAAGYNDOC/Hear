package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HearingAidDao {
    @Query("SELECT * FROM hearing_settings WHERE id = 1")
    fun getSettingsFlow(): Flow<HearingAidSettings?>

    @Query("SELECT * FROM hearing_settings WHERE id = 1")
    suspend fun getSettings(): HearingAidSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: HearingAidSettings)

    @Query("SELECT * FROM audiogram_results ORDER BY dateEpoch DESC")
    fun getAllAudiograms(): Flow<List<AudiogramResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudiogram(result: AudiogramResult): Long

    @Query("DELETE FROM audiogram_results WHERE id = :id")
    suspend fun deleteAudiogram(id: Long)
}

@Database(
    entities = [HearingAidSettings::class, AudiogramResult::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(HearingTypeConverters::class)
abstract class HearingDatabase : RoomDatabase() {
    abstract fun hearingAidDao(): HearingAidDao

    companion object {
        @Volatile
        private var INSTANCE: HearingDatabase? = null

        fun getDatabase(context: Context): HearingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HearingDatabase::class.java,
                    "acuhear_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
