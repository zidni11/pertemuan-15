package exception;

import java.io.IOException;

/**
 * Exception checked untuk kegagalan operasi penyimpanan atau pembacaan data.
 *
 * <p>Kelas ini mewarisi {@link IOException} agar tetap kompatibel dengan
 * penanganan input/output standar, sekaligus memberi konteks domain yang lebih
 * spesifik ketika berkas rusak atau gagal ditulis.</p>
 */
public class PenyimpananException extends IOException {
    private static final long serialVersionUID = 1L;

    /**
     * Membuat exception dengan pesan kesalahan.
     *
     * @param pesan penjelasan kegagalan penyimpanan
     */
    public PenyimpananException(String pesan) {
        super(pesan);
    }

    /**
     * Membuat exception dengan pesan dan penyebab kegagalan.
     *
     * @param pesan penjelasan kegagalan penyimpanan
     * @param penyebab exception asli yang menyebabkan kegagalan
     */
    public PenyimpananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
