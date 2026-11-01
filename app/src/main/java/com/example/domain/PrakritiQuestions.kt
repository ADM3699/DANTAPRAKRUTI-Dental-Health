package com.example.domain

data class PrakritiQuestion(
  val id: Int,
  val section: PrakritiSection,
  val parameter: String,
  val vataOption: String,
  val pittaOption: String,
  val kaphaOption: String
)

enum class PrakritiSection(val title: String, val subtitle: String) {
  MENTAL(
    "Mental Dosha Assessment",
    "Section I: Psychological, cognitive & behavioural constitutional traits (19 items)"
  ),
  PHYSICAL(
    "Body Type Assessment",
    "Section II: Somatological, anatomical & physiological constitutional traits (22 items)"
  )
}

object PrakritiQuestions {
  val mentalQuestions: List<PrakritiQuestion> = listOf(
    PrakritiQuestion(
      id = 1,
      section = PrakritiSection.MENTAL,
      parameter = "Mental Activity & Flow of Thoughts",
      vataOption = "Restless, quick, constantly racing; wanders swiftly from one idea to another",
      pittaOption = "Sharp, focused, penetrating, organized and goal-oriented",
      kaphaOption = "Calm, steady, unhurried, peaceful and contemplative"
    ),
    PrakritiQuestion(
      id = 2,
      section = PrakritiSection.MENTAL,
      parameter = "Memory & Recall Ability",
      vataOption = "Grasps quickly but forgets quickly; short-term recall is quick, long-term retention poor",
      pittaOption = "Sharp, clear, retentive memory; easily recalls essential principles, logic and visual details",
      kaphaOption = "Slow to grasp initially, but retains permanently once learned; exceptional long-term memory"
    ),
    PrakritiQuestion(
      id = 3,
      section = PrakritiSection.MENTAL,
      parameter = "Emotional Temperament",
      vataOption = "Anxious, fearful, nervous, excitable, easily unsettled by change",
      pittaOption = "Irritable, impatient, intense, prone to anger or frustration when provoked",
      kaphaOption = "Affectionate, patient, calm, forgiving, loving, rarely loses temper"
    ),
    PrakritiQuestion(
      id = 4,
      section = PrakritiSection.MENTAL,
      parameter = "Speech & Communication Style",
      vataOption = "Fast, erratic, talkative, wandering; tends to jump between topics rapidly",
      pittaOption = "Articulate, sharp, authoritative, convincing, precise and direct",
      kaphaOption = "Slow, sweet, melodious, deliberate; speaks sparingly and with composure"
    ),
    PrakritiQuestion(
      id = 5,
      section = PrakritiSection.MENTAL,
      parameter = "Intellect & Comprehension (Buddhi)",
      vataOption = "Quick to understand theories; highly imaginative, intuitive and inventive",
      pittaOption = "Penetrating, highly analytical, rational, logical, critically evaluative",
      kaphaOption = "Methodical, practical, thorough; reflective, takes time to deliberate"
    ),
    PrakritiQuestion(
      id = 6,
      section = PrakritiSection.MENTAL,
      parameter = "Response to Stress & Crisis",
      vataOption = "Panic, acute anxiety, feeling overwhelmed, fearful apprehension, withdrawal",
      pittaOption = "Confrontational, anger, blame, hyper-focused fight response, frustration",
      kaphaOption = "Complacent, unruffled, denial, stoic endurance, retreats into quiet inertia"
    ),
    PrakritiQuestion(
      id = 7,
      section = PrakritiSection.MENTAL,
      parameter = "Concentration & Attention Span",
      vataOption = "Easily distracted, wanders quickly, erratic multitasking, low endurance",
      pittaOption = "Intensely concentrated, laser-focused on objectives, ignores peripheral noise",
      kaphaOption = "Consistent, steady, calm attention; maintains focus over extended periods"
    ),
    PrakritiQuestion(
      id = 8,
      section = PrakritiSection.MENTAL,
      parameter = "Decision Making & Certainty",
      vataOption = "Hesitant, vacillating, second-guesses choices, easily swayed by others",
      pittaOption = "Decisive, confident, swift, determined; rarely wavers once decided",
      kaphaOption = "Slow, cautious, ponders deeply; dislikes abrupt changes in decision"
    ),
    PrakritiQuestion(
      id = 9,
      section = PrakritiSection.MENTAL,
      parameter = "General Mood & Affect",
      vataOption = "Fluctuating, euphoric then despondent, unpredictable, moody",
      pittaOption = "Passionate, ambitious, competitive, assertive and purposeful",
      kaphaOption = "Even-tempered, contented, serene, joyful, emotionally grounded"
    ),
    PrakritiQuestion(
      id = 10,
      section = PrakritiSection.MENTAL,
      parameter = "Social Behaviour & Interpersonal Relations",
      vataOption = "Makes friends easily but fluctuates; enjoys lively social bursts then gets exhausted",
      pittaOption = "Values purposeful, intellectually stimulating alliances; commands leadership",
      kaphaOption = "Forms deep, long-lasting, loyal bonds; nurturing, maternal and protective"
    ),
    PrakritiQuestion(
      id = 11,
      section = PrakritiSection.MENTAL,
      parameter = "Sleep Quality & Mental Rest",
      vataOption = "Light, broken, interrupted sleep; troubled by racing thoughts and awakenings",
      pittaOption = "Moderate sleep; awakens alert; can be awakened by heat or vivid dreams",
      kaphaOption = "Deep, heavy, prolonged sleep; difficulty waking up in the morning, loves siestas"
    ),
    PrakritiQuestion(
      id = 12,
      section = PrakritiSection.MENTAL,
      parameter = "Dream Patterns & Imagery",
      vataOption = "Flying in air, running, leaping, falling, feeling cold, being chased",
      pittaOption = "Flames, battles, arguments, fiery skies, bright lights, technical challenges",
      kaphaOption = "Water bodies, tranquil lakes, romance, blooming gardens, swan ponds, snow"
    ),
    PrakritiQuestion(
      id = 13,
      section = PrakritiSection.MENTAL,
      parameter = "Financial & Spending Tendencies",
      vataOption = "Impulsive spender on fleeting items; money slips quickly through fingers",
      pittaOption = "Calculated spending on premium quality, luxury, status or high-grade items",
      kaphaOption = "Conservative accumulator; saves systematically, dislikes unnecessary expenditure"
    ),
    PrakritiQuestion(
      id = 14,
      section = PrakritiSection.MENTAL,
      parameter = "Leadership & Initiative",
      vataOption = "Great at brainstorming and initiating concepts, but struggles with tedious follow-through",
      pittaOption = "Natural, demanding commander; delegates effectively, expects high perfection",
      kaphaOption = "Supportive, dependable backbone; maintains operational stability and harmony"
    ),
    PrakritiQuestion(
      id = 15,
      section = PrakritiSection.MENTAL,
      parameter = "Reaction to Criticism",
      vataOption = "Takes criticism deeply to heart, becomes insecure, anxious or self-doubting",
      pittaOption = "Aggressive counter-argument, debates facts, refutes or dismisses critic's merit",
      kaphaOption = "Absorbs quietly without outward reaction; maintains composure but retains hurt"
    ),
    PrakritiQuestion(
      id = 16,
      section = PrakritiSection.MENTAL,
      parameter = "Beliefs & Philosophical Outlook",
      vataOption = "Eclectic, continually searching, shifts spiritual or philosophical views often",
      pittaOption = "Conviction-driven, rationalistic, philosophically dogmatic, ideological",
      kaphaOption = "Deeply traditional, devoted, loyal to customary and ancestral values"
    ),
    PrakritiQuestion(
      id = 17,
      section = PrakritiSection.MENTAL,
      parameter = "Creativity & Artistry",
      vataOption = "Highly spontaneous, poetic, whimsical, innovative, out-of-the-box thinker",
      pittaOption = "Architectural, strategic, technical precision, design thinking, problem solving",
      kaphaOption = "Solid, classic, crafting, preserving timeless cultural or artistic heritage"
    ),
    PrakritiQuestion(
      id = 18,
      section = PrakritiSection.MENTAL,
      parameter = "Patience & Forgiveness",
      vataOption = "Impatient in the moment, but quickly moves on and forgets past resentments",
      pittaOption = "Low tolerance for delays or foolishness; holds standards, slow to pardon betrayal",
      kaphaOption = "Vastly patient, broad-hearted, forgiving, tolerant of others' faults"
    ),
    PrakritiQuestion(
      id = 19,
      section = PrakritiSection.MENTAL,
      parameter = "Drive & Motivation",
      vataOption = "Enthusiastic in short bursts; easily fatigued when novelty wears off",
      pittaOption = "Fiercely ambitious, motivated by mastery, achievements, status and milestones",
      kaphaOption = "Steady, reliable perseverance; motivated by peace, family security and comfort"
    )
  )

