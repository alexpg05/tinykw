# ESP32-S3 Keyword Spotting

## Project Description

This project demonstrates keyword spotting on the ESP32-S3-DevKit using the TinyKW library and the INMP441 microphone.

## Demo

https://github.com/user-attachments/assets/86ac1329-a85a-476f-8b70-16d951141226

## Hardware setup

![](img/esp32-s3.jpg)

INMP441 > ESP32-S3:
- VDD > 3V3
- GND > GND
- SCK > GPIO 4
- WS > GPIO 5
- SD > GPIO 6
- L/R > GND

## Software setup

```
idf.py set-target esp32s3
idf.py build flash monitor
```

Tested on ESP-IDF version 6.1.1.

## Memory usage

TinyKW uses about 20 KB of static RAM with no heap allocation and about 300 KB of flash.

## CPU usage

| Setting                                                    | Clock Frequency | CPU usage (one core)    |
| --------                                                   | -------         | -------                 |
| Flash (QIO, 80 MHz)<sup>1</sup>                            | 160 MHz         | **63 %**                | 
| Flash (QIO, 80 MHz)                                        |   240 MHz       | **46 %**                |
| Read-only data in PSRAM (Octal mode, 80 MHz)<sup>2</sup>   | 240 MHz         | **40 %**                |

Measured on ESP32-S3-N16R8. Numbers are measured at "peak" periods, that is when voice/noise is detected. During silence, CPU consumption is minimal and close to 0%.

<sup>1</sup>: `idf.py menuconfig` > `Serial Flasher Config` > `Flash SPI mode (QIO)` and `Flash SPI speed (80 MHz)`

<sup>2</sup>: `idf.py menuconfig` > `Component Config` > `ESP PSRAM` > Enable `Support for external, SPI-connected RAM`, 
then `SPI RAM config` > `Mode (Octal Mode PSRAM)`, `Set RAM clock speed (80 MHz)` and Enable `Move Read-Only Data in Flash to PSRAM`.

## Using another language

Select the language in `idf.py menuconfig` → `Component config` → `TinyKW` → `Language` (English by default).
You can choose between English, French, German, Spanish, Italian, Portuguese, Chinese and Japanese.
Make sure the keywords are of the selected language.

## Using other keywords

Keywords encodings can be retrieved from the [TinyKW Console](https://tinykw.com/encoder). 
Then you can add them to or replace existing ones by modifying `main/keywords_encodings.h` and `main/keywords_encodings.c`.
Please note that keywords encodings must match the language selected in the config for the TinyKW library.
If needed, detection threshold can be modified to reach desired sensitivity. Refer to TinyKW documentation for more details.

## License

The code in this repository is licensed under MIT.
