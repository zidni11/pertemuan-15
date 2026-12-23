package app;

import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import model.CetakBukti;
import model.DapatDiskon;
import model.Pembayaran;
import model.Produk;
import model.StatusPesanan;
import service.AplikasiPembayaran;
import service.Checkout;

/**
 * Antarmuka konsol interaktif untuk aplikasi pembayaran.
 *
 * <p>Kelas ini menangani pembacaan input, parsing manual, tampilan menu,
 * konfirmasi {@code y/n}, peringatan perubahan belum tersimpan, serta
 * pemanggilan operasi pada {@link AplikasiPembayaran}.</p>
 */
public class AplikasiKonsol {
    private static final String PESAN_NOMINAL_FORMAT =
            "Nominal harus bilangan bulat Rupiah positif tanpa titik ribuan, koma, "
            + "maupun desimal (contoh: 150000)";
    private static final String PESAN_NOMINAL_POSITIF = "Nominal harus lebih besar dari 0";
    private static final String PESAN_NOMINAL_BATAS =
            "Nominal tidak boleh melebihi " + Pembayaran.formatRupiah(
                    Pembayaran.BATAS_MAKSIMAL_TRANSAKSI);
    private static final String PESAN_PERSEN_TIDAK_VALID =
            "Persen diskon harus angka antara 0 dan 100";

    private final AplikasiPembayaran aplikasi;
    private final Scanner input;
    private final PrintStream out;
    private final Checkout checkout = new Checkout();

    /**
     * Membuat konsol aplikasi dengan layanan, pembaca input, dan keluaran tertentu.
     *
     * @param aplikasi layanan aplikasi pembayaran
     * @param input pembaca input pengguna
     * @param out aliran keluaran konsol
     * @throws IllegalArgumentException jika salah satu argumen bernilai null
     */
    public AplikasiKonsol(AplikasiPembayaran aplikasi, Scanner input, PrintStream out) {
        if (aplikasi == null || input == null || out == null) {
            throw new IllegalArgumentException("Argumen konsol tidak boleh null");
        }
        this.aplikasi = aplikasi;
        this.input = input;
        this.out = out;
    }

    /**
     * Menjalankan loop menu utama sampai pengguna memilih keluar atau input berakhir.
     */
    public void jalankan() {
        muatAwal();
        try {
            while (true) {
                tampilkanMenu();
                String pilihan = bacaBaris().trim();
                switch (pilihan) {
                    case "1":
                        menuTambahTransaksi();
                        break;
                    case "2":
                        menuLihatTransaksi();
                        break;
                    case "3":
                        menuProsesCheckout();
                        break;
                    case "4":
                        menuCetakBukti();
                        break;
                    case "5":
                        menuMajukanStatus();
                        break;
                    case "6":
                        kelolaProduk();
                        break;
                    case "7":
                        menuSimpanRiwayat();
                        break;
                    case "8":
                        menuMuatUlangRiwayat();
                        break;
                    case "9":
                        menuHapusSemuaRiwayat();
                        break;
                    case "10":
                        menuJalankanDemo();
                        break;
                    case "0":
                        if (konfirmasiKeluar()) {
                            out.println("Terima kasih telah menggunakan aplikasi.");
                            return;
                        }
                        break;
                    default:
                        out.println("Pilihan tidak valid. Masukkan angka 0-10.");
                        break;
                }
            }
        } catch (InputSelesaiException e) {
            out.println();
            out.println("Input berakhir (EOF). Keluar dengan aman.");
        }
    }

