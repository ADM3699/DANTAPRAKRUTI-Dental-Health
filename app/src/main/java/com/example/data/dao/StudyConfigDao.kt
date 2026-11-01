package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.StudyConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyConfigDao {
  @Query("SELECT * FROM study_config WHERE id = 1")
  fun getConfigFlow(): Flow<StudyConfigEntity?>

  @Query("SELECT * FROM study_config WHERE id = 1")
  suspend fun getConfig(): StudyConfigEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(config: StudyConfigEntity)

  @Update
  suspend fun update(config: StudyConfigEntity)
}
