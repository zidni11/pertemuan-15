package app;

import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import model.COD;
import model.CetakBukti;
import model.DapatDibayar;
import model.DapatDiskon;
import model.EWallet;
import model.Invoice;
import model.Pembayaran;
import model.Produk;
import model.StatusPesanan;
import model.Struk;
import model.Transfer;
import repository.RiwayatTransaksi;
import service.Checkout;

/**
 * Demo 11 bagian Capstone Project yang dipindahkan dari {@code Main} lama.
 *
 * <p>Demo ini memakai direktori sementara untuk bagian persistensi sehingga
 * tidak pernah menyentuh berkas {@code data/riwayat.ser} milik aplikasi
 * interaktif.</p>
 */
public class DemoPembayaran {
    private static final int PERSEN_DISKON_UTAMA = 15;
    private static final int PERSEN_DISKON_POLIMORFIK = 25;
    private static final int PERSEN_DISKON_NOL = 0;
    private static final int JUMLAH_TRANSAKSI_DIHARAPKAN = 6;

    /**
     * Membuat objek demo.
     */
    public DemoPembayaran() {
    }

    /**
     * Menjalankan seluruh skenario demo. Kesalahan domain ditangkap agar
     * aplikasi tidak berhenti dengan stack trace.
     */
    public static void jalankan() {
        cetakJudul("DEMO PEMBAYARAN - CAPSTONE PROJECT PERTEMUAN 15");
        try {
            jalankanDemo();
        } catch (TransaksiTidakValidException | PenyimpananException e) {
            System.out.println("Demo dihentikan dengan aman: " + e.getMessage());
        }
        System.out.println("Selesai. Jalankan ulang untuk melihat riwayat dimuat kembali.");
    }

    private static void jalankanDemo()
            throws TransaksiTidakValidException, PenyimpananException {
        Checkout checkout = new Checkout();

        Transfer transferBca = new Transfer("TRX001", 150000, "BCA");
        Transfer transferMandiri = new Transfer("TRX004", 250000, "Mandiri");
        EWallet ewalletGoPay = new EWallet("TRX002", 75000, "GoPay");
        EWallet ewalletOvo = new EWallet("TRX005", 120000, "OVO");
        COD codBerbayar = new COD("TRX003", 90000, "Jl. Merdeka No. 10");
        COD codGratisOngkir = new COD("TRX006", 150000, "Jl. Sudirman No. 25");

        Produk produk1 = new Produk("PRD01", "Mechanical Keyboard", 450000);
        Produk produk2 = new Produk("PRD02", "Wireless Mouse", 150000);
        Produk produk3 = new Produk("PRD03", "Monitor 24 Inch", 1250000);

        ujiDapatDibayar(1, transferBca, transferMandiri, ewalletGoPay, ewalletOvo,
                codBerbayar, codGratisOngkir);
        ujiDapatDiskon(2, checkout, produk1, produk2, produk3);
        ujiProsesCheckout(3, checkout, transferBca, ewalletGoPay, codBerbayar);
        ujiCetakBukti(4, checkout, transferBca, transferMandiri, ewalletGoPay,
                ewalletOvo, codBerbayar, codGratisOngkir);
        ujiStruk(5, ewalletGoPay, ewalletOvo, codBerbayar, codGratisOngkir);
        ujiInvoice(6, transferBca, transferMandiri);
        ujiJumlahTransaksi(7, JUMLAH_TRANSAKSI_DIHARAPKAN);
        ujiStatusPesanan(8, transferBca);
        ujiWrapper(9, transferBca, ewalletGoPay);
        ujiCustomException(10, transferBca);
        ujiRiwayatTransaksi(11);
    }

    private static void cetakJudul(String teks) {
        System.out.println(Pembayaran.GARIS_PEMISAH);
        System.out.println(teks);
        System.out.println(Pembayaran.GARIS_PEMISAH);
        System.out.println();
    }

    private static void cetakSubJudul(int nomor, String teks) {
        System.out.println("[" + nomor + "] === " + teks + " ===");
        System.out.println(Pembayaran.GARIS_PEMISAH);
    }

