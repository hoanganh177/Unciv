"""Usage: python browser.py MODULE.wasm ORACLE.txt [reference.js] (Playwright and Chromium required)."""
import sys
from base64 import b64encode
from pathlib import Path
from shutil import which

from playwright.sync_api import sync_playwright

module = b64encode(Path(sys.argv[1]).read_bytes()).decode()
reference = Path(sys.argv[2]).read_text().splitlines()
assert len(reference) == 16384
with sync_playwright() as playwright:
    browser = playwright.chromium.launch(executable_path=which("chromium"))
    page = browser.new_page()
    if len(sys.argv) > 3:
        page.add_script_tag(path=sys.argv[3])
    result = page.evaluate("""async ([module, reference]) => {
        const bytes = Uint8Array.from(atob(module), c => c.charCodeAt(0));
        const {instance} = await WebAssembly.instantiate(bytes);
        function measure(noise) {
            const sample = i => noise(
                (i % 997 - 500) / 7, (i % 271 - 135) / 13, (i % 71 - 35) / 11);
            reference.forEach((expected, i) => {
                if (!Object.is(sample(i), Number(expected))) throw Error('Mismatch at ' + i + ': ' + sample(i) + ' vs ' + expected);
            });
            const times = [];
            let checksum;
            for (let run = 0; run < 16; run++) {
                let sum = 0;
                const start = performance.now();
                for (let i = 0; i < 1000000; i++) sum += sample(i);
                const elapsed = performance.now() - start;
                if (run >= 5) times.push(elapsed);
                if (run && sum !== checksum) throw Error('Unstable result');
                checksum = sum;
            }
            return {medianMs: times.sort((a, b) => a - b)[5], checksum};
        }
        return {wasm: measure(instance.exports.noise),
            kotlinJs: globalThis.reference ? measure(globalThis.reference.kotlinNoise) : null};
    }""", [module, reference])
    print(browser.version, result)
    browser.close()
