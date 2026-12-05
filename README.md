# 🚀 Bandwidth Tester

<p align="center">

<img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge">
<img src="https://img.shields.io/badge/Language-Kotlin-purple?style=for-the-badge">
<img src="https://img.shields.io/badge/UI-Jetpack%20Compose-blue?style=for-the-badge">
<img src="https://img.shields.io/badge/Architecture-MVVM-orange?style=for-the-badge">

</p>

A native Android application built with **Kotlin** that continuously downloads internet data and measures real-time network performance.

The app works similarly to a speed test tool but focuses on continuous bandwidth consumption, live statistics, and background operation.

---

# 📱 Features

## 🌐 Continuous Download Engine

- Unlimited downloading
- Four simultaneous download streams
- Downloads streamed from Cloudflare's speed-test endpoint
- Data streamed directly from the internet and discarded
- Downloaded bytes are counted and discarded
- No files are saved to device storage
- Automatic retry after network failures

---

## 📊 Live Statistics

The application displays:

- Current and average download speed, sampled once per second
- Total data consumed in MB, GB, or TB
- Running duration
- Download status

---

## ⚠️ Data Usage Warning

- Shows a data-usage warning whenever the app is opened and again before each download starts
- The warning includes the total traffic consumed in the current session
- Continuous downloads can use GBs or TBs of data until manually stopped

---

## ⚙️ Settings

- Includes a link to [github.com/bwnbits](https://github.com/bwnbits)

---

## 🔋 Background Support

The application uses Android Foreground Service:

- Continues downloading when app is minimized
- Persistent notification
- Live speed and traffic totals in the notification

Android may impose foreground-service runtime limits or stop background work
based on system policy, battery settings, and the device manufacturer.

---

# 🛠 Tech Stack

## Android

- Kotlin
- Android SDK 26+
- Android Studio
- Jetpack Compose
- Material 3

## Architecture

- MVVM
- Kotlin Coroutines
- StateFlow

## Networking

- OkHttp
- Streaming HTTP requests
- Buffered downloading

---

# 🏗 Project Structure
BandwidthTester
│
├── MainActivity.kt
│
├── BandwidthViewModel.kt
│
├── Downloader.kt
│
├── DownloadService.kt
│
├── NotificationHelper.kt
│
├── model
│ └── DownloadStats.kt
│
└── ui
├── BandwidthScreen.kt
└── theme

---

# 📸 Screenshots

Coming soon.

---

# 📦 Installation

## Download APK

Download the [debug APK](https://github.com/bwnbits/BandwidthTester/raw/main/releases/BandwidthTester-debug.apk)
from this repository.

Install on Android 8.0+

---

# ⚙ Requirements

- Android 8.0 or higher
- Active internet connection
- Network permission enabled

---

# 🔐 Permissions Used

Required for download notifications.

---

# 🚧 Development Status

Current Version:
v1.0.0

Completed:

✅ Kotlin Android project  
✅ Material 3 UI  
✅ MVVM structure  
✅ Foreground service setup  
✅ APK build system  
✅ GitHub publishing  

Future improvements:

- Better speed graph
- Server selection
- Network history
- Dark mode improvements
- Advanced analytics

---

# 👨‍💻 Author

**bwnbits**

GitHub:

https://github.com/bwnbits

---

# ⚠️ Disclaimer

This application continuously downloads and discards internet data. It can use
large amounts of mobile or Wi-Fi data, including many GB or TB, until you stop
the download manually. You are responsible for monitoring your usage and for
any data charges, overages, loss, or other consequences resulting from using
the application. The developer does not provide a promise of support or
assistance. The software is provided "as is" under the [MIT License](LICENSE);
to the maximum extent permitted by law, the authors and contributors disclaim
warranties and liability for claims, damages, or other liability arising from
the software or its use.
