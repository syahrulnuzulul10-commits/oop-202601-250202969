package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes buatan saya untuk AsetFactory (Factory) dan LayananDenda (Strategy), minggu 10. */
@Tag("week10")
class FabrikasiDanDendaTest {

    @Test
    void factoryRuangMembuatKapasitasValid() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-9", "Aula", "80");
        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(80);
    }

    @Test
    void factoryLaptopMenyimpanSpesifikasiDanInventaris() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-9", "Laptop", "i9/64GB", "INV-9");
        assertThat(a).isInstanceOf(Laptop.class);
        Laptop laptop = (Laptop) a;
        assertThat(laptop.getSpesifikasi()).isEqualTo("i9/64GB");
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-9");
    }

    @Test
    void factoryAlatLabMenerimaNamaEnum() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-9", "Mikroskop", "Lab Bio", "TINGGI");
        assertThat(a).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakKapasitasTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-3"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "abc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJenisNullDanJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X", "Y"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "L", "satu"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "A", "Lab"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMendelegasikanKeStrategi() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda((aset, hari) -> 42L).hitung(a, 3)).isEqualTo(42L);
        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 3)).isEqualTo(a.hitungDenda(3));
    }

    @Test
    void strategiProgresifLebihBeratDariFlat() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda(new DendaProgresif()).hitung(a, 30))
                .isGreaterThan(a.hitungDenda(30));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
