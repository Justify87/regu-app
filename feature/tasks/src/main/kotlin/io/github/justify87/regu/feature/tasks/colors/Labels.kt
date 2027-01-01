package io.github.justify87.regu.feature.tasks.colors

import io.github.justify87.regu.core.domain.ColorPlace
import io.github.justify87.regu.core.domain.Palette
import io.github.justify87.regu.core.domain.Strength
import io.github.justify87.regu.feature.tasks.R

internal val Palette.label: Int
    get() = when (this) {
        Palette.WARM -> R.string.tasks_palette_warm
        Palette.TRAFFIC -> R.string.tasks_palette_traffic
        Palette.SUNSET -> R.string.tasks_palette_sunset
        Palette.BLUE_ORANGE -> R.string.tasks_palette_blue_orange
        Palette.ONE_TONE -> R.string.tasks_palette_one_tone
        Palette.OWN -> R.string.tasks_palette_own
    }

internal val ColorPlace.label: Int
    get() = when (this) {
        ColorPlace.CARD -> R.string.tasks_colors_card
        ColorPlace.RING -> R.string.tasks_colors_ring
        ColorPlace.OFF -> R.string.tasks_colors_off
    }

internal val Strength.label: Int
    get() = when (this) {
        Strength.SOFT -> R.string.tasks_colors_soft
        Strength.MEDIUM -> R.string.tasks_colors_medium
        Strength.STRONG -> R.string.tasks_colors_strong
    }
