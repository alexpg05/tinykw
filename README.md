![Workflow Status](https://github.com/alexpg05/tinykw/actions/workflows/github-actions.yml/badge.svg)

# TinyKW

TinyKW ("Tiny Keyword") is a lightweight, configurable, keyword spotting engine.

It can be used for local wake word detection and voice commands on MCUs (Arm Cortex-M, ESP32-S3), Raspberry Pis, browsers and desktops.

It supports 8 languages: English, French, German, Spanish, Italian, Portuguese, Chinese and Japanese.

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

## MCUs

See [stm32f411-keyword-spotting](https://github.com/alexpg05/stm32f411-keyword-spotting) for a demo on STM32F411 board.\
See [esp32-s3-keyword-spotting](https://github.com/alexpg05/esp32-s3-keyword-spotting) for a demo on ESP32-S3.\
See [tinykw-arduino-en](https://github.com/alexpg05/tinykw-arduino-en/) for an example on Arduino. Other languages are also available.

## Custom keywords

Encodings of keywords can be retrieved from the [web console](https://tinykw.com). It outputs a binary representation ready to paste into the C, Python or JavaScript code.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](LICENSE) for details.
