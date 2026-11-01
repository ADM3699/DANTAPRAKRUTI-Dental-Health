package com.example.data.repository

import com.example.data.database.AppDatabase
import com.example.data.model.DentalExaminationEntity
import com.example.data.model.OralHygieneEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.PrakritiEntity
import com.example.data.model.StudyConfigEntity
import com.example.domain.DentalIndices
import com.example.domain.PrakritiQuestions
import com.example.domain.ReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

class ResearchRepository(private val db: AppDatabase) {

  private val participantDao = db.participantDao()
  private val prakritiDao = db.prakritiDao()
  private val oralHygieneDao = db.oralHygieneDao()
  private val dentalDao = db.dentalExaminationDao()
  private val configDao = db.studyConfigDao()

  val allParticipantsFlow: Flow<List<ParticipantEntity>> = participantDao.getAllParticipantsFlow()
  val verifiedParticipantsFlow: Flow<List<ParticipantEntity>> = participantDao.getVerifiedParticipantsFlow()
  val enrolledCountFlow: Flow<Int> = participantDao.getEnrolledCountFlow()
  val groupACountFlow: Flow<Int> = participantDao.getGroupACountFlow()
  val groupBCountFlow: Flow<Int> = participantDao.getGroupBCountFlow()
  val configFlow: Flow<StudyConfigEntity?> = configDao.getConfigFlow()

  val prakritiCompletedCountFlow: Flow<Int> = prakritiDao.getCompletedCountFlow()
  val hygieneCompletedCountFlow: Flow<Int> = oralHygieneDao.getCompletedCountFlow()
  val piCompletedCountFlow: Flow<Int> = dentalDao.getPiCompletedCountFlow()
  val giCompletedCountFlow: Flow<Int> = dentalDao.getGiCompletedCountFlow()
  val fullyExaminedCountFlow: Flow<Int> = dentalDao.getFullyExaminedCountFlow()

  suspend fun getNextParticipantId(): String = withContext(Dispatchers.IO) {
    val list = participantDao.getAllParticipants()
    val maxNum = list.mapNotNull { p ->
      val parts = p.id.split("-")
      if (parts.size == 2) parts[1].toIntOrNull() else null
    }.maxOrNull() ?: 0
    String.format(Locale.US, "DP-%03d", maxNum + 1)
  }

  suspend fun getParticipantById(id: String): ParticipantEntity? = withContext(Dispatchers.IO) {
    participantDao.getParticipantById(id)
  }

  fun getParticipantByIdFlow(id: String): Flow<ParticipantEntity?> = participantDao.getParticipantByIdFlow(id)

