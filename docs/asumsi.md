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

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
