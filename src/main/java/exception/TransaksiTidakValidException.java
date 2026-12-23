package exception;

/**
 * Exception checked untuk pelanggaran aturan bisnis transaksi.
 */
public class TransaksiTidakValidException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan kesalahan.
     *
     * @param pesan penjelasan pelanggaran aturan bisnis
     */
    public TransaksiTidakValidException(String pesan) {
        super(pesan);
    }
}
