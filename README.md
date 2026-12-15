# Depot Habibi

Aplikasi web responsif untuk depot air minum isi ulang. Mendukung pesanan pelanggan melalui halaman pemesanan dan input pesanan oleh admin/kasir, dashboard penjualan, status pesanan real-time, katalog produk, pelanggan, stok sederhana, dan riwayat transaksi.

## Teknologi
- React + Vite
- Supabase Database + Auth + Realtime
- Recharts
- Lucide React

## 1. Jalankan lokal
```bash
npm install
cp .env.example .env
npm run dev
```
Isi `.env` dengan URL dan anon key dari Supabase Project Settings → API.

Jika Supabase belum dikonfigurasi, aplikasi tetap bisa dibuka dalam **mode demo lokal**. Data demo tersimpan di browser perangkat tersebut dan tidak tersinkron antarperangkat. Untuk data sungguhan dan realtime, konfigurasi Supabase. Pesanan pelanggan online memakai fungsi database yang memvalidasi produk dan harga dari database, bukan mempercayai harga dari browser.

## 2. Siapkan database Supabase
1. Buat project di https://supabase.com
2. Buka SQL Editor.
3. Salin seluruh isi `supabase-schema.sql`, lalu jalankan.
4. Buka Authentication → Users, buat akun admin.
5. Salin UUID akun admin dari Authentication → Users.
6. Jalankan SQL berikut dengan mengganti UUID:
```sql
update public.profiles
set role = 'admin'
where id = 'UUID-AKUN-ADMIN';
```
7. Masukkan URL dan anon key ke `.env`.

**Penting:** Jangan pernah memasukkan `service_role` key ke frontend atau GitHub. Gunakan hanya anon/publishable key.

## 3. Upload ke GitHub
Buat repository baru, ekstrak ZIP ini, lalu upload seluruh isi folder (bukan folder ZIP-nya). Atau:
```bash
git init
git add .
git commit -m "Initial Depot Habibi app"
git branch -M main
git remote add origin https://github.com/USERNAME/depot-habibi.git
git push -u origin main
```

## 4. Deploy ke Vercel
1. Import repository GitHub ke Vercel.
2. Framework preset: Vite.
3. Tambahkan Environment Variables:
   - `VITE_SUPABASE_URL`
   - `VITE_SUPABASE_ANON_KEY`
   - `VITE_DEPOT_NAME` (opsional)
   - `VITE_DEPOT_PHONE` (opsional)
   - `VITE_DEPOT_ADDRESS` (opsional)
4. Deploy.

## Fitur yang tersedia
- Halaman pelanggan: lihat produk, isi nama, nomor WhatsApp, alamat/catatan, jumlah, metode pengantaran/ambil sendiri, lalu kirim pesanan.
- Admin/kasir: login, dashboard KPI, grafik omzet, daftar pesanan realtime, ubah status, input pesanan manual, produk, pelanggan, riwayat transaksi.
- Status: Baru, Dikonfirmasi, Diproses, Siap Diantar, Selesai, Dibatalkan.
- Realtime: pesanan baru dan perubahan status dipantau melalui Supabase Realtime.
- Filter tanggal pada riwayat.
- Mode demo jika Supabase belum disiapkan.

## Catatan operasional
- Nilai omzet dihitung dari pesanan berstatus selain `Dibatalkan`; laporan penjualan yang sudah terealisasi menggunakan status `Selesai`.
- Kolom stok merupakan stok kemasan/produk yang dapat diperbarui admin. Ini bukan sistem inventaris bahan baku otomatis.
- Integrasi WhatsApp gateway, pembayaran online, printer struk, ongkir otomatis, dan multi-cabang belum diaktifkan pada versi awal.


## Struktur repository
Semua file aplikasi sengaja diletakkan langsung pada root repository agar mudah diunggah dan tidak perlu masuk ke folder `src`, `lib`, atau `supabase`.


## Logo aplikasi dan instalasi Android
- Logo Depot Habibi tersedia di `public/icons/depot-habibi-logo.png`.
- Logo tampil pada bagian identitas/sidebar aplikasi dan menjadi ikon browser.
- Manifest PWA dan service worker sudah disertakan agar aplikasi dapat dipasang dari browser Android setelah website di-deploy melalui HTTPS.
- Setelah deploy, buka website menggunakan Chrome Android, pilih menu **⋮ → Install app** atau **Tambahkan ke layar utama** (nama menu dapat berbeda).
- Paket ini adalah aplikasi web/PWA, bukan APK native. Untuk file APK, proyek perlu dibungkus dan dibangun terpisah menggunakan Android Studio/Capacitor.
