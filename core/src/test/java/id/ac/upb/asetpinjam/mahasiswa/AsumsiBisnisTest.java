package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes pembuktian untuk setiap keputusan di docs/asumsi.md (A-01 sampai A-08). */
@Tag("week10")
class AsumsiBisnisTest {

    @Test
    void pembulatanSebagianHariDibulatkanKeAtas() {
        Ruang ruang = new Ruang("R-1", "Aula", 10);
        DendaFlat flat = new DendaFlat();
        long tarif = Varian.aktif().dendaPerHari;
        assertThat(flat.hitung(ruang, 1)).isEqualTo(tarif);       // 1 menit -> 1 hari
        assertThat(flat.hitung(ruang, 2)).isEqualTo(2 * tarif);   // 25 jam -> 2 hari
    }

    @Test
    void asetSamaDuaSlotSehariDiperbolehkan() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        var p = peminjam("P1");
        jadwal.ajukan(pinjam("1", p, ruang("R-1"), 9, 11));
        jadwal.ajukan(pinjam("2", p, ruang("R-1"), 13, 15));
        assertThat(jadwal.semuaUrutMulai()).extracting(Peminjaman::getId).containsExactly("1", "2");
    }

    @Test
    void kondisiRusakBeratMenolakPeminjaman() {
        Ruang ruang = new Ruang("R-1", "Aula", 10);
        assertThat(ruang.bisaDipinjam()).isTrue();
        ruang.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(ruang.bisaDipinjam()).isFalse();
    }

    @Test
    void asetTidakTersediaMenolakPeminjaman() {
        Ruang ruang = new Ruang("R-1", "Aula", 10);
        ruang.setStatus(StatusAset.RUSAK);
        assertThat(ruang.bisaDipinjam()).isFalse();
        ruang.setStatus(StatusAset.TERSEDIA);
        ruang.setKondisi(Kondisi.RUSAK_RINGAN);
        assertThat(ruang.bisaDipinjam()).isTrue();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        Peminjaman p = pinjam("x", peminjam("P1"), ruang("R-1"), 9, 11);
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void ubahStatusNullMelemparStatusTidakSahException() {
        Peminjaman p = pinjam("x", peminjam("P1"), ruang("R-1"), 9, 11);
        assertThatThrownBy(() -> p.ubahStatus(null)).isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void ajukanNullMelemparIllegalArgumentException() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        assertThatThrownBy(() -> jadwal.ajukan(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(jadwal.semuaUrutMulai()).isEmpty();
    }

    @Test
    void factoryDendaCocokDenganVarian() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-V", "Aula", "10");
        assertThat(a.hitungDenda(3)).isEqualTo(3L * Varian.aktif().dendaPerHari);
    }

    @Test
    void factoryMenerimaTingkatRisikoHurufKecil() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "  tinggi  ");
        assertThat(a).isInstanceOf(id.ac.upb.asetpinjam.model.AlatLab.class);
        assertThat(((id.ac.upb.asetpinjam.model.AlatLab) a).getTingkatRisiko())
                .isEqualTo(id.ac.upb.asetpinjam.model.TingkatRisiko.TINGGI);
    }
}
