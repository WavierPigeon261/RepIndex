package com.example

import kotlin.math.roundToInt

enum class AppTab {
    PLAN_MOVES,
    JARGON_DECODER,
    PROTEIN_FUEL,
    LIVE_TRACKER,
}

enum class ExerciseAnimationType {
    LATERAL_RAISES,
    DECLINE_PUSH_UPS,
    BACKPACK_ROWS,
    CLOSE_GRIP_PUSH_UPS,
    HAMMER_CURLS,
}

enum class FoodFilter {
    ALL,
    VEGETARIAN,
    EGGETARIAN,
}

enum class DietaryCategory {
    VEGETARIAN,
    EGGETARIAN,
    NON_VEG,
}

data class SplitDay(
    val shortDay: String,
    val isWorkoutDay: Boolean,
)

data class TargetZone(
    val number: Int,
    val title: String,
    val description: String,
)

data class Exercise(
    val id: String,
    val order: Int,
    val name: String,
    val targetMuscle: String,
    val setsCount: Int,
    val repPrescription: String,
    val shortRepBadge: String,
    val homeGear: String,
    val formCues: List<String>,
    val commonMistakes: List<String>,
    val animationType: ExerciseAnimationType,
)

data class JargonTerm(
    val id: String,
    val term: String,
    val shortTag: String,
    val explanation: String,
    val example: String,
)

data class FoodExample(
    val id: String,
    val name: String,
    val serving: String,
    val proteinGrams: Int,
    val category: DietaryCategory,
    val note: String,
)

data class GrowthRule(
    val id: String,
    val number: Int,
    val title: String,
    val detail: String,
)

object WorkoutData {
    val weeklySplit = listOf(
        SplitDay("MON", isWorkoutDay = true),
        SplitDay("TUE", isWorkoutDay = false),
        SplitDay("WED", isWorkoutDay = true),
        SplitDay("THU", isWorkoutDay = false),
        SplitDay("FRI", isWorkoutDay = true),
        SplitDay("SAT", isWorkoutDay = false),
        SplitDay("SUN", isWorkoutDay = false),
    )

    val targetZones = listOf(
        TargetZone(
            number = 1,
            title = "Zone 1: Side Shoulders",
            description = "Builds horizontal upper-body width to create a sharp V-taper silhouette from the front.",
        ),
        TargetZone(
            number = 2,
            title = "Zone 2: Upper Chest & Upper Back",
            description = "Fills out the upper collar and shoulder line on both the front and back of your t-shirt.",
        ),
        TargetZone(
            number = 3,
            title = "Zone 3: Arms (Triceps First, Then Hammer Curls)",
            description = "Triceps make up ~2/3 of upper arm size—hitting them before hammer curls fills sleeves faster.",
        ),
    )

