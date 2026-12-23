package test.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.TransaksiTidakValidException;
import java.util.List;
import model.COD;
import model.CetakBukti;
import model.DapatDibayar;
import model.EWallet;
import model.Invoice;
import model.Pembayaran;
import model.Produk;
import model.StatusPesanan;
import model.Struk;
import model.Transfer;
import org.junit.jupiter.api.Test;
import service.Checkout;

class DomainTest {

    @Test
    void hitungTotalBayarBerbedaPerMetode() {
        Pembayaran transfer = new Transfer("TRX-T1", 150_000, "BCA");
        Pembayaran ewallet = new EWallet("TRX-T2", 75_000, "GoPay");
        Pembayaran codBerbayar = new COD("TRX-T3", 90_000, "Jl. Merdeka No. 10");
        Pembayaran codGratisOngkir = new COD("TRX-T4", 150_000, "Jl. Merdeka No. 10");

        assertEquals(154_000.0, transfer.hitungTotalBayar(), 0.001);
        assertEquals(76_125.0, ewallet.hitungTotalBayar(), 0.001);
        assertEquals(100_000.0, codBerbayar.hitungTotalBayar(), 0.001);
        assertEquals(150_000.0, codGratisOngkir.hitungTotalBayar(), 0.001);
    }

    @Test
    void validasiTransaksiMelemparSaatMelebihiBatas() {
        Pembayaran transaksi = new Transfer(
                "TRX-T5", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA");

        TransaksiTidakValidException exception = assertThrows(
                TransaksiTidakValidException.class, transaksi::validasiTransaksi);

        assertTrue(exception.getMessage().contains("batas maksimal"));
    }

    @Test
    void validasiTransaksiMelemparUntukNominalTakHingga() {
        Pembayaran transaksi = new EWallet(
                "TRX-TAK-HINGGA", Double.POSITIVE_INFINITY, "GoPay");

        TransaksiTidakValidException exception = assertThrows(
                TransaksiTidakValidException.class, transaksi::validasiTransaksi);

        assertTrue(exception.getMessage().contains("batas maksimal"));
    }

    @Test
    void majukanStatusMengikutiAlurDanMelemparSetelahSelesai() throws Exception {
        Pembayaran transaksi = new Transfer("TRX-T6", 50_000, "BCA");

        assertEquals(StatusPesanan.DIBAYAR, transaksi.majukanStatus());
        assertEquals(StatusPesanan.DIKIRIM, transaksi.majukanStatus());
        assertEquals(StatusPesanan.SELESAI, transaksi.majukanStatus());

        TransaksiTidakValidException exception = assertThrows(
                TransaksiTidakValidException.class, transaksi::majukanStatus);

        assertTrue(exception.getMessage().contains("SELESAI"));
    }

    @Test
    void konstruktorMenolakNomorKosongDanNominalNegatif() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer("  ", 1_000, "BCA"));
        assertThrows(IllegalArgumentException.class, () -> new EWallet(null, 1_000, "GoPay"));
        assertThrows(IllegalArgumentException.class, () -> new COD("TRX-NEG", -1, "Jl. Merdeka"));
    }

    @Test
    void subclassMenolakDataKhususKosong() {
        assertThrows(IllegalArgumentException.class, () -> new Transfer("TRX-B1", 1_000, " "));
        assertThrows(IllegalArgumentException.class, () -> new EWallet("TRX-B2", 1_000, null));
        assertThrows(IllegalArgumentException.class, () -> new COD("TRX-B3", 1_000, ""));
    }

    @Test
    void produkMenghitungDiskonSesuaiPersen() {
        Produk produk = new Produk("PRD-1", "Keyboard", 450_000);

        assertEquals(67_500.0, produk.hitungDiskon(15), 0.001);
        assertEquals(382_500.0, produk.hitungHargaSetelahDiskon(15), 0.001);
        assertEquals(450_000.0, produk.hitungHargaSetelahDiskon(0), 0.001);
    }

    @Test
    void produkMenolakPersenDiskonTidakValid() {
        Produk produk = new Produk("PRD-2", "Mouse", 150_000);

        assertThrows(IllegalArgumentException.class, () -> produk.hitungDiskon(-1));
        assertThrows(IllegalArgumentException.class, () -> produk.hitungDiskon(101));
        assertThrows(IllegalArgumentException.class, () -> produk.hitungDiskon(Double.NaN));
    }

    @Test
    void produkMenggunakanKodeUntukEqualsDanHashCode() {
        Produk pertama = new Produk("PRD-3", "Monitor", 2_000_000);
        Produk kedua = new Produk("PRD-3", "Monitor Baru", 2_500_000);
        Produk berbeda = new Produk("PRD-4", "Monitor", 2_000_000);

        assertEquals(pertama, kedua);
        assertEquals(pertama.hashCode(), kedua.hashCode());
        assertTrue(!pertama.equals(berbeda));
    }

    @Test
    void koleksiDapatDibayarMenghitungTotalSecaraPolimorfik() {
        List<DapatDibayar> daftar = List.of(
                new Transfer("TRX-P1", 150_000, "BCA"),
                new EWallet("TRX-P2", 75_000, "GoPay"),
                new COD("TRX-P3", 90_000, "Jl. Merdeka"));

        double total = 0;
        for (DapatDibayar item : daftar) {
            total += item.hitungTotalBayar();
        }

        assertEquals(330_125.0, total, 0.001);
    }

    @Test
    void buktiPolimorfikMemilihInvoiceAtauStruk() {
        Transfer transfer = new Transfer("TRX-P4", 100_000, "BCA");
        EWallet ewallet = new EWallet("TRX-P5", 100_000, "OVO");

        CetakBukti buktiTransfer = transfer;
        CetakBukti buktiEwallet = ewallet;

        assertInstanceOf(Invoice.class, buktiTransfer);
        assertInstanceOf(Struk.class, buktiEwallet);
        assertInstanceOf(CetakBukti.class, transfer);
        assertInstanceOf(CetakBukti.class, ewallet);
    }

    @Test
    void staticCounterBertambahSaatObjekTransaksiDibuat() {
        int sebelum = Pembayaran.getJumlahTransaksi();
        new Transfer("TRX-COUNTER", 10_000, "BCA");
        int sesudah = Pembayaran.getJumlahTransaksi();

        assertEquals(sebelum + 1, sesudah);
    }

    @Test
    void checkoutMenolakPersenDiskonTidakValid() {
        Checkout checkout = new Checkout();
        Produk produk = new Produk("PRD-5", "Headset", 300_000);

        assertThrows(IllegalArgumentException.class,
                () -> checkout.terapkanDiskon(List.of(produk), 101));
        assertThrows(IllegalArgumentException.class,
                () -> checkout.terapkanDiskon(List.of(produk), -1));
    }
}
