# Laporan Singkat Minggu 10: Design Pattern dan Testing

## 1. Tujuan dan ruang lingkup
Minggu ini saya mengimplementasikan dua pola desain. **Factory** diwujudkan lewat `AsetFactory.buat`, satu pintu untuk membuat `Ruang`, `Laptop`, dan `AlatLab` dari `JenisAset` beserta atributnya. **Strategy** diwujudkan lewat `LayananDenda` yang menerima `AturanDenda` melalui konstruktor, bukan membuatnya di dalam kelas. Saya juga menulis tes buatan sendiri di folder `mahasiswa/` dan melengkapi seluruh keputusan ambigu di `docs/asumsi.md`.

## 2. Desain
- `AsetFactory.buat` memakai `switch` expression pada enum `JenisAset`. Tiap cabang memeriksa jumlah atribut dengan `butuhJumlah`, lalu mengonversi data (kapasitas harus angka positif, `tingkatRisiko` dibaca dengan `trim().toUpperCase(Locale.ROOT)` dan `valueOf`) sebelum memanggil konstruktor aset. Helper validasi dipusatkan agar pesan `IllegalArgumentException` konsisten.
- `LayananDenda` menyimpan strategi dalam field `private final`, menolak null di konstruktor, dan mendelegasikan `hitung` ke `aturan.hitung(aset, hari)`. Kelas ini tidak mengetahui rumus denda, sehingga strategi bisa diganti tanpa mengubah `LayananDenda` (Open/Closed dan Dependency Inversion).
- `Peminjaman.ubahStatus` melakukan validasi sebelum mutasi. Sesuai panduan, `null` maupun perpindahan tidak sah sama-sama melempar `StatusTidakSahException`. `JadwalPeminjaman.ajukan` menolak `null` lebih awal dengan `IllegalArgumentException`, lalu mengecek bentrok dan kuota sebelum menambah.

## 3. Hasil
Perintah `powershell -ExecutionPolicy Bypass -File scripts\uji.ps1 10` menghasilkan **BUILD SUCCESS**: 84 tes lulus, 0 gagal, 0 error. Tes buatan saya berjumlah 25 butir: `AsumsiBisnisTest` (9), `FabrikasiDanDendaTest` (8), `BatasBentrokTest` (4), dan `KeputusanMinggu09Test` (4). Tautan commit belum ada karena pekerjaan belum di-commit sesuai permintaan; tautan akan diisi setelah commit dengan format `minggu-10: ringkasan`.

## 4. Keputusan dan asumsi
Seluruh tujuh pertanyaan ambigu di `docs/aturan-bisnis.md` sudah dijawab di `docs/asumsi.md` (A-01 sampai A-07), ditambah A-08 untuk rumus denda progresif. Setiap keputusan memiliki tes pembuktian di `mahasiswa/`.

Tes yang saya anggap paling penting:
1. `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok` — karena batas waktu sengaja tidak diputuskan dosen; tes ini mengunci keputusan A-01 agar tidak berubah diam-diam.
2. `KeputusanMinggu09Test.diajukanTidakDihitungDalamKuota` — karena kesalahan umum adalah menghitung semua status, padahal hanya DISETUJUI/DIPINJAM yang aktif (A-07).
3. `Minggu09ExceptionTest.ajukanBentrokMelemparExceptionDanTidakMenambahkan` — karena menjamin konsistensi objek saat validasi gagal (jadwal tidak berubah setengah).
4. `FabrikasiDanDendaTest.factoryMenolakKapasitasTidakValid` — karena objek aset harus valid sejak dibuat; validasi Factory mencegah data rusak masuk ke sistem.

## 5. Kendala dan solusi
- **Validasi varargs Factory**: jumlah atribut kurang memicu `ArrayIndexOutOfBoundsException`, angka rusak memicu `NumberFormatException`. Saya atasi dengan memeriksa jumlah atribut terlebih dahulu dan membungkus konversi angka menjadi `IllegalArgumentException`. Nama enum juga dinormalisasi dengan `trim().toUpperCase(Locale.ROOT)`.
- **Penanganan `null`**: revisi panduan mengubah `ubahStatus(null)` dari `IllegalArgumentException` menjadi `StatusTidakSahException`, dan `ajukan(null)` kini ditolak lebih awal. Saya perbarui kode dan menambah tes `AsumsiBisnisTest.ubahStatusNullMelemparStatusTidakSahException` serta `ajukanNullMelemparIllegalArgumentException`.
- **Kelengkapan asumsi**: semula hanya empat entri asumsi; checklist akhir panduan meminta 6–7 aturan ambigu dijawab dan diuji. Saya lengkapi menjadi delapan entri dan sembilan tes baru di `AsumsiBisnisTest`.

## 6. Refleksi
Bila mengulang, saya akan membaca panduan bab terkait sebelum menulis kode, bukan sesudahnya. Beberapa keputusan (penanganan `null`, lokasi laporan, dan cakupan asumsi) ternyata sudah diatur panduan sehingga revisi bisa dihindari dengan membaca kontrak lebih awal.
