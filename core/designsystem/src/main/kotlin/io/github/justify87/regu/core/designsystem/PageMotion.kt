package io.github.justify87.regu.core.designsystem

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation3.ui.NavDisplay

/** Dort sitzt der Plus-Knopf. */
private val PlusButton = TransformOrigin(0.88f, 0.94f)

/** Kennzeichnet eine Seite, die aus dem Plus-Knopf herauswächst und wieder in ihm verschwindet. */
fun growsFromPlusButton(): Map<String, Any> =
    NavDisplay.transitionSpec { grow() } +
        NavDisplay.popTransitionSpec { shrink() } +
        NavDisplay.predictivePopTransitionSpec { shrink() }

private fun <T> soft(): FiniteAnimationSpec<T> = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)

private fun grow(): ContentTransform =
    fadeIn(soft()) + scaleIn(soft(), initialScale = 0.6f, PlusButton) togetherWith fadeOut(soft())

private fun shrink(): ContentTransform =
    fadeIn(soft()) togetherWith fadeOut(soft()) + scaleOut(soft(), targetScale = 0.6f, PlusButton)
