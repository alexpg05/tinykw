# Android example

Detects "hello world", "banana split" and "activate" from the microphone, using `AudioRecord` and the [Android binding](../../bindings/android/).

## Run

1. Open this folder (`examples/android`) in Android Studio.
2. Start an emulator or plug in a phone with USB debugging enabled.
3. Click Run, then allow the microphone permission.

Or from the command line: `./gradlew installDebug`.

On the emulator, enable the host microphone in the emulator's Extended controls > Microphone > "Virtual microphone uses host audio input".