    val exercises = listOf(
        Exercise(
            id = "lateral_raises",
            order = 1,
            name = "Lateral Raises",
            targetMuscle = "Side Shoulders",
            setsCount = 3,
            repPrescription = "3 sets × 12–15 reps",
            shortRepBadge = "12–15 reps",
            homeGear = "2 full water bottles, light dumbbells, or a loaded backpack",
            formCues = listOf(
                "Stand tall with a slight 10° forward lean from the hips.",
                "Lead with your elbows and raise arms out to shoulder height (T-pose).",
                "Pause for 1 full second at the top with soft elbows.",
                "Lower slowly for 3 full seconds back toward your sides.",
            ),
            commonMistakes = listOf(
                "Shrugging your traps toward your ears instead of pushing out wide.",
                "Swinging your torso or using momentum to heave heavy weights up.",
                "Dropping your arms quickly without controlling the 3-second descent.",
            ),
            animationType = ExerciseAnimationType.LATERAL_RAISES,
        ),
        Exercise(
            id = "decline_push_ups",
            order = 2,
            name = "Decline Push-Ups",
            targetMuscle = "Upper Chest",
            setsCount = 3,
            repPrescription = "3 sets × 8–12 reps",
            shortRepBadge = "8–12 reps",
            homeGear = "Bed edge, sturdy chair, or low bench",
            formCues = listOf(
                "Place feet up on a bed or sturdy chair (higher feet emphasize upper chest).",
                "Brace your abs and glutes so your body stays straight like a plank.",
                "Lower your chest toward the floor with elbows tucked at ~45°.",
                "Press powerfully through your palms to full arm extension.",
            ),
            commonMistakes = listOf(
                "Flaring elbows straight out at 90°, which stresses the front shoulder joint.",
                "Letting your lower back sag or hips pike up toward the ceiling.",
                "Stopping halfway down instead of bringing chest close to the floor.",
            ),
            animationType = ExerciseAnimationType.DECLINE_PUSH_UPS,
        ),
        Exercise(
            id = "backpack_rows",
            order = 3,
            name = "Dumbbell / Backpack Rows",
            targetMuscle = "Upper Back",
            setsCount = 3,
            repPrescription = "3 sets × 8–12 reps",
            shortRepBadge = "8–12 reps",
            homeGear = "Backpack loaded with books or dumbbells",
            formCues = listOf(
                "Hinge forward at the hips with a flat, braced back and soft knees.",
                "Pull the weight up toward your lower ribs rather than your neck.",
                "Squeeze your shoulder blades together like pinching a pencil for 1 second.",
                "Lower the weight under full control until your arms stretch straight.",
            ),
            commonMistakes = listOf(
                "Rounding your lower back while holding the hinged position.",
                "Jerking your chest upright to finish the rep with momentum.",
                "Shrugging shoulders up instead of pulling elbows back toward your hips.",
            ),
            animationType = ExerciseAnimationType.BACKPACK_ROWS,
        ),
        Exercise(
            id = "close_grip_push_ups",
            order = 4,
            name = "Close-Grip Push-Ups",
            targetMuscle = "Triceps (Back of Arm)",
            setsCount = 3,
            repPrescription = "3 sets × AMRAP",
            shortRepBadge = "AMRAP",
            homeGear = "Bodyweight only (floor)",
            formCues = listOf(
                "Place hands directly under your chest at shoulder width or slightly narrower.",
                "Keep upper arms and elbows tucked tightly against your ribs on every rep.",
                "Lower slowly until your chest hovers an inch above the floor, then drive up.",
                "Stop 1–2 reps before your form breaks or hips sag.",
            ),
            commonMistakes = listOf(
                "Placing hands so close together in a tight diamond that wrists hurt.",
                "Letting elbows flare outward when fatigue kicks in.",
                "Rushing half-reps instead of locking out smoothly at the top.",
            ),
            animationType = ExerciseAnimationType.CLOSE_GRIP_PUSH_UPS,
        ),
        Exercise(
            id = "hammer_curls",
            order = 5,
            name = "Hammer Curls",
            targetMuscle = "Brachialis & Forearms (Arm Thickness)",
            setsCount = 3,
            repPrescription = "3 sets × 10–12 reps",
            shortRepBadge = "10–12 reps",
            homeGear = "Water bottles, dumbbells, or backpack straps",
            formCues = listOf(
                "Hold weights with palms facing each other (thumbs pointing up like a hammer).",
                "Pin your elbows tight to your ribcage and keep your torso motionless.",
                "Curl up smoothly, squeeze at the top for 1 second, and lower over 3 seconds.",
            ),
            commonMistakes = listOf(
                "Swinging your elbows forward or leaning back to cheat the weight up.",
                "Rotating palms upward mid-rep instead of keeping a neutral thumb-up grip.",
                "Cutting the bottom stretch short before your arms straighten.",
            ),
            animationType = ExerciseAnimationType.HAMMER_CURLS,
        ),
    )

