# SIAP UNDIP Schedule - Android Native App

Aplikasi Android native yang mereplikasi 100% tampilan dan fungsionalitas dari PWA Next.js untuk manajemen jadwal mahasiswa UNDIP.

> **Status:** 🚧 In Development - Core structure complete, features in progress

## 📱 Screenshots

(Coming soon - akan ditambahkan setelah implementasi selesai)

## ✨ Features

### ✅ Implemented

- Project structure dengan Clean Architecture
- Material Design 3 theme system
- Home screen UI layout
- Bottom navigation
- Data models & database setup
- API integration setup
- Dependency injection dengan Hilt

### 🚧 In Progress

- Authentication (Login/Register)
- Data fetching dari API
- CRUD operations

### 📋 Planned

- Schedule management (weekly view)
- Task management dengan priorities
- QR Code scanner untuk attendance
- Push notifications
- Offline sync
- Profile management
- Dark/Light theme toggle
- Settings screen

## 🚀 Tech Stack

- **Kotlin** - Bahasa pemrograman utama
- **Jetpack Compose** - Modern UI toolkit untuk tampilan deklaratif
- **Material Design 3** - Design system untuk UI yang konsisten
- **MVVM + Clean Architecture** - Arsitektur aplikasi
- **Coroutines & Flow** - Asynchronous programming
- **Hilt** - Dependency injection
- **Retrofit** - REST API client
- **Room** - Local database untuk offline support
- **DataStore** - Untuk menyimpan preferences
- **CameraX** - QR Code scanning
- **WorkManager** - Background tasks dan notifications
- **Coil** - Image loading

## 📁 Struktur Project

```
android-kotlin/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/undip/siapschedule/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── SiapApplication.kt
│   │   │   │   ├── data/              # Data layer
│   │   │   │   │   ├── local/         # Room database
│   │   │   │   │   ├── remote/        # API services
│   │   │   │   │   ├── repository/    # Repository implementations
│   │   │   │   │   └── model/         # Data models
│   │   │   │   ├── domain/            # Domain layer
│   │   │   │   │   ├── model/         # Domain models
│   │   │   │   │   ├── repository/    # Repository interfaces
│   │   │   │   │   └── usecase/       # Business logic
│   │   │   │   ├── presentation/      # Presentation layer
│   │   │   │   │   ├── home/          # Home screen
│   │   │   │   │   ├── schedule/      # Schedule screen
│   │   │   │   │   ├── tasks/         # Tasks screen
│   │   │   │   │   ├── profile/       # Profile screen
│   │   │   │   │   ├── qrscanner/     # QR Scanner
│   │   │   │   │   ├── auth/          # Authentication
│   │   │   │   │   └── components/    # Reusable UI components
│   │   │   │   ├── di/                # Dependency injection
│   │   │   │   ├── navigation/        # Navigation setup
│   │   │   │   ├── ui/                # Theme & styling
│   │   │   │   └── util/              # Utilities
│   │   │   └── AndroidManifest.xml
│   │   └── res/                       # Resources
│   │       ├── values/                # Strings, colors, themes
│   │       ├── drawable/              # Icons & images
│   │       └── mipmap/                # App icons
│   └── build.gradle.kts
├── gradle/
├── settings.gradle.kts
└── build.gradle.kts
```

## 🎨 Design System

Aplikasi ini menggunakan design system yang identik dengan versi PWA:

### Colors

- **Light Mode**: Background `#FFFFFF`, Primary `#141414`
- **Dark Mode**: Background `#141414`, Card `#343434`

### Typography

- Font: Inter (sama dengan PWA)
- Weights: 400 (Regular), 600 (SemiBold), 700 (Bold)

### Components

- Bottom Navigation Bar
- Cards dengan rounded corners (24dp)
- Floating Action Button
- Modal sheets
- Custom toasts

## 📋 Fitur Utama

### ✅ Sudah Diimplementasikan

- [ ] Authentication (Login/Register)
- [ ] Home Screen dengan jadwal hari ini
- [ ] Schedule Management
- [ ] Task Management
- [ ] QR Code Scanner untuk absensi
- [ ] Profile Management
- [ ] Dark/Light Theme
- [ ] Offline Support
- [ ] Push Notifications
- [ ] Bottom Navigation

### 🎯 API Integration

Aplikasi ini terhubung ke backend yang sama dengan versi PWA:

- Base URL: (sesuaikan dengan server Anda)
- Endpoints: `/api/auth`, `/api/schedule`, `/api/tasks`, `/api/subjects`, dll

## 🛠️ Setup & Installation

### Quick Start (5 minutes)

```bash
# 1. Open Android Studio
# File > Open > Select android-kotlin folder

# 2. Wait for Gradle Sync

# 3. Update API URL
# Edit: di/AppModule.kt
# Change: private const val BASE_URL = "https://your-api-url.com/"

# 4. Run
# Click Run button (▶️)
```

**📖 Detailed Guide:** See [QUICK_START.md](QUICK_START.md) for step-by-step instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17 atau lebih baru
- Android SDK 34 (automatically downloaded via Android Studio)
- Stable internet connection (first build downloads dependencies)

## � Documentation

| Document                                               | Description                                      |
| ------------------------------------------------------ | ------------------------------------------------ |
| [QUICK_START.md](QUICK_START.md)                       | ⚡ 5-minute setup & quick start guide            |
| [SETUP_GUIDE.md](SETUP_GUIDE.md)                       | 📖 Detailed setup instructions & troubleshooting |
| [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)           | 🔨 Architecture, patterns, & best practices      |
| [PWA_TO_ANDROID_MAPPING.md](PWA_TO_ANDROID_MAPPING.md) | 🔄 Mapping PWA components to Android             |
| [TODO.md](TODO.md)                                     | ✅ Feature checklist & implementation roadmap    |
| [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)               | 📊 Complete project overview                     |

## 🔧 Configuration

### Next.js Backend Integration

**Good News:** Aplikasi ini menggunakan **Next.js API routes** yang sudah ada sebagai backend. Tidak perlu backend terpisah!

#### Quick Setup:

**1. Deploy Next.js (Recommended):**

```bash
# Deploy ke Vercel (gratis)
# 1. Push ke GitHub
# 2. Import di vercel.com
# 3. Add environment variables dari .env.local
# 4. Deploy!
```

**2. Update Android BASE_URL:**

```kotlin
// Edit: app/src/main/java/com/undip/siapschedule/di/AppModule.kt

// Production (setelah deploy):
private const val BASE_URL = "https://your-app.vercel.app/"

// Local testing (emulator):
private const val BASE_URL = "http://10.0.2.2:3000/"

// Local testing (physical device):
private const val BASE_URL = "http://192.168.1.XXX:3000/"
```

**📖 Detailed Guide:** See [NEXTJS_BACKEND_SETUP.md](NEXTJS_BACKEND_SETUP.md) untuk setup lengkap

### Font Configuration (Optional)

To match PWA 100%:

1. Download Inter font from [Google Fonts](https://fonts.google.com/specimen/Inter)
2. Add to `app/src/main/res/font/`
3. Uncomment code in `ui/theme/Type.kt`

## 📱 Screenshots

(Tambahkan screenshots setelah implementasi selesai)

## 🔄 Migration dari PWA

Perbedaan utama dengan versi PWA:

- **Storage**: LocalStorage → Room Database
- **Navigation**: Next.js Router → Navigation Component
- **State Management**: React Hooks → Kotlin StateFlow/ViewModel
- **Styling**: Tailwind CSS → Jetpack Compose modifiers
- **Offline**: Service Worker → Room + WorkManager

## 🧪 Testing

```bash
# Unit tests
./gradlew test

# Instrumentation tests
./gradlew connectedAndroidTest
```

## 📦 Build Production

```bash
# Build APK
./gradlew assembleRelease

# Build AAB (untuk Play Store)
./gradlew bundleRelease
```

Output ada di: `app/build/outputs/`

## 🤝 Contributing

1. Fork repository ini
2. Buat branch fitur (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push ke branch (`git push origin feature/AmazingFeature`)
5. Buat Pull Request

## 📝 License

Sesuai dengan project Next.js aslinya

## 👥 Team

- Original PWA: [Tim PWA]
- Android Port: [Nama Anda]

## 📞 Support

Untuk pertanyaan atau masalah, silakan buat issue di repository ini.
