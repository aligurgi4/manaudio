package com.manacode.manaudio.data

data class EqPreset(val name: String, val bands: List<Float>)

object EqualizerPresets {
    val all: List<EqPreset> = listOf(
        EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
        EqPreset("Bass", listOf(8f, 5f, 0f, -1f, -2f)),
        EqPreset("Vocal", listOf(-2f, 1f, 5f, 4f, 0f)),
        EqPreset("Electronic", listOf(6f, 2f, -1f, 3f, 6f)),
        EqPreset("Rock", listOf(4f, 1f, -2f, 2f, 5f)),
        EqPreset("Jazz", listOf(3f, 2f, 1f, 2f, 3f)),
        EqPreset("Late night", listOf(-1f, -2f, 0f, 3f, 1f)),
    )

    const val CUSTOM = -1
}
