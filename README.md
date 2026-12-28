<div align="center">
    <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/logo-dark.svg">
    <img src="assets/logo.svg" alt="TinyKW" width="400">
    </picture>
    <p>TinyKW ("Tiny Keyword") is a lightweight, configurable keyword spotting engine for wake word detection and voice commands.</p>

[![CI](https://github.com/alexpg05/tinykw/actions/workflows/github-actions.yml/badge.svg)](https://github.com/alexpg05/tinykw/actions/workflows/github-actions.yml)
[![PyPI](https://img.shields.io/pypi/v/tinykw)](https://pypi.org/project/tinykw/)
[![npm](https://img.shields.io/npm/v/tinykw)](https://www.npmjs.com/package/tinykw)
[![Maven Central](https://img.shields.io/maven-central/v/com.tinykw/tinykw)](https://central.sonatype.com/artifact/com.tinykw/tinykw)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)
</div>

- Runs locally on MCUs, mobiles, browsers and desktops.
- 8 languages: English, French, German, Spanish, Italian, Portuguese, Chinese and Japanese.
- Custom keywords without training, created and tested in the [web console](https://tinykw.com/encoder).
- Can run up to 20 keywords simultaneously.
- Small footprint: about 300 KB of flash and 20 KB of RAM on Cortex-M4.

## C

### Installation

Precompiled binaries for various platforms can be downloaded from the [release page](https://github.com/alexpg05/tinykw/releases).

### Usage

```C
#include "tinykw.h"

void on_detection(uint8_t id, void* user_ctx)
{
    // called when a keyword is detected
}

tkw_context ctx;
tkw_status status = tkw_init(&ctx);

uint8_t id;
status = tkw_add_keyword(keyword_bytes, detection_threshold, &id, &ctx);
status = tkw_set_callback(on_detection, NULL, &ctx);
// samples are 16-bit PCM audio sampled at 16 kHz, in frames of 480 samples (30 ms).
status = tkw_process_frame(samples, size, &ctx); // calls on_detection() when a keyword is detected
```

See [examples/C](examples/C/) for a full example on desktop using PortAudio for audio capture.

## Python

See [bindings/python](bindings/python/).

## JavaScript

See [bindings/javascript](bindings/javascript/).

## Android

See [bindings/android](bindings/android/).

## iOS

See [bindings/ios](bindings/ios/).

## ESP-IDF

An [ESP-IDF component](https://components.espressif.com/components/alexpg05/tinykw) is available along with a [demo](https://github.com/alexpg05/esp32-s3-keyword-spotting) on the ESP32-S3.

## Arduino

Libraries are available in the Library Manager, one per language (TinyKW_EN, TinyKW_FR, ...). See [tinykw-arduino-en](https://github.com/alexpg05/tinykw-arduino-en/) for an example with English.

## STM32 and other Arm Cortex-M

Binaries for Cortex-M (M4, M7, M33) are available from the [release page](https://github.com/alexpg05/tinykw/releases). See [stm32f411-keyword-spotting](https://github.com/alexpg05/stm32f411-keyword-spotting) for a demo on an STM32F411 board, using STM32CubeMX and STM32CubeIDE.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](LICENSE) for details.