    private static void ujiDapatDibayar(int nomor, DapatDibayar... daftar) {
        cetakSubJudul(nomor, "DapatDibayar");
        for (DapatDibayar item : daftar) {
            System.out.println("  " + item.getClass().getSimpleName() + " -> Total: "
                    + Pembayaran.formatRupiah(item.hitungTotalBayar()));
        }
        System.out.println();
    }

    private static void ujiDapatDiskon(int nomor, Checkout checkout,
            Produk produk1, Produk produk2, Produk produk3) {
        cetakSubJudul(nomor, "DapatDiskon");
        System.out.println(produk1);
        System.out.println("  Diskon " + PERSEN_DISKON_UTAMA + "%        : "
                + Pembayaran.formatRupiah(produk1.hitungDiskon(PERSEN_DISKON_UTAMA)));
        System.out.println("  Harga setelah " + PERSEN_DISKON_UTAMA + "% : "
                + Pembayaran.formatRupiah(produk1.hitungHargaSetelahDiskon(PERSEN_DISKON_UTAMA)));

        System.out.println("-- Diskon polimorfik via Checkout (" + PERSEN_DISKON_POLIMORFIK + "%) --");
        checkout.terapkanDiskon(List.of(produk3), PERSEN_DISKON_POLIMORFIK);

        System.out.println("-- Diskon nol persen (" + PERSEN_DISKON_NOL + "%) --");
        checkout.terapkanDiskon(List.of(produk2), PERSEN_DISKON_NOL);
        System.out.println();
    }

    private static void ujiProsesCheckout(int nomor, Checkout checkout, Pembayaran... daftar) {
        cetakSubJudul(nomor, "Proses Checkout (template method)");
        checkout.prosesCheckout(List.of(daftar));
        System.out.println();
    }

    private static void ujiCetakBukti(int nomor, Checkout checkout, CetakBukti... daftar) {
        cetakSubJudul(nomor, "CetakBukti (polimorfik)");
        checkout.cetakDaftarBukti(List.of(daftar));
        System.out.println();
    }

