LOCAL_PATH := $(call my-dir)

# HS Voices: RHVoice engine without the package-download client (no curl).
MY_COMMON_DEFINES := -DENABLE_PKG=0
MY_CORE_DEFINES := -DPACKAGE=\"HSVoices\" -DVERSION=\"0.1.0\" -DDATA_PATH=\"\" -DCONFIG_PATH=\"\" -DENABLE_SONIC=0 -DHTS_EMBEDDED -DMAX_VOLUME=MAX_MAX_VOLUME -DDEFAULT_PUNCTUATION_MODE=RHVoice_punctuation_some -DMAX_RATE=3
MY_ROOT := $(LOCAL_PATH)/../../../..
MY_SRC_DIR := $(MY_ROOT)/native
MY_INCLUDE_DIR := $(MY_SRC_DIR)/include
MY_BOOST_INCLUDE_DIR := $(MY_ROOT)/external/libs/boost/include
MY_THIRD_PARTY_DIR := $(MY_SRC_DIR)/third-party
MY_HTS_ENGINE_DIR := $(MY_SRC_DIR)/hts_engine
MY_UTF8_DIR := $(MY_THIRD_PARTY_DIR)/utf8
MY_RAPIDXML_DIR := $(MY_THIRD_PARTY_DIR)/rapidxml
MY_CORE_DIR := $(MY_SRC_DIR)/core

include $(CLEAR_VARS)
LOCAL_MODULE := hts_engine
LOCAL_C_INCLUDES := $(MY_INCLUDE_DIR)
LOCAL_SRC_FILES := $(patsubst $(LOCAL_PATH)/%, %, $(wildcard $(MY_HTS_ENGINE_DIR)/*.c))
LOCAL_EXPORT_C_INCLUDES := $(MY_HTS_ENGINE_DIR)
include $(BUILD_STATIC_LIBRARY)

include $(CLEAR_VARS)
LOCAL_MODULE := RHVoice_core
LOCAL_C_INCLUDES := $(MY_INCLUDE_DIR) $(MY_UTF8_DIR) $(MY_RAPIDXML_DIR) $(MY_HTS_ENGINE_DIR) $(MY_BOOST_INCLUDE_DIR)
LOCAL_SRC_FILES := $(patsubst $(LOCAL_PATH)/%, %, $(filter-out $(MY_CORE_DIR)/unidata.cpp $(MY_CORE_DIR)/emoji_data.cpp, $(wildcard $(MY_CORE_DIR)/*.cpp)))
LOCAL_CFLAGS := $(MY_CORE_DEFINES) $(MY_COMMON_DEFINES)
LOCAL_EXPORT_C_INCLUDES := $(LOCAL_C_INCLUDES)
include $(BUILD_STATIC_LIBRARY)

include $(CLEAR_VARS)
LOCAL_MODULE := RHVoice_jni
LOCAL_SRC_FILES := native.cpp
LOCAL_WHOLE_STATIC_LIBRARIES := RHVoice_core hts_engine
LOCAL_CFLAGS := $(MY_COMMON_DEFINES)
# 16 KB page-size devices (newer Android 14/15 hardware): align LOAD
# segments so libRHVoice_jni.so loads there too.
LOCAL_LDFLAGS := -Wl,-z,max-page-size=16384
include $(BUILD_SHARED_LIBRARY)
