package com.example.domain

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object StatisticsEngine {

  data class DescriptiveStats(
    val n: Int,
    val mean: Double,
    val sd: Double,
    val median: Double,
    val q1: Double,
    val q3: Double,
    val iqr: Double,
    val min: Double,
    val max: Double
  )

  data class TwoSampleComparison(
    val outcomeName: String,
    val groupAName: String,
    val groupBName: String,
    val statsA: DescriptiveStats,
    val statsB: DescriptiveStats,
    val isNormal: Boolean,
    val testName: String,
    val testStatistic: Double,
    val pValue: Double,
    val effectSize: Double,
    val effectSizeName: String,
    val ciLower: Double,
    val ciUpper: Double,
    val isStatisticallySignificant: Boolean
  )

  data class TwoWayAnovaResult(
    val outcomeName: String,
    val ssMethod: Double,
    val dfMethod: Int,
    val msMethod: Double,
    val fMethod: Double,
    val pMethod: Double,
    val etaMethod: Double,

    val ssPrakriti: Double,
    val dfPrakriti: Int,
    val msPrakriti: Double,
    val fPrakriti: Double,
    val pPrakriti: Double,
    val etaPrakriti: Double,

    val ssInteraction: Double,
    val dfInteraction: Int,
    val msInteraction: Double,
    val fInteraction: Double,
    val pInteraction: Double,
    val etaInteraction: Double,

    val ssError: Double,
    val dfError: Int,
    val msError: Double,

    val ssTotal: Double,
    val dfTotal: Int,

    val cellStats: Map<String, DescriptiveStats> // key: "GROUP_A_VATA", etc.
  )

  data class ChiSquareResult(
    val chiSquare: Double,
    val df: Int,
    val pValue: Double,
    val cramersV: Double,
    val observedMatrix: List<List<Int>>,
    val expectedMatrix: List<List<Double>>
  )

  // 1. Basic descriptive statistics
  fun calculateDescriptive(values: List<Double>): DescriptiveStats {
    if (values.isEmpty()) {
      return DescriptiveStats(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    }
    val n = values.size
    val sorted = values.sorted()
    val mean = sorted.average()

    val variance = if (n > 1) {
      sorted.sumOf { (it - mean).pow(2) } / (n - 1)
    } else {
      0.0
    }
    val sd = sqrt(variance)

    val median = getPercentile(sorted, 50.0)
    val q1 = getPercentile(sorted, 25.0)
    val q3 = getPercentile(sorted, 75.0)
    val iqr = q3 - q1

    return DescriptiveStats(
      n = n,
      mean = mean,
      sd = sd,
      median = median,
      q1 = q1,
      q3 = q3,
      iqr = iqr,
      min = sorted.first(),
      max = sorted.last()
    )
  }

  private fun getPercentile(sorted: List<Double>, percentile: Double): Double {
    if (sorted.isEmpty()) return 0.0
    if (sorted.size == 1) return sorted[0]
    val index = (percentile / 100.0) * (sorted.size - 1)
    val lower = index.toInt()
    val upper = lower + 1
    val weight = index - lower
    return if (upper < sorted.size) {
      sorted[lower] * (1.0 - weight) + sorted[upper] * weight
    } else {
      sorted[lower]
    }
  }

  // 2. Normality check via skewness and kurtosis z-tests
  fun checkNormality(values: List<Double>): Boolean {
    if (values.size < 6) return true // Small sample fallback
    val n = values.size.toDouble()
    val mean = values.average()
    val m2 = values.sumOf { (it - mean).pow(2) } / n
    val m3 = values.sumOf { (it - mean).pow(3) } / n
    val m4 = values.sumOf { (it - mean).pow(4) } / n

    if (m2 == 0.0) return true
    val g1 = m3 / (m2.pow(1.5))
    val g2 = (m4 / (m2.pow(2.0))) - 3.0

    val seSkew = sqrt(6.0 * n * (n - 1.0) / ((n - 2.0) * (n + 1.0) * (n + 3.0)))
    val zSkew = abs(g1 / seSkew)

    // Normality assumed if skewness z-score < 1.96 (alpha 0.05)
    return zSkew < 1.96
  }

  // 3. Independent-Samples Two-Sample Comparison (t-test / Mann-Whitney U)
  fun compareGroups(
    outcomeName: String,
    groupAValues: List<Double>,
    groupBValues: List<Double>,
    groupAName: String = "Timur Datun (Group A)",
    groupBName: String = "Toothbrush (Group B)"
  ): TwoSampleComparison? {
    if (groupAValues.size < 2 || groupBValues.size < 2) return null

    val statsA = calculateDescriptive(groupAValues)
    val statsB = calculateDescriptive(groupBValues)

    val isNormal = checkNormality(groupAValues) && checkNormality(groupBValues)

    val n1 = statsA.n.toDouble()
    val n2 = statsB.n.toDouble()

    if (isNormal) {
      // Independent Two-Sample Student's t-test
      val df = (n1 + n2 - 2).toInt()
      val pooledVariance = (((n1 - 1) * statsA.sd.pow(2)) + ((n2 - 1) * statsB.sd.pow(2))) / df
      val seDiff = sqrt(pooledVariance * ((1.0 / n1) + (1.0 / n2)))
      val meanDiff = statsA.mean - statsB.mean
      val tStat = if (seDiff > 0.0) meanDiff / seDiff else 0.0

      val pVal = studentTPValue(abs(tStat), df.toDouble())
      val pooledSd = sqrt(pooledVariance)
      val cohensD = if (pooledSd > 0.0) meanDiff / pooledSd else 0.0

      // 95% CI critical value approx
      val tCrit = getStudentTCritical(df)
      val ciLower = meanDiff - (tCrit * seDiff)
      val ciUpper = meanDiff + (tCrit * seDiff)

      return TwoSampleComparison(
        outcomeName = outcomeName,
        groupAName = groupAName,
        groupBName = groupBName,
        statsA = statsA,
        statsB = statsB,
        isNormal = true,
        testName = "Independent-Samples Student's t-test",
        testStatistic = tStat,
        pValue = pVal,
        effectSize = cohensD,
        effectSizeName = "Cohen's d",
        ciLower = ciLower,
        ciUpper = ciUpper,
        isStatisticallySignificant = pVal < 0.05
      )
    } else {
      // Mann-Whitney U Test
      val combined = (groupAValues.map { Pair(it, 1) } + groupBValues.map { Pair(it, 2) })
        .sortedBy { it.first }

      val ranks = DoubleArray(combined.size)
      var i = 0
      while (i < combined.size) {
        var j = i
        while (j < combined.size && combined[j].first == combined[i].first) {
          j++
        }
        val avgRank = (i + 1 + j).toDouble() / 2.0
        for (k in i until j) {
          ranks[k] = avgRank
        }
        i = j
      }

      var r1 = 0.0
      for (k in combined.indices) {
        if (combined[k].second == 1) {
          r1 += ranks[k]
        }
      }

      val u1 = r1 - (n1 * (n1 + 1.0) / 2.0)
      val u2 = (n1 * n2) - u1
      val uStat = minOf(u1, u2)

      val meanU = (n1 * n2) / 2.0
      val seU = sqrt((n1 * n2 * (n1 + n2 + 1.0)) / 12.0)
      val zStat = if (seU > 0.0) (uStat - meanU) / seU else 0.0
      val pVal = normalTwoTailedPValue(abs(zStat))

      val rankBiserialR = 1.0 - ((2.0 * uStat) / (n1 * n2))

      return TwoSampleComparison(
        outcomeName = outcomeName,
        groupAName = groupAName,
        groupBName = groupBName,
        statsA = statsA,
        statsB = statsB,
        isNormal = false,
        testName = "Mann-Whitney U Test",
        testStatistic = uStat,
        pValue = pVal,
        effectSize = rankBiserialR,
        effectSizeName = "Rank-Biserial r",
        ciLower = statsA.median - statsB.median,
        ciUpper = statsA.median - statsB.median,
        isStatisticallySignificant = pVal < 0.05
      )
    }
  }

  // 4. Two-Way ANOVA: Cleaning Method (2) × Prakriti (3)
  fun calculateTwoWayAnova(
    outcomeName: String,
    data: List<Pair<Pair<String, String>, Double>> // ((Group, Prakriti), Score)
  ): TwoWayAnovaResult? {
    if (data.size < 12) return null

    val groups = listOf("GROUP_A", "GROUP_B")
    val prakritis = listOf("VATA", "PITTA", "KAPHA")

    val cellData = mutableMapOf<String, MutableList<Double>>()
    val cellStats = mutableMapOf<String, DescriptiveStats>()

    for (g in groups) {
      for (p in prakritis) {
        val key = "${g}_$p"
        cellData[key] = mutableListOf()
      }
    }

    for (item in data) {
      val key = "${item.first.first}_${item.first.second}"
      cellData[key]?.add(item.second)
    }

    for ((key, list) in cellData) {
      cellStats[key] = calculateDescriptive(list)
    }

    val totalN = data.size.toDouble()
    val grandMean = data.map { it.second }.average()

    // SS Total
    val ssTotal = data.sumOf { (it.second - grandMean).pow(2) }
    val dfTotal = data.size - 1

    // SS Method (A)
    val groupAMean = data.filter { it.first.first == "GROUP_A" }.map { it.second }.average()
    val groupBMean = data.filter { it.first.first == "GROUP_B" }.map { it.second }.average()
    val nGroupA = data.count { it.first.first == "GROUP_A" }.toDouble()
    val nGroupB = data.count { it.first.first == "GROUP_B" }.toDouble()

    val ssMethod = (nGroupA * (groupAMean - grandMean).pow(2)) +
        (nGroupB * (groupBMean - grandMean).pow(2))
    val dfMethod = 1
    val msMethod = ssMethod / dfMethod

    // SS Prakriti (B)
    val vataMean = data.filter { it.first.second == "VATA" }.map { it.second }.let { if (it.isEmpty()) grandMean else it.average() }
    val pittaMean = data.filter { it.first.second == "PITTA" }.map { it.second }.let { if (it.isEmpty()) grandMean else it.average() }
    val kaphaMean = data.filter { it.first.second == "KAPHA" }.map { it.second }.let { if (it.isEmpty()) grandMean else it.average() }

    val nVata = data.count { it.first.second == "VATA" }.toDouble()
    val nPitta = data.count { it.first.second == "PITTA" }.toDouble()
    val nKapha = data.count { it.first.second == "KAPHA" }.toDouble()

    val ssPrakriti = (nVata * (vataMean - grandMean).pow(2)) +
        (nPitta * (pittaMean - grandMean).pow(2)) +
        (nKapha * (kaphaMean - grandMean).pow(2))
    val dfPrakriti = 2
    val msPrakriti = ssPrakriti / dfPrakriti

    // SS Error (Within cells)
    var ssError = 0.0
    for ((_, list) in cellData) {
      if (list.isNotEmpty()) {
        val m = list.average()
        ssError += list.sumOf { (it - m).pow(2) }
      }
    }
    val dfError = maxOf(1, data.size - 6)
    val msError = ssError / dfError

    // SS Interaction (A x B)
    val ssSubcells = cellData.entries.sumOf { entry ->
      val n = entry.value.size.toDouble()
      if (n > 0) n * (entry.value.average() - grandMean).pow(2) else 0.0
    }
    val ssInteraction = maxOf(0.0, ssSubcells - ssMethod - ssPrakriti)
    val dfInteraction = 2
    val msInteraction = ssInteraction / dfInteraction

    val fMethod = if (msError > 0) msMethod / msError else 0.0
    val fPrakriti = if (msError > 0) msPrakriti / msError else 0.0
    val fInteraction = if (msError > 0) msInteraction / msError else 0.0

    val pMethod = fDistPValue(fMethod, dfMethod.toDouble(), dfError.toDouble())
    val pPrakriti = fDistPValue(fPrakriti, dfPrakriti.toDouble(), dfError.toDouble())
    val pInteraction = fDistPValue(fInteraction, dfInteraction.toDouble(), dfError.toDouble())

    val etaMethod = if (ssMethod + ssError > 0) ssMethod / (ssMethod + ssError) else 0.0
    val etaPrakriti = if (ssPrakriti + ssError > 0) ssPrakriti / (ssPrakriti + ssError) else 0.0
    val etaInteraction = if (ssInteraction + ssError > 0) ssInteraction / (ssInteraction + ssError) else 0.0

    return TwoWayAnovaResult(
      outcomeName = outcomeName,
      ssMethod = ssMethod,
      dfMethod = dfMethod,
      msMethod = msMethod,
      fMethod = fMethod,
      pMethod = pMethod,
      etaMethod = etaMethod,
      ssPrakriti = ssPrakriti,
      dfPrakriti = dfPrakriti,
      msPrakriti = msPrakriti,
      fPrakriti = fPrakriti,
      pPrakriti = pPrakriti,
      etaPrakriti = etaPrakriti,
      ssInteraction = ssInteraction,
      dfInteraction = dfInteraction,
      msInteraction = msInteraction,
      fInteraction = fInteraction,
      pInteraction = pInteraction,
      etaInteraction = etaInteraction,
      ssError = ssError,
      dfError = dfError,
      msError = msError,
      ssTotal = ssTotal,
      dfTotal = dfTotal,
      cellStats = cellStats
    )
  }

  // 5. Chi-Square Test of Independence (2x3: Group A/B vs Vata/Pitta/Kapha)
  fun calculateChiSquare(
    matrix: List<List<Int>> // 2 rows (Group A, Group B), 3 cols (Vata, Pitta, Kapha)
  ): ChiSquareResult? {
    if (matrix.size != 2 || matrix[0].size != 3 || matrix[1].size != 3) return null

    val rowSums = matrix.map { it.sum() }
    val colSums = (0..2).map { c -> matrix[0][c] + matrix[1][c] }
    val total = rowSums.sum().toDouble()

    if (total == 0.0) return null

    var chiSquare = 0.0
    val expected = mutableListOf<List<Double>>()

    for (r in 0..1) {
      val expRow = mutableListOf<Double>()
      for (c in 0..2) {
        val e = (rowSums[r].toDouble() * colSums[c].toDouble()) / total
        expRow.add(e)
        if (e > 0.0) {
          chiSquare += (matrix[r][c] - e).pow(2) / e
        }
      }
      expected.add(expRow)
    }

    val df = (2 - 1) * (3 - 1) // df = 2
    val pVal = chiSquarePValue(chiSquare, df)
    val cramersV = sqrt(chiSquare / (total * minOf(1, 2)))

    return ChiSquareResult(
      chiSquare = chiSquare,
      df = df,
      pValue = pVal,
      cramersV = cramersV,
      observedMatrix = matrix,
      expectedMatrix = expected
    )
  }

  // ---------------- Mathematical Distributions & Approximations ----------------

  private fun normalTwoTailedPValue(z: Double): Double {
    // Error function approximation
    val p = 0.3275911
    val a1 = 0.254829592
    val a2 = -0.284496736
    val a3 = 1.421413741
    val a4 = -1.453152027
    val a5 = 1.061405429

    val t = 1.0 / (1.0 + p * (z / sqrt(2.0)))
    val erf = 1.0 - (((((a5 * t + a4) * t + a3) * t + a2) * t + a1) * t) * exp(-(z * z / 2.0))
    val cdf = 0.5 * (1.0 + erf)
    return (1.0 - cdf) * 2.0
  }

  private fun studentTPValue(t: Double, df: Double): Double {
    // Regularized incomplete beta function approximation
    val x = df / (df + t * t)
    val beta = regularizedIncompleteBeta(x, df / 2.0, 0.5)
    return maxOf(0.0001, minOf(1.0, beta))
  }

  private fun fDistPValue(f: Double, d1: Double, d2: Double): Double {
    if (f <= 0.0) return 1.0
    val x = d2 / (d2 + d1 * f)
    return maxOf(0.0001, minOf(1.0, regularizedIncompleteBeta(x, d2 / 2.0, d1 / 2.0)))
  }

  private fun chiSquarePValue(chi2: Double, df: Int): Double {
    if (chi2 <= 0.0) return 1.0
    // for df = 2, exact CDF is 1 - exp(-chi2 / 2)
    return if (df == 2) {
      exp(-chi2 / 2.0)
    } else {
      val x = chi2 / 2.0
      1.0 - regularizedIncompleteGamma(df / 2.0, x)
    }
  }

  private fun regularizedIncompleteBeta(x: Double, a: Double, b: Double): Double {
    if (x <= 0.0) return 0.0
    if (x >= 1.0) return 1.0

    // Continued fraction expansion (Lanczos / Lentz method)
    val lbeta = lnGamma(a) + lnGamma(b) - lnGamma(a + b)
    val front = exp(a * ln(x) + b * ln(1.0 - x) - lbeta) / a

    // Lentz continued fraction
    val tiny = 1e-30
    var c = 1.0
    var d = 1.0 - (a + b) * x / (a + 1.0)
    if (abs(d) < tiny) d = tiny
    d = 1.0 / d
    var h = d

    for (m in 1..100) {
      val mD = m.toDouble()
      // even step
      val numerator1 = -(a + mD) * (a + b + mD) * x / ((a + 2.0 * mD) * (a + 2.0 * mD + 1.0))
      d = 1.0 + numerator1 * d
      if (abs(d) < tiny) d = tiny
      c = 1.0 + numerator1 / c
      if (abs(c) < tiny) c = tiny
      d = 1.0 / d
      h *= d * c

      // odd step
      val numerator2 = mD * (b - mD) * x / ((a + 2.0 * mD - 1.0) * (a + 2.0 * mD))
      d = 1.0 + numerator2 * d
      if (abs(d) < tiny) d = tiny
      c = 1.0 + numerator2 / c
      if (abs(c) < tiny) c = tiny
      d = 1.0 / d
      val delta = d * c
      h *= delta
      if (abs(delta - 1.0) < 1e-7) break
    }

    return front * h
  }

  private fun regularizedIncompleteGamma(a: Double, x: Double): Double {
    if (x <= 0.0) return 0.0
    var sum = 1.0 / a
    var term = sum
    for (n in 1..100) {
      term *= x / (a + n)
      sum += term
      if (term < sum * 1e-10) break
    }
    return sum * exp(-x + a * ln(x) - lnGamma(a))
  }

  private fun lnGamma(x: Double): Double {
    val coefficients = doubleArrayOf(
      76.18009172947146,
      -86.50532032941677,
      24.01409824083091,
      -1.231739572450155,
      0.1208650973866179e-2,
      -0.5395239384953e-5
    )
    var y = x
    var tmp = x + 5.5
    tmp -= (x + 0.5) * ln(tmp)
    var ser = 1.000000000190015
    for (j in 0..5) {
      y += 1.0
      ser += coefficients[j] / y
    }
    return -tmp + ln(2.5066282746310005 * ser / x)
  }

  private fun getStudentTCritical(df: Int): Double {
    // 95% critical value lookup
    return when {
      df <= 10 -> 2.228
      df <= 20 -> 2.086
      df <= 30 -> 2.042
      df <= 60 -> 2.000
      df <= 120 -> 1.980
      else -> 1.960
    }
  }
}
