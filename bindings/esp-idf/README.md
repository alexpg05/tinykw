# ESP-IDF component for TinyKW

Wake word detection and keyword spotting for ESP32-S3.

## Installation

```
idf.py add-dependency "alexpg05/tinykw"
```

Then select the language in `idf.py menuconfig` → `Component config` → `TinyKW` → `Language` (English by default).

See [esp32-s3-keyword-spotting](https://github.com/alexpg05/esp32-s3-keyword-spotting) for a full example.

## Compatibility

The library has been tested on IDF version 6.0.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](https://github.com/alexpg05/tinykw/tree/main/LICENSE) for details.
