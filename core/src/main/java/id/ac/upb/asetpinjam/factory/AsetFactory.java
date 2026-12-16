package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.util.Locale;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }
        return switch (jenis) {
            case RUANG -> {
                butuhJumlah(atribut, 1, "RUANG");
                yield new Ruang(kode, nama, angkaPositif(atribut[0], "kapasitas"));
            }
            case LAPTOP -> {
                butuhJumlah(atribut, 2, "LAPTOP");
                yield new Laptop(kode, nama, atribut[0], atribut[1]);
            }
            case ALAT_LAB -> {
                butuhJumlah(atribut, 2, "ALAT_LAB");
                yield new AlatLab(kode, nama, atribut[0], tingkatRisiko(atribut[1]));
            }
        };
    }

    private static void butuhJumlah(String[] atribut, int jumlah, String jenis) {
        if (atribut.length != jumlah) {
            throw new IllegalArgumentException(
                    "Jenis " + jenis + " butuh " + jumlah + " atribut, tetapi diberikan " + atribut.length);
        }
    }

    private static int angkaPositif(String nilai, String namaAtribut) {
        try {
            int angka = Integer.parseInt(nilai);
            if (angka <= 0) {
                throw new IllegalArgumentException(namaAtribut + " harus lebih dari 0: " + nilai);
            }
            return angka;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaAtribut + " harus berupa angka: " + nilai, e);
        }
    }

    private static TingkatRisiko tingkatRisiko(String nama) {
        if (nama == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        try {
            return TingkatRisiko.valueOf(nama.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + nama, e);
        }
    }
}
