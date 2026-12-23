package model;

/**
 * Kontrak untuk objek yang memiliki nilai total yang harus dibayar.
 */
public interface DapatDibayar {
    /**
     * Menghitung total pembayaran.
     *
     * @return total yang harus dibayar
     */
    double hitungTotalBayar();
}
