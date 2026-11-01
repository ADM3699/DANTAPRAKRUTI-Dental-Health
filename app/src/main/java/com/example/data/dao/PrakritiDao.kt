package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PrakritiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrakritiDao {
  @Query("SELECT * FROM prakriti_assessments WHERE participantId = :participantId")
  suspend fun getByParticipantId(participantId: String): PrakritiEntity?

  @Query("SELECT * FROM prakriti_assessments WHERE participantId = :participantId")
  fun getByParticipantIdFlow(participantId: String): Flow<PrakritiEntity?>

  @Query("SELECT * FROM prakriti_assessments")
  suspend fun getAllPrakriti(): List<PrakritiEntity>

  @Query("SELECT COUNT(*) FROM prakriti_assessments WHERE isCompleted = 1")
  fun getCompletedCountFlow(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(entity: PrakritiEntity)

  @Update
  suspend fun update(entity: PrakritiEntity)

  @Query("DELETE FROM prakriti_assessments WHERE participantId = :participantId")
  suspend fun deleteByParticipantId(participantId: String)

  @Query("DELETE FROM prakriti_assessments")
  suspend fun deleteAll()
}
