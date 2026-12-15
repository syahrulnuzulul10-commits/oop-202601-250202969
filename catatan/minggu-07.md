# Catatan Minggu 07: Koleksi (List, Map, Set)

## Yang saya kerjakan
Minggu ini saya menyelesaikan empat metode di `JadwalPeminjaman`: `bentrok` untuk mendeteksi bentrok jadwal pada aset yang sama, `semuaUrutMulai` untuk mengurutkan semua peminjaman menurut waktu mulai menggunakan Comparator, `perAset` untuk mengelompokkan peminjaman menurut kode aset ke dalam Map, dan `hapus` untuk menghapus peminjaman berdasarkan id. Saya juga menulis tes batas waktu bentrok sendiri di `mahasiswa/BatasBentrokTest.java` dan mencatat keputusan batas waktu di `docs/asumsi.md`.

## Keputusan desain
- **Struktur data internal**: Saya mempertahankan `List<Peminjaman> daftar` saja, tanpa menambah Map atau Set internal. Alasan: operasi saat ini (cek bentrok, urutkan, kelompokkan, hapus) skala kecil dan cukup diatasi dengan List; menambah Map internal akan menimbulkan beban menjaga sinkronisasi antara List dan Map setiap kali `tambah` atau `hapus` dipanggil, sementara manfaatnya belum terasa pada tahap ini. `perAset` membuat Map baru dari List saat dipanggil, jadi internal tetap konsisten.
- **Batas waktu bentrok**: Saya memutuskan bahwa peminjaman yang selesai tepat saat yang lain mulai pada aset yang sama TIDAK bentrok (09:00-11:00 dan 11:00-13:00 tidak bentrok). Alasan: aset dapat diserahkan langsung tanpa tumpang tindih. Ini dicatat di `docs/asumsi.md` entri A-01 dan dibuktikan dengan tes di `mahasiswa/BatasBentrokTest.java`.
- **Comparator**: `semuaUrutMulai` menggunakan `Comparator.comparing(Peminjaman::getMulai)` dan mengembalikan salinan yang terurut (tidak mengubah daftar internal).

## Kendala
Menentukan perilaku di batas waktu adalah keputusan ambigu yang harus saya ambil sendiri karena dosen sengaja tidak menentukan. Saya mengatasi dengan menuliskan asumsi dan tesnya sendiri sebelum menentukan implementasi, agar implementasi konsisten dengan asumsi.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (percakapan ini).
- Bagian yang dibantu AI: merumuskan implementasi `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus` di `JadwalPeminjaman.java`, menyusun `BatasBentrokTest.java`, serta menyarankan isi `catatan/minggu-07.md` dan entri `docs/asumsi.md`.
- Prompt utama: "Implementasikan metode bentrok, semuaUrutMulai, perAset, dan hapus di JadwalPeminjaman sesuai aturan minggu 7, dengan batas waktu selesai==mulai tidak dianggap bentrok, gunakan Comparator, dan jangan ubah metode tambah maupun ajukan."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menolak saran AI yang menambahkan Map internal untuk mempercepat `perAset`, karena menurut saya menambah kompleksitas sinkronisasi tanpa manfaat yang nyata pada skala ini. Saya juga menyesuaikan nama variabel dan komentar agar jelas dalam bahasa Indonesia dan konsisten dengan gaya kode yang ada.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan antara mengurutkan dan mengembalikan salinan baru versus mengubah daftar internal, dan mengapa `removeIf` cocok untuk `hapus` karena langsung mengembalikan boolean apakah ada yang terhapus.
