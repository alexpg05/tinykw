// Swift binding for TinyKW.
// Each language is a separate framework (TinyKW_<lang>.framework) embedded in the app,
// loaded at runtime with dlopen(), so that several languages can be used in the same app.
import Foundation

public struct TkwError: Error, CustomStringConvertible {
    public let description: String
}

/// Keyword spotting engine for one language, e.g. `TkwEngine(language: "en")`.
/// The language must be added to the app (product TinyKW-<language> of the package).
public final class TkwEngine {
    public let frameSize = 480

    private typealias Callback = @convention(c) (UInt8, UnsafeMutableRawPointer?) -> Void
    private let lib: UnsafeMutableRawPointer
    private let ctx: OpaquePointer
    private let destroy: @convention(c) (OpaquePointer) -> Void
    private let cAddKeyword: @convention(c) (UnsafePointer<UInt8>, UInt8, UnsafeMutablePointer<UInt8>, OpaquePointer) -> Int32
    private let cRemoveKeyword: @convention(c) (UInt8, OpaquePointer) -> Int32
    private let cProcessFrame: @convention(c) (UnsafePointer<Int16>, Int, OpaquePointer) -> Int32
    private let cStatusString: @convention(c) (Int32) -> UnsafePointer<CChar>
    private var names: [UInt8: String] = [:] // keyword id -> name
    private var callback: ((String) -> Void)?

    public init(language: String) throws {
        guard let lib = dlopen("@rpath/TinyKW_\(language).framework/TinyKW_\(language)", RTLD_NOW) else {
            throw TkwError(description: "language '\(language)' is not available")
        }
        func load<T>(_ name: String) -> T { unsafeBitCast(dlsym(lib, name)!, to: T.self) }
        let create: @convention(c) () -> OpaquePointer? = load("tkw_create")
        guard let ctx = create() else {
            dlclose(lib)
            throw TkwError(description: "out of memory")
        }
        self.lib = lib
        self.ctx = ctx
        destroy = load("tkw_destroy")
        cAddKeyword = load("tkw_add_keyword")
        cRemoveKeyword = load("tkw_remove_keyword")
        cProcessFrame = load("tkw_process_frame")
        cStatusString = load("tkw_status_string")

        // the C callback finds this engine through user_ctx, then calls the user's callback with the keyword name
        let setCallback: @convention(c) (Callback, UnsafeMutableRawPointer?, OpaquePointer) -> Int32 = load("tkw_set_callback")
        _ = setCallback({ id, user in
            let engine = Unmanaged<TkwEngine>.fromOpaque(user!).takeUnretainedValue()
            if let name = engine.names[id] { engine.callback?(name) }
        }, Unmanaged.passUnretained(self).toOpaque(), ctx)
    }

    deinit {
        destroy(ctx)
        dlclose(lib)
    }

    /// Sets the function called when a keyword is detected, or nil to remove it.
    /// It receives the name of the detected keyword (as given to addKeyword()) and is called from within processFrame().
    public func setCallback(_ callback: ((String) -> Void)?) {
        self.callback = callback
    }

    /// Adds a keyword to the engine.
    /// - Parameters:
    ///   - name: name of the keyword, passed to the callback when it is detected. Must be unique.
    ///   - data: 48 bytes keyword encoding (can be obtained from https://tinykw.com/encoder).
    ///   - detectionThreshold: value between 0 and 1. Higher: fewer false positives, but more missed detections.
    ///     A good starting point is 0.5.
    public func addKeyword(_ name: String, _ data: [UInt8], _ detectionThreshold: Float = 0.5) throws {
        guard !names.values.contains(name) else { throw TkwError(description: "keyword '\(name)' already added") }
        guard data.count == 48 else { throw TkwError(description: "data must be exactly 48 bytes, got \(data.count)") }
        guard (0...1).contains(detectionThreshold) else { throw TkwError(description: "detectionThreshold must be in [0, 1]") }
        var id: UInt8 = 0
        try check(cAddKeyword(data, UInt8(min(255, (detectionThreshold * 256).rounded())), &id, ctx))
        names[id] = name
    }

    /// Removes a keyword, given its name as passed to addKeyword().
    public func removeKeyword(_ name: String) throws {
        guard let id = names.first(where: { $0.value == name })?.key else {
            throw TkwError(description: "unknown keyword '\(name)'")
        }
        try check(cRemoveKeyword(id, ctx))
        names[id] = nil
    }

    /// Processes one frame of 16-bit PCM audio sampled at 16 kHz, of length frameSize.
    /// The callback is called for each detected keyword.
    public func processFrame(_ samples: [Int16]) throws {
        try check(cProcessFrame(samples, samples.count, ctx))
    }

    private func check(_ status: Int32) throws {
        if status != 0 { throw TkwError(description: String(cString: cStatusString(status))) }
    }
}
