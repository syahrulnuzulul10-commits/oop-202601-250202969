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

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Selesai tepat sama dengan mulai lain dianggap tidak tumpang tindih.
- Alasan: Pada batas waktu, peminjaman pertama sudah selesai saat peminjaman kedua memulai, sehingga aset dapat diserahkan langsung tanpa overlap. Ini adalah keputusan saya, bukan aturan yang dipaksa dosen.
- Dampak ke kode: `JadwalPeminjaman.bentrok` menggunakan `isBefore` dan `isAfter` (keduanya ketat), sehingga kasus `mulai == selesaiLain` atau `selesai == mulaiLain` menghasilkan false.
- Tes yang membuktikan: `mahasiswa/BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok` dan `mulaiSamaDenganSelesaiLainTidakBentrok`.

## A-02: apakah DIAJUKAN dihitung dalam kuota?
- Pertanyaan: Apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: Tidak. Kuota hanya menghitung peminjaman laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama.
- Alasan: Aturan pasti nomor 5 di `docs/aturan-bisnis.md` sudah menyebut status aktif hanya DISETUJUI atau DIPINJAM; DIAJUKAN belum tentu disetujui sehingga belum mengikat kuota.
- Dampak ke kode: `JadwalPeminjaman.laptopAktif` hanya memfilter status `DISETUJUI` dan `DIPINJAM`.
- Tes yang membuktikan: `mahasiswa/KeputusanMinggu09Test.diajukanTidakDihitungDalamKuota`.

## A-03: apakah DITOLAK/DIBATALKAN masih menempati jadwal?
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal (menyebabkan bentrok)?
- Keputusan: Tidak. Peminjaman DITOLAK dan DIBATALKAN diabaikan saat memeriksa bentrok.
- Alasan: Kedua status itu berarti permintaan sudah tidak berlaku, sehingga aset pada rentang waktu tersebut bebas dipinjam lagi.
- Dampak ke kode: `JadwalPeminjaman.bentrok` melewati (`continue`) entri berstatus `DITOLAK` atau `DIBATALKAN`; `ajukan` ikut memakai `bentrok` yang sama.
- Tes yang membuktikan: `mahasiswa/KeputusanMinggu09Test.ditolakTidakMenempatiJadwal` dan `dibatalkanTidakMenempatiJadwal`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
