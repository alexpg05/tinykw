// AudioWorklet: turns the microphone stream (float32, 128 samples per call)
// into frames of 480 int16 samples and sends them to the main thread.
class FrameProcessor extends AudioWorkletProcessor {
  frame = new Int16Array(480);
  n = 0;

  process([input]) {
    const samples = input[0]; // first channel
    if (samples) {
      for (const s of samples) {
        this.frame[this.n++] = Math.max(-1, Math.min(1, s)) * 32767;
        if (this.n === this.frame.length) {
          this.port.postMessage(this.frame, [this.frame.buffer]);
          this.frame = new Int16Array(480);
          this.n = 0;
        }
      }
    }
    return true; // keep the processor alive
  }
}

registerProcessor("frame-processor", FrameProcessor);
