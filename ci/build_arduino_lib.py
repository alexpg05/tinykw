"""
Generates the Arduino library for one language from the template in bindings/arduino.

Usage: python ci/build_arduino_lib.py <lang> <version> <output_dir>
Example: python ci/build_arduino_lib.py en 1.1.10 tinykw-arduino-en
"""
import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "bindings" / "arduino"
TEXT_FILES = ["library.properties", "README.md", "examples/MicrophoneKeyword/MicrophoneKeyword.ino"]

lang, version, out = sys.argv[1], sys.argv[2], Path(sys.argv[3])
info = json.loads((TEMPLATE / "languages.json").read_text())[lang]

encoding = info["encoding"]
assert len(encoding) == 48
encoding_lines = ",\n".join("  " + ", ".join(encoding[i:i + 8]) for i in range(0, 48, 8))

values = {
    "{{NAME}}": f"TinyKW_{lang.upper()}",
    "{{REPO}}": f"tinykw-arduino-{lang}",
    "{{VERSION}}": version,
    "{{LANGUAGE}}": info["language"],
    "{{PHRASE}}": info["phrase"],
    "{{ENCODING}}": encoding_lines,
}

# text files with placeholders
for name in TEXT_FILES:
    text = (TEMPLATE / name).read_text(encoding="utf-8")
    for key, value in values.items():
        text = text.replace(key, value)
    assert "{{" not in text, f"unreplaced placeholder in {name}"
    (out / name).parent.mkdir(parents=True, exist_ok=True)
    (out / name).write_text(text, encoding="utf-8")

# files copied as-is
shutil.copytree(TEMPLATE / "extras", out / "extras", dirs_exist_ok=True)
shutil.copy(ROOT / "LICENSE", out / "LICENSE")

# library binaries
(out / "src" / "esp32s3").mkdir(parents=True, exist_ok=True)
shutil.copy(ROOT / "libs" / "esp32s3" / "tinykw.h", out / "src" / "tinykw.h")
shutil.copy(ROOT / "libs" / "esp32s3" / lang / "libtinykw.a", out / "src" / "esp32s3" / "libtinykw.a")
