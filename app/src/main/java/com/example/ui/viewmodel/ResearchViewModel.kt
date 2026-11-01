package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.DentalExaminationEntity
import com.example.data.model.OralHygieneEntity
import com.example.data.model.ParticipantEntity
import com.example.data.model.PrakritiEntity
import com.example.data.model.StudyConfigEntity
import com.example.data.repository.ResearchRepository
import com.example.domain.DentalIndices
import com.example.domain.PrakritiQuestions
import com.example.domain.ReportGenerator
import com.example.domain.StatisticsEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResearchViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: ResearchRepository

  init {
    val db = AppDatabase.getDatabase(application)
    repository = ResearchRepository(db)
  }

  val allParticipants: StateFlow<List<ParticipantEntity>> = repository.allParticipantsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val verifiedParticipants: StateFlow<List<ParticipantEntity>> = repository.verifiedParticipantsFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val enrolledCount: StateFlow<Int> = repository.enrolledCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val groupACount: StateFlow<Int> = repository.groupACountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val groupBCount: StateFlow<Int> = repository.groupBCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val prakritiCompletedCount: StateFlow<Int> = repository.prakritiCompletedCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val hygieneCompletedCount: StateFlow<Int> = repository.hygieneCompletedCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val piCompletedCount: StateFlow<Int> = repository.piCompletedCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val giCompletedCount: StateFlow<Int> = repository.giCompletedCountFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val config: StateFlow<StudyConfigEntity?> = repository.configFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyConfigEntity())

  // Selected participant for workflow modules
  private val _selectedParticipantId = MutableStateFlow<String?>(null)
  val selectedParticipantId: StateFlow<String?> = _selectedParticipantId.asStateFlow()

  private val _activeParticipant = MutableStateFlow<ParticipantEntity?>(null)
  val activeParticipant: StateFlow<ParticipantEntity?> = _activeParticipant.asStateFlow()

  private val _activePrakriti = MutableStateFlow<PrakritiEntity?>(null)
  val activePrakriti: StateFlow<PrakritiEntity?> = _activePrakriti.asStateFlow()

  private val _activeHygiene = MutableStateFlow<OralHygieneEntity?>(null)
  val activeHygiene: StateFlow<OralHygieneEntity?> = _activeHygiene.asStateFlow()

  private val _activeDental = MutableStateFlow<DentalExaminationEntity?>(null)
  val activeDental: StateFlow<DentalExaminationEntity?> = _activeDental.asStateFlow()

  // Statistical results state
  private val _statsState = MutableStateFlow<StatsUiState>(StatsUiState.Initial)
  val statsState: StateFlow<StatsUiState> = _statsState.asStateFlow()

  // Operation messages
  private val _userMessage = MutableStateFlow<String?>(null)
  val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

  fun clearUserMessage() {
    _userMessage.value = null
  }

  fun selectParticipant(id: String) {
    _selectedParticipantId.value = id
    viewModelScope.launch {
      _activeParticipant.value = repository.getParticipantById(id)
      _activePrakriti.value = repository.getPrakriti(id)
      _activeHygiene.value = repository.getOralHygiene(id)
      _activeDental.value = repository.getDentalExam(id)
    }
  }

  fun refreshActiveParticipant() {
    val id = _selectedParticipantId.value ?: return
    selectParticipant(id)
  }

  suspend fun getNextId(): String = repository.getNextParticipantId()

  fun registerParticipant(
    participant: ParticipantEntity,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
  ) {
    viewModelScope.launch {
      val result = repository.insertParticipant(participant)
      result.onSuccess {
        _userMessage.value = "Participant ${participant.id} registered successfully."
        selectParticipant(participant.id)
        onSuccess(participant.id)
      }.onFailure { err ->
        onError(err.message ?: "Registration failed.")
      }
    }
  }

  fun updateParticipant(participant: ParticipantEntity) {
    viewModelScope.launch {
      repository.updateParticipant(participant)
      refreshActiveParticipant()
      _userMessage.value = "Participant record updated."
    }
  }

  fun deleteParticipant(id: String) {
    viewModelScope.launch {
      repository.deleteParticipant(id)
      if (_selectedParticipantId.value == id) {
        _selectedParticipantId.value = null
        _activeParticipant.value = null
      }
      _userMessage.value = "Participant $id withdrawn and removed from database."
    }
  }

  fun savePrakriti(
    participantId: String,
    mentalList: List<Int>,
    physicalList: List<Int>,
    overrideDosha: String? = null
  ) {
    viewModelScope.launch {
      val scoreResult = PrakritiQuestions.calculateScores(mentalList, physicalList)
      val entity = PrakritiEntity(
        participantId = participantId,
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
        dominantPrakriti = scoreResult.dominantPrakriti,
        isCompleted = scoreResult.isComplete,
        isVerified = scoreResult.isComplete
      )
      repository.savePrakriti(entity, overrideDosha)
      refreshActiveParticipant()
      _userMessage.value = "Prakriti assessment saved."
    }
  }

  fun saveOralHygiene(entity: OralHygieneEntity) {
    viewModelScope.launch {
      repository.saveOralHygiene(entity)
      refreshActiveParticipant()
      _userMessage.value = "Oral hygiene questionnaire saved."
    }
  }

  fun saveDentalExam(
    participantId: String,
    date: String,
    examiner: String,
    piScores: List<Int>,
    giScores: List<Int>
  ) {
    viewModelScope.launch {
      val piCalc = DentalIndices.calculateIndex(piScores)
      val giCalc = DentalIndices.calculateIndex(giScores)

      val entity = DentalExaminationEntity(
        participantId = participantId,
        examinationDate = date,
        examinerName = examiner,
        piScores = piScores.joinToString(","),
        giScores = giScores.joinToString(","),
        piMean = piCalc.overallMean,
        giMean = giCalc.overallMean,
        isPiComplete = piCalc.isComplete,
        isGiComplete = giCalc.isComplete,
        isVerified = piCalc.isComplete && giCalc.isComplete,
        verifiedAt = if (piCalc.isComplete && giCalc.isComplete) System.currentTimeMillis() else null
      )
      repository.saveDentalExam(entity)
      refreshActiveParticipant()
      _userMessage.value = "Dental examination scores recorded."
    }
  }

  fun runStatisticalAnalysis() {
    viewModelScope.launch {
      _statsState.value = StatsUiState.Loading
      val enrichedVerified = repository.getEnrichedParticipants(onlyVerified = true)

      if (enrichedVerified.size < 4) {
        _statsState.value = StatsUiState.InsufficientData(
          "Insufficient verified records (N = ${enrichedVerified.size}). A minimum of 4 verified participants (with both Group A and Group B records) is required for comparative hypothesis testing."
        )
        return@launch
      }

      val groupAParticipants = enrichedVerified.filter { it.participant.studyGroup == "GROUP_A" }
      val groupBParticipants = enrichedVerified.filter { it.participant.studyGroup == "GROUP_B" }

      val piA = groupAParticipants.mapNotNull { it.dental?.piMean }
      val piB = groupBParticipants.mapNotNull { it.dental?.piMean }
      val giA = groupAParticipants.mapNotNull { it.dental?.giMean }
      val giB = groupBParticipants.mapNotNull { it.dental?.giMean }

      val piComp = StatisticsEngine.compareGroups("Plaque Index (Silness-Löe)", piA, piB)
      val giComp = StatisticsEngine.compareGroups("Gingival Index (Löe-Silness)", giA, giB)

      // 2-Way ANOVA data preparation
      val anovaGiData = enrichedVerified.mapNotNull { item ->
        val g = item.participant.studyGroup
        val p = item.participant.prakritiConfirmed
        val score = item.dental?.giMean
        if (score != null && p in listOf("VATA", "PITTA", "KAPHA")) {
          Pair(Pair(g, p), score)
        } else null
      }
      val anovaGi = StatisticsEngine.calculateTwoWayAnova("Gingival Index", anovaGiData)

      val anovaPiData = enrichedVerified.mapNotNull { item ->
        val g = item.participant.studyGroup
        val p = item.participant.prakritiConfirmed
        val score = item.dental?.piMean
        if (score != null && p in listOf("VATA", "PITTA", "KAPHA")) {
          Pair(Pair(g, p), score)
        } else null
      }
      val anovaPi = StatisticsEngine.calculateTwoWayAnova("Plaque Index", anovaPiData)

      // Chi-square for Prakriti balance
      val matrix = listOf(
        listOf(
          groupAParticipants.count { it.participant.prakritiConfirmed == "VATA" },
          groupAParticipants.count { it.participant.prakritiConfirmed == "PITTA" },
          groupAParticipants.count { it.participant.prakritiConfirmed == "KAPHA" }
        ),
        listOf(
          groupBParticipants.count { it.participant.prakritiConfirmed == "VATA" },
          groupBParticipants.count { it.participant.prakritiConfirmed == "PITTA" },
          groupBParticipants.count { it.participant.prakritiConfirmed == "KAPHA" }
        )
      )
      val chiSq = StatisticsEngine.calculateChiSquare(matrix)

      val chapter = ReportGenerator.generateDissertationChapter(
        enrichedVerified,
        piComp,
        giComp,
        anovaPi,
        anovaGi,
        chiSq
      )

      _statsState.value = StatsUiState.Success(
        verifiedCount = enrichedVerified.size,
        groupACount = groupAParticipants.size,
        groupBCount = groupBParticipants.size,
        piComparison = piComp,
        giComparison = giComp,
        giAnova = anovaGi,
        piAnova = anovaPi,
        chiSquare = chiSq,
        dissertationChapter = chapter
      )
    }
  }

  suspend fun getExportData(anonymisedOnly: Boolean): String {
    val list = repository.getEnrichedParticipants(onlyVerified = false)
    return if (anonymisedOnly) {
      ReportGenerator.generateAnonymisedCsv(list)
    } else {
      ReportGenerator.generateFullCsv(list)
    }
  }

  fun loadValidationDataset(onComplete: () -> Unit) {
    viewModelScope.launch {
      repository.loadAcademicValidationCohort()
      _userMessage.value = "Loaded 150 verified participants (balanced 6x25 recruitment matrix)."
      runStatisticalAnalysis()
      onComplete()
    }
  }

  fun purgeAllData(onComplete: () -> Unit) {
    viewModelScope.launch {
      repository.purgeAllData()
      _selectedParticipantId.value = null
      _activeParticipant.value = null
      _statsState.value = StatsUiState.Initial
      _userMessage.value = "All participant records purged. Fresh 0/150 state initialized."
      onComplete()
    }
  }
}

sealed class StatsUiState {
  object Initial : StatsUiState()
  object Loading : StatsUiState()
  data class InsufficientData(val reason: String) : StatsUiState()
  data class Success(
    val verifiedCount: Int,
    val groupACount: Int,
    val groupBCount: Int,
    val piComparison: StatisticsEngine.TwoSampleComparison?,
    val giComparison: StatisticsEngine.TwoSampleComparison?,
    val giAnova: StatisticsEngine.TwoWayAnovaResult?,
    val piAnova: StatisticsEngine.TwoWayAnovaResult?,
    val chiSquare: StatisticsEngine.ChiSquareResult?,
    val dissertationChapter: String
  ) : StatsUiState()
}
