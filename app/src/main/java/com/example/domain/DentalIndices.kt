package com.example.domain

data class IndexTooth(
  val fdiNumber: Int,
  val name: String,
  val jaw: String, // "Maxillary" or "Mandibular"
  val side: String // "Right" or "Left"
)

enum class ToothSurface(val code: String, val displayName: String) {
  MESIAL("M", "Mesial"),
  DISTAL("D", "Distal"),
  BUCCAL("B", "Buccal / Facial"),
  LINGUAL("L", "Lingual / Palatal")
}

object DentalIndices {
  val ramfjordTeeth: List<IndexTooth> = listOf(
    IndexTooth(16, "Maxillary Right First Molar", "Maxillary", "Right"),
    IndexTooth(21, "Maxillary Left Central Incisor", "Maxillary", "Left"),
    IndexTooth(24, "Maxillary Left First Premolar", "Maxillary", "Left"),
    IndexTooth(36, "Mandibular Left First Molar", "Mandibular", "Left"),
    IndexTooth(41, "Mandibular Right Central Incisor", "Mandibular", "Right"),
    IndexTooth(44, "Mandibular Right First Premolar", "Mandibular", "Right")
  )

  val surfaces: List<ToothSurface> = listOf(
    ToothSurface.MESIAL,
    ToothSurface.DISTAL,
    ToothSurface.BUCCAL,
    ToothSurface.LINGUAL
  )

  // 6 teeth * 4 surfaces = 24 observations
  const val TOTAL_SURFACES = 24

  fun getSurfaceIndex(toothIndex: Int, surfaceIndex: Int): Int {
    return toothIndex * 4 + surfaceIndex
  }

  // Plaque Index criteria (Silness & Löe, 1964)
  val plaqueIndexCriteria: Map<Int, String> = mapOf(
    0 to "Score 0: No plaque in the gingival area.",
    1 to "Score 1: A film of plaque adhering to free gingival margin & adjacent tooth area, detectable only by running a probe across the tooth surface.",
    2 to "Score 2: Moderate accumulation of soft deposits within gingival pocket, or on tooth & gingival margin, visible to naked eye.",
    3 to "Score 3: Abundance of soft matter within gingival pocket and/or on tooth & gingival margin."
  )

  // Gingival Index criteria (Löe & Silness, 1963)
  val gingivalIndexCriteria: Map<Int, String> = mapOf(
    0 to "Score 0: Normal gingiva; no inflammation, no discoloration, no bleeding.",
    1 to "Score 1: Mild inflammation; slight change in colour and slight oedema; no bleeding on probing.",
    2 to "Score 2: Moderate inflammation; redness, oedema and glazing; bleeding on probing.",
    3 to "Score 3: Severe inflammation; marked redness and oedema; ulceration and tendency to spontaneous bleeding."
  )

  data class IndexCalculation(
    val toothMeans: List<Double>,
    val overallMean: Double,
    val isComplete: Boolean,
    val completedCount: Int
  )

  fun calculateIndex(scores: List<Int>): IndexCalculation {
    if (scores.size != TOTAL_SURFACES) {
      return IndexCalculation(emptyList(), 0.0, false, 0)
    }

    val toothMeans = mutableListOf<Double>()
    var validCount = 0
    var totalSum = 0

    for (t in ramfjordTeeth.indices) {
      val toothScores = mutableListOf<Int>()
      for (s in surfaces.indices) {
        val score = scores[getSurfaceIndex(t, s)]
        if (score in 0..3) {
          toothScores.add(score)
          validCount++
          totalSum += score
        }
      }
      if (toothScores.size == 4) {
        toothMeans.add(toothScores.average())
      } else {
        toothMeans.add(-1.0) // Incomplete tooth
      }
    }

    val isComplete = validCount == TOTAL_SURFACES
    val overallMean = if (isComplete && validCount > 0) {
      totalSum.toDouble() / TOTAL_SURFACES
    } else {
      0.0
    }

    return IndexCalculation(
      toothMeans = toothMeans,
      overallMean = overallMean,
      isComplete = isComplete,
      completedCount = validCount
    )
  }
}
