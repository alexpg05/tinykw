![Workflow Status](https://github.com/alexpg05/tinykw/actions/workflows/github-actions.yml/badge.svg)

# TinyKW

TinyKW ("Tiny Keyword") is a lightweight, configurable, keyword spotting engine.

It can be used for local wake word detection and voice commands on MCUs, mobiles, browsers and desktops.

It supports 8 languages: English, French, German, Spanish, Italian, Portuguese, Chinese and Japanese.

Keyword encodings can be retrieved and tested in the [web console](https://tinykw.com/encoder), which produces a binary representation ready to paste into the code.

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

## MCUs

See [stm32f411-keyword-spotting](https://github.com/alexpg05/stm32f411-keyword-spotting) for a demo on an STM32F411 board (Arm Cortex-M), using STM32CubeMX and STM32CubeIDE.\
See [esp32-s3-keyword-spotting](https://github.com/alexpg05/esp32-s3-keyword-spotting) for a demo on ESP32-S3 using the [esp-idf component](https://components.espressif.com/components/alexpg05/tinykw).\
See [tinykw-arduino-en](https://github.com/alexpg05/tinykw-arduino-en/) for an example using the Arduino package from the Library Manager. A package for every language is available.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](LICENSE) for details.
