# Python binding for TinyKW

## Installation

```
pip install tinykw
```

## Usage

```python
from tinykw import TkwEngine

engine = TkwEngine(language="es")

# keyword encodings (48 bytes each) can be obtained from https://tinykw.com/encoder
engine.add_keyword("hola mundo", hola_mundo_bytes, detection_threshold=0.5)
engine.add_keyword("buenos días", buenos_dias_bytes, detection_threshold=0.5)
engine.set_callback(lambda name: print(f"{name} detected"))
# ... 
engine.process_frame(samples) # int16 numpy array of 480 samples at 16 kHz, calls the callback when a keyword is detected
```

See [examples/python](https://github.com/alexpg05/tinykw/tree/main/examples/python) for a full example.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](https://github.com/alexpg05/tinykw/tree/main/LICENSE) for details.
