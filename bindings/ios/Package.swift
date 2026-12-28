// swift-tools-version:5.7
import PackageDescription

let languages = ["de", "en", "es", "fr", "it", "ja", "pt", "zh"]

// Binaries: in the tinykw repository, a copy of libs/ios in libs/ (cp -R ../../libs/ios libs).
// In tinykw-swift, the zips attached to its GitHub release (set by ci/build_swift_package.py).
func binary(_ lang: String) -> Target {
    .binaryTarget(name: "TinyKW_\(lang)", path: "libs/\(lang)/TinyKW_\(lang).xcframework")
}

let package = Package(
    name: "TinyKW",
    platforms: [.iOS(.v15)],
    // one product per language, apps pick the ones they need
    products: languages.map { .library(name: "TinyKW-\($0)", targets: ["TinyKW", "TinyKW_\($0)"]) },
    targets: [
        .target(name: "TinyKW"),
        .testTarget(name: "TinyKWTests", dependencies: ["TinyKW"] + languages.map { .target(name: "TinyKW_\($0)") },
                    resources: [.copy("audio_files")]),
    ] + languages.map(binary)
)
