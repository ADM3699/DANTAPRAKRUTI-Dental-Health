package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.OralHygieneEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OralHygieneDao {
  @Query("SELECT * FROM oral_hygiene_records WHERE participantId = :participantId")
  suspend fun getByParticipantId(participantId: String): OralHygieneEntity?

  @Query("SELECT * FROM oral_hygiene_records WHERE participantId = :participantId")
  fun getByParticipantIdFlow(participantId: String): Flow<OralHygieneEntity?>

  @Query("SELECT * FROM oral_hygiene_records")
  suspend fun getAll(): List<OralHygieneEntity>

  @Query("SELECT COUNT(*) FROM oral_hygiene_records WHERE isCompleted = 1")
  fun getCompletedCountFlow(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(entity: OralHygieneEntity)

  @Update
  suspend fun update(entity: OralHygieneEntity)

  @Query("DELETE FROM oral_hygiene_records WHERE participantId = :participantId")
  suspend fun deleteByParticipantId(participantId: String)

  @Query("DELETE FROM oral_hygiene_records")
  suspend fun deleteAll()
}
