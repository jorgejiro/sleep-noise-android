package com.jjrapps.sleepnoise.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.jjrapps.sleepnoise.R
import com.jjrapps.sleepnoise.domain.model.NoiseType

/**
 * How each sound is named and drawn.
 *
 * In one place rather than in every screen: with two sounds an inline `if` was
 * tolerable, with six it becomes six chances to forget one. `when` over an enum
 * also means the compiler catches the next sound the day it appears.
 */
@StringRes
fun NoiseType.nameRes(): Int = when (this) {
    NoiseType.White -> R.string.sound_white_name
    NoiseType.Pink -> R.string.sound_pink_name
    NoiseType.Brown -> R.string.sound_brown_name
    NoiseType.Masking -> R.string.sound_masking_name
    NoiseType.Green -> R.string.sound_green_name
    NoiseType.Rain -> R.string.sound_rain_name
}

@StringRes
fun NoiseType.shortNameRes(): Int = when (this) {
    NoiseType.White -> R.string.sound_white_short
    NoiseType.Pink -> R.string.sound_pink_short
    NoiseType.Brown -> R.string.sound_brown_short
    NoiseType.Masking -> R.string.sound_masking_short
    NoiseType.Green -> R.string.sound_green_short
    NoiseType.Rain -> R.string.sound_rain_short
}

/** What the sound is for, in the few words that fit under its name. */
@StringRes
fun NoiseType.taglineRes(): Int = when (this) {
    NoiseType.White -> R.string.sound_white_tagline
    NoiseType.Pink -> R.string.sound_pink_tagline
    NoiseType.Brown -> R.string.sound_brown_tagline
    NoiseType.Masking -> R.string.sound_masking_tagline
    NoiseType.Green -> R.string.sound_green_tagline
    NoiseType.Rain -> R.string.sound_rain_tagline
}

/** What the sound is for, at the length the comparison sheet has room for. */
@StringRes
fun NoiseType.descriptionRes(): Int = when (this) {
    NoiseType.White -> R.string.sound_white_description
    NoiseType.Pink -> R.string.sound_pink_description
    NoiseType.Brown -> R.string.sound_brown_description
    NoiseType.Masking -> R.string.sound_masking_description
    NoiseType.Green -> R.string.sound_green_description
    NoiseType.Rain -> R.string.sound_rain_description
}

/**
 * Each icon draws the shape of its own spectrum: flat, sloping, a plateau or a hump.
 * Rain draws rain, because it is the one sound whose name is a thing you can picture.
 */
@DrawableRes
fun NoiseType.iconRes(): Int = when (this) {
    NoiseType.White -> R.drawable.ic_noise_white
    NoiseType.Pink -> R.drawable.ic_noise_pink
    NoiseType.Brown -> R.drawable.ic_noise_brown
    NoiseType.Masking -> R.drawable.ic_noise_masking
    NoiseType.Green -> R.drawable.ic_noise_green
    NoiseType.Rain -> R.drawable.ic_noise_rain
}
