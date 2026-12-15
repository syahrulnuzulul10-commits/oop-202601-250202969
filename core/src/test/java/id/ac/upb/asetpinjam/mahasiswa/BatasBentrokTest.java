package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes milik saya untuk keputusan batas waktu bentrok (docs/asumsi.md entri A-01).
 *
 * <p>Keputusan saya: peminjaman yang selesai tepat saat peminjaman lain mulai pada aset yang sama
 * TIDAK dianggap bentrok (aset bisa diserahkan langsung tanpa tumpang tindih).
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void mulaiSamaDenganSelesaiLainTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 11, 13));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void satuMenitSebelumSelesaiMasihBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 11);
        assertThat(jadwal.bentrok(baru)).isTrue();
    }

    @Test
    void batasWaktuAsetBerbedaTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        jadwal.tambah(pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-2"), 11, 13);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}
