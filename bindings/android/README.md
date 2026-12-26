# Android binding for TinyKW

For Android apps written in Kotlin or Java.

## Installation

In your app's `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.tinykw:tinykw:1.1.11")
}
```

All languages are included (de, en, es, fr, it, ja, pt, zh). To leave out unused ones and reduce the app size, in `app/build.gradle.kts`:

```kotlin
android {
    packaging { jniLibs { excludes += listOf("**/libtinykw_ja.so", "**/libtinykw_zh.so") } }
}
```

## Usage

```kotlin
import com.tinykw.TkwEngine

val engine = TkwEngine(language = "en")

// keyword encodings (48 bytes each) can be obtained from https://tinykw.com/encoder
engine.addKeyword("hello world", helloWorldBytes, 0.5f)
engine.addKeyword("banana split", bananaSplitBytes, 0.5f)
engine.setCallback { name -> Log.i("tinykw", "$name detected") }
// ...
engine.processFrame(samples) // ShortArray of 480 samples at 16 kHz, calls the callback when a keyword is detected
// ...
engine.close()
```

See [examples/android](https://github.com/alexpg05/tinykw/tree/main/examples/android) for a full example.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](https://github.com/alexpg05/tinykw/tree/main/LICENSE) for details.
