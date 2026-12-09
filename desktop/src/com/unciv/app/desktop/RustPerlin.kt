package com.unciv.app.desktop

import com.unciv.logic.map.mapgenerator.NoiseSampler
import com.unciv.logic.map.mapgenerator.Perlin

internal object RustPerlin : NoiseSampler {
    external override fun sample(x: Double, y: Double, z: Double): Double

    fun install() {
        val library = System.getProperty("unciv.perlin.library") ?: return
        System.load(library)
        Perlin.platformSampler = this
    }
}
