package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ParticipantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {
  @Query("SELECT * FROM participants ORDER BY createdAt ASC")
  fun getAllParticipantsFlow(): Flow<List<ParticipantEntity>>

  @Query("SELECT * FROM participants ORDER BY createdAt ASC")
  suspend fun getAllParticipants(): List<ParticipantEntity>

  @Query("SELECT * FROM participants WHERE id = :id")
  suspend fun getParticipantById(id: String): ParticipantEntity?

  @Query("SELECT * FROM participants WHERE id = :id")
  fun getParticipantByIdFlow(id: String): Flow<ParticipantEntity?>

  @Query("SELECT * FROM participants WHERE isEligible = 1")
  fun getEligibleParticipantsFlow(): Flow<List<ParticipantEntity>>

  @Query("SELECT * FROM participants WHERE status = 'VERIFIED' AND isEligible = 1")
  fun getVerifiedParticipantsFlow(): Flow<List<ParticipantEntity>>

  @Query("SELECT * FROM participants WHERE status = 'VERIFIED' AND isEligible = 1")
  suspend fun getVerifiedParticipants(): List<ParticipantEntity>

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1")
  fun getEnrolledCountFlow(): Flow<Int>

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1 AND studyGroup = 'GROUP_A'")
  fun getGroupACountFlow(): Flow<Int>

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1 AND studyGroup = 'GROUP_B'")
  fun getGroupBCountFlow(): Flow<Int>

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1 AND studyGroup = :group AND prakritiConfirmed = :prakriti")
  fun getSubgroupCountFlow(group: String, prakriti: String): Flow<Int>

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1 AND studyGroup = :group AND prakritiConfirmed = :prakriti")
  suspend fun getSubgroupCount(group: String, prakriti: String): Int

  @Query("SELECT COUNT(*) FROM participants WHERE isEligible = 1")
  suspend fun getEnrolledCount(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertParticipant(participant: ParticipantEntity)

  @Update
  suspend fun updateParticipant(participant: ParticipantEntity)

  @Query("DELETE FROM participants WHERE id = :id")
  suspend fun deleteParticipantById(id: String)

  @Query("DELETE FROM participants")
  suspend fun deleteAllParticipants()
}
