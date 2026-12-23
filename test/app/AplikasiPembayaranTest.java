package test.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.AplikasiKonsol;
import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import model.COD;
import model.EWallet;
import model.Pembayaran;
import model.Produk;
import model.StatusPesanan;
import model.Transfer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.RiwayatTransaksi;
import service.AplikasiPembayaran;

class AplikasiPembayaranTest {

    @TempDir
    Path direktoriSementara;

    private AplikasiPembayaran buatAplikasi() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        return new AplikasiPembayaran(new RiwayatTransaksi(berkas));
    }

    @Test
    void tambahTigaJenisTransaksiMenghasilkanTotalSesuaiDanMenandaiDirty() throws Exception {
        AplikasiPembayaran aplikasi = buatAplikasi();

        Pembayaran transfer = aplikasi.tambahTransfer(" TRX-T1 ", 150_000, "BCA");
        Pembayaran ewallet = aplikasi.tambahEWallet("TRX-T2", 75_000, "GoPay");
        Pembayaran cod = aplikasi.tambahCOD("TRX-T3", 90_000, "Jl. Merdeka No. 10");

        assertEquals(3, aplikasi.getTransaksi().size());
        assertEquals("TRX-T1", transfer.getNomor());
        assertInstanceOf(Transfer.class, aplikasi.getTransaksi().get(0));
        assertInstanceOf(EWallet.class, aplikasi.getTransaksi().get(1));
        assertInstanceOf(COD.class, aplikasi.getTransaksi().get(2));
        assertEquals(154_000.0, aplikasi.getTransaksi().get(0).hitungTotalBayar(), 0.001);
        assertEquals(76_125.0, aplikasi.getTransaksi().get(1).hitungTotalBayar(), 0.001);
        assertEquals(100_000.0, aplikasi.getTransaksi().get(2).hitungTotalBayar(), 0.001);
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());
        assertEquals(transfer, aplikasi.cariTransaksi("trx-t1").orElseThrow());
        assertEquals(ewallet, aplikasi.cariTransaksi("  TRX-T2 ").orElseThrow());
        assertEquals(cod, aplikasi.cariTransaksi("trx-t3").orElseThrow());
    }

    @Test
    void tambahMenolakNomorKosongDanDuplikatCaseInsensitive() throws Exception {
        AplikasiPembayaran aplikasi = buatAplikasi();

        assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahTransfer("  ", 10_000, "BCA"));
        assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahEWallet(null, 10_000, "GoPay"));

        aplikasi.tambahTransfer("trx-1", 100_000, "BCA");
        IllegalArgumentException duplikat = assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahCOD(" TRX-1 ", 50_000, "Jl. Merdeka"));
        assertTrue(duplikat.getMessage().contains("sudah digunakan"));
        assertEquals(1, aplikasi.getTransaksi().size());
    }

    @Test
    void tambahMenolakNominalTidakValid() {
        AplikasiPembayaran aplikasi = buatAplikasi();

        assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahTransfer("TRX-0", 0, "BCA"));
        assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahTransfer("TRX-NEG", -1, "BCA"));
        assertThrows(TransaksiTidakValidException.class,
                () -> aplikasi.tambahTransfer("TRX-BATAS",
                        Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA"));
        assertThrows(TransaksiTidakValidException.class,
                () -> aplikasi.tambahEWallet("TRX-NAN", Double.NaN, "GoPay"));
        assertThrows(TransaksiTidakValidException.class,
                () -> aplikasi.tambahEWallet("TRX-INF", Double.POSITIVE_INFINITY, "GoPay"));

        assertTrue(aplikasi.getTransaksi().isEmpty());
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());
    }

    @Test
    void parseNominalMenolakFormatTidakValidDanMenerimaBilanganBulat() {
        assertEquals(150_000.0, AplikasiKonsol.parseNominal(" 150000 "), 0.001);
        assertEquals(1_000_000_000.0, AplikasiKonsol.parseNominal("1000000000"), 0.001);
        assertEquals(1.0, AplikasiKonsol.parseNominal("1"), 0.001);

        IllegalArgumentException titik = assertThrows(IllegalArgumentException.class,
                () -> AplikasiKonsol.parseNominal("150.000"));
        assertTrue(titik.getMessage().contains("tanpa titik ribuan"));

        List<String> tidakValid = List.of(
                "", "  ", "0", "-5", "150,000", "1e5", "NaN", "Infinity",
                "1000000001", "1.5", "abc", "1_000");
        for (String teks : tidakValid) {
            assertThrows(IllegalArgumentException.class,
                    () -> AplikasiKonsol.parseNominal(teks), teks);
        }
        IllegalArgumentException nol = assertThrows(IllegalArgumentException.class,
                () -> AplikasiKonsol.parseNominal("0"));
        assertTrue(nol.getMessage().contains("lebih besar dari 0"));
        IllegalArgumentException batas = assertThrows(IllegalArgumentException.class,
                () -> AplikasiKonsol.parseNominal("1000000001"));
        assertTrue(batas.getMessage().contains("melebihi"));
    }

    @Test
    void majukanStatusMengikutiAlurDanMenandaiDirty() throws Exception {
        AplikasiPembayaran aplikasi = buatAplikasi();
        aplikasi.tambahTransfer("TRX-S1", 50_000, "BCA");
        aplikasi.simpanRiwayat();
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());

        assertEquals(StatusPesanan.DIBAYAR, aplikasi.majukanStatus(" trx-s1 "));
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());
        assertEquals(StatusPesanan.DIKIRIM, aplikasi.majukanStatus("TRX-S1"));
        assertEquals(StatusPesanan.SELESAI, aplikasi.majukanStatus("TRX-S1"));

        assertThrows(TransaksiTidakValidException.class,
                () -> aplikasi.majukanStatus("TRX-S1"));
        assertEquals(StatusPesanan.SELESAI,
                aplikasi.cariTransaksi("TRX-S1").orElseThrow().getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> aplikasi.majukanStatus("TRX-TIDAK-ADA"));
    }

    @Test
    void getTransaksiDanGetProdukTidakDapatDiubah() throws Exception {
        AplikasiPembayaran aplikasi = buatAplikasi();
        aplikasi.tambahTransfer("TRX-U1", 10_000, "BCA");
        aplikasi.tambahProduk("PRD-U1", "Mouse", 150_000);

        assertThrows(UnsupportedOperationException.class,
                () -> aplikasi.getTransaksi().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> aplikasi.getProduk().clear());
        assertEquals(1, aplikasi.getTransaksi().size());
        assertEquals(1, aplikasi.getProduk().size());
    }

    @Test
    void produkDanDiskonTidakMengubahDirty() {
        AplikasiPembayaran aplikasi = buatAplikasi();

        Produk produk = aplikasi.tambahProduk(" prd1 ", " Keyboard ", 450_000);
        assertEquals("prd1", produk.getKodeProduk());
        assertEquals("Keyboard", produk.getNamaProduk());
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());

        IllegalArgumentException duplikat = assertThrows(IllegalArgumentException.class,
                () -> aplikasi.tambahProduk(" Prd1 ", "Keyboard Lain", 500_000));
        assertTrue(duplikat.getMessage().contains("sudah digunakan"));
        assertEquals(1, aplikasi.getProduk().size());
        assertEquals(produk, aplikasi.cariProduk("  prd1 ").orElseThrow());

        assertEquals(67_500.0, produk.hitungDiskon(15), 0.001);
        assertEquals(382_500.0, produk.hitungHargaSetelahDiskon(15), 0.001);
        assertEquals(450_000.0, produk.getHarga(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> produk.hitungDiskon(101));
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());
    }

    @Test
    void simpanDanMuatRoundTripMengaturDirty() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        AplikasiPembayaran aplikasi = new AplikasiPembayaran(new RiwayatTransaksi(berkas));
        aplikasi.tambahTransfer("TRX-R1", 150_000, "BCA");
        aplikasi.tambahEWallet("TRX-R2", 75_000, "GoPay");

        aplikasi.simpanRiwayat();
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());
        assertTrue(Files.exists(berkas));

        AplikasiPembayaran hasilMuat = new AplikasiPembayaran(new RiwayatTransaksi(berkas));
        hasilMuat.muatRiwayat();
        assertEquals(2, hasilMuat.getTransaksi().size());
        assertInstanceOf(Transfer.class, hasilMuat.getTransaksi().get(0));
        assertInstanceOf(EWallet.class, hasilMuat.getTransaksi().get(1));
        assertEquals("TRX-R1", hasilMuat.getTransaksi().get(0).getNomor());
        assertFalse(hasilMuat.adaPerubahanBelumTersimpan());

        hasilMuat.majukanStatus("TRX-R1");
        assertTrue(hasilMuat.adaPerubahanBelumTersimpan());
        assertEquals(StatusPesanan.DIBAYAR,
                hasilMuat.cariTransaksi("TRX-R1").orElseThrow().getStatus());
    }

    @Test
    void muatBerkasHilangDanRusakMempertahankanState() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        AplikasiPembayaran aplikasi = new AplikasiPembayaran(new RiwayatTransaksi(berkas));

        aplikasi.muatRiwayat();
        assertTrue(aplikasi.getTransaksi().isEmpty());
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());

        aplikasi.tambahTransfer("TRX-RUSAK", 100_000, "BCA");
        Files.writeString(berkas, "rusak");
        assertThrows(PenyimpananException.class, aplikasi::muatRiwayat);

        assertEquals(1, aplikasi.getTransaksi().size());
        assertEquals("TRX-RUSAK", aplikasi.getTransaksi().get(0).getNomor());
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());
        try (Stream<Path> daftar = Files.list(direktoriSementara)) {
            assertTrue(daftar.anyMatch(
                    p -> p.getFileName().toString().startsWith("riwayat.ser.rusak-")));
        }
    }

    @Test
    void simpanGagalTidakMeresetDirty() throws Exception {
        Path direktori = direktoriSementara.resolve("folder");
        Files.createDirectory(direktori);
        AplikasiPembayaran aplikasi = new AplikasiPembayaran(
                new RiwayatTransaksi(direktori));

        aplikasi.tambahEWallet("TRX-G1", 50_000, "OVO");
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());
        assertThrows(PenyimpananException.class, aplikasi::simpanRiwayat);
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());
        assertEquals(1, aplikasi.getTransaksi().size());
    }

    @Test
    void hapusSemuaTransaksiMengosongkanDanMenandaiDirty() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        AplikasiPembayaran aplikasi = new AplikasiPembayaran(new RiwayatTransaksi(berkas));
        aplikasi.tambahTransfer("TRX-H1", 100_000, "BCA");
        aplikasi.simpanRiwayat();
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());

        aplikasi.hapusSemuaTransaksi();
        assertTrue(aplikasi.getTransaksi().isEmpty());
        assertTrue(aplikasi.adaPerubahanBelumTersimpan());

        aplikasi.simpanRiwayat();
        assertFalse(aplikasi.adaPerubahanBelumTersimpan());
        assertTrue(Files.exists(berkas));

        AplikasiPembayaran hasilMuat = new AplikasiPembayaran(new RiwayatTransaksi(berkas));
        hasilMuat.muatRiwayat();
        assertTrue(hasilMuat.getTransaksi().isEmpty());
    }
}
