# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Minggu ini saya mendesain pesan untuk tiga exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`), mengimplementasikan `Peminjaman.ubahStatus` agar hanya mengizinkan perpindahan status yang sah, dan melengkapi `JadwalPeminjaman.ajukan` untuk memeriksa bentrok serta kuota laptop sebelum menambahkan peminjaman. Saya juga memutuskan dua aturan ambigu minggu 9 (status DIAJUKAN dalam kuota, dan DITOLAK/DIBATALKAN terhadap jadwal), mencatatnya di `docs/asumsi.md`, dan menulis tesnya di `mahasiswa/KeputusanMinggu09Test.java`.

## Keputusan desain
- **Perpindahan status**: `ubahStatus` memeriksa kecocokan `(asal, tujuan)` melalui method `perpindahanSah` menggunakan `switch` pada status asal, sesuai tabel di `docs/aturan-bisnis.md` nomor 6. Jika `baru == null` atau perpindahan tidak sah, `StatusTidakSahException` dilempar sebelum status diubah sehingga status asli tetap.
- **Pesan exception**: konstruktor menerima data yang relevan agar pesan jelas — kode aset untuk bentrok, id peminjam dan angka kuota untuk kuota habis, serta status asal dan tujuan untuk perpindahan tidak sah.
- **Urutan pemeriksaan `ajukan`**: tolak `null` dengan `IllegalArgumentException`, lalu cek bentrok, lalu kuota, baru `tambah`. Jika salah satu gagal, `daftar` tidak berubah.
- **DIAJUKAN dan kuota (A-07)**: DIAJUKAN tidak dihitung dalam kuota; hanya DISETUJUI dan DIPINJAM yang dihitung, mengikuti aturan pasti nomor 5.
- **DITOLAK/DIBATALKAN dan jadwal (A-07)**: kedua status tersebut tidak lagi menempati jadwal, sehingga `bentrok` melewatinya. Alasan: permintaan sudah tidak berlaku sehingga aset bebas dipinjam kembali.

## Kendala
Bagian tersulit adalah memastikan keadaan objek tetap konsisten saat kegagalan: `ubahStatus` harus melempar exception tanpa mengubah status, dan `ajukan` tidak boleh menambah peminjaman jika pemeriksaan gagal. Saya mengatasinya dengan selalu melakukan semua validasi sebelum mutasi. Menentukan apakah DITOLAK/DIBATALKAN menempati jadwal juga ambigu, sehingga saya memutuskan sendiri dan mendokumentasikannya di `docs/asumsi.md`.

## Penggunaan AI
- Alat yang dipakai: AI coding assistant (percakapan ini).
- Bagian yang dibantu AI: perumusan pesan dan konstruktor tiga exception domain, implementasi `Peminjaman.ubahStatus` beserta `perpindahanSah`, implementasi `JadwalPeminjaman.ajukan` beserta `laptopAktif`, penulisan tes `KeputusanMinggu09Test.java`, serta saran isi catatan dan entri `docs/asumsi.md` A-07.
- Prompt utama: "Implementasikan minggu 9: pesan exception domain, Peminjaman.ubahStatus sesuai docs/aturan-bisnis.md, dan JadwalPeminjaman.ajukan yang memeriksa bentrok lalu kuota laptop DISETUJUI/DIPINJAM, dengan keputusan DIAJUKAN tidak dihitung kuota dan DITOLAK/DIBATALKAN tidak menempati jadwal."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya mempertahankan pemeriksaan bentrok lebih dulu sebelum kuota sesuai urutan pada Javadoc, dan memastikan pesan exception menyebut data yang diminta tes (kode aset, id peminjaman, angka kuota, status asal/tujuan) tanpa kata "TODO". Setelah membaca `docs/panduan/04-...md`, saya mengubah `ubahStatus(null)` dari `IllegalArgumentException` menjadi `StatusTidakSahException` dan menambah pemeriksaan `ajukan(null)` yang semula terlewat; keduanya saya kunci dengan tes di `AsumsiBisnisTest`.
- Satu hal yang saya pahami lebih baik sekarang: Pentingnya validasi sebelum mutasi agar objek tetap konsisten saat exception terjadi, serta bagaimana `switch` expression dapat menggambarkan tabel perpindahan status dengan ringkas dan aman karena semua kemungkinan enum tertangani.
