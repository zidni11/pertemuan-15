package model;

import java.util.Locale;
import java.util.Objects;

/**
 * Produk yang harga jualnya dapat dihitung ulang setelah diskon.
 */
public class Produk implements DapatDiskon {
    private static final String LOCALE_ID = "id-ID";

    private final String kodeProduk;
    private final String namaProduk;
    private final double harga;

    /**
     * Membuat produk dengan kode, nama, dan harga awal.
     *
     * @param kodeProduk kode unik produk, tidak boleh kosong
     * @param namaProduk nama produk, tidak boleh kosong
     * @param harga harga awal produk, tidak boleh negatif
     * @throws IllegalArgumentException jika data produk tidak valid
     */
    public Produk(String kodeProduk, String namaProduk, double harga) {
        if (kodeProduk == null || kodeProduk.isBlank()) {
            throw new IllegalArgumentException("Kode produk tidak boleh kosong");
        }
        if (namaProduk == null || namaProduk.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        }
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.harga = harga;
    }

    /**
     * Mengambil kode produk.
     *
     * @return kode produk
     */
    public String getKodeProduk() {
        return kodeProduk;
    }

    /**
     * Mengambil nama produk.
     *
     * @return nama produk
     */
    public String getNamaProduk() {
        return namaProduk;
    }

    /**
     * Mengambil harga produk sebelum diskon.
     *
     * @return harga produk
     */
    public double getHarga() {
        return harga;
    }

    /**
     * Menghitung nominal potongan diskon berdasarkan harga produk.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return nominal potongan harga
     */
    @Override
    public double hitungDiskon(double persenDiskon) {
        DapatDiskon.validasiPersenDiskon(persenDiskon);
        return harga * persenDiskon / DapatDiskon.PERSEN_MAKS;
    }

    /**
     * Menghitung harga produk setelah dipotong diskon.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return harga setelah diskon
     */
    @Override
    public double hitungHargaSetelahDiskon(double persenDiskon) {
        return harga - hitungDiskon(persenDiskon);
    }

    // Override toString() untuk menampilkan informasi objek secara rapi
    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag(LOCALE_ID),
                "Produk[Kode: %s | Nama: %s | Harga: Rp %,.0f]",
                kodeProduk, namaProduk, harga);
    }

    // Override equals() untuk membandingkan kesamaan dua objek Produk berdasarkan kodeProduk
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Produk)) {
            return false;
        }
        Produk produkLain = (Produk) obj;
        return Objects.equals(this.kodeProduk, produkLain.kodeProduk);
    }

    // Praktik terbaik di Java: selalu override hashCode() saat meng-override equals()
    @Override
    public int hashCode() {
        return Objects.hash(kodeProduk);
    }
}
