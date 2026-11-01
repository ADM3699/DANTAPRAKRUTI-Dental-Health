package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DentalExaminationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DentalExaminationDao {
  @Query("SELECT * FROM dental_examinations WHERE participantId = :participantId")
  suspend fun getByParticipantId(participantId: String): DentalExaminationEntity?

  @Query("SELECT * FROM dental_examinations WHERE participantId = :participantId")
  fun getByParticipantIdFlow(participantId: String): Flow<DentalExaminationEntity?>

  @Query("SELECT * FROM dental_examinations")
  suspend fun getAll(): List<DentalExaminationEntity>

  @Query("SELECT COUNT(*) FROM dental_examinations WHERE isPiComplete = 1")
  fun getPiCompletedCountFlow(): Flow<Int>

  @Query("SELECT COUNT(*) FROM dental_examinations WHERE isGiComplete = 1")
  fun getGiCompletedCountFlow(): Flow<Int>

  @Query("SELECT COUNT(*) FROM dental_examinations WHERE isPiComplete = 1 AND isGiComplete = 1")
  fun getFullyExaminedCountFlow(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(entity: DentalExaminationEntity)

  @Update
  suspend fun update(entity: DentalExaminationEntity)

  @Query("DELETE FROM dental_examinations WHERE participantId = :participantId")
  suspend fun deleteByParticipantId(participantId: String)

  @Query("DELETE FROM dental_examinations")
  suspend fun deleteAll()
}
