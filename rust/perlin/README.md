# Rust terrain noise pilot

The desktop and TeaVM launchers can select the Rust implementation of
`Perlin.noise`. Both normal and ridged octave samplers use that method.
Kotlin is the default. The project-wide game code and save formats are shared.

From the repository root, with Rust and the project build prerequisites installed:

```sh
cargo build --manifest-path rust/perlin/Cargo.toml --release
rustup target add wasm32-unknown-unknown
cargo build --manifest-path rust/perlin/Cargo.toml --release --target wasm32-unknown-unknown
./gradlew -Pweb -PrustPerlinWasm=rust/perlin/target/wasm32-unknown-unknown/release/unciv_perlin.wasm :web:gdx_teavm_web_js_build
```

For desktop, pass `-Dunciv.perlin.library=/absolute/path/to/libunciv_perlin.so`
to the game JVM. Windows builds produce `unciv_perlin.dll` and macOS builds
produce `libunciv_perlin.dylib`. Build the library for the game's OS and architecture.

## Reproduce the kernel tests

The following Linux commands use Kotlin 2.2.21, a JVM, Chromium, and Python
with Playwright installed. Run them from the repository root after the Cargo builds.

```sh
tmp=$(mktemp -d)
src=core/src/com/unciv/logic/map/mapgenerator/Perlin.kt
bench=rust/perlin/validation
kotlinc "$src" desktop/src/com/unciv/app/desktop/RustPerlin.kt "$bench/Compare.kt" -include-runtime -d "$tmp/compare.jar"
java -jar "$tmp/compare.jar" oracle > "$tmp/oracle.txt"
java -jar "$tmp/compare.jar"
java -Dunciv.perlin.library="$PWD/rust/perlin/target/release/libunciv_perlin.so" -jar "$tmp/compare.jar"

# Set KOTLIN_HOME to the compiler distribution directory.
stdlib="$KOTLIN_HOME/lib/kotlin-stdlib-js.klib"
kotlinc-js "$src" "$bench/BrowserReference.kt" -libraries "$stdlib" -ir-output-dir "$tmp/lib" -ir-output-name reference -Xir-produce-klib-file
kotlinc-js -Xir-produce-js -Xinclude="$tmp/lib/reference.klib" -libraries "$stdlib" -ir-output-dir "$tmp/js" -ir-output-name reference -module-kind plain
python "$bench/browser.py" rust/perlin/target/wasm32-unknown-unknown/release/unciv_perlin.wasm "$tmp/oracle.txt" "$tmp/js/reference.js"
```

The browser comparison uses the Kotlin/JS compiler to isolate the same Kotlin
method. Production web builds use TeaVM. Both runners verify 16,384 coordinates
against Kotlin/JVM and report the median of 11 batches of one million samples
after five warm-up batches. Each batch includes coordinate calculation and
the platform call. Use a whole-game benchmark to measure map generation or FPS.

On one Linux x86-64 cloud machine (AMD EPYC 9V74), Kotlin/JVM took 26.2 ms
and Rust via JNI took 42.0 ms per batch. On headless Chromium 156.0.8078.79,
Kotlin/JS took 97.5 ms and Rust/Wasm took 39.0 ms. All four checksums were
263.13070828459763. These measurements cover the single-sample API only.
