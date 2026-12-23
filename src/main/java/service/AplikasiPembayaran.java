package service;

import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import model.COD;
import model.EWallet;
import model.Pembayaran;
import model.Produk;
import model.StatusPesanan;
import model.Transfer;
import repository.RiwayatTransaksi;

/**
 * Layanan state aplikasi pembayaran yang mengelola daftar transaksi, daftar
 * produk sesi, dan integrasi persistensi riwayat.
 *
 * <p>Kelas ini tidak membaca input maupun mencetak keluaran. Seluruh operasi
 * domain dikembalikan ke pemanggil agar mudah diuji dan dipakai oleh lapisan
 * konsol.</p>
 */
public class AplikasiPembayaran {
    private static final String PESAN_RIWAYAT_NULL = "Riwayat transaksi tidak boleh null";
    private static final String PESAN_NOMINAL_POSITIF = "Jumlah harus lebih besar dari 0";
    private static final String PESAN_NOMOR_DUPLIKAT = "Nomor transaksi sudah digunakan: ";
    private static final String PESAN_KODE_DUPLIKAT = "Kode produk sudah digunakan: ";
    private static final String PESAN_TRANSAKSI_TIDAK_DITEMUKAN =
            "Transaksi tidak ditemukan: ";
    private static final String PESAN_HARGA_TIDAK_VALID = "Harga produk tidak valid";

    private final RiwayatTransaksi riwayat;
    private final List<Pembayaran> daftarTransaksi = new ArrayList<>();
    private final List<Produk> daftarProduk = new ArrayList<>();
    private boolean dirty;

    /**
     * Membuat layanan aplikasi dengan repositori riwayat tertentu.
     *
     * @param riwayat repositori riwayat transaksi
     * @throws IllegalArgumentException jika repositori bernilai null
     */
    public AplikasiPembayaran(RiwayatTransaksi riwayat) {
        if (riwayat == null) {
            throw new IllegalArgumentException(PESAN_RIWAYAT_NULL);
        }
        this.riwayat = riwayat;
    }

