# Pengembangan Sistem Optimasi Rute dan Biaya Pengiriman Barang Berdasarkan Jarak dan Estimasi Waktu Tempuh Menggunakan Algoritma Dijkstra

Aplikasi desktop Java (Swing, kompatibel WindowBuilder) + PostgreSQL. Pengguna login, memilih kendaraan dan 2 titik lokasi
(lewat combo box atau klik di peta), lalu sistem menghitung rute terbaik dengan **Dijkstra** dan **Tabu Search**.

## Cara menjalankan

Prasyarat: JDK 17+, Maven, PostgreSQL (default di `db.properties`: port **5433**, user `postgres`, password `password123`).

1. Sesuaikan `src/main/resources/db.properties` (atau taruh file `db.properties` di folder yang sama dengan `pom.xml`, file ini diprioritaskan).
2. **Tidak perlu membuat database/tabel manual.** Saat pertama jalan, aplikasi membuat database `smartroute`, semua tabel, dan data awal otomatis (`schema.sql`).
3. Jalankan:
   - Eclipse: *File > Import > Existing Maven Projects*, lalu run `com.smartroute.App`.
   - Terminal: `mvn compile exec:java`
   - JAR: `mvn package` lalu `java -jar target/optimasi-rute-1.0.0.jar`
4. Login bawaan: **admin / admin123** (atau Register akun baru). Peta butuh internet untuk memuat tile OpenStreetMap.

## Alur penggunaan (sesuai use case)

| Use case | Implementasi |
|---|---|
| AUTH | `LoginFrame` + `AuthService` (password di-hash PBKDF2-SHA256 + salt) |
| Mengelola data pengiriman / Memilih kendaraan | Tab **Data Kendaraan** (CRUD) dan combo Kendaraan/Asal/Tujuan di tab **Optimasi Rute** |
| Memproses data pengiriman | `RouteOptimizer` |
| Mengatur parameter optimasi | Bobot jarak/waktu/biaya + batas waktu (menit) |
| Melakukan optimasi rute | Tombol **Cari Rute Optimal** (Dijkstra x3 + Tabu Search) |
| Melihat hasil dan riwayat | Tabel hasil + rute di peta, tab **Riwayat Optimasi** |

## Algoritma

**Graf**: simpul = tabel `locations`, sisi = tabel `road_edges` (jarak km dan waktu menit, dua arah).

**Biaya** satu ruas = `jarak_km x biaya_per_km + (waktu_menit / 60) x biaya_per_jam` (tarif dari tabel `vehicles`).

**Dijkstra** (priority queue) dijalankan tiga kali dengan bobot berbeda: jarak (**terdekat**), waktu (**tercepat**), biaya (**termurah**).
Hasil Dijkstra optimal untuk satu kriteria.

**Tabu Search** mencari rute yang menyeimbangkan beberapa kriteria sekaligus dengan batas waktu:

- Fungsi objektif `F = wJ·jarak/refJ + wW·waktu/refW + wB·biaya/refB + penalti` (penalti besar jika waktu melebihi batas).
  `ref` = nilai terbaik dari masing-masing Dijkstra (normalisasi).
- Solusi awal: Dijkstra dengan bobot gabungan.
- Neighborhood: mengganti sub-rute dengan jalur Dijkstra berbobot lain, dan menyisipkan simpul perantara.
- Tabu list + aspirasi, berhenti setelah iterasi maksimum atau tanpa perbaikan.

Tanpa batas waktu, `F` bersifat aditif sehingga Dijkstra dengan bobot gabungan sudah optimal dan Tabu Search menghasilkan rute yang sama.
Nilai tambah Tabu Search muncul saat **batas waktu** diisi: ia dapat menemukan rute campuran (mis. sebagian tol, sebagian jalan arteri)
yang lebih murah daripada rute tercepat tetapi tetap memenuhi batas, sesuatu yang tidak dihasilkan Dijkstra satu kriteria.

## Perubahan dari ERD / class diagram

- Tabel baru **`road_edges`** (ruas jalan) sebagai sisi graf untuk Dijkstra.
- Kolom baru **`routes.jalur`** (urutan id lokasi) dan nilai `kriteria` ditambah **`tabu_search`**.
- Satu sesi optimasi menyimpan 4 baris `routes` (terdekat, tercepat, termurah, tabu_search); `optimization_results` menunjuk rute Tabu Search.
- `optimizations.biaya_waktu` = komponen biaya waktu (`waktu/60 x biaya_per_jam`) dari rute terpilih.
- `optimization_history.status`: `selesai` bila tersimpan, `gagal` bila rute tidak ditemukan.
- Tipe composite `tarif_kendaraan` dan `geo_point` dipakai sesuai ERD.

## Struktur paket

```
com.smartroute
 ├─ App                 titik masuk
 ├─ config/Database     koneksi JDBC + pembuatan DB/skema otomatis
 ├─ model/              User, Vehicle, Location, Edge, RouteResult
 ├─ algo/               Graph, Dijkstra, TabuSearch, RouteEvaluator, RouteOptimizer
 ├─ dao/                UserDAO, VehicleDAO, LocationDAO, OptimizationDAO
 ├─ service/            AuthService
 └─ ui/                 LoginFrame, MainFrame, OptimizationPanel, VehiclePanel, HistoryPanel, MapPanel
```

## Catatan

- **Data jalan bersifat simulasi**: 17 lokasi Jabodetabek dengan jarak/waktu yang dihitung dari koordinat (haversine x faktor kelokan,
  kecepatan berbeda untuk tol/arteri/macet). Untuk data nyata, ganti isi `locations` dan `road_edges` (mis. dari OSM/OSRM); kode tidak perlu diubah.
- Peta memakai tile OpenStreetMap (atribusi ditampilkan di peta). Untuk penggunaan berat, gunakan penyedia tile sendiri.
