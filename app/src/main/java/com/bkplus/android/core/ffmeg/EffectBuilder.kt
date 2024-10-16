package com.bkplus.android.core.ffmeg

object EffectBuilder {

    private fun parseEffect(
        atempo: List<Double>? = null,
        asetrate: List<Int>? = null,
        echo: List<Double>? = null
    ): String {
        val asetrateStr =
            asetrate?.takeIf { it.isNotEmpty() }?.joinToString(",", prefix = "asetrate=") ?: ""
        val atempoStr = atempo?.joinToString(",", transform = { "atempo=$it" }) ?: ""
        val aechoStr = echo?.takeIf { it.size == 4 }?.joinToString(":", prefix = "aecho=") ?: ""

        return listOf(asetrateStr, atempoStr, aechoStr)
            .filter { it.isNotEmpty() }
            .joinToString(",")
    }


    fun getEffect(effect: Effect): String {
        return when (effect) {
            Effect.ROBOT -> {
                parseEffect(
                    asetrate = listOf(11100),
                    atempo = listOf(4.0 / 3, 1.0 / 2, 3.0 / 4)
                )
            }

            Effect.CAVE -> {
                parseEffect(
                    echo = listOf(0.8, 0.9, 10000.0, 0.3)
                )
            }

            else -> {
                ""
            }
        }
    }
}