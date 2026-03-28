# RainAlert Kenya

A production-ready Android application that monitors weather conditions using real-time GPS location and sends notifications when rain is detected or predicted in Kenya.

## Features

- **Real-time Weather Monitoring**: Uses OpenWeatherMap API to fetch current weather conditions
- **GPS Location Detection**: Automatic location detection using FusedLocationProviderClient
- **Smart Notifications**: Rain alerts with customizable check intervals (15/30/60 minutes)
- **Background Processing**: WorkManager-based periodic weather checks even when app is closed
- **Offline Support**: Cached weather data for offline viewing
- **Battery Optimized**: Efficient background processing with network and battery constraints

## Architecture

- **MVVM Pattern**: Clean separation of UI and business logic
- **Repository Pattern**: Centralized data management
- **Room Database**: Local storage for settings and cached weather
- **Retrofit**: Network layer for API calls

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin |
| Min SDK | API 21 (Android 5.0) |
| Target SDK | API 34 |
| Architecture | MVVM |
| Database | Room |
| Networking | Retrofit + OkHttp |
| Background | WorkManager |
| Location | Google Play Services Location |
| Permissions | Dexter |

## Project Structure

```
app/src/main/java/com/rainalertkenya/
├── RainAlertApp.kt                 # Application class
├── data/
│   ├── local/                      # Room database
│   │   ├── AppDatabase.kt
│   │   ├── AppSettings.kt
│   │   ├── CachedWeather.kt
│   │   └── DAOs
│   ├── remote/                     # API layer
│   │   ├── RetrofitClient.kt
│   │   ├── WeatherApiService.kt
│   │   └── WeatherResponse.kt
│   └── repository/
│       └── WeatherRepository.kt
├── helper/                         # Utilities
│   ├── LocationHelper.kt
│   ├── NotificationHelper.kt
│   └── PermissionHelper.kt
├── ui/                             # UI layer
│   ├── main/
│   ├── settings/
│   └── status/
└── worker/                         # Background tasks
    ├── WeatherWorker.kt
    └── WeatherWorkerManager.kt
```

## Setup

### Prerequisites

- Android Studio (Arctic Fox or later)
- Java 17+
- OpenWeatherMap API Key (free tier)

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/aasz253/alertsmartapp-for-android--rain.git
   ```

2. Open the project in Android Studio

3. Get your free API key from [OpenWeatherMap](https://openweathermap.org/api)

4. Build and run on a device or emulator

### First Run Setup

1. Launch the app
2. Grant location permission when prompted
3. Go to Settings
4. Enter your OpenWeatherMap API key
5. Configure your preferred check interval
6. Start monitoring!

## Permissions

| Permission | Purpose |
|------------|---------|
| `INTERNET` | Weather API calls |
| `ACCESS_FINE_LOCATION` | Precise GPS location |
| `ACCESS_COARSE_LOCATION` | Approximate location |
| `POST_NOTIFICATIONS` | Rain alerts (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | Restart after reboot |

## Configuration

### Check Intervals

- 15 minutes: Frequent updates, higher battery usage
- 30 minutes: Recommended balance
- 60 minutes: Minimal battery impact

### Location Modes

- **Auto-detect**: Uses device GPS
- **Manual**: Set fixed coordinates

## Building the APK

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

APK will be generated at: `app/build/outputs/apk/debug/` or `app/build/outputs/apk/release/`

## Screenshots

The app features three main screens:

1. **Main Screen**: Weather display with monitoring toggle
2. **Settings Screen**: API key, location mode, check interval
3. **Status Screen**: Monitoring status, last check/notification times

## License

This project is available for educational and personal use.
