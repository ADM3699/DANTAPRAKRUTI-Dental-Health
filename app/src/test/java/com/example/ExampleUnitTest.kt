package com.example

import com.example.domain.DentalIndices
import com.example.domain.PrakritiQuestions
import com.example.domain.StatisticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testPrakritiScoring() {
    // 19 mental + 22 physical = 41 items total
    assertEquals(19, PrakritiQuestions.mentalQuestions.size)
    assertEquals(22, PrakritiQuestions.physicalQuestions.size)

    // All Vata answers (0)
    val mentalAllVata = List(19) { 0 }
    val physicalAllVata = List(22) { 0 }
    val resultVata = PrakritiQuestions.calculateScores(mentalAllVata, physicalAllVata)

    assertEquals(19, resultVata.mentalVata)
    assertEquals(0, resultVata.mentalPitta)
    assertEquals(0, resultVata.mentalKapha)
    assertEquals(22, resultVata.physicalVata)
    assertEquals(41, resultVata.totalVata)
    assertEquals("VATA", resultVata.dominantPrakriti)
    assertTrue(resultVata.isComplete)

    // Incomplete answers
    val incompleteMental = List(18) { 0 } + listOf(-1)
    val resultIncomplete = PrakritiQuestions.calculateScores(incompleteMental, physicalAllVata)
    assertEquals("INCOMPLETE", resultIncomplete.dominantPrakriti)
    assertFalse(resultIncomplete.isComplete)
  }

  @Test
  fun testDentalIndicesCalculation() {
    assertEquals(6, DentalIndices.ramfjordTeeth.size)
    assertEquals(4, DentalIndices.surfaces.size)
    assertEquals(24, DentalIndices.TOTAL_SURFACES)

    // Complete scoring with all 1s
    val allOnes = List(24) { 1 }
    val calc = DentalIndices.calculateIndex(allOnes)
    assertTrue(calc.isComplete)
    assertEquals(24, calc.completedCount)
    assertEquals(1.0, calc.overallMean, 0.001)

    // Incomplete scoring
    val missingScores = List(23) { 1 } + listOf(-1)
    val calcIncomplete = DentalIndices.calculateIndex(missingScores)
    assertFalse(calcIncomplete.isComplete)
    assertEquals(23, calcIncomplete.completedCount)
    assertEquals(0.0, calcIncomplete.overallMean, 0.001)
  }

  @Test
  fun testDescriptiveStatistics() {
    val sample = listOf(1.0, 2.0, 3.0, 4.0, 5.0)
    val stats = StatisticsEngine.calculateDescriptive(sample)
    assertEquals(5, stats.n)
    assertEquals(3.0, stats.mean, 0.001)
    assertEquals(1.581, stats.sd, 0.01)
    assertEquals(3.0, stats.median, 0.001)
    assertEquals(1.0, stats.min, 0.001)
    assertEquals(5.0, stats.max, 0.001)
  }

  @Test
  fun testTwoSampleComparison() {
    val groupA = listOf(1.2, 1.4, 1.1, 1.3, 1.5, 1.2)
    val groupB = listOf(0.8, 0.9, 0.7, 0.9, 1.0, 0.8)

    val comp = StatisticsEngine.compareGroups("Plaque Index", groupA, groupB)
    assertNotNull(comp)
    assertEquals("Plaque Index", comp!!.outcomeName)
    assertTrue(comp.statsA.mean > comp.statsB.mean)
    assertTrue(comp.pValue < 0.05)
    assertTrue(comp.isStatisticallySignificant)
  }

  @Test
  fun testTwoWayAnovaCalculation() {
    val sampleData = mutableListOf<Pair<Pair<String, String>, Double>>()
    // 2 groups x 3 prakritis = 6 cells, 3 observations per cell = 18 items
    val groups = listOf("GROUP_A", "GROUP_B")
    val prakritis = listOf("VATA", "PITTA", "KAPHA")

    for (g in groups) {
      for (p in prakritis) {
        val base = if (g == "GROUP_A") 1.2 else 0.9
        sampleData.add(Pair(Pair(g, p), base + 0.1))
        sampleData.add(Pair(Pair(g, p), base + 0.0))
        sampleData.add(Pair(Pair(g, p), base - 0.1))
      }
    }

    val anova = StatisticsEngine.calculateTwoWayAnova("Gingival Index", sampleData)
    assertNotNull(anova)
    assertEquals(1, anova!!.dfMethod)
    assertEquals(2, anova.dfPrakriti)
    assertEquals(2, anova.dfInteraction)
    assertTrue(anova.fMethod > 0)
  }
}
