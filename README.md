# YouTube Ad Volume Helper

A personal Android helper for listening to YouTube over Bluetooth. When enabled, it lowers media volume while a YouTube ad is detected, restores the volume level saved before that ad, and can tap a visible **Skip** control.

> This is an unofficial personal project. It is not affiliated with or endorsed by YouTube or Google. YouTube’s interface may change, so ad and skip detection is not guaranteed.

## Features

- Separate switches for automatic volume reduction and automatic skip. Both are off by default.
- A configurable reduced media volume level.
- Accessibility events are limited to the official YouTube app (`com.google.android.youtube`).
- Skip is attempted only for a visible, enabled control labeled **Skip**, **Skip ad**, or **Skip ads**, while an ad indicator is detected. The service uses the accessibility node’s click action, not screen coordinates.
- The previous media volume is saved during a detected ad and restored when the ad is no longer detected or the volume feature/service is disabled.

## Privacy and permissions

The Accessibility Service reads visible accessibility text and content descriptions from YouTube to identify ad indicators and skip controls. When enabled, it can also click a matching skip control. Accessibility access is sensitive; enable it only if you understand and want this behavior.

The app does not send accessibility text or viewing history over the network, and does not store that text or history. Its settings and saved volume level are stored locally on the device. The service is scoped to YouTube in its accessibility configuration. The app declares no Internet permission or other runtime permissions.

## Requirements

- Android 7.0 (API 24) or later.
- Android SDK 36.1 as configured by the project.
- A supported JDK for the configured Gradle version. JDK 21 is a suitable choice.

## Build

Open the project in IntelliJ IDEA with the Android plugin and allow Gradle sync to complete. In the Gradle tool window, run **app → Tasks → build → assemble**.

Or, from PowerShell in the project directory:

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is created at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Install and enable

1. Install the debug APK on your device. Android or Google Play Protect may show additional warnings for apps installed outside an app store, especially apps that use Accessibility. Review those warnings and keep device protections enabled unless you have independently decided otherwise.
2. Open **AdVolumeHelper** and use **Open Accessibility Settings**.
3. If Android reports **Restricted setting**, open the app’s info page in **Settings → Apps**, use the menu to allow restricted settings, then return to Accessibility Settings and enable **YouTube Ad Helper**.
4. Return to the app and turn on either feature you want to use. Both switches remain off until you turn them on.

Menu labels can differ between Android versions and device manufacturers.

## Detection limits

Ad recognition depends on visible YouTube accessibility labels such as “Ad,” “Sponsored,” or ad timing text. A button may appear only after a delay, and YouTube can change its labels, layout, or accessibility tree. The service may miss an ad or fail to find a skip control. Volume restoration also depends on the service receiving a visible transition out of the ad. This helper does not block ads, alter YouTube traffic, click advertisements, or interact with other apps.
