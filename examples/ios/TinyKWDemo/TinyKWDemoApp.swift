// This demo uses AVAudioEngine to read the microphone audio and TinyKW to detect keywords.
import AVFoundation
import SwiftUI
import TinyKW

// Encoding of keywords can be retrieved from https://tinykw.com/encoder.
let helloWorld: [UInt8] = [
    0x11, 0xb4, 0x15, 0xc0, 0x54, 0xb6, 0xcc, 0x22,
    0xc5, 0xb6, 0xd6, 0x2e, 0x7a, 0xe3, 0xb9, 0x75,
    0xf6, 0xb6, 0xbc, 0x70, 0xf7, 0x29, 0x3b, 0x14,
    0x67, 0x9a, 0x81, 0x07, 0x93, 0x51, 0xa2, 0x90,
    0x40, 0x74, 0xc9, 0x06, 0xb6, 0x41, 0x6a, 0xf5,
    0x2a, 0xe2, 0x7c, 0x39, 0xfa, 0x9e, 0x5a, 0x92,
]
let bananaSplit: [UInt8] = [
    0x58, 0xef, 0x25, 0x32, 0x4b, 0x18, 0x95, 0x67,
    0x20, 0x52, 0x85, 0x4b, 0x34, 0x02, 0x7b, 0x9e,
    0x6b, 0x61, 0x8a, 0x17, 0xf9, 0x6f, 0x8c, 0xfd,
    0x8a, 0x7f, 0x2b, 0x1f, 0x49, 0x5b, 0x46, 0x81,
    0xed, 0x3e, 0xdf, 0xc1, 0x5a, 0x98, 0x40, 0x9c,
    0xd0, 0x59, 0xed, 0xdd, 0x6e, 0x3a, 0xa2, 0x56,
]
let activate: [UInt8] = [
    0xb2, 0xfd, 0xa7, 0x25, 0x47, 0xaf, 0x4a, 0xda,
    0x87, 0x6a, 0x99, 0x51, 0x71, 0x1a, 0x9a, 0xdb,
    0x80, 0xa5, 0x9a, 0x53, 0x92, 0x92, 0x49, 0xbc,
    0x50, 0xbf, 0x48, 0x8e, 0xf5, 0xff, 0x1a, 0xb9,
    0x46, 0xce, 0x9f, 0xd1, 0xb7, 0xb2, 0x40, 0xa3,
    0x98, 0xc0, 0x3c, 0x63, 0xde, 0x09, 0x7c, 0x8c,
]

@main
struct TinyKWDemoApp: App {
    @StateObject private var listener = Listener()

    var body: some Scene {
        WindowGroup {
            Text(listener.text)
                .font(.title)
                .multilineTextAlignment(.center)
                .padding()
                .onAppear { listener.start() }
        }
    }
}

final class Listener: ObservableObject {
    @Published var text = ""
    private let audioEngine = AVAudioEngine()

    func start() {
        AVAudioSession.sharedInstance().requestRecordPermission { granted in
            DispatchQueue.main.async {
                if granted { self.listen() } else { self.text = "Microphone permission denied" }
            }
        }
    }

    private func listen() {
        do {
            // 1. Initialization of the engine.
            let engine = try TkwEngine(language: "en")

            // 2. Add the keywords to the engine, each with a name.
            try engine.addKeyword("hello world", helloWorld, 0.5)
            try engine.addKeyword("banana split", bananaSplit, 0.5)
            try engine.addKeyword("activate", activate, 0.5)

            // 3. Set the function called when a keyword is detected. It receives the keyword's name.
            engine.setCallback { name in DispatchQueue.main.async { self.text = "\(name) detected" } }

            // 4. Read the microphone's data, convert it to 16-bit PCM, 16 kHz, mono, and process it in frames.
            try AVAudioSession.sharedInstance().setCategory(.record)
            try AVAudioSession.sharedInstance().setActive(true)
            let input = audioEngine.inputNode
            let inputFormat = input.outputFormat(forBus: 0)
            let format = AVAudioFormat(commonFormat: .pcmFormatInt16, sampleRate: 16000, channels: 1, interleaved: true)!
            let converter = AVAudioConverter(from: inputFormat, to: format)!
            var samples: [Int16] = []

            input.installTap(onBus: 0, bufferSize: 4096, format: inputFormat) { buffer, _ in
                let capacity = AVAudioFrameCount(Double(buffer.frameLength) * format.sampleRate / inputFormat.sampleRate) + 1
                let converted = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: capacity)!
                var done = false
                converter.convert(to: converted, error: nil) { _, status in
                    status.pointee = done ? .noDataNow : .haveData
                    defer { done = true }
                    return done ? nil : buffer
                }
                samples += UnsafeBufferPointer(start: converted.int16ChannelData![0], count: Int(converted.frameLength))
                while samples.count >= engine.frameSize {
                    // process one audio frame, the callback is called if a keyword is detected
                    try? engine.processFrame(Array(samples.prefix(engine.frameSize)))
                    samples.removeFirst(engine.frameSize)
                }
            }
            try audioEngine.start()
            text = "Say \"hello world\", \"banana split\" or \"activate\""
        } catch {
            text = "Error: \(error)"
        }
    }
}
