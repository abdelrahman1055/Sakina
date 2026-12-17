package com.example.domain

import com.example.data.OnboardingGoal
import com.example.i18n.AppLanguage

/**
 * The daily steps offered in "small steps every day".
 * They are generated from the goals the user picked during onboarding instead of a fixed list.
 */
object GoalTasks {

    fun forGoals(goals: Set<OnboardingGoal>, lang: AppLanguage): List<Pair<String, String>> {
        if (goals.isEmpty()) return defaults(lang)
        val out = mutableListOf<Pair<String, String>>()
        OnboardingGoal.entries.filter { goals.contains(it) }.forEach { goal ->
            out += forGoal(goal, lang)
        }
        return out.distinctBy { it.first }.take(6)
    }

    fun defaults(lang: AppLanguage): List<Pair<String, String>> = if (lang == AppLanguage.AR) {
        listOf(
            "walk_10" to "تمشية 10 دقايق بالراحة",
            "call_friend" to "تكلم صاحبك أو حد بتحبه",
            "tidy_corner" to "تروّق ركن صغير في أوضتك",
            "sunlight_10" to "تقعد في الشمس 10 دقايق",
            "water_stretch" to "تشرب كوباية مية وتفرد جسمك"
        )
    } else {
        listOf(
            "walk_10" to "A gentle 10 minute walk",
            "call_friend" to "Call a friend or someone you love",
            "tidy_corner" to "Tidy one small corner",
            "sunlight_10" to "Sit in the sun for 10 minutes",
            "water_stretch" to "Drink a glass of water and stretch"
        )
    }

    private fun forGoal(goal: OnboardingGoal, lang: AppLanguage): List<Pair<String, String>> {
        val ar = lang == AppLanguage.AR
        return when (goal) {
            OnboardingGoal.SLEEP -> if (ar) {
                listOf(
                    "sleep_screens_off" to "اقفل الشاشة قبل النوم بنص ساعة",
                    "sleep_same_time" to "نام في نفس الميعاد النهارده",
                    "sleep_dim" to "خفّف النور قبل النوم"
                )
            } else {
                listOf(
                    "sleep_screens_off" to "Screens off 30 minutes before bed",
                    "sleep_same_time" to "Go to bed at the same time today",
                    "sleep_dim" to "Dim the lights before bed"
                )
            }
            OnboardingGoal.ANXIETY -> if (ar) {
                listOf(
                    "anx_breathe" to "دقيقتين تنفّس استرخاء",
                    "anx_worry" to "اكتب اللي مقلقك في فضفضة القلق",
                    "anx_walk" to "امشي 10 دقايق بره"
                )
            } else {
                listOf(
                    "anx_breathe" to "Two minutes of calming breath",
                    "anx_worry" to "Write the worry down",
                    "anx_walk" to "Walk outside for 10 minutes"
                )
            }
            OnboardingGoal.MOOD -> if (ar) {
                listOf(
                    "mood_log" to "سجّل مزاجك النهارده",
                    "mood_sun" to "اقعد في الشمس 10 دقايق",
                    "mood_call" to "كلم حد بتحبه"
                )
            } else {
                listOf(
                    "mood_log" to "Log your mood today",
                    "mood_sun" to "Sit in the sun for 10 minutes",
                    "mood_call" to "Call someone you love"
                )
            }
            OnboardingGoal.ROUTINE -> if (ar) {
                listOf(
                    "rout_wake" to "اصحى في نفس الميعاد",
                    "rout_water" to "اشرب كوباية مية وتفرد جسمك",
                    "rout_tidy" to "روّق ركن صغير في أوضتك"
                )
            } else {
                listOf(
                    "rout_wake" to "Wake up at the same time",
                    "rout_water" to "Drink a glass of water and stretch",
                    "rout_tidy" to "Tidy one small corner"
                )
            }
        }
    }
}
