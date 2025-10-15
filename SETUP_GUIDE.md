# SETUP GUIDE - SIAP UNDIP Schedule Android

Panduan lengkap untuk setup dan menjalankan aplikasi Android SIAP UNDIP Schedule.

## 📋 Prerequisites

Pastikan Anda sudah menginstall:

1. **Android Studio** (Hedgehog 2023.1.1 atau lebih baru)

   - Download dari: https://developer.android.com/studio

2. **JDK 17**

   - Biasanya sudah include dengan Android Studio
   - Atau download dari: https://adoptium.net/

3. **Android SDK** (minimal API 26, target API 34)
   - Install via Android Studio SDK Manager

## 🚀 Langkah-Langkah Setup

### 1. Buka Project di Android Studio

```bash
# Buka Android Studio
# File > Open
# Pilih folder: android-kotlin/
```

### 2. Gradle Sync

Setelah project terbuka, Android Studio akan otomatis melakukan Gradle Sync.
Jika tidak, klik:

- `File > Sync Project with Gradle Files`

Tunggu sampai semua dependencies ter-download (pertama kali bisa lama).

### 3. Konfigurasi API Base URL

Buka file: `app/src/main/java/com/undip/siapschedule/di/AppModule.kt`

```kotlin
// Ganti BASE_URL dengan URL backend Anda
private const val BASE_URL = "https://your-api-url.com/"

// Contoh:
// private const val BASE_URL = "http://10.0.2.2:3000/" // Untuk emulator
// private const val BASE_URL = "http://192.168.1.100:3000/" // Untuk device fisik
```

**PENTING untuk Testing:**

- Jika menggunakan **Android Emulator**: gunakan `http://10.0.2.2:PORT/` untuk akses localhost
- Jika menggunakan **Device Fisik**: gunakan IP komputer Anda di network yang sama

### 4. Download Font Inter (Opsional)

Untuk tampilan yang 100% identik dengan PWA:

1. Download font Inter dari: https://fonts.google.com/specimen/Inter
2. Extract file .ttf untuk weights: Regular (400), SemiBold (600), Bold (700)
3. Rename file:
   - `Inter-Regular.ttf` → `inter_regular.ttf`
   - `Inter-SemiBold.ttf` → `inter_semibold.ttf`
   - `Inter-Bold.ttf` → `inter_bold.ttf`
4. Copy ke folder: `app/src/main/res/font/`
5. Buat folder `font` jika belum ada
6. Uncomment code di `app/src/main/java/.../ui/theme/Type.kt` (baris 10-15)

### 5. Setup Emulator atau Device

#### Opsi A: Menggunakan Android Emulator

1. Buka AVD Manager: `Tools > Device Manager`
2. Klik `Create Device`
3. Pilih device (rekomendasi: Pixel 6)
4. Pilih System Image: API 34 (Android 14)
5. Klik Finish

#### Opsi B: Menggunakan Device Fisik

1. Aktifkan **Developer Options** di phone Anda
2. Aktifkan **USB Debugging**
3. Hubungkan phone ke komputer via USB
4. Izinkan USB Debugging saat prompt muncul
5. Device akan muncul di Android Studio

### 6. Run Application

1. Pastikan device/emulator sudah dipilih di toolbar
2. Klik tombol Run (▶️) atau tekan `Shift + F10`
3. Aplikasi akan di-build dan install otomatis
4. Tunggu sampai aplikasi terbuka di device

## 🔧 Troubleshooting

### Gradle Sync Failed

**Masalah:** Gradle sync error atau dependencies tidak bisa di-download

**Solusi:**

```bash
# Clear Gradle cache
./gradlew clean
./gradlew --stop

# Di Windows PowerShell:
.\gradlew.bat clean
.\gradlew.bat --stop

# Kemudian File > Invalidate Caches > Invalidate and Restart
```

### Cannot Connect to Backend

**Masalah:** Aplikasi tidak bisa connect ke API

**Solusi:**

1. Pastikan backend sudah running
2. Periksa BASE_URL sudah benar
3. Untuk emulator, gunakan `10.0.2.2` bukan `localhost`
4. Untuk device fisik, pastikan di network yang sama dengan komputer
5. Cek firewall tidak memblock connection

### Build Error: Hilt/Dagger

**Masalah:** Error terkait Hilt dependency injection

**Solusi:**

1. Pastikan class `SiapApplication` ada `@HiltAndroidApp` annotation
2. Pastikan `MainActivity` ada `@AndroidEntryPoint` annotation
3. Clean & Rebuild: `Build > Clean Project` lalu `Build > Rebuild Project`

### Camera Not Working

**Masalah:** QR Scanner tidak bisa akses kamera

**Solusi:**

1. Grant camera permission di phone settings
2. Untuk emulator, pastikan virtual camera enabled
3. Periksa manifest memiliki permission `CAMERA`

## 📱 Testing di Device Fisik

### Setup Network untuk Local Backend

Jika backend running di localhost komputer Anda:

1. **Cek IP Address Komputer:**

   ```bash
   # Windows:
   ipconfig
   # Cari "IPv4 Address" di WiFi adapter

   # Contoh: 192.168.1.100
   ```

2. **Update BASE_URL:**

   ```kotlin
   private const val BASE_URL = "http://192.168.1.100:3000/"
   ```

3. **Pastikan Firewall Allow:**

   - Windows Defender Firewall > Allow an app
   - Allow Node.js/Backend port

4. **Device dan Komputer di WiFi yang Sama**

## 🎨 Customization

### Mengubah Theme Colors

Edit file: `app/src/main/java/.../ui/theme/Color.kt`

### Mengubah App Icon

1. Generate icon di: https://romannurik.github.io/AndroidAssetStudio/
2. Replace di folder: `app/src/main/res/mipmap-*/`

### Mengubah App Name

Edit: `app/src/main/res/values/strings.xml`

```xml
<string name="app_name">Your App Name</string>
```

## 🏗️ Build untuk Production

### Generate Signed APK

1. `Build > Generate Signed Bundle / APK`
2. Pilih `APK`
3. Create/select keystore
4. Build
5. APK ada di: `app/build/outputs/apk/release/`

### Generate AAB untuk Play Store

1. `Build > Generate Signed Bundle / APK`
2. Pilih `Android App Bundle`
3. Create/select keystore
4. Build
5. AAB ada di: `app/build/outputs/bundle/release/`

## 📝 Next Steps

Setelah aplikasi berjalan, Anda bisa:

1. **Implementasi Authentication**

   - Login/Register screen
   - JWT token handling

2. **Lengkapi Schedule Screen**

   - Weekly view
   - Calendar integration

3. **Lengkapi Tasks Screen**

   - Add/Edit/Delete tasks
   - Filter by status/priority

4. **Implementasi QR Scanner**

   - Attendance tracking
   - Camera integration

5. **Add Notifications**
   - Class reminders
   - Task deadlines

## 🆘 Need Help?

Jika ada masalah:

1. Check error di Logcat (Android Studio)
2. Enable debug logging di `AppModule.kt`
3. Test API dengan Postman/curl terlebih dahulu
4. Pastikan semua dependencies ter-install dengan benar

## 📚 Resources

- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)
- [Android Developers](https://developer.android.com/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
