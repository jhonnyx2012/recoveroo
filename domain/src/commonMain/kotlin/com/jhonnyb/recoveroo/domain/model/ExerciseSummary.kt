package com.jhonnyb.recoveroo.domain.model

data class ExerciseSummary(
    val orderNumber: Int,
    val title: String,
    val targetDescription: String,
    val mediaKey: String = "",
    val mode: ExerciseExecutionMode = ExerciseExecutionMode.REPETITIONS,
    val isBilateral: Boolean = false,
    val targetValue: Int = 0,
    val sets: Int = 1,
) {
    val numberedTitle: String
        get() = "$orderNumber. $title"
}
