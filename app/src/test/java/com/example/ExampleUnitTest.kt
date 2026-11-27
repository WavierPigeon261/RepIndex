package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun proteinCalculation_defaultWeight60kg_returns96gAnd32gPerMeal() {
        val daily = WorkoutData.calculateDailyProtein(60f)
        val perMeal = WorkoutData.calculatePerMealProtein(daily)
        assertEquals(96, daily)
        assertEquals(32, perMeal)
    }

    @Test
    fun foodFilter_separatesVegetarianEggetarianAndAll() {
        val all = WorkoutData.filterFoods(FoodFilter.ALL)
        val veg = WorkoutData.filterFoods(FoodFilter.VEGETARIAN)
        val egg = WorkoutData.filterFoods(FoodFilter.EGGETARIAN)

        assertTrue(all.size > egg.size)
        assertTrue(egg.size > veg.size)
        assertTrue(veg.all { it.category == DietaryCategory.VEGETARIAN })
        assertTrue(egg.none { it.category == DietaryCategory.NON_VEG })
    }

    @Test
    fun streakCalculation_countsConsecutiveSessionsUpToLatest() {
        val slots = setOf("w1_s1", "w1_s2", "w1_s3", "w2_s1")
        assertEquals(4, WorkoutData.calculateCurrentStreak(slots))
        assertEquals("w2_s2", WorkoutData.nextOpenCalendarSlot(slots))
    }

    @Test
    fun programContainsFiveExercisesTotalingFifteenSets() {
        assertEquals(5, WorkoutData.exercises.size)
        assertEquals(15, WorkoutData.exercises.sumOf { it.setsCount })
        assertEquals(8, WorkoutData.jargonTerms.size)
        assertEquals(3, WorkoutData.growthRules.size)
    }
}
