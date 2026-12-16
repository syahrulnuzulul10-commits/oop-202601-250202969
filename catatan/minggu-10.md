# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Minggu ini saya mengimplementasikan pola Factory pada `AsetFactory.buat` untuk membuat Ruang, Laptop, dan AlatLab dari `JenisAset` beserta atributnya dengan validasi yang jelas. Saya juga melengkapi `LayananDenda` agar menerima `AturanDenda` lewat konstruktor dan menolak strategi null, sehingga strategi bisa diganti tanpa mengubah kelas tersebut. Saya menulis 25 tes buatan sendiri di empat berkas `mahasiswa/` (`FabrikasiDanDendaTest`, `AsumsiBisnisTest`, `KeputusanMinggu09Test`, `BatasBentrokTest`), melengkapi seluruh keputusan A-01 sampai A-08 di `docs/asumsi.md`, dan menyusun laporan singkat di `docs/laporan-minggu-10.md`.

## Keputusan desain
- **Factory**: `buat` memakai `switch` expression pada enum `JenisAset`. Setiap cabang memanggil `butuhJumlah` terlebih dahulu sebelum mengakses atribut, lalu mengonversi kapasitas dengan `angkaPositif` dan tingkat risiko dengan `nama.trim().toUpperCase(Locale.ROOT)` sebelum `TingkatRisiko.valueOf`. Helper ini memusatkan validasi agar pesan error konsisten dan tidak ada akses indeks di luar batas.
- **Strategy**: `LayananDenda` menyimpan `AturanDenda` dalam field `final`, menolak null di konstruktor, dan mendelegasikan `hitung` ke strategi. Dengan begitu perubahan aturan denda tidak perlu mengubah `LayananDenda`.
- **Tes paling penting** (ditulis di laporan): tes batas waktu bentrok (A-01), tes DIAJUKAN tidak masuk kuota (A-07), tes `ajukan` tidak mengubah jadwal saat bentrok, dan tes Factory menolak kapasitas invalid. Keempatnya mengunci keputusan ambigu dan menjaga konsistensi objek.

## Kendala
Kesulitan utama ada pada validasi varargs `AsetFactory`: jumlah atribut yang kurang dapat menyebabkan `ArrayIndexOutOfBoundsException`, dan angka bukan numerik menyebabkan `NumberFormatException`. Saya mengatasinya dengan memeriksa jumlah atribut terlebih dahulu dan membungkus konversi angka dalam `try/catch` yang melempar `IllegalArgumentException` dengan pesan jelas. Kendala lain adalah checklist akhir panduan yang meminta seluruh aturan ambigu dijawab dan diuji; saya menambahkan sembilan tes di `AsumsiBisnisTest` sehingga total tes buatan saya menjadi 25.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (percakapan ini).
- Bagian yang dibantu AI: implementasi `AsetFactory.buat` beserta helper `butuhJumlah`, `angkaPositif`, dan `tingkatRisiko`; implementasi konstruktor serta method `hitung` di `LayananDenda`; penulisan `FabrikasiDanDendaTest.java` dan `AsumsiBisnisTest.java`; serta saran isi `docs/asumsi.md` A-01 sampai A-08, laporan, dan catatan ini.
- Prompt utama: "Implementasikan AsetFactory.buat dengan aturan atribut per JenisAset dan validasi IllegalArgumentException, LayananDenda yang menyuntikkan AturanDenda lewat konstruktor dan menolak null, lalu tulis tes buatan sendiri di folder mahasiswa/ minimal 8 tes."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menolak saran AI yang membuat `LayananDenda` memilih strategi default di dalam kelas, karena bertentangan dengan tujuan minggu ini (strategi harus disuntikkan). Saya juga memastikan pengecekan jumlah atribut dilakukan sebelum akses indeks agar tidak muncul `ArrayIndexOutOfBoundsException`.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan Factory (membuat objek) dan Strategy (memilih perilaku), serta bagaimana dependency injection lewat konstruktor membuat kelas lebih mudah diuji dengan strategi tiruan sederhana.
