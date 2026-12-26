cmake_minimum_required(VERSION 3.22.1)
project(tinykw_jni C)

add_library(tinykw_jni SHARED tinykw_jni.c)
# tinykw.h (the same for all platforms) from the repository's libs/ folder. The language libraries are loaded at runtime, not linked.
target_include_directories(tinykw_jni PRIVATE ${CMAKE_CURRENT_SOURCE_DIR}/../../../../../libs/android-arm64)
target_link_libraries(tinykw_jni dl)
