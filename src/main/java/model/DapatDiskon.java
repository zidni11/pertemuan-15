package model;

/**
 * Kontrak untuk objek yang dapat menerima diskon.
 */
public interface DapatDiskon {
    /** Batas bawah persen diskon. */
    double PERSEN_MIN = 0;
    /** Batas atas persen diskon. */
    double PERSEN_MAKS = 100;

    /**
     * Menghitung nominal potongan diskon.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return nominal potongan harga
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    double hitungDiskon(double persenDiskon);

    /**
     * Menghitung harga akhir setelah diskon.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return harga setelah dipotong diskon
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    double hitungHargaSetelahDiskon(double persenDiskon);

    /**
     * Memvalidasi nilai persen diskon.
     *
     * @param persenDiskon persen diskon yang akan divalidasi
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    static void validasiPersenDiskon(double persenDiskon) {
        if (Double.isNaN(persenDiskon) || persenDiskon < PERSEN_MIN || persenDiskon > PERSEN_MAKS) {
            throw new IllegalArgumentException("Persen diskon harus di antara 0 dan 100");
        }
    }
}
