// Minimal JavaScript binding for the TinyKW WASM library.
//
// Usage:
//   const engine = await TkwEngine.create("en");
//   engine.addKeyword("hello world", keywordBytes, 0.5);
//   engine.setCallback((name) => console.log(name, "detected"));
//   engine.processFrame(int16Frame);   // Int16Array of length AUDIO_FRAME_SIZE
//   engine.close();

export const AUDIO_FRAME_SIZE = 480;

export class TkwError extends Error {}

const modules = {};

async function loadModule(language) {
  if (!modules[language]) {
    modules[language] = import(`./libs/${language}/libtinykw.mjs`).then((m) => m.default());
  }
  return modules[language];
}

export class TkwEngine {
  static async create(language = "en") {
    return new TkwEngine(await loadModule(language));
  }

  constructor(mod) {
    this._m = mod;
    this._ctx = mod._tkw_create();
    if (!this._ctx) throw new Error("tkw_create failed");
    this.frameSize = AUDIO_FRAME_SIZE;
    this._frame = mod._malloc(AUDIO_FRAME_SIZE * 2); // in int16
    this._cb = 0;
    this._names = new Map(); // keyword id -> name
  }

  setCallback(callback) {
    if (this._cb) {
      this._m.removeFunction(this._cb);
      this._cb = 0;
    }
    // signature "vii": void(uint8_t keyword_id, void* user_ctx)
    if (callback) this._cb = this._m.addFunction((kwId) => callback(this._names.get(kwId)), "vii");
    this._check(this._m._tkw_set_callback(this._cb, 0, this._ctx));
  }

  addKeyword(name, data, detectionThreshold = 0.5) {
    if ([...this._names.values()].includes(name)) throw new Error(`keyword '${name}' already added`);
    if (data.length !== 48) throw new RangeError(`data must be exactly 48 bytes, got ${data.length}`);
    if (!(detectionThreshold >= 0 && detectionThreshold <= 1))
      throw new RangeError("detectionThreshold must be in [0, 1]");
    let thr = Math.max(0, Math.min(255, Math.round(detectionThreshold * 256)));
    let dataPtr = this._m._malloc(48);
    let idPtr = this._m._malloc(1);
    try {
      this._m.HEAPU8.set(data, dataPtr);
      this._check(this._m._tkw_add_keyword(dataPtr, thr, idPtr, this._ctx));
      this._names.set(this._m.HEAPU8[idPtr], name);
    } finally {
      this._m._free(dataPtr);
      this._m._free(idPtr);
    }
  }

  removeKeyword(name) {
    const id = [...this._names].find(([, n]) => n === name)?.[0];
    if (id === undefined) throw new Error(`unknown keyword '${name}'`);
    this._check(this._m._tkw_remove_keyword(id, this._ctx));
    this._names.delete(id);
  }

  // waveform: Int16Array (16 kHz, 16-bit PCM) of length AUDIO_FRAME_SIZE
  processFrame(waveform) {
    if (waveform.length !== AUDIO_FRAME_SIZE)
      throw new RangeError(`waveform must have length ${AUDIO_FRAME_SIZE}, got ${waveform.length}`);
    this._m.HEAP16.set(waveform, this._frame / 2);
    this._check(this._m._tkw_process_frame(this._frame, AUDIO_FRAME_SIZE, this._ctx));
  }

  close() {
    if (!this._ctx) return;
    if (this._cb) this._m.removeFunction(this._cb);
    this._m._free(this._frame);
    this._m._tkw_destroy(this._ctx);
    this._ctx = 0;
  }

  _check(status) {
    if (status !== 0) {
      const ptr = this._m._tkw_status_string(status);
      throw new TkwError(ptr ? this._m.UTF8ToString(ptr) : `Error code ${status}`);
    }
  }
}