    /**
     * Mengambil salinan daftar transaksi yang saat ini berada di memori.
     *
     * @return daftar transaksi yang tidak dapat diubah
     */
    public List<Pembayaran> getTransaksi() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTransaksi));
    }

    /**
     * Mengambil salinan daftar produk sesi yang tidak dipersistensi.
     *
     * @return daftar produk yang tidak dapat diubah
     */
    public List<Produk> getProduk() {
        return Collections.unmodifiableList(new ArrayList<>(daftarProduk));
    }

    /**
     * Mengetahui apakah ada perubahan transaksi yang belum tersimpan.
     *
     * @return {@code true} jika ada perubahan belum tersimpan
     */
    public boolean adaPerubahanBelumTersimpan() {
        return dirty;
    }

    /**
     * Menambahkan transaksi transfer bank baru.
     *
     * @param nomor nomor transaksi unik
     * @param jumlah nominal transfer
     * @param bank nama bank tujuan
     * @return transaksi yang berhasil ditambahkan
     * @throws TransaksiTidakValidException jika nominal melanggar batas bisnis
     * @throws IllegalArgumentException jika data transaksi tidak valid atau duplikat
     */
    public Pembayaran tambahTransfer(String nomor, double jumlah, String bank)
            throws TransaksiTidakValidException {
        return tambahTransaksi(new Transfer(rapikan(nomor), jumlah, bank));
    }

    /**
     * Menambahkan transaksi e-wallet baru.
     *
     * @param nomor nomor transaksi unik
     * @param jumlah nominal pembayaran
     * @param namaAkun nama akun e-wallet
     * @return transaksi yang berhasil ditambahkan
     * @throws TransaksiTidakValidException jika nominal melanggar batas bisnis
     * @throws IllegalArgumentException jika data transaksi tidak valid atau duplikat
     */
    public Pembayaran tambahEWallet(String nomor, double jumlah, String namaAkun)
            throws TransaksiTidakValidException {
        return tambahTransaksi(new EWallet(rapikan(nomor), jumlah, namaAkun));
    }

    /**
     * Menambahkan transaksi COD baru.
     *
     * @param nomor nomor transaksi unik
     * @param jumlah nominal pembayaran
     * @param alamatPengiriman alamat pengiriman
     * @return transaksi yang berhasil ditambahkan
     * @throws TransaksiTidakValidException jika nominal melanggar batas bisnis
     * @throws IllegalArgumentException jika data transaksi tidak valid atau duplikat
     */
    public Pembayaran tambahCOD(String nomor, double jumlah, String alamatPengiriman)
            throws TransaksiTidakValidException {
        return tambahTransaksi(new COD(rapikan(nomor), jumlah, alamatPengiriman));
    }

    /**
     * Mencari transaksi berdasarkan nomor tanpa membedakan huruf besar/kecil.
     *
     * @param nomor nomor transaksi yang dicari
     * @return transaksi yang cocok, atau kosong jika tidak ditemukan
     */
    public Optional<Pembayaran> cariTransaksi(String nomor) {
        if (nomor == null) {
            return Optional.empty();
        }
        String dicari = nomor.trim();
        for (Pembayaran transaksi : daftarTransaksi) {
            if (transaksi.getNomor().equalsIgnoreCase(dicari)) {
                return Optional.of(transaksi);
            }
        }
        return Optional.empty();
    }

    /**
     * Memajukan status transaksi berdasarkan nomornya.
     *
     * @param nomor nomor transaksi
     * @return status pesanan setelah dimajukan
     * @throws TransaksiTidakValidException jika status sudah SELESAI
     * @throws IllegalArgumentException jika transaksi tidak ditemukan
     */
    public StatusPesanan majukanStatus(String nomor) throws TransaksiTidakValidException {
        Pembayaran transaksi = cariTransaksi(nomor)
                .orElseThrow(() -> new IllegalArgumentException(
                        PESAN_TRANSAKSI_TIDAK_DITEMUKAN + (nomor == null ? "" : nomor.trim())));
        StatusPesanan statusBaru = transaksi.majukanStatus();
        dirty = true;
        return statusBaru;
    }

    /**
     * Menghapus seluruh transaksi dari memori dan menandai perubahan belum tersimpan.
     */
    public void hapusSemuaTransaksi() {
        daftarTransaksi.clear();
        dirty = true;
    }

    /**
     * Menambahkan produk baru ke daftar produk sesi tanpa menandai dirty.
     *
     * @param kode kode produk unik
     * @param nama nama produk
     * @param harga harga produk
     * @return produk yang berhasil ditambahkan
     * @throws IllegalArgumentException jika data produk tidak valid atau kode duplikat
     */
    public Produk tambahProduk(String kode, String nama, double harga) {
        String kodeRapi = rapikan(kode);
        String namaRapi = rapikan(nama);
        if (kodeRapi != null && cariProduk(kodeRapi).isPresent()) {
            throw new IllegalArgumentException(PESAN_KODE_DUPLIKAT + kodeRapi);
        }
        if (!Double.isFinite(harga) || harga < 0) {
            throw new IllegalArgumentException(PESAN_HARGA_TIDAK_VALID);
        }
        Produk produk = new Produk(kodeRapi, namaRapi, harga);
        daftarProduk.add(produk);
        return produk;
    }

    /**
     * Mencari produk berdasarkan kode tanpa membedakan huruf besar/kecil.
     *
     * @param kode kode produk yang dicari
     * @return produk yang cocok, atau kosong jika tidak ditemukan
     */
    public Optional<Produk> cariProduk(String kode) {
        if (kode == null) {
            return Optional.empty();
        }
        String dicari = kode.trim();
        for (Produk produk : daftarProduk) {
            if (produk.getKodeProduk().equalsIgnoreCase(dicari)) {
                return Optional.of(produk);
            }
        }
        return Optional.empty();
    }

    /**
     * Menyimpan riwayat transaksi ke repositori dan mereset status dirty
     * hanya jika penyimpanan berhasil.
     *
     * @throws PenyimpananException jika penulisan berkas gagal
     * @throws TransaksiTidakValidException jika ada transaksi tidak valid
     */
    public void simpanRiwayat()
            throws PenyimpananException, TransaksiTidakValidException {
        riwayat.simpan(daftarTransaksi);
        dirty = false;
    }

    /**
     * Memuat riwayat dari repositori. Jika berhasil, daftar transaksi diganti
     * dan status dirty direset. Jika gagal, daftar dan status dirty lama
     * dipertahankan.
     *
     * @throws PenyimpananException jika berkas rusak, tidak terbaca, atau bukan berkas reguler
     */
    public void muatRiwayat() throws PenyimpananException {
        List<Pembayaran> hasil = riwayat.muat();
        daftarTransaksi.clear();
        daftarTransaksi.addAll(hasil);
        dirty = false;
    }

    private Pembayaran tambahTransaksi(Pembayaran transaksi)
            throws TransaksiTidakValidException {
        transaksi.validasiTransaksi();
        if (transaksi.getJumlah() <= 0) {
            throw new IllegalArgumentException(PESAN_NOMINAL_POSITIF);
        }
        if (cariTransaksi(transaksi.getNomor()).isPresent()) {
            throw new IllegalArgumentException(
                    PESAN_NOMOR_DUPLIKAT + transaksi.getNomor());
        }
        daftarTransaksi.add(transaksi);
        dirty = true;
        return transaksi;
    }

    private static String rapikan(String teks) {
        return teks == null ? null : teks.trim();
    }
}