    /**
     * Mengubah teks nominal menjadi bilangan Rupiah bulat positif.
     *
     * <p>Format yang diterima hanya digit polos setelah {@code trim()} (pola
     * {@code ^\d+$}). Titik ribuan, koma, desimal, notasi ilmiah,
     * {@code NaN}/{@code Infinity}, nilai nol, dan nilai di atas
     * {@code 1_000_000_000} ditolak.</p>
     *
     * @param teks teks nominal yang akan diurai
     * @return nominal dalam rupiah
     * @throws IllegalArgumentException jika format atau nilai nominal tidak valid
     */
    public static double parseNominal(String teks) {
        if (teks == null) {
            throw new IllegalArgumentException(PESAN_NOMINAL_FORMAT);
        }
        String rapi = teks.trim();
        if (!rapi.matches("\\d+")) {
            throw new IllegalArgumentException(PESAN_NOMINAL_FORMAT);
        }
        double nilai;
        try {
            nilai = Double.parseDouble(rapi);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(PESAN_NOMINAL_FORMAT, e);
        }
        if (!Double.isFinite(nilai) || nilai > Pembayaran.BATAS_MAKSIMAL_TRANSAKSI) {
            throw new IllegalArgumentException(PESAN_NOMINAL_BATAS);
        }
        if (nilai <= 0) {
            throw new IllegalArgumentException(PESAN_NOMINAL_POSITIF);
        }
        return nilai;
    }

    private void muatAwal() {
        try {
            aplikasi.muatRiwayat();
            int jumlah = aplikasi.getTransaksi().size();
            if (jumlah > 0) {
                out.println("Riwayat dimuat: " + jumlah + " transaksi.");
            } else {
                out.println("Riwayat kosong atau belum tersedia.");
            }
        } catch (PenyimpananException e) {
            out.println("[GAGAL MEMUAT] " + e.getMessage());
            out.println("Aplikasi tetap berjalan dengan riwayat kosong.");
        }
    }

    private void tampilkanMenu() {
        out.println();
        if (aplikasi.adaPerubahanBelumTersimpan()) {
            out.println("[!] Ada perubahan belum tersimpan.");
        }
        out.println("=== APLIKASI PEMBAYARAN ===");
        out.println("1. Tambah Transaksi");
        out.println("2. Lihat Semua Transaksi");
        out.println("3. Proses Checkout");
        out.println("4. Cetak Bukti");
        out.println("5. Majukan Status Pesanan");
        out.println("6. Kelola Produk & Diskon");
        out.println("7. Simpan Riwayat");
        out.println("8. Muat Ulang Riwayat");
        out.println("9. Hapus Semua Riwayat");
        out.println("10. Jalankan Demo Lama");
        out.println("0. Keluar");
        tanya("Pilihan: ");
    }