    private static void ujiStruk(int nomor, Struk... daftar) {
        cetakSubJudul(nomor, "Struk (extends CetakBukti)");
        for (Struk struk : daftar) {
            struk.cetakStruk();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiInvoice(int nomor, Invoice... daftar) {
        cetakSubJudul(nomor, "Invoice (extends CetakBukti)");
        for (Invoice invoice : daftar) {
            invoice.cetakInvoice();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiJumlahTransaksi(int nomor, int jumlahDiharapkan) {
        cetakSubJudul(nomor, "jumlahTransaksi (static)");
        Integer jumlah = Pembayaran.getJumlahTransaksi(); // autoboxing int -> Integer
        System.out.println("  Jumlah transaksi dibuat : " + jumlah);
        System.out.println("  Sesuai perkiraan        : " + jumlah.equals(jumlahDiharapkan));
        System.out.println();
    }

    private static void ujiStatusPesanan(int nomor, Pembayaran pembayaran)
            throws TransaksiTidakValidException {
        cetakSubJudul(nomor, "StatusPesanan");
        StatusPesanan status = pembayaran.getStatus();
        System.out.println("  Awal : " + status + " - " + status.getKeterangan());
        while (status != StatusPesanan.SELESAI) {
            status = pembayaran.majukanStatus();
            System.out.println("  Next : " + status + " - " + status.getKeterangan());
        }
        System.out.println();
    }

    private static void ujiWrapper(int nomor, Transfer transfer, EWallet ewallet) {
        cetakSubJudul(nomor, "Wrapper Class & Autoboxing");
        Double totalTransfer = transfer.hitungTotalBayar(); // autoboxing double -> Double
        Double totalEWallet = ewallet.hitungTotalBayar();   // autoboxing double -> Double
        double selisih = totalTransfer - totalEWallet;      // unboxing Double -> double

        System.out.println("  Total transfer (Double) : " + Pembayaran.formatRupiah(totalTransfer));
        System.out.println("  Total e-wallet (Double) : " + Pembayaran.formatRupiah(totalEWallet));
        System.out.println("  Selisih (unboxing)      : " + Pembayaran.formatRupiah(selisih));
        System.out.println("  Total sama? (.equals()) : " + totalTransfer.equals(totalEWallet));

        Integer kecilA = 100;
        Integer kecilB = 100;
        Integer besarA = 200;
        Integer besarB = 200;

        System.out.println("  100 == 100 (dalam cache)   : " + (kecilA == kecilB));
        System.out.println("  200 == 200 (di luar cache) : " + (besarA == besarB));
        System.out.println("  200.equals(200)            : " + besarA.equals(besarB));
        System.out.println();
    }

    private static void ujiCustomException(int nomor, Pembayaran transaksi)
            throws TransaksiTidakValidException {
        cetakSubJudul(nomor, "Custom Exception");
        try {
            new Transfer("TRX-BATAS", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA")
                    .validasiTransaksi();
            System.out.println("  Tidak ada exception nominal (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("  Nominal melebihi batas : " + e.getMessage());
        }

        while (transaksi.getStatus() != StatusPesanan.SELESAI) {
            transaksi.majukanStatus();
        }
        try {
            transaksi.majukanStatus();
            System.out.println("  Status berhasil dimajukan (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("  Status sudah selesai   : " + e.getMessage());
        }
        System.out.println();
    }

    private static void ujiRiwayatTransaksi(int nomor)
            throws TransaksiTidakValidException, PenyimpananException {
        cetakSubJudul(nomor, "Riwayat Transaksi (persisten, atomik, dan tahan berkas rusak)");
        Path direktoriSementara = null;
        try {
            direktoriSementara = Files.createTempDirectory("demo-riwayat-");
            Path berkas = direktoriSementara.resolve("riwayat.ser");
            RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
            try {
                List<Pembayaran> hasil = riwayat.muat();
                if (hasil.isEmpty()) {
                    System.out.println("  Berkas belum tersedia/kosong -> 0 transaksi (list kosong)");
                    riwayat.simpan(riwayatAwal());
                    hasil = riwayat.muat();
                    System.out.println("  Riwayat awal disimpan ke " + berkas);
                } else {
                    System.out.println("  Riwayat dimuat dari " + berkas);
                }
                tampilkanRiwayat(hasil);
            } catch (PenyimpananException e) {
                System.out.println("  [GAGAL] " + e.getMessage());
                System.out.println("  Berkas rusak telah dicadangkan; aplikasi tetap berjalan.");
            }
            System.out.println();
        } catch (IOException e) {
            throw new PenyimpananException("Gagal membuat direktori sementara demo", e);
        } finally {
            bersihkanDirektori(direktoriSementara);
        }
    }

    private static void bersihkanDirektori(Path direktori) {
        if (direktori == null) {
            return;
        }
        try (Stream<Path> daftar = Files.list(direktori)) {
            List<Path> isi = daftar.toList();
            for (Path berkas : isi) {
                Files.deleteIfExists(berkas);
            }
        } catch (IOException e) {
            return;
        }
        try {
            Files.deleteIfExists(direktori);
        } catch (IOException e) {
            return;
        }
    }

    private static List<Pembayaran> riwayatAwal() {
        return List.of(
                new Transfer("TRX-R1", 150_000, "BCA"),
                new EWallet("TRX-R2", 75_000, "GoPay"),
                new COD("TRX-R3", 90_000, "Jl. Merdeka No. 10"),
                new EWallet("TRX-R4", 120_000, "OVO"));
    }

    private static void tampilkanRiwayat(List<Pembayaran> daftar) {
        System.out.println("  Jumlah transaksi dimuat: " + daftar.size());
        for (int i = 0; i < daftar.size(); i++) {
            Pembayaran p = daftar.get(i);
            System.out.println("  " + (i + 1) + ". " + p.getNomor() + " | "
                    + p.getClass().getSimpleName() + " | "
                    + Pembayaran.formatRupiah(p.hitungTotalBayar()));
        }
    }
}
