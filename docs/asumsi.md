# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab.

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Selesai tepat sama dengan mulai lain dianggap tidak tumpang tindih.
- Alasan: Pada batas waktu, peminjaman pertama sudah selesai saat peminjaman kedua memulai, sehingga aset dapat diserahkan langsung tanpa overlap.
- Dampak ke kode: `JadwalPeminjaman.bentrok` memakai `isBefore` dan `isAfter` (keduanya ketat), sehingga kasus `mulai == selesaiLain` atau `selesai == mulaiLain` menghasilkan false.
- Tes yang membuktikan: `mahasiswa/BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok` dan `mulaiSamaDenganSelesaiLainTidakBentrok`.

## A-02: pembulatan keterlambatan sebagian hari
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Sistem hanya mengenal hari bulat pada `hitungDenda`.)
- Keputusan: Dibulatkan ke atas ke hari berikutnya: 1 menit = 1 hari, 25 jam = 2 hari. Denda = `hitungDenda(jumlahHari)`.
- Alasan: Denda dikenakan per hari mulai, jadi keterlambatan sedikit pun sudah memakai satu hari; 25 jam melewati satu hari penuh sehingga menjadi dua hari.
- Dampak ke kode: `Aset.hitungDenda(int)` tetap menerima hari bulat; konversi menit/jam menjadi tanggung jawab pemanggil. `DendaFlat.hitung` memakai `aset.hitungDenda(hari)`.
- Tes yang membuktikan: `mahasiswa/AsumsiBisnisTest.pembulatanSebagianHariDibulatkanKeAtas`.

## A-03: pinjam aset yang sama dua kali sehari
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama kedua slot waktu tidak tumpang tindih.
- Alasan: Aturan bentrok hanya didasarkan pada kode aset dan rentang waktu (aturan pasti nomor 4), bukan pada identitas peminjam atau tanggal.
- Dampak ke kode: `JadwalPeminjaman.bentrok` dan `ajukan` tidak menambah pemeriksaan peminjam untuk aset non-laptop.
- Tes yang membuktikan: `mahasiswa/AsumsiBisnisTest.asetSamaDuaSlotSehariDiperbolehkan`.

## A-04: kondisi aset lebih buruk tanpa saksi
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Peminjam yang mengembalikan menanggung biaya perbaikan; petugas mencatat kondisi akhir sebagai `RUSAK_RINGAN` atau `RUSAK_BERAT`.
- Alasan: Peminjam sedang menguasai aset saat kondisi berubah, sehingga beban pembuktian berada padanya bila tidak ada saksi.
- Dampak ke kode: `Aset.setKondisi` menyimpan kondisi akhir. Belum ada kelas biaya perbaikan, jadi keputusan ini baru tercatat untuk alur serah terima.
- Tes yang membuktikan: `mahasiswa/AsumsiBisnisTest.kondisiRusakBeratMenolakPeminjaman`.

## A-05: pengajuan disetujui sebelum aset rusak
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: Pengajuan tetap `DISETUJUI`, tetapi serah terima ditolak karena `bisaDipinjam()` bernilai false.
- Alasan: Status peminjaman dan kondisi aset adalah dua dimensi berbeda; perubahan kondisi aset tidak membatalkan status peminjaman secara otomatis.
- Dampak ke kode: `Aset.setKondisi` dan `Aset.bisaDipinjam`. `JadwalPeminjaman.ajukan` belum memeriksa `bisaDipinjam()` sesuai kontrak dosen.
- Tes yang membuktikan: `mahasiswa/AsumsiBisnisTest.asetTidakTersediaMenolakPeminjaman`.

## A-06: pembatalan mendadak / DIAJUKAN langsung DIBATALKAN
- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah `DIAJUKAN` langsung `DIBATALKAN`?
- Keputusan: Tidak ada sanksi otomatis, dan `DIAJUKAN` tidak boleh langsung `DIBATALKAN`; harus `DISETUJUI` dulu lalu `DIBATALKAN`.
- Alasan: Aturan pasti nomor 6 hanya mengizinkan `DIAJUKAN -> DISETUJUI/DITOLAK`. Sanksi pembatalan belum diatur sistem sehingga tidak ditambahkan.
- Dampak ke kode: `Peminjaman.perpindahanSah` tetap menolak `DIAJUKAN -> DIBATALKAN`.
- Tes yang membuktikan: `mahasiswa/AsumsiBisnisTest.diajukanTidakBisaLangsungDibatalkan`.

## A-07: DITOLAK/DIBATALKAN di jadwal dan DIAJUKAN dalam kuota
- Pertanyaan: Apakah peminjaman berstatus `DITOLAK` atau `DIBATALKAN` masih menempati jadwal? Apakah `DIAJUKAN` dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal. `DIAJUKAN` tidak dihitung dalam kuota; hanya `DISETUJUI` dan `DIPINJAM` yang dihitung.
- Alasan: Kedua status tersebut berarti permintaan sudah tidak berlaku, sehingga aset bebas dipinjam kembali. Aturan pasti nomor 5 juga membatasi kuota pada status aktif `DISETUJUI`/`DIPINJAM`.
- Dampak ke kode: `JadwalPeminjaman.bentrok` melewati entri `DITOLAK`/`DIBATALKAN`; `laptopAktif` hanya menghitung `DISETUJUI`/`DIPINJAM`.
- Tes yang membuktikan: `mahasiswa/KeputusanMinggu09Test.diajukanTidakDihitungDalamKuota`, `ditolakTidakMenempatiJadwal`, dan `dibatalkanTidakMenempatiJadwal`.

## A-08: rumus denda progresif
- Pertanyaan: Bagaimana denda progresif dihitung agar makin lama terlambat makin berat, tetapi tidak pernah lebih murah dari denda flat?
- Keputusan: `denda = dendaFlat(hari) * (20 + hari) / 20` untuk hari > 0, dan 0 untuk hari <= 0.
- Alasan: Faktor `(20 + hari)/20` selalu >= 1 sehingga tidak pernah lebih murah dari flat, dan naik bersama hari sehingga denda tidak pernah turun. Pembagian integer membulatkan ke bawah agar hasil tetap `long`.
- Dampak ke kode: `DendaProgresif.hitung` dan `LayananDenda` yang menyuntikkan strategi tersebut.
- Tes yang membuktikan: `mahasiswa/FabrikasiDanDendaTest.strategiProgresifLebihBeratDariFlat` dan `Minggu10PatternTest.layananDendaMemakaiStrategiYangDisuntikkan`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: format error API, perubahan skema database, dan seterusnya.
