import com.unciv.app.desktop.RustPerlin
import com.unciv.logic.map.mapgenerator.Perlin
import kotlin.system.measureNanoTime

private fun sample(i: Int): Double =
    Perlin.noise((i % 997 - 500) / 7.0, (i % 271 - 135) / 13.0, (i % 71 - 35) / 11.0)

private fun runBatch(): Double {
    var sum = 0.0
    repeat(1_000_000) { sum += sample(it) }
    return sum
}

fun main(args: Array<String>) {
    val reference = DoubleArray(16384, ::sample)
    if (args.contains("oracle")) {
        reference.forEach(::println)
        return
    }
    RustPerlin.install()
    for (i in reference.indices) check(sample(i).toBits() == reference[i].toBits())
    val expected = runBatch()
    repeat(4) { check(runBatch() == expected) }
    val times = List(11) { measureNanoTime { check(runBatch() == expected) } / 1e6 }
    println("medianMs=${times.sorted()[5]} checksum=$expected")
}
