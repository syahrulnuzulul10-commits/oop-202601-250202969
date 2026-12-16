package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes milik saya untuk keputusan ambigu minggu 9 (docs/asumsi.md A-02 dan A-03):
 * - DIAJUKAN tidak dihitung dalam kuota (hanya DISETUJUI/DIPINJAM sesuai aturan pasti).
 * - DITOLAK dan DIBATALKAN tidak lagi menempati jadwal (tidak menyebabkan bentrok).
 */
@Tag("week9")
class KeputusanMinggu09Test {

    @Test
    void diajukanTidakDihitungDalamKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        var budi = peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("d" + i, budi, laptop("L-" + i), 8, 9);
            assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
            jadwal.tambah(p);
        }
        Peminjaman lagi = pinjam("lebih", budi, laptop("L-LEBIH"), 8, 9);
        assertThatCode(() -> jadwal.ajukan(lagi)).doesNotThrowAnyException();
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjaman p1 = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        p1.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(p1);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjaman p1 = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        p1.ubahStatus(StatusPeminjaman.DISETUJUI);
        p1.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(p1);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void disetujuiMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjaman p1 = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        p1.ubahStatus(StatusPeminjaman.DISETUJUI);
        jadwal.tambah(p1);
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }
}
