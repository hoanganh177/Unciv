package com.unciv.app.web

import com.unciv.logic.map.mapgenerator.Perlin
import org.teavm.jso.JSBody

internal object WebPerlin {
    @JvmStatic
    @JSBody(script = "return typeof globalThis.uncivPerlinNoise === 'function';")
    external fun available(): Boolean

    @JvmStatic
    @JSBody(params = ["x", "y", "z"], script = "return globalThis.uncivPerlinNoise(x, y, z);")
    external fun sample(x: Double, y: Double, z: Double): Double

    fun install() {
        if (available()) Perlin.platformSampler = com.unciv.logic.map.mapgenerator.NoiseSampler(::sample)
    }
}
