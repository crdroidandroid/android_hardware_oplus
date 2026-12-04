/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#include <dlfcn.h>
#include <chrono>
#include <cstdlib>
#include <memory>
#include <thread>

#include <android-base/logging.h>
#include <android/hardware/media/c2/1.0/IComponentStore.h>
#include <binder/ProcessState.h>
#include <codec2/hidl/1.0/ComponentStore.h>
#include <hidl/HidlTransportSupport.h>

namespace {

constexpr int kDefaultStoreRetries = 20;
constexpr auto kDefaultStoreRetryDelay = std::chrono::milliseconds(500);

// Dolby components proxy to the default store and abort if a call to it fails.
void waitForDefaultStore() {
    using android::hardware::media::c2::V1_0::IComponentStore;

    for (int i = 0; i < kDefaultStoreRetries; i++) {
        android::sp<IComponentStore> store = IComponentStore::getService("default");
        if (store != nullptr && store->ping().isOk()) return;
        LOG(WARNING) << "Default Codec2 store not ready, retrying.";
        std::this_thread::sleep_for(kDefaultStoreRetryDelay);
    }
    LOG(WARNING) << "Default Codec2 store not ready, starting anyway.";
}

}  // anonymous namespace

int main() {
    using android::hardware::media::c2::V1_0::utils::ComponentStore;

    android::ProcessState::initWithDriver("/dev/vndbinder");
    android::ProcessState::self()->startThreadPool();
    android::hardware::configureRpcThreadpool(8, true);

    waitForDefaultStore();

    // Keep the library loaded for the lifetime of the store and its components.
    void* library = dlopen("c2.dolby.store.so", RTLD_NOW | RTLD_LOCAL);
    if (library == nullptr) {
        LOG(ERROR) << "Cannot load Dolby component store: " << dlerror();
        return EXIT_FAILURE;
    }

    using GetStore = std::shared_ptr<C2ComponentStore> (*)();
    auto getStore = reinterpret_cast<GetStore>(
            dlsym(library, "_ZN7android28GetCodec2DolbyComponentStoreEv"));
    if (getStore == nullptr) {
        LOG(ERROR) << "Cannot find Dolby component store factory: " << dlerror();
        return EXIT_FAILURE;
    }

    auto implementation = getStore();
    if (implementation == nullptr) {
        LOG(ERROR) << "Dolby component store factory returned null";
        return EXIT_FAILURE;
    }

    auto service = android::sp<ComponentStore>::make(implementation);
    android::status_t status = service->registerAsService("dolby");
    if (status != android::OK) {
        LOG(ERROR) << "Cannot register Dolby Codec2 service: " << status;
        return EXIT_FAILURE;
    }

    android::hardware::joinRpcThreadpool();
    return EXIT_FAILURE;
}