    val jargonTerms = listOf(
        JargonTerm(
            id = "reps",
            term = "Reps (Repetitions)",
            shortTag = "Single Motion",
            explanation = "One single complete movement from the starting position to the finish and back again.",
            example = "1 push-up lowered down to the floor and pressed back up = 1 rep.",
        ),
        JargonTerm(
            id = "sets",
            term = "Sets",
            shortTag = "Group of Reps",
            explanation = "A cluster of consecutive reps performed without stopping, followed by a rest period.",
            example = "\"3 sets × 10 reps\" means do 10 reps, rest 60 seconds, and repeat 3 times (30 total reps).",
        ),
        JargonTerm(
            id = "amrap",
            term = "AMRAP (As Many Reps As Possible)",
            shortTag = "Strict Effort",
            explanation = "Keep performing clean, controlled reps until you cannot complete another rep with proper form.",
            example = "Stop 1–2 reps before your hips sag or elbows flare on Close-Grip Push-Ups.",
        ),
        JargonTerm(
            id = "eccentric",
            term = "3-Second Slow Lower (Eccentric)",
            shortTag = "Tempo Control",
            explanation = "Taking 3 full seconds to lower the weight back down instead of letting gravity drop it—this creates maximum muscle-building tension.",
            example = "Count \"1-one-thousand, 2-one-thousand, 3-one-thousand\" while lowering Lateral Raises.",
        ),
        JargonTerm(
            id = "progressive_overload",
            term = "Progressive Overload (\"Beat Last Week\")",
            shortTag = "Weekly Growth",
            explanation = "Gradually making workouts slightly more challenging each week so muscles have a reason to grow bigger and stronger.",
            example = "Add +1 rep per set compared to last Monday, or place one extra textbook inside your backpack.",
        ),
        JargonTerm(
            id = "calorie_surplus",
            term = "Calorie Surplus (+300 kcal)",
            shortTag = "Fuel Surplus",
            explanation = "Eating roughly 300 calories more than your body burns daily so it has the raw energy needed to build new muscle tissue.",
            example = "Simply add 1 glass of milk + 1 banana to your normal daily meals—no junk-food binges.",
        ),
        JargonTerm(
            id = "decline_vs_incline",
            term = "Decline vs. Incline",
            shortTag = "Chest Angle",
            explanation = "Both target the upper chest—incline means lying back on an angled gym bench pressing upward, while decline push-ups elevate your feet on a bed or chair to match that exact angle at home.",
            example = "Feet on bed + hands on floor = upper chest angle identical to an incline bench press.",
        ),
        JargonTerm(
            id = "brachialis",
            term = "Brachialis",
            shortTag = "Arm Thickness",
            explanation = "The deep muscle sitting directly underneath your biceps; growing it pushes the biceps upward and makes your arms look noticeably thicker from the side.",
            example = "Neutral-grip Hammer Curls target the brachialis better than regular palms-up curls.",
        ),
    )

    val foodExamples = listOf(
        FoodExample(
            id = "soya_chunks",
            name = "Soya Chunks (Cooked)",
            serving = "50g dry weight",
            proteinGrams = 26,
            category = DietaryCategory.VEGETARIAN,
            note = "Budget-friendly plant protein powerhouse for curries or stir-fries.",
        ),
        FoodExample(
            id = "paneer_tofu",
            name = "Paneer or Firm Tofu",
            serving = "100g portion",
            proteinGrams = 18,
            category = DietaryCategory.VEGETARIAN,
            note = "Easy pan-seared addition to lunch or dinner.",
        ),
        FoodExample(
            id = "eggs",
            name = "Whole Eggs",
            serving = "3 large eggs",
            proteinGrams = 18,
            category = DietaryCategory.EGGETARIAN,
            note = "Fast breakfast staple packed with bioavailable protein.",
        ),
        FoodExample(
            id = "egg_whites",
            name = "Boiled Egg Whites + 1 Whole Egg",
            serving = "4 whites + 1 whole",
            proteinGrams = 20,
            category = DietaryCategory.EGGETARIAN,
            note = "High protein with minimal extra cooking time.",
        ),
        FoodExample(
            id = "milk_banana",
            name = "Full-Cream Milk + 1 Banana",
            serving = "350 ml milk + 1 banana",
            proteinGrams = 12,
            category = DietaryCategory.VEGETARIAN,
            note = "Also hits your clean +300 kcal surplus in one cup.",
        ),
        FoodExample(
            id = "dal_rice",
            name = "Thick Lentils (Dal) + Curd",
            serving = "1 large bowl dal + 150g curd",
            proteinGrams = 17,
            category = DietaryCategory.VEGETARIAN,
            note = "Classic everyday home pairing combining plant & dairy protein.",
        ),
        FoodExample(
            id = "peanuts_curd",
            name = "Roasted Peanuts & Greek/Thick Curd",
            serving = "30g peanuts + 200g curd",
            proteinGrams = 16,
            category = DietaryCategory.VEGETARIAN,
            note = "Zero-cook afternoon snack between meals.",
        ),
        FoodExample(
            id = "chicken_breast",
            name = "Grilled Chicken Breast / Fish Fillet",
            serving = "120g cooked",
            proteinGrams = 32,
            category = DietaryCategory.NON_VEG,
            note = "Leanest single-plate protein hit for dinner.",
        ),
    )

