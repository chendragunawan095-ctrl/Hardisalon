# Panduan Build Hardi Salon di Code on the Go

Proyek **Hardi Salon** sudah menggunakan **Gradle 9.3.1**, **AGP 9.1.1**, **Kotlin 2.4.21**, **JDK 21**, dan **compileSdk 37**. Pastikan aplikasi **Code on the Go** sudah versi terbaru agar mendukung toolchain ini.

---

## 1. Clone Repositori di Code on the Go
1. Buka **Code on the Go** → **Clone Repository**
2. Masukkan URL: `https://github.com/chendragunawan095-ctrl/Hardisalon.git`
3. Tunggu hingga proses clone dan Gradle Sync selesai.

> **Tips RAM HP (4–6 GB):** Jika Gradle berhenti karena kehabisan memori, buka file `gradle.properties` lalu ubah sementara baris:
> ```properties
> org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8
> org.gradle.workers.max=2
> ```

---

## 2. Siapkan Keystore Rilis (`my-upload-key.jks`)
File `app/build.gradle.kts` sudah dikonfigurasi untuk membaca keystore rilis dengan **alias `upload`** dan password dari environment variable.

Buka **Terminal** di dalam Code on the Go (di folder proyek utama), lalu buat keystore **cukup sekali saja**:
```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```
**Penting:** Simpan salinan cadangan `my-upload-key.jks` dan password-nya di tempat aman (Google Drive pribadi). Jangan hapus atau unggah file `.jks` ini ke GitHub publik agar update aplikasi di masa depan tetap cocok tanpa kehilangan data offline & foto salon.

*(Atau Anda juga bisa memakai plugin **Keystore Generator** bawaan Code on the Go, lalu pastikan nama file-nya `my-upload-key.jks` dan alias-nya `upload`.)*

---

## 3. Build APK Rilis (Sudah Signed)
Jalankan perintah ini di **Terminal** Code on the Go:
```bash
STORE_PASSWORD="PASSWORD_KEYSTORE_ANDA" KEY_PASSWORD="PASSWORD_KEY_ANDA" ./gradlew :app:assembleRelease
```
Setelah selesai (`BUILD SUCCESSFUL`), file APK rilis bertanda tangan tersimpan di:
```
app/build/outputs/apk/release/app-release.apk
```
Buka file tersebut melalui manajer file HP untuk memasang **Hardi Salon**.

---

## 4. (Opsional) Jika Ingin Build Debug
Karena `debug.keystore` tidak ikut di-push ke GitHub, jalankan perintah ini sekali sebelum build debug:
```bash
base64 -d debug.keystore.base64 > debug.keystore
./gradlew :app:assembleDebug
```
Hasilnya ada di:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 5. Alternatif Tanpa Setup Lokal
Jika perangkat HP kesulitan melakukan build secara lokal, Anda juga dapat memakai workflow GitHub Actions yang sudah tersedia di `.github/workflows/build-apk.yml` dengan menambahkan 3 secret di **GitHub → Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64` (hasil dari `base64 -w0 my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
