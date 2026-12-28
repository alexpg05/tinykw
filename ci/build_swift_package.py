"""
Generates the Swift package (tinykw-swift repository) from bindings/ios.
The binaries are zips attached to the tinykw-swift release, written to the current directory (TinyKW_<lang>.xcframework.zip).

Usage: python ci/build_swift_package.py <version> <output_dir>
Example: python ci/build_swift_package.py 1.1.12 tinykw-swift
"""
import hashlib
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "bindings" / "ios"

version, out = sys.argv[1], Path(sys.argv[2])

# one zip per language, and its checksum
checksums = {}
for xcframework in sorted((ROOT / "libs" / "ios").glob("*/*.xcframework")):
    zip_path = Path(f"{xcframework.name}.zip").resolve()
    subprocess.run(["zip", "-qr", zip_path, xcframework.name], cwd=xcframework.parent, check=True)
    checksums[xcframework.parent.name] = hashlib.sha256(zip_path.read_bytes()).hexdigest()

# Package.swift with the release zips instead of local binaries
url = f"https://github.com/alexpg05/tinykw-swift/releases/download/{version}/TinyKW_\\(lang).xcframework.zip"
local = '.binaryTarget(name: "TinyKW_\\(lang)", path: "libs/\\(lang)/TinyKW_\\(lang).xcframework")'
remote = f'.binaryTarget(name: "TinyKW_\\(lang)", url: "{url}", checksum: checksums[lang]!)'
text = (TEMPLATE / "Package.swift").read_text(encoding="utf-8")
assert local in text
swift_checksums = "let checksums = [\n" + "".join(f'    "{lang}": "{sha}",\n' for lang, sha in checksums.items()) + "]\n\n"
text = text.replace(local, remote).replace("func binary(", swift_checksums + "func binary(")
(out / "Package.swift").write_text(text, encoding="utf-8")

# files copied as-is
for name in ["Sources", "Tests"]:
    shutil.copytree(TEMPLATE / name, out / name, dirs_exist_ok=True)
for name in ["README.md", ".gitignore"]:
    shutil.copy(TEMPLATE / name, out / name)
shutil.copy(ROOT / "LICENSE", out / "LICENSE")
