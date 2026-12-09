package com.altarnik88.calculator.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing

object Motion {
    const val fast: Int = 150
    const val overlay: Int = 200
    const val sheet: Int = 250

    val emphasizedDecelerate: Easing = LinearOutSlowInEasing
    val standard: Easing = FastOutSlowInEasing
    val standardOut: Easing = FastOutSlowInEasing
}

fun motionMillis(target: Int): Int =
    if (!ValueAnimator.areAnimatorsEnabled()) 0 else target
