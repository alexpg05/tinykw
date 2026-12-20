# JavaScript binding for TinyKW

For browsers and Node.js

## Installation

```
npm install tinykw
```

## Usage

```js
import { TkwEngine } from "tinykw";

const engine = await TkwEngine.create("es");

// keyword encodings (48 bytes each) can be obtained from https://tinykw.com/encoder
engine.addKeyword("hola mundo", holaMundoBytes, 0.5);
engine.addKeyword("buenos días", buenosDiasBytes, 0.5);
engine.setCallback((name) => console.log(`${name} detected`));
// ...
engine.processFrame(samples); // Int16Array of 480 samples at 16 kHz, calls the callback when a keyword is detected
```

See [examples/web](https://github.com/alexpg05/tinykw/tree/main/examples/web) for a full example.

## License

TinyKW is licensed under the Apache License 2.0.
Please see [LICENSE](https://github.com/alexpg05/tinykw/tree/main/LICENSE) for details.
