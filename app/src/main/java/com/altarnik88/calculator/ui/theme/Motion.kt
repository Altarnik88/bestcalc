package com.altarnik88.calculator.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

object Motion {
    const val fast: Int = 150
    const val overlay: Int = 200
    const val sheet: Int = 250

    val emphasizedDecelerate: Easing = LinearOutSlowInEasing
    val standard: Easing = FastOutSlowInEasing
    val standardOut: Easing = FastOutSlowInEasing

    /** Key press: quick dip, one soft overshoot on release. */
    val press = spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow * 2f)
}

fun motionMillis(target: Int): Int =
    if (!ValueAnimator.areAnimatorsEnabled()) 0 else target
