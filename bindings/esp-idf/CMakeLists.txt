idf_component_register(INCLUDE_DIRS "include")

add_prebuilt_library(tinykw_prebuilt "${CMAKE_CURRENT_LIST_DIR}/lib/${CONFIG_TINYKW_LANG}/libtinykw.a")
target_link_libraries(${COMPONENT_LIB} INTERFACE tinykw_prebuilt)
