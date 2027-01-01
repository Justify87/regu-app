package io.github.justify87.regu.feature.tasks.settings

import io.github.justify87.regu.core.designsystem.Tint
import io.github.justify87.regu.core.domain.AppColor
import io.github.justify87.regu.core.domain.Brightness
import io.github.justify87.regu.feature.tasks.R

/** `null` heißt: Farben vom Handy. */
val AppColor.tint: Tint?
    get() = when (this) {
        AppColor.PHONE -> null
        AppColor.TURQUOISE -> Tint.TURQUOISE
        AppColor.GREEN -> Tint.GREEN
        AppColor.VIOLET -> Tint.VIOLET
        AppColor.GREY -> Tint.GREY
    }

internal val AppColor.label: Int
    get() = when (this) {
        AppColor.PHONE -> R.string.tasks_like_phone
        AppColor.TURQUOISE -> R.string.tasks_color_turquoise
        AppColor.GREEN -> R.string.tasks_color_green
        AppColor.VIOLET -> R.string.tasks_color_violet
        AppColor.GREY -> R.string.tasks_color_grey
    }

internal val Brightness.label: Int
    get() = when (this) {
        Brightness.PHONE -> R.string.tasks_like_phone
        Brightness.LIGHT -> R.string.tasks_brightness_light
        Brightness.DARK -> R.string.tasks_brightness_dark
    }
