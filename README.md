# DepotKu — Galon Air Minum Haradin

Project Android Kotlin + Jetpack Compose + Firebase Authentication + Cloud Firestore.

## Fitur tahap awal
- Login email/password Firebase.
- Dashboard profesional dengan sidebar.
- Menu: Dashboard, Pesanan, Pelanggan, Stok Galon, Pengiriman, Laporan, Pengaturan.
- Role Owner, Admin, Kurir.
- Harga awal isi ulang Rp7.000 dan galon baru Rp35.000.
- Model transaksi dan repository Firestore awal.

## Setup Firebase
1. Buat project di https://console.firebase.google.com/.
2. Tambahkan Android app dengan package `id.co.depotku`.
3. Download `google-services.json` ke folder `app/`.
4. Aktifkan Authentication Email/Password dan buat Firestore.
5. Publish aturan dari `firestore.rules`.
6. Buat akun Owner di Authentication, lalu dokumen `users/{uid}` di Firestore (document ID = UID) dengan field `uid`, `name`, `email`, `role: OWNER`, `active: true`.
7. Buka project dengan Android Studio, JDK 17, SDK 35, lalu Gradle Sync.

`google-services.json` tidak disertakan agar rahasia konfigurasi Firebase tidak terunggah ke GitHub. Menu selain dashboard masih berupa placeholder dan belum terhubung ke CRUD Firestore. Ini source tahap awal, bukan APK produksi.
