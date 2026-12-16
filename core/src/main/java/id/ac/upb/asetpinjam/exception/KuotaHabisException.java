package id.ac.upb.asetpinjam.exception;

/** Minggu 9: kuota peminjaman peminjam sudah habis. Pesan menyebut peminjam dan kuotanya. */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException() {
        super("Kuota peminjaman laptop peminjam sudah habis");
    }

    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Kuota peminjaman laptop habis untuk peminjam " + idPeminjam
                + " (kuota " + kuota + " laptop)");
    }
}
