import com.unciv.logic.map.mapgenerator.Perlin

@OptIn(ExperimentalJsExport::class)
@JsExport
fun kotlinNoise(x: Double, y: Double, z: Double): Double = Perlin.noise(x, y, z)