  suspend fun insertParticipant(participant: ParticipantEntity): Result<Unit> = withContext(Dispatchers.IO) {
    val currentTotal = participantDao.getEnrolledCount()
    val config = configDao.getConfig() ?: StudyConfigEntity()

    if (currentTotal >= config.targetTotal) {
      return@withContext Result.failure(IllegalStateException("Recruitment target reached (${config.targetTotal}/${config.targetTotal}). Cannot enroll more participants without adjusting study configuration."))
    }

    if (participant.studyGroup == "GROUP_A") {
      val countA = participantDao.getAllParticipants().count { it.isEligible && it.studyGroup == "GROUP_A" }
      if (countA >= config.targetGroupA) {
        return@withContext Result.failure(IllegalStateException("Group A (Timur Datun) target reached (${config.targetGroupA}/${config.targetGroupA})."))
      }
    } else if (participant.studyGroup == "GROUP_B") {
      val countB = participantDao.getAllParticipants().count { it.isEligible && it.studyGroup == "GROUP_B" }
      if (countB >= config.targetGroupB) {
        return@withContext Result.failure(IllegalStateException("Group B (Toothbrush) target reached (${config.targetGroupB}/${config.targetGroupB})."))
      }
    }

    if (participant.prakritiConfirmed != "UNASSIGNED") {
      val subCount = participantDao.getSubgroupCount(participant.studyGroup, participant.prakritiConfirmed)
      if (subCount >= config.targetSubgroup) {
        return@withContext Result.failure(IllegalStateException("Subgroup quota for ${participant.studyGroup} - ${participant.prakritiConfirmed} reached (${config.targetSubgroup}/${config.targetSubgroup})."))
      }
    }

    try {
      participantDao.insertParticipant(participant)
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateParticipant(participant: ParticipantEntity): Unit = withContext(Dispatchers.IO) {
    participantDao.updateParticipant(participant.copy(updatedAt = System.currentTimeMillis()))
    evaluateRecordVerification(participant.id)
  }

  suspend fun deleteParticipant(id: String): Unit = withContext(Dispatchers.IO) {
    participantDao.deleteParticipantById(id)
    prakritiDao.deleteByParticipantId(id)
    oralHygieneDao.deleteByParticipantId(id)
    dentalDao.deleteByParticipantId(id)
  }

  // Prakriti
  fun getPrakritiFlow(participantId: String): Flow<PrakritiEntity?> = prakritiDao.getByParticipantIdFlow(participantId)

  suspend fun getPrakriti(participantId: String): PrakritiEntity? = withContext(Dispatchers.IO) {
    prakritiDao.getByParticipantId(participantId)
  }

  suspend fun savePrakriti(entity: PrakritiEntity, researcherOverrideDosha: String? = null): Unit = withContext(Dispatchers.IO) {
    prakritiDao.insertOrUpdate(entity)
    val participant = participantDao.getParticipantById(entity.participantId)
    if (participant != null) {
      val finalDosha = researcherOverrideDosha ?: if (entity.dominantPrakriti in listOf("VATA", "PITTA", "KAPHA")) {
        entity.dominantPrakriti
      } else {
        participant.prakritiConfirmed
      }
      participantDao.updateParticipant(
        participant.copy(
          prakritiConfirmed = finalDosha,
          updatedAt = System.currentTimeMillis()
        )
      )
      evaluateRecordVerification(participant.id)
    }
  }

  // Oral Hygiene
  fun getOralHygieneFlow(participantId: String): Flow<OralHygieneEntity?> = oralHygieneDao.getByParticipantIdFlow(participantId)

  suspend fun getOralHygiene(participantId: String): OralHygieneEntity? = withContext(Dispatchers.IO) {
    oralHygieneDao.getByParticipantId(participantId)
  }

  suspend fun saveOralHygiene(entity: OralHygieneEntity): Unit = withContext(Dispatchers.IO) {
    oralHygieneDao.insertOrUpdate(entity)
    evaluateRecordVerification(entity.participantId)
  }

  // Dental Examination
  fun getDentalExamFlow(participantId: String): Flow<DentalExaminationEntity?> = dentalDao.getByParticipantIdFlow(participantId)

  suspend fun getDentalExam(participantId: String): DentalExaminationEntity? = withContext(Dispatchers.IO) {
    dentalDao.getByParticipantId(participantId)
  }

  suspend fun saveDentalExam(entity: DentalExaminationEntity): Unit = withContext(Dispatchers.IO) {
    dentalDao.insertOrUpdate(entity)
    evaluateRecordVerification(entity.participantId)
  }

  // Record Verification engine
  suspend fun evaluateRecordVerification(participantId: String): Unit = withContext(Dispatchers.IO) {
    val p = participantDao.getParticipantById(participantId) ?: return@withContext
    val pr = prakritiDao.getByParticipantId(participantId)
    val oh = oralHygieneDao.getByParticipantId(participantId)
    val de = dentalDao.getByParticipantId(participantId)

    val isPrakritiValid = pr != null && pr.isCompleted && p.prakritiConfirmed in listOf("VATA", "PITTA", "KAPHA")
    val isHygieneValid = oh != null && oh.isCompleted
    val isDentalValid = de != null && de.isPiComplete && de.isGiComplete
    val isEligible = p.isEligible && p.informedConsentObtained

    val newStatus = when {
      isEligible && isPrakritiValid && isHygieneValid && isDentalValid -> "VERIFIED"
      pr != null || oh != null || de != null -> "INCOMPLETE"
      else -> "DRAFT"
    }

    if (p.status != newStatus) {
      participantDao.updateParticipant(
        p.copy(
          status = newStatus,
          verifiedAt = if (newStatus == "VERIFIED") System.currentTimeMillis() else null,
          updatedAt = System.currentTimeMillis()
        )
      )
    }
  }

  suspend fun getEnrichedParticipants(onlyVerified: Boolean = false): List<ReportGenerator.EnrichedParticipant> = withContext(Dispatchers.IO) {
    val participants = if (onlyVerified) participantDao.getVerifiedParticipants() else participantDao.getAllParticipants()
    val prakritiList = prakritiDao.getAllPrakriti().associateBy { it.participantId }
    val hygieneList = oralHygieneDao.getAll().associateBy { it.participantId }
    val dentalList = dentalDao.getAll().associateBy { it.participantId }

    participants.map { p ->
      ReportGenerator.EnrichedParticipant(
        participant = p,
        prakriti = prakritiList[p.id],
        hygiene = hygieneList[p.id],
        dental = dentalList[p.id]
      )
    }
  }

  // Database Management
  suspend fun purgeAllData(): Unit = withContext(Dispatchers.IO) {
    participantDao.deleteAllParticipants()
    prakritiDao.deleteAll()
    oralHygieneDao.deleteAll()
    dentalDao.deleteAll()
  }

  suspend fun loadAcademicValidationCohort(): Unit = withContext(Dispatchers.IO) {
    purgeAllData()
    val villages = listOf("Sundernagar", "Jogindernagar", "Sarkaghat", "Karsog", "Mandi Sadar", "Pandoh", "Rewalsar")
    val groups = listOf("GROUP_A", "GROUP_B")
    val prakritiTypes = listOf("VATA", "PITTA", "KAPHA")

    var idCounter = 1
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    for (group in groups) {
      val isDatun = group == "GROUP_A"
      for (prakriti in prakritiTypes) {
        // Exactly 25 participants per subgroup to fulfill 6x25 = 150
        for (i in 1..25) {
          val pId = String.format(Locale.US, "DP-%03d", idCounter++)
          val age = Random.nextInt(18, 46)
          val sex = if (Random.nextBoolean()) "Male" else "Female"
          val village = villages.random()

          val participant = ParticipantEntity(
            id = pId,
            name = if (sex == "Male") "Participant M-$pId" else "Participant F-$pId",
            age = age,
            sex = sex,
            village = village,
            locality = "Mandi, Himachal Pradesh",
            contact = "+91 9816${Random.nextInt(100000, 999999)}",
            recruitmentDate = today,
            studyGroup = group,
            isEligible = true,
            informedConsentObtained = true,
            prakritiConfirmed = prakriti,
            status = "VERIFIED",
            verifiedAt = System.currentTimeMillis()
          )
          participantDao.insertParticipant(participant)

          // 19 mental + 22 physical answers aligned with the dominant prakriti
          val targetVal = when (prakriti) {
            "VATA" -> 0
            "PITTA" -> 1
            "KAPHA" -> 2
            else -> 0
          }
          val mentalList = (1..19).map { if (Random.nextDouble() < 0.70) targetVal else (0..2).random() }
          val physicalList = (1..22).map { if (Random.nextDouble() < 0.70) targetVal else (0..2).random() }

          val scoreResult = PrakritiQuestions.calculateScores(mentalList, physicalList)
          prakritiDao.insertOrUpdate(
            PrakritiEntity(
              participantId = pId,
              mentalAnswers = mentalList.joinToString(","),
              physicalAnswers = physicalList.joinToString(","),
              mentalVata = scoreResult.mentalVata,
              mentalPitta = scoreResult.mentalPitta,
              mentalKapha = scoreResult.mentalKapha,
              physicalVata = scoreResult.physicalVata,
              physicalPitta = scoreResult.physicalPitta,
              physicalKapha = scoreResult.physicalKapha,
              totalVata = scoreResult.totalVata,
              totalPitta = scoreResult.totalPitta,
              totalKapha = scoreResult.totalKapha,
              dominantPrakriti = prakriti,
              isCompleted = true,
              isVerified = true
            )
          )

          // Oral hygiene
          oralHygieneDao.insertOrUpdate(
            OralHygieneEntity(
              participantId = pId,
              cleaningMethod = if (isDatun) "TIMUR_DATUN" else "TOOTHBRUSH",
              frequencyPerDay = if (isDatun) "Once daily" else "Twice daily",
              habitDuration = ">5 years",
              sessionDuration = if (isDatun) "5–10 minutes" else "3–5 minutes",
              technique = if (isDatun) "Chewing and massaging with twig fibers" else "Modified Bass",
              dentifriceUsed = if (isDatun) "Fresh twig sap/fibers" else "Fluoride toothpaste",
              datunPreparation = if (isDatun) "Freshly harvested twig" else "N/A - Toothbrush user",
              toothbrushBristle = if (isDatun) "N/A - Datun user" else "Soft",
              additionalPractices = "Tongue scraper",
              dietaryHabit = "Vegetarian",
              sweetSnackingFrequency = "Rarely",
              isCompleted = true
            )
          )

          // Realistic dental indices
          // Plaque: typically 0.8 - 1.5; GI: typically 0.6 - 1.4
          val basePlaque = if (isDatun) 1.15 else 1.10
          val baseGi = if (isDatun) 0.95 else 0.92
          val prakritiAdjustment = when (prakriti) {
            "PITTA" -> 0.15 // Pitta shows slightly higher gingival vascular response
            "KAPHA" -> 0.08 // Kapha slightly more plaque accumulation tendency
            else -> 0.00
          }

          val piScoresList = (1..DentalIndices.TOTAL_SURFACES).map {
            val randScore = (basePlaque + prakritiAdjustment + (Random.nextDouble(-0.4, 0.4))).roundToInt()
            maxOf(0, minOf(3, randScore))
          }
          val giScoresList = (1..DentalIndices.TOTAL_SURFACES).map {
            val randScore = (baseGi + prakritiAdjustment + (Random.nextDouble(-0.4, 0.4))).roundToInt()
            maxOf(0, minOf(3, randScore))
          }

          val piCalc = DentalIndices.calculateIndex(piScoresList)
          val giCalc = DentalIndices.calculateIndex(giScoresList)

          dentalDao.insertOrUpdate(
            DentalExaminationEntity(
              participantId = pId,
              examinationDate = today,
              examinerName = "Lead Dental Examiner",
              piScores = piScoresList.joinToString(","),
              giScores = giScoresList.joinToString(","),
              piMean = piCalc.overallMean,
              giMean = giCalc.overallMean,
              isPiComplete = true,
              isGiComplete = true,
              isVerified = true,
              verifiedAt = System.currentTimeMillis()
            )
          )
        }
      }
    }
  }
}
