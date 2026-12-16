package id.ac.upb.asetpinjam.exception;

/** Minggu 9: jadwal peminjaman bentrok. Pesan menyebut aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    public PeminjamanBentrokException() {
        super("Jadwal peminjaman bentrok pada aset yang sama");
    }

    public PeminjamanBentrokException(String kodeAset) {
        super("Jadwal peminjaman bentrok pada aset " + kodeAset);
    }
}