  val physicalQuestions: List<PrakritiQuestion> = listOf(
    PrakritiQuestion(
      id = 20,
      section = PrakritiSection.PHYSICAL,
      parameter = "Body Frame & Skeletal Structure",
      vataOption = "Slender, thin, light-boned, prominent joints; tall or short with lean extremities",
      pittaOption = "Medium build, proportionate, symmetrical musculature and moderate bone frame",
      kaphaOption = "Broad, sturdy, heavy bone structure, wide chest and well-covered joints"
    ),
    PrakritiQuestion(
      id = 21,
      section = PrakritiSection.PHYSICAL,
      parameter = "Body Weight & Gain Tendency",
      vataOption = "Light weight; hard to put on weight, tends to remain underweight easily",
      pittaOption = "Moderate, stable weight; gains or loses weight with deliberate control",
      kaphaOption = "Heavy build; gains weight rapidly, finds it difficult to lose weight"
    ),
    PrakritiQuestion(
      id = 22,
      section = PrakritiSection.PHYSICAL,
      parameter = "Skin Texture & Moisture",
      vataOption = "Dry, rough, cool to touch, thin, cracked or chapped in cold seasons",
      pittaOption = "Warm, soft, sensitive, slightly oily in T-zone, prone to flushing or moles",
      kaphaOption = "Thick, smooth, oily, well-hydrated, cool, firm, supple and glowing"
    ),
    PrakritiQuestion(
      id = 23,
      section = PrakritiSection.PHYSICAL,
      parameter = "Skin Complexion & Luster",
      vataOption = "Dull, dusky, darker tone, tanned, lacking radiant oily sheen",
      pittaOption = "Fair, pinkish or reddish flush, yellowish undertone, photosensitive",
      kaphaOption = "Fair, milky, pale, bright, clear, naturally radiant and uniform"
    ),
    PrakritiQuestion(
      id = 24,
      section = PrakritiSection.PHYSICAL,
      parameter = "Scalp Hair Characteristics",
      vataOption = "Dry, brittle, coarse, split ends, curly, frizzy, dull brownish-black",
      pittaOption = "Fine, soft, straight, oily, prone to early greying, thinning or baldness",
      kaphaOption = "Thick, abundant, glossy, wavy, deeply rooted, luxuriant dark black"
    ),
    PrakritiQuestion(
      id = 25,
      section = PrakritiSection.PHYSICAL,
      parameter = "Eyes & Gaze Characteristics",
      vataOption = "Small, sunken, dry, fast-moving, frequent blinking, dull or brownish sclera",
      pittaOption = "Medium, sharp, bright, penetrating gaze, reddish conjunctiva, sensitive to light",
      kaphaOption = "Large, wide, attractive, calm, clear white sclera, thick luxuriant lashes"
    ),
    PrakritiQuestion(
      id = 26,
      section = PrakritiSection.PHYSICAL,
      parameter = "Dentition & Gums (Danta & Dantamoola)",
      vataOption = "Irregular, crooked, thin teeth; spaces present, pale thin gums prone to recession",
      pittaOption = "Medium sized, yellowish tinge, soft spongy gums prone to redness and bleeding",
      kaphaOption = "Large, white, strong, well-aligned, symmetrical; pink, thick, firm resilient gums"
    ),
    PrakritiQuestion(
      id = 27,
      section = PrakritiSection.PHYSICAL,
      parameter = "Finger & Toenails",
      vataOption = "Rough, brittle, ridged, cracked, dusky, break easily",
      pittaOption = "Flexible, smooth, pinkish, lustrous, soft with moderate strength",
      kaphaOption = "Broad, thick, strong, smooth, white or pale pink, very resilient"
    ),
    PrakritiQuestion(
      id = 28,
      section = PrakritiSection.PHYSICAL,
      parameter = "Appetite & Digestive Fire (Agni)",
      vataOption = "Irregular, fluctuating (Vishama Agni); skips meals, bloating, variable digestion",
      pittaOption = "Strong, sharp, intense (Tikshna Agni); cannot delay meals, prone to acidity",
      kaphaOption = "Slow, steady, low (Manda Agni); tolerates fasting comfortably, slow metabolism"
    ),
    PrakritiQuestion(
      id = 29,
      section = PrakritiSection.PHYSICAL,
      parameter = "Thirst & Fluid Intake",
      vataOption = "Variable, scanty; prefers warm or hot beverages, rarely drinks large volumes",
      pittaOption = "Excessive, frequent, intense; craves chilled water and cold drinks",
      kaphaOption = "Low to moderate; rarely feels acute thirst, satisfied with small amounts"
    ),
    PrakritiQuestion(
      id = 30,
      section = PrakritiSection.PHYSICAL,
      parameter = "Bowel Elimination & Habit (Kostha)",
      vataOption = "Dry, hard, irregular, prone to constipation and gas (Krura Kostha)",
      pittaOption = "Soft, loose, frequent (2-3 times daily), prone to loose stools (Mrudu Kostha)",
      kaphaOption = "Regular, formed, heavy, once daily in morning, sluggish (Madhyama Kostha)"
    ),
    PrakritiQuestion(
      id = 31,
      section = PrakritiSection.PHYSICAL,
      parameter = "Physical Activity & Gait Pattern",
      vataOption = "Fast, restless, brisk, light-footed, jerky, erratic pace",
      pittaOption = "Determined, purposeful, sharp, steady, medium-speed marching stride",
      kaphaOption = "Slow, graceful, measured, steady, dignified and unhurried movement"
    ),
    PrakritiQuestion(
      id = 32,
      section = PrakritiSection.PHYSICAL,
      parameter = "Physical Strength & Stamina (Bala)",
      vataOption = "Low stamina, fatigues quickly, works in short energetic bursts",
      pittaOption = "Moderate endurance, high drive, pushes body through willpower, easily overheated",
      kaphaOption = "High physical stamina, great endurance, resistant to exhaustion and fatigue"
    ),
    PrakritiQuestion(
      id = 33,
      section = PrakritiSection.PHYSICAL,
      parameter = "Perspiration Tendency (Sveda)",
      vataOption = "Scanty, minimal, dry skin, odourless or faint",
      pittaOption = "Profuse, easily triggered by heat, hot perspiration with distinct sour odour",
      kaphaOption = "Moderate sweating with heavy physical exertion, pleasant or mild odour"
    ),
    PrakritiQuestion(
      id = 34,
      section = PrakritiSection.PHYSICAL,
      parameter = "Climate & Weather Sensitivity",
      vataOption = "Averse to cold, windy, dry weather; feels best in warm, sunny environment",
      pittaOption = "Averse to hot, humid weather and direct sun; thrives in cool mountain climate",
      kaphaOption = "Averse to cold, damp, rainy overcast weather; prefers dry and warm conditions"
    ),
    PrakritiQuestion(
      id = 35,
      section = PrakritiSection.PHYSICAL,
      parameter = "Radial Pulse Quality (Nadi Gati)",
      vataOption = "Rapid, thin, feeble, irregular, snake-like motion (Sarpa Gati)",
      pittaOption = "Bounding, forceful, warm, jumping like a frog (Manduka Gati)",
      kaphaOption = "Slow, deep, broad, steady, graceful like a swan (Hansa Gati)"
    ),
    PrakritiQuestion(
      id = 36,
      section = PrakritiSection.PHYSICAL,
      parameter = "Tongue Appearance (Jihwa)",
      vataOption = "Dry, rough, thin, cracks on dorsum, brownish or greyish light coating",
      pittaOption = "Red, inflamed borders, papillae prominent, yellowish central fur, prone to cankers",
      kaphaOption = "Pale, broad, moist, thick white coating, scalloped margins from teeth marks"
    ),
    PrakritiQuestion(
      id = 37,
      section = PrakritiSection.PHYSICAL,
      parameter = "Voice & Acoustic Pitch (Swara)",
      vataOption = "High-pitched, weak, dry, raspy, fast, easily strained",
      pittaOption = "Clear, penetrating, commanding, sharp, authoritative and medium-pitched",
      kaphaOption = "Deep, resonant, melodious, heavy, soft and pleasant"
    ),
    PrakritiQuestion(
      id = 38,
      section = PrakritiSection.PHYSICAL,
      parameter = "Body Odour (Gandha)",
      vataOption = "Faint, dry, subtle, generally minimal perspiration odour",
      pittaOption = "Strong, pungent, sour or sulfurous; noticeable perspiration aroma",
      kaphaOption = "Mild, sweetish, musky or pleasant natural body scent"
    ),
    PrakritiQuestion(
      id = 39,
      section = PrakritiSection.PHYSICAL,
      parameter = "Joints & Articulations (Sandhi)",
      vataOption = "Prominent, crackling sound (crepitus), stiff, dry, hypermobile or ache easily",
      pittaOption = "Medium, soft, flexible, warm, prone to inflammatory swelling",
      kaphaOption = "Well-covered with flesh, well-lubricated, solid, stable, rarely dislocated"
    ),
    PrakritiQuestion(
      id = 40,
      section = PrakritiSection.PHYSICAL,
      parameter = "Taste Desires & Preferences (Rasa)",
      vataOption = "Craves sweet, sour, salty tastes; warm soups, ghee, oily and soothing food",
      pittaOption = "Craves sweet, bitter, astringent tastes; cold water, salads, cooling fruits",
      kaphaOption = "Craves pungent, bitter, astringent tastes; dry, light, spicy, stimulating food"
    ),
    PrakritiQuestion(
      id = 41,
      section = PrakritiSection.PHYSICAL,
      parameter = "Physical Endurance & Recovery",
      vataOption = "Slow to recover from strenuous exertion, needs frequent rest and oil massage",
      pittaOption = "Rapid recovery if hydrated and cooled down, but burns out under heat",
      kaphaOption = "Exceptional resilience; withstands physical hardship without breaking down"
    )
  )

