package model;

import exception.TransaksiTidakValidException;
import java.io.Serializable;
import java.util.Locale;

/**
 * Kelas abstrak dasar untuk seluruh metode pembayaran.
 *
 * <p>Menyimpan data umum transaksi, mengelola status pesanan, dan menjadi
 * titik penerapan template method {@link #proses()} serta polimorfisme
 * melalui {@link #hitungBiaya()} dan {@link #hitungTotalBayar()}.</p>
 */
public abstract class Pembayaran implements DapatDibayar, Serializable {
    private static final long serialVersionUID = 1L;

    /** Garis pemisah yang dipakai pada keluaran transaksi. */
    public static final String GARIS_PEMISAH = "-----------------------------------";

    /** Batas nominal maksimal yang dianggap wajar untuk satu transaksi. */
    public static final double BATAS_MAKSIMAL_TRANSAKSI = 1_000_000_000.0;

    private static final String LOCALE_ID = "id-ID";
    private static final String PESAN_NOMOR_KOSONG = "Nomor transaksi tidak boleh kosong";
    private static final String PESAN_JUMLAH_NEGATIF = "Jumlah tidak boleh negatif";
    private static final String PESAN_BATAS_MAKSIMAL = "Jumlah transaksi melebihi batas maksimal ";
    private static final String PESAN_STATUS_SELESAI =
            "Status pesanan sudah SELESAI dan tidak dapat dimajukan lagi";

    private static int jumlahTransaksi = 0;

    /** Nomor transaksi yang bersifat tetap sejak objek dibuat. */
    protected final String nomor;
    /** Nominal transaksi yang bersifat tetap sejak objek dibuat. */
    protected final double jumlah;
    /** Status pesanan saat ini, diawali dari {@link StatusPesanan#BARU}. */
    private StatusPesanan status = StatusPesanan.BARU;

    /**
     * Membuat transaksi dasar dengan nomor dan nominal tertentu.
     *
     * @param nomor nomor unik transaksi, tidak boleh kosong
     * @param jumlah nominal transaksi, tidak boleh negatif
     * @throws IllegalArgumentException jika nomor kosong atau nominal negatif
     */
    public Pembayaran(String nomor, double jumlah) {
        if (nomor == null || nomor.isBlank()) {
            throw new IllegalArgumentException(PESAN_NOMOR_KOSONG);
        }
        if (jumlah < 0) {
            throw new IllegalArgumentException(PESAN_JUMLAH_NEGATIF);
        }
        this.nomor = nomor;
        this.jumlah = jumlah;
        jumlahTransaksi++;
    }

    /**
     * Mengambil jumlah objek transaksi yang telah dibuat.
     *
     * @return jumlah transaksi yang dibuat sejak program berjalan
     */
    public static int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    /**
     * Mengambil nomor transaksi.
     *
     * @return nomor transaksi
     */
    public String getNomor() {
        return nomor;
    }

    /**
     * Mengambil nominal transaksi sebelum biaya tambahan.
     *
     * @return nominal transaksi
     */
    public double getJumlah() {
        return jumlah;
    }

    /**
     * Mengambil status pesanan saat ini.
     *
     * @return status pesanan
     */
    public StatusPesanan getStatus() {
        return status;
    }

    /**
     * Memvalidasi aturan bisnis nominal transaksi.
     *
     * @throws TransaksiTidakValidException jika nominal tidak wajar atau melebihi batas
     */
    public void validasiTransaksi() throws TransaksiTidakValidException {
        if (!Double.isFinite(jumlah) || jumlah > BATAS_MAKSIMAL_TRANSAKSI) {
            throw new TransaksiTidakValidException(
                    PESAN_BATAS_MAKSIMAL + formatRupiah(BATAS_MAKSIMAL_TRANSAKSI));
        }
    }

    /**
     * Memajukan status pesanan ke tahap berikutnya.
     *
     * @return status pesanan setelah dimajukan
     * @throws TransaksiTidakValidException jika status sudah SELESAI
     */
    public StatusPesanan majukanStatus() throws TransaksiTidakValidException {
        if (status == StatusPesanan.SELESAI) {
            throw new TransaksiTidakValidException(PESAN_STATUS_SELESAI);
        }
        status = status.berikutnya();
        return status;
    }

    /**
     * Menghitung total pembayaran dari jumlah transaksi dan biaya tambahan.
     * Biaya bertipe long dilebarkan secara eksplisit ke double agar hasilnya
     * konsisten dengan tipe kembalian double.
     *
     * @return total yang harus dibayar
     */
    @Override
    public double hitungTotalBayar() {
        final long biaya = hitungBiaya();
        return jumlah + (double) biaya;
    }

    /**
     * Menghitung biaya tambahan sesuai jenis pembayaran.
     *
     * @return biaya tambahan dalam rupiah
     */
    public abstract long hitungBiaya();

    /**
     * Menyusun keterangan tambahan yang ditampilkan pada detail transaksi.
     *
     * @return keterangan detail transaksi
     */
    protected String detailPembayaran() {
        return "-";
    }

    /**
     * Menampilkan detail transaksi menggunakan template method. Subclass hanya
     * perlu mengimplementasikan {@link #hitungBiaya()} dan
     * {@link #detailPembayaran()}.
     */
    public final void proses() {
        final long biaya = hitungBiaya();
        final double total = jumlah + (double) biaya;

        System.out.println(">> DETAIL TRANSAKSI");
        System.out.println(GARIS_PEMISAH);
        System.out.println("Nomor Transaksi : " + nomor);
        System.out.println("Jumlah          : " + formatRupiah(jumlah));
        System.out.println("Biaya           : " + formatRupiah(biaya));
        System.out.println("Total           : " + formatRupiah(total));
        System.out.println("Status          : " + status.getKeterangan());
        System.out.println("Detail          : " + detailPembayaran());
    }

    /**
     * Memformat nilai numerik menjadi teks rupiah berlocale Indonesia.
     *
     * @param nilai nilai yang akan diformat
     * @return teks rupiah, misalnya {@code Rp 150.000}
     */
    public static String formatRupiah(double nilai) {
        return "Rp " + String.format(Locale.forLanguageTag(LOCALE_ID), "%,.0f", nilai);
    }
}