    val growthRules = listOf(
        GrowthRule(
            id = "rule_surplus",
            number = 1,
            title = "+300 Extra Calories/Day",
            detail = "Add clean fuel such as 1 glass of milk + 1 banana daily—avoid dirty junk-food binges.",
        ),
        GrowthRule(
            id = "rule_protein",
            number = 2,
            title = "1.6g Protein per kg Bodyweight",
            detail = "Split your daily target evenly across 3 meals so your body absorbs it efficiently.",
        ),
        GrowthRule(
            id = "rule_sleep_photos",
            number = 3,
            title = "7–9 Hours Sleep + Bi-Weekly Progress Photos",
            detail = "Growth happens overnight; take progress photos every 2 weeks in the exact same spot and lighting.",
        ),
    )

    const val TOTAL_WEEKS = 10
    const val SESSIONS_PER_WEEK = 3
    const val TOTAL_PROGRAM_SESSIONS = TOTAL_WEEKS * SESSIONS_PER_WEEK // 30

    fun calculateDailyProtein(weightKg: Float): Int = (weightKg * 1.6f).roundToInt()

    fun calculatePerMealProtein(dailyProtein: Int): Int = (dailyProtein / 3f).roundToInt()

    fun calendarSlotKey(week: Int, session: Int): String = "w${week}_s${session}"

    fun setKey(exerciseId: String, setNumber: Int): String = "${exerciseId}_$setNumber"

    fun filterFoods(filter: FoodFilter): List<FoodExample> = when (filter) {
        FoodFilter.ALL -> foodExamples
        FoodFilter.VEGETARIAN -> foodExamples.filter { it.category == DietaryCategory.VEGETARIAN }
        FoodFilter.EGGETARIAN -> foodExamples.filter {
            it.category == DietaryCategory.VEGETARIAN || it.category == DietaryCategory.EGGETARIAN
        }
    }

    fun calculateCurrentStreak(completedSlots: Set<String>): Int {
        // Ordered sequential slots from w1_s1 through w10_s3
        val ordered = buildList {
            for (w in 1..TOTAL_WEEKS) {
                for (s in 1..SESSIONS_PER_WEEK) {
                    add(calendarSlotKey(w, s))
                }
            }
        }
        val highestCompletedIndex = ordered.indexOfLast { it in completedSlots }
        if (highestCompletedIndex < 0) return 0
        var streak = 0
        for (i in highestCompletedIndex downTo 0) {
            if (ordered[i] in completedSlots) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    fun nextOpenCalendarSlot(completedSlots: Set<String>): String? {
        for (w in 1..TOTAL_WEEKS) {
            for (s in 1..SESSIONS_PER_WEEK) {
                val key = calendarSlotKey(w, s)
                if (key !in completedSlots) return key
            }
        }
        return null
    }
}
