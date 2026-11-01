package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.DentalExaminationDao
import com.example.data.dao.OralHygieneDao
import com.example.data.dao.ParticipantDao
import com.example.data.dao.PrakritiDao
import com.example.data.dao.StudyConfigDao
import com.example.data.model.DentalExaminationEntity
import com.example.data.model.OralHygieneEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.PrakritiEntity
import com.example.data.model.StudyConfigEntity

@Database(
  entities = [
    ParticipantEntity::class,
    PrakritiEntity::class,
    OralHygieneEntity::class,
    DentalExaminationEntity::class,
    StudyConfigEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun participantDao(): ParticipantDao
  abstract fun prakritiDao(): PrakritiDao
  abstract fun oralHygieneDao(): OralHygieneDao
  abstract fun dentalExaminationDao(): DentalExaminationDao
  abstract fun studyConfigDao(): StudyConfigDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "dantaprakruti_research_db"
        )
          .fallbackToDestructiveMigration(false)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
