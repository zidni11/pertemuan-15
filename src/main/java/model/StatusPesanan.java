package model;

import java.io.Serializable;

/**
 * Status perjalanan sebuah pesanan/transaksi.
 */
public enum StatusPesanan implements Serializable {
    /** Pesanan baru dibuat. */
    BARU("Pesanan baru dibuat"),
    /** Pesanan sudah dibayar. */
    DIBAYAR("Pesanan sudah dibayar"),
    /** Pesanan sedang dikirim. */
    DIKIRIM("Pesanan sedang dikirim"),
    /** Pesanan sudah selesai. */
    SELESAI("Pesanan sudah selesai");

    private final String keterangan;

    StatusPesanan(String keterangan) {
        this.keterangan = keterangan;
    }

    /**
     * Mengambil keterangan status dalam bentuk teks.
     *
     * @return keterangan status
     */
    public String getKeterangan() {
        return keterangan;
    }

    /**
     * Menentukan status berikutnya dalam alur pesanan.
     *
     * @return status berikutnya, atau SELESAI jika sudah final
     */
    public StatusPesanan berikutnya() {
        switch (this) {
            case BARU:
                return DIBAYAR;
            case DIBAYAR:
                return DIKIRIM;
            case DIKIRIM:
                return SELESAI;
            default:
                return SELESAI;
        }
    }
}