    private void menuTambahTransaksi() {
        out.println("--- TAMBAH TRANSAKSI ---");
        out.println("Jenis transaksi: 1. Transfer 2. E-Wallet 3. COD");
        tanya("Pilih jenis (1/2/3): ");
        String jenis = bacaBaris().trim();
        String labelDetail;
        switch (jenis) {
            case "1":
                labelDetail = "Nama bank: ";
                break;
            case "2":
                labelDetail = "Nama akun e-wallet: ";
                break;
            case "3":
                labelDetail = "Alamat pengiriman: ";
                break;
            default:
                out.println("[GAGAL] Jenis transaksi tidak valid.");
                return;
        }

        tanya("Nomor transaksi: ");
        String nomor = bacaBaris().trim();
        tanya("Nominal (bilangan bulat Rupiah positif, contoh 150000): ");
        String teksNominal = bacaBaris().trim();
        double jumlah;
        try {
            jumlah = parseNominal(teksNominal);
        } catch (IllegalArgumentException e) {
            out.println("[GAGAL] " + e.getMessage());
            return;
        }

        tanya(labelDetail);
        String detail = bacaBaris().trim();
        try {
            Pembayaran transaksi;
            switch (jenis) {
                case "1":
                    transaksi = aplikasi.tambahTransfer(nomor, jumlah, detail);
                    break;
                case "2":
                    transaksi = aplikasi.tambahEWallet(nomor, jumlah, detail);
                    break;
                default:
                    transaksi = aplikasi.tambahCOD(nomor, jumlah, detail);
                    break;
            }
            out.println("Transaksi ditambahkan: " + transaksi.getNomor()
                    + " | " + transaksi.getClass().getSimpleName()
                    + " | Total: " + Pembayaran.formatRupiah(transaksi.hitungTotalBayar()));
            simpanOtomatis();
        } catch (IllegalArgumentException | TransaksiTidakValidException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void menuLihatTransaksi() {
        List<Pembayaran> daftar = aplikasi.getTransaksi();
        if (daftar.isEmpty()) {
            out.println("Belum ada transaksi.");
            return;
        }
        out.println("--- DAFTAR TRANSAKSI ---");
        double totalKeseluruhan = 0;
        for (int i = 0; i < daftar.size(); i++) {
            Pembayaran transaksi = daftar.get(i);
            double total = transaksi.hitungTotalBayar();
            totalKeseluruhan += total;
            out.println((i + 1) + ". " + transaksi.getNomor()
                    + " | " + transaksi.getClass().getSimpleName()
                    + " | Nominal: " + Pembayaran.formatRupiah(transaksi.getJumlah())
                    + " | Biaya: " + Pembayaran.formatRupiah(transaksi.hitungBiaya())
                    + " | Total: " + Pembayaran.formatRupiah(total)
                    + " | Status: " + transaksi.getStatus());
        }
        out.println("Total keseluruhan: " + Pembayaran.formatRupiah(totalKeseluruhan));
    }

    private void menuProsesCheckout() {
        List<Pembayaran> daftar = aplikasi.getTransaksi();
        if (daftar.isEmpty()) {
            out.println("Belum ada transaksi untuk diproses.");
            return;
        }
        out.println("--- PROSES CHECKOUT ---");
        out.println("1. Satu transaksi (berdasarkan nomor)");
        out.println("2. Semua transaksi");
        tanya("Pilih (1/2): ");
        String pilihan = bacaBaris().trim();
        if (pilihan.equals("1")) {
            tanya("Nomor transaksi: ");
            String nomor = bacaBaris().trim();
            Optional<Pembayaran> transaksi = aplikasi.cariTransaksi(nomor);
            if (transaksi.isEmpty()) {
                out.println("[GAGAL] Transaksi tidak ditemukan: " + nomor);
                return;
            }
            checkout.prosesCheckout(List.of(transaksi.get()));
        } else if (pilihan.equals("2")) {
            checkout.prosesCheckout(daftar);
        } else {
            out.println("[GAGAL] Pilihan tidak valid.");
            return;
        }
        out.println("Catatan: checkout hanya menampilkan detail dan tidak mengubah status transaksi.");
    }

    private void menuCetakBukti() {
        List<Pembayaran> daftar = aplikasi.getTransaksi();
        if (daftar.isEmpty()) {
            out.println("Belum ada transaksi untuk dicetak buktinya.");
            return;
        }
        tanya("Nomor transaksi: ");
        String nomor = bacaBaris().trim();
        Optional<Pembayaran> transaksi = aplikasi.cariTransaksi(nomor);
        if (transaksi.isEmpty()) {
            out.println("[GAGAL] Transaksi tidak ditemukan: " + nomor);
            return;
        }
        Pembayaran pembayaran = transaksi.get();
        if (pembayaran instanceof CetakBukti bukti) {
            bukti.cetakBukti();
        } else {
            out.println("Transaksi ini tidak memiliki bukti cetak.");
        }
    }

    private void menuMajukanStatus() {
        List<Pembayaran> daftar = aplikasi.getTransaksi();
        if (daftar.isEmpty()) {
            out.println("Belum ada transaksi untuk dimajukan statusnya.");
            return;
        }
        tanya("Nomor transaksi: ");
        String nomor = bacaBaris().trim();
        Optional<Pembayaran> transaksi = aplikasi.cariTransaksi(nomor);
        if (transaksi.isEmpty()) {
            out.println("[GAGAL] Transaksi tidak ditemukan: " + nomor);
            return;
        }
        Pembayaran pembayaran = transaksi.get();
        StatusPesanan statusLama = pembayaran.getStatus();
        try {
            StatusPesanan statusBaru = aplikasi.majukanStatus(pembayaran.getNomor());
            out.println("Status " + pembayaran.getNomor() + ": " + statusLama
                    + " -> " + statusBaru + " (" + statusBaru.getKeterangan() + ")");
            simpanOtomatis();
        } catch (TransaksiTidakValidException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void kelolaProduk() {
        while (true) {
            out.println();
            out.println("--- KELOLA PRODUK & DISKON ---");
            out.println("1. Tambah Produk");
            out.println("2. Lihat Produk");
            out.println("3. Hitung Diskon Satu Produk");
            out.println("4. Terapkan Diskon ke Semua Produk");
            out.println("0. Kembali");
            tanya("Pilihan: ");
            String pilihan = bacaBaris().trim();
            switch (pilihan) {
                case "1":
                    menuTambahProduk();
                    break;
                case "2":
                    menuLihatProduk();
                    break;
                case "3":
                    menuHitungDiskonSatu();
                    break;
                case "4":
                    menuTerapkanDiskonSemua();
                    break;
                case "0":
                    return;
                default:
                    out.println("Pilihan tidak valid. Masukkan angka 0-4.");
                    break;
            }
        }
    }

    private void menuTambahProduk() {
        out.println("--- TAMBAH PRODUK ---");
        tanya("Kode produk: ");
        String kode = bacaBaris().trim();
        tanya("Nama produk: ");
        String nama = bacaBaris().trim();
        tanya("Harga (bilangan bulat Rupiah positif, contoh 150000): ");
        String teksHarga = bacaBaris().trim();
        try {
            double harga = parseNominal(teksHarga);
            Produk produk = aplikasi.tambahProduk(kode, nama, harga);
            out.println("Produk ditambahkan: " + produk);
            out.println("Catatan: produk hanya tersimpan selama sesi ini dan tidak ikut dipersistensi.");
        } catch (IllegalArgumentException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void menuLihatProduk() {
        List<Produk> daftar = aplikasi.getProduk();
        if (daftar.isEmpty()) {
            out.println("Belum ada produk.");
            return;
        }
        out.println("--- DAFTAR PRODUK ---");
        for (int i = 0; i < daftar.size(); i++) {
            Produk produk = daftar.get(i);
            out.println((i + 1) + ". " + produk.getKodeProduk()
                    + " | " + produk.getNamaProduk()
                    + " | Harga: " + Pembayaran.formatRupiah(produk.getHarga()));
        }
    }

    private void menuHitungDiskonSatu() {
        List<Produk> daftar = aplikasi.getProduk();
        if (daftar.isEmpty()) {
            out.println("Belum ada produk untuk dihitung diskonnya.");
            return;
        }
        tanya("Kode produk: ");
        String kode = bacaBaris().trim();
        Optional<Produk> produk = aplikasi.cariProduk(kode);
        if (produk.isEmpty()) {
            out.println("[GAGAL] Produk tidak ditemukan: " + kode);
            return;
        }
        tanya("Persen diskon (0-100): ");
        try {
            double persen = parsePersen(bacaBaris());
            Produk item = produk.get();
            double potongan = item.hitungDiskon(persen);
            double hargaAkhir = item.hitungHargaSetelahDiskon(persen);
            out.println("Produk      : " + item);
            out.println("Diskon      : " + persen + "%");
            out.println("Potongan    : " + Pembayaran.formatRupiah(potongan));
            out.println("Harga Akhir : " + Pembayaran.formatRupiah(hargaAkhir));
            out.println("Catatan: perhitungan ini hanya menampilkan simulasi; harga produk tidak diubah.");
        } catch (IllegalArgumentException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void menuTerapkanDiskonSemua() {
        List<Produk> daftar = aplikasi.getProduk();
        if (daftar.isEmpty()) {
            out.println("Belum ada produk untuk diberi diskon.");
            return;
        }
        tanya("Persen diskon (0-100): ");
        try {
            double persen = parsePersen(bacaBaris());
            out.println("Catatan: perhitungan diskon hanya menampilkan simulasi; harga Produk tidak diubah.");
            for (Produk produk : daftar) {
                double potongan = produk.hitungDiskon(persen);
                double hargaAkhir = produk.hitungHargaSetelahDiskon(persen);
                out.println("Produk      : " + produk);
                out.println("Potongan    : " + Pembayaran.formatRupiah(potongan));
                out.println("Harga Akhir : " + Pembayaran.formatRupiah(hargaAkhir));
                out.println(Pembayaran.GARIS_PEMISAH);
            }
        } catch (IllegalArgumentException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void menuSimpanRiwayat() {
        try {
            aplikasi.simpanRiwayat();
            out.println("Riwayat berhasil disimpan (" + aplikasi.getTransaksi().size()
                    + " transaksi).");
        } catch (PenyimpananException | TransaksiTidakValidException e) {
            out.println("[GAGAL] " + e.getMessage());
        }
    }

    private void menuMuatUlangRiwayat() {
        try {
            aplikasi.muatRiwayat();
            out.println("Riwayat dimuat ulang: " + aplikasi.getTransaksi().size()
                    + " transaksi.");
        } catch (PenyimpananException e) {
            out.println("[GAGAL MEMUAT] " + e.getMessage());
            out.println("Riwayat di memori tidak diubah.");
        }
    }

    private void menuHapusSemuaRiwayat() {
        if (!konfirmasi("Hapus semua riwayat transaksi? (y/n): ")) {
            out.println("Penghapusan dibatalkan.");
            return;
        }
        aplikasi.hapusSemuaTransaksi();
        out.println("Semua transaksi di memori telah dihapus.");
        simpanOtomatis();
    }

    private void menuJalankanDemo() {
        out.println("Menjalankan demo lama...");
        DemoPembayaran.jalankan();
        out.println("Demo lama selesai.");
    }

    private void simpanOtomatis() {
        try {
            aplikasi.simpanRiwayat();
            out.println("Perubahan tersimpan otomatis ke riwayat.");
        } catch (PenyimpananException | TransaksiTidakValidException e) {
            out.println("[GAGAL SIMPAN] " + e.getMessage());
            out.println("Perubahan masih di memori dan ditandai belum tersimpan. "
                    + "Gunakan menu 7 untuk mencoba lagi.");
        }
    }

    private boolean konfirmasiKeluar() {
        if (!aplikasi.adaPerubahanBelumTersimpan()) {
            return true;
        }
        return konfirmasi("Ada perubahan belum tersimpan. Keluar tanpa menyimpan? (y/n): ");
    }

    private boolean konfirmasi(String pertanyaan) {
        while (true) {
            tanya(pertanyaan);
            String jawaban = bacaBaris().trim();
            if (jawaban.equalsIgnoreCase("y")) {
                return true;
            }
            if (jawaban.equalsIgnoreCase("n")) {
                return false;
            }
            out.println("Jawaban tidak valid. Ketik y atau n.");
        }
    }

    private static double parsePersen(String teks) {
        if (teks == null) {
            throw new IllegalArgumentException(PESAN_PERSEN_TIDAK_VALID);
        }
        double nilai;
        try {
            nilai = Double.parseDouble(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(PESAN_PERSEN_TIDAK_VALID, e);
        }
        DapatDiskon.validasiPersenDiskon(nilai);
        return nilai;
    }

    private void tanya(String teks) {
        out.print(teks);
        out.flush();
    }

    private String bacaBaris() {
        if (!input.hasNextLine()) {
            throw new InputSelesaiException();
        }
        String baris = input.nextLine();
        return baris == null ? "" : baris;
    }

    private static final class InputSelesaiException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
