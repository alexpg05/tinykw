// JNI glue between TkwEngine.kt and the TinyKW libraries.
// Each language is a separate library (libtinykw_<lang>.so), loaded at runtime with dlopen(),
// so that several languages can be used in the same app.
// Errors are returned to Kotlin as negative status codes.
#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdlib.h>
#include "tinykw.h"

// One engine: the tkw_* functions of its language's library, and its context
typedef struct {
    void* lib;
    tkw_context* (*create)(void);
    void (*destroy)(tkw_context*);
    tkw_status (*set_callback)(tkw_callback, void*, tkw_context*);
    tkw_status (*add_keyword)(const uint8_t*, uint8_t, uint8_t*, tkw_context*);
    tkw_status (*remove_keyword)(uint8_t, tkw_context*);
    tkw_status (*process_frame)(const int16_t*, size_t, tkw_context*);
    const char* (*status_string)(tkw_status);
    tkw_context* ctx;
} engine;

#define ENGINE(ptr) ((engine*)(intptr_t)(ptr))

// IDs of the keywords detected during one call to tkw_process_frame()
typedef struct {
    uint8_t ids[256];
    int count;
} detections;

static void on_detection(uint8_t id, void* user_ctx) {
    detections* d = user_ctx;
    if (d->count < 256) d->ids[d->count++] = id;
}

// Returns the engine, or 0 if the language's library is not available.
JNIEXPORT jlong JNICALL
Java_com_tinykw_TkwEngine_nativeCreate(JNIEnv* env, jobject thiz, jstring language) {
    char name[64];
    const char* lang = (*env)->GetStringUTFChars(env, language, NULL);
    snprintf(name, sizeof(name), "libtinykw_%s.so", lang);
    (*env)->ReleaseStringUTFChars(env, language, lang);

    void* lib = dlopen(name, RTLD_NOW | RTLD_LOCAL);
    if (!lib) return 0;
    engine* e = calloc(1, sizeof(engine));
    if (e) {
        e->lib = lib;
        e->create = dlsym(lib, "tkw_create");
        e->destroy = dlsym(lib, "tkw_destroy");
        e->set_callback = dlsym(lib, "tkw_set_callback");
        e->add_keyword = dlsym(lib, "tkw_add_keyword");
        e->remove_keyword = dlsym(lib, "tkw_remove_keyword");
        e->process_frame = dlsym(lib, "tkw_process_frame");
        e->status_string = dlsym(lib, "tkw_status_string");
        if (e->create && e->destroy && e->set_callback && e->add_keyword && e->remove_keyword &&
            e->process_frame && e->status_string && (e->ctx = e->create())) {
            return (jlong)(intptr_t)e;
        }
        free(e);
    }
    dlclose(lib);
    return 0;
}

JNIEXPORT void JNICALL
Java_com_tinykw_TkwEngine_nativeDestroy(JNIEnv* env, jobject thiz, jlong ptr) {
    engine* e = ENGINE(ptr);
    e->destroy(e->ctx);
    dlclose(e->lib);
    free(e);
}

// Returns the keyword ID, or -status on error.
JNIEXPORT jint JNICALL
Java_com_tinykw_TkwEngine_nativeAddKeyword(JNIEnv* env, jobject thiz, jlong ptr, jbyteArray data, jint threshold) {
    engine* e = ENGINE(ptr);
    uint8_t bytes[48];
    uint8_t id;
    (*env)->GetByteArrayRegion(env, data, 0, 48, (jbyte*)bytes);
    tkw_status status = e->add_keyword(bytes, (uint8_t)threshold, &id, e->ctx);
    return status == TKW_OK ? id : -(jint)status;
}

// Returns 0, or -status on error.
JNIEXPORT jint JNICALL
Java_com_tinykw_TkwEngine_nativeRemoveKeyword(JNIEnv* env, jobject thiz, jlong ptr, jint id) {
    engine* e = ENGINE(ptr);
    return -(jint)e->remove_keyword((uint8_t)id, e->ctx);
}

// Writes the detected keyword IDs into `out` and returns their count, or -status on error.
JNIEXPORT jint JNICALL
Java_com_tinykw_TkwEngine_nativeProcessFrame(JNIEnv* env, jobject thiz, jlong ptr, jshortArray samples, jbyteArray out) {
    engine* e = ENGINE(ptr);
    int16_t frame[TKW_AUDIO_FRAME_SIZE];
    detections d = { .count = 0 };
    (*env)->GetShortArrayRegion(env, samples, 0, TKW_AUDIO_FRAME_SIZE, frame);
    // the callback collects the detected IDs into `d` (local to this call), Kotlin then calls the user's callback
    e->set_callback(on_detection, &d, e->ctx);
    tkw_status status = e->process_frame(frame, TKW_AUDIO_FRAME_SIZE, e->ctx);
    if (status != TKW_OK) return -(jint)status;
    (*env)->SetByteArrayRegion(env, out, 0, d.count, (jbyte*)d.ids);
    return d.count;
}

JNIEXPORT jstring JNICALL
Java_com_tinykw_TkwEngine_nativeStatusString(JNIEnv* env, jobject thiz, jlong ptr, jint status) {
    return (*env)->NewStringUTF(env, ENGINE(ptr)->status_string((tkw_status)status));
}