  val allQuestions: List<PrakritiQuestion> = mentalQuestions + physicalQuestions

  fun calculateScores(mentalAnswers: List<Int>, physicalAnswers: List<Int>): PrakritiScoreResult {
    var mVata = 0
    var mPitta = 0
    var mKapha = 0
    mentalAnswers.forEach { ans ->
      when (ans) {
        0 -> mVata++
        1 -> mPitta++
        2 -> mKapha++
      }
    }

    var pVata = 0
    var pPitta = 0
    var pKapha = 0
    physicalAnswers.forEach { ans ->
      when (ans) {
        0 -> pVata++
        1 -> pPitta++
        2 -> pKapha++
      }
    }

    val totalVata = mVata + pVata
    val totalPitta = mPitta + pPitta
    val totalKapha = mKapha + pKapha

    val isComplete = mentalAnswers.size == 19 &&
        physicalAnswers.size == 22 &&
        !mentalAnswers.contains(-1) &&
        !physicalAnswers.contains(-1)

    val dominant: String = if (!isComplete) {
      "INCOMPLETE"
    } else {
      val maxScore = maxOf(totalVata, totalPitta, totalKapha)
      val tiedCount = listOf(totalVata, totalPitta, totalKapha).count { it == maxScore }
      if (tiedCount > 1) {
        "TIED"
      } else {
        when (maxScore) {
          totalVata -> "VATA"
          totalPitta -> "PITTA"
          totalKapha -> "KAPHA"
          else -> "UNASSIGNED"
        }
      }
    }

    return PrakritiScoreResult(
      mentalVata = mVata,
      mentalPitta = mPitta,
      mentalKapha = mKapha,
      physicalVata = pVata,
      physicalPitta = pPitta,
      physicalKapha = pKapha,
      totalVata = totalVata,
      totalPitta = totalPitta,
      totalKapha = totalKapha,
      dominantPrakriti = dominant,
      isComplete = isComplete
    )
  }
}

data class PrakritiScoreResult(
  val mentalVata: Int,
  val mentalPitta: Int,
  val mentalKapha: Int,
  val physicalVata: Int,
  val physicalPitta: Int,
  val physicalKapha: Int,
  val totalVata: Int,
  val totalPitta: Int,
  val totalKapha: Int,
  val dominantPrakriti: String,
  val isComplete: Boolean
)
