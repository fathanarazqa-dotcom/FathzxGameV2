# FATHZX GAME AI V2 — Anti-False-X source project

## Status jujur
Ini adalah **starter Android project**, bukan APK siap pasang dan belum merupakan bot Juicy Tile yang sudah bisa bermain sendiri. V2 menyediakan dashboard, permintaan izin MediaProjection, foreground capture service, dan detektor iklan konservatif berbasis label Accessibility. Pengenalan tile, solver, dan integrasi frame-by-frame belum diimplementasikan. Anti-False-X hanya menekan kontrol yang secara eksplisit dilabeli Close/Tutup DAN berada pada layar yang juga memiliki penanda iklan.

## Build
1. Ekstrak ZIP di komputer.
2. Instal Android Studio versi stabil dan Android SDK Platform 35.
3. Buka folder `FATHZX_GAME_AI_V1` melalui Android Studio.
4. Tunggu Gradle sync.
5. Build > Build Bundle(s) / APK(s) > Build APK(s).
6. APK debug biasanya ada di `app/build/outputs/apk/debug/app-debug.apk`.
7. Pindahkan APK ke Vivo Y03 dan instal. Izinkan instalasi dari sumber tersebut hanya untuk file yang Anda build sendiri.

## Setup Vivo Y03
1. Instal dan jalankan Shizuku dari sumber resminya.
2. Aktifkan Developer options dan USB debugging.
3. Jalankan Shizuku melalui metode Wireless debugging atau ADB sesuai panduan resmi Shizuku untuk versi Android Anda.
4. Buka FATHZX GAME AI.
5. Tekan `AKTIFKAN ACCESSIBILITY`, lalu aktifkan FATHZX Game Controller di pengaturan Accessibility.
6. Kembali ke aplikasi dan tekan `IZINKAN SCREEN CAPTURE`; setujui dialog Android.
7. Buka Juicy Tile secara manual.

## Batasan dan keamanan
- Android menampilkan indikator/notification ketika screen capture aktif.
- Izin screen capture perlu diberikan oleh pengguna dan dapat dicabut kapan saja.
- Jangan gunakan gesture otomatis untuk menekan iklan atau memalsukan interaksi iklan berhadiah. Saat rewarded ad muncul, AI harus pause; pengguna menyelesaikan alur iklan secara normal.
- Jangan jalankan sentuhan otomatis sebelum koordinat dikalibrasi pada screenshot aktual.
- Shizuku bukan syarat untuk MediaProjection atau Accessibility; V1 belum memakai API Shizuku untuk menjalankan perintah istimewa. Accessibility dan MediaProjection adalah jalur Android yang digunakan.
- Uji dulu di layar non-kritis. Gunakan tombol STOP/putuskan izin capture untuk menghentikan sesi.

## Berikutnya
Kirim screenshot papan Juicy Tile dan layar tombol koin. Itu diperlukan untuk membuat TileRecognizer dan solver yang sesuai dengan tata letak game sebenarnya.


## Cloud build tanpa Android Studio
ZIP ini juga menyertakan workflow GitHub Actions di `.github/workflows/android-build.yml`.
1. Buat repository GitHub baru (bisa private).
2. Ekstrak ZIP ini di HP.
3. Upload **isi folder** proyek ke repository (bukan ZIP-nya), pastikan `.github/workflows/android-build.yml` ikut terunggah.
4. Buka tab Actions pada repository dan pilih `Build FATHZX GAME AI APK`.
5. Tekan `Run workflow` jika belum berjalan otomatis.
6. Setelah selesai, buka hasil run dan unduh artifact `FATHZX-GAME-AI-debug-apk`.
7. Ekstrak artifact ZIP untuk mendapatkan `app-debug.apk`.

Build artifact adalah APK debug untuk pengujian, bukan rilis Play Store.


## V2 Anti-False-X limitations
- Enable the strict ad detector explicitly from the app.
- It requires both an ad-context marker (for example “Iklan”, “Advertisement”, “Sponsored”) and a clickable control with an exact close label (“Close”, “Close ad”, “Tutup”, “Tutup iklan”, etc.).
- A graphical X with no accessible label is not enough; the app deliberately does nothing in that case.
- Ad networks may expose no accessible labels, so automatic closing is not guaranteed for every ad format. This conservative behavior avoids tapping misleading install/download/skip controls.
- This build does not yet play Juicy Tile automatically; tile recognition and solving remain future work.
