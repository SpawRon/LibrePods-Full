<p align="center">
  <img src="docs/header.svg" width="100%" alt="LibrePods — AirPods on Android">
</p>

<p align="center">
  <a href="https://github.com/SpawRon/LibrePods-Full/releases/download/v1.0.4-r3/LibrePods-1.0.4-r3.apk"><img src="docs/download.svg" width="232" alt="Download the latest LibrePods APK"></a>
</p>

<p align="center">
  <strong>1.0.4-r3</strong> · Android 13+ · <a href="https://github.com/SpawRon/LibrePods-Full/releases/latest">Release notes</a> · <a href="download.png">QR code for your phone</a>
</p>

**LibrePods** lets you control your AirPods on Android. Check each earbud’s battery, adjust noise cancellation, or pause playback when you take an earbud out. This unofficial fork includes all features of the free, open-source edition. Available controls depend on your AirPods, firmware and phone.

## Get connected

1. [Download the APK](https://github.com/SpawRon/LibrePods-Full/releases/download/v1.0.4-r3/LibrePods-1.0.4-r3.apk) on your phone, open the file and confirm installation.
2. Pair your AirPods in Android’s Bluetooth settings. Open LibrePods and allow **Nearby devices**.
3. Tap the [round headset button](docs/reconnect.png) to reconnect. If no saved or unambiguous pair is available, LibrePods opens Bluetooth settings.
4. **Display over other apps** is optional. It enables connection popups.

**To update**, open **Settings → Update LibrePods**. The app checks GitHub only when you tap the button. If a new version is available, your browser downloads the APK. Open the file to install it.

## Listening controls

<p align="center">
  <img src="android/imgs/long-press.png" width="30%" alt="Choose which listening modes a long press cycles through">
  <img src="android/imgs/head-tracking-and-gestures.png" width="30%" alt="Test head gestures for accepting or declining calls">
  <img src="android/imgs/transparency.png" width="30%" alt="Adjust amplification, balance and tone in Transparency mode">
</p>
<p align="center"><sub>Original LibrePods screenshots · Press and hold · Head gestures · Transparency</sub></p>

If track skipping does not work, turn on **Switch tracks with LibrePods** on supported models. Press either stem **twice** for the next track or **three times** for the previous one. Call controls stay the same.

## Compatibility

The fork retains all [device profiles from LibrePods 1.0.4](android/app/src/main/java/me/kavishdevar/librepods/data/AirPods.kt).

| Family | Profiles |
| --- | --- |
| AirPods | 1, 2, 3, 4 with or without ANC, 5 and 5 with Wireless Charging Case |
| AirPods Pro | 1, 2 with Lightning or USB-C, 3 |

The [Bluetooth scanner](android/app/src/main/java/me/kavishdevar/librepods/bluetooth/BLEManager.kt) also recognizes AirPods Max and AirPods Max USB-C. They have no dedicated settings profile in this version.

Android 17 and [some Android 16 phones](android/README.md#root-requirement) support a direct connection. On other phones running Android 13–16, you may need root and an active Xposed module for Bluetooth. Advanced features that rely on the VendorID hook still require root and Xposed on Android 17.

This fork installs separately from the original LibrePods app. Run only one at a time to avoid connection conflicts.

<details>
<summary><strong>Build from source</strong></summary>

Use JDK 21 and the Android SDK, NDK and CMake versions in the [Android build workflow](.github/workflows/full.yml).

```sh
cd android
./gradlew :app:assembleFossDebug
```

On Windows use `gradlew.bat :app:assembleFossDebug`. The debug APK appears in `android/app/build/outputs/apk/foss/debug/`.

</details>

## Credits

This is an unofficial fork of [LibrePods 1.0.4 FOSS](https://github.com/librepods-org/librepods/tree/89356c08cea3db0b6b54792d9329d09a87cc85fa) by the LibrePods contributors, distributed under the [GNU GPL v3](LICENSE).

[Support the original developer](https://github.com/sponsors/kavishdevar) · [Report an issue with this fork](https://github.com/SpawRon/LibrePods-Full/issues/new)
