package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Dua rentang waktu tumpang tindih jika masing-masing mulai sebelum yang lain selesai.
     * Batas waktu (selesai sama dengan mulai) TIDAK dianggap bentrok: keputusan ini dicatat
     * di docs/asumsi.md (A-01) dan diuji di mahasiswa/BatasBentrokTest.java.
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman existing : daftar) {
            if (existing.getStatus() == StatusPeminjaman.DITOLAK
                    || existing.getStatus() == StatusPeminjaman.DIBATALKAN) {
                continue; // DITOLAK/DIBATALKAN tidak lagi menempati jadwal (docs/asumsi.md A-07)
            }
            if (!baru.getAset().getKode().equals(existing.getAset().getKode())) {
                continue; // bentrok hanya untuk aset yang sama
            }
            if (baru.getMulai().isBefore(existing.getSelesai())
                    && baru.getSelesai().isAfter(existing.getMulai())) {
                return true;
            }
        }
        return false;
    }

    /** semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
        return daftar.stream()
                .sorted(Comparator.comparing(Peminjaman::getMulai))
                .toList();
    }

    /** peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        return daftar.stream()
                .collect(Collectors.groupingBy(p -> p.getAset().getKode()));
    }

    /** hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Periksa lalu tambahkan.
     * Bentrok: {@link PeminjamanBentrokException}. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: {@link KuotaHabisException}.
     * Jadwal tidak berubah bila salah satu pemeriksaan gagal.
     */
    public void ajukan(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP
                && laptopAktif(baru.getPeminjam().id()) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        tambah(baru);
    }

    /** Jumlah laptop yang sedang aktif (DISETUJUI atau DIPINJAM) milik peminjam tertentu. */
    private long laptopAktif(String idPeminjam) {
        return daftar.stream()
                .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}
