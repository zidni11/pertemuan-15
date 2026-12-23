package test.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import model.COD;
import model.EWallet;
import model.Pembayaran;
import model.StatusPesanan;
import model.Transfer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.RiwayatTransaksi;

class PersistenceTest {

    @TempDir
    Path direktoriSementara;

    @Test
    void simpanDanMuatRiwayatTransaksi() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
        List<Pembayaran> transaksi = List.of(
                new Transfer("TRX-T7", 150_000, "BCA"),
                new EWallet("TRX-T8", 75_000, "GoPay"),
                new COD("TRX-T9", 90_000, "Jl. Merdeka No. 10"));

        riwayat.simpan(transaksi);
        List<Pembayaran> hasil = riwayat.muat();

        assertEquals(3, hasil.size());
        assertInstanceOf(Transfer.class, hasil.get(0));
        assertInstanceOf(EWallet.class, hasil.get(1));
        assertInstanceOf(COD.class, hasil.get(2));
        assertEquals("TRX-T7", hasil.get(0).getNomor());
        assertEquals(154_000.0, hasil.get(0).hitungTotalBayar(), 0.001);
        assertEquals(StatusPesanan.BARU, hasil.get(0).getStatus());
    }

    @Test
    void muatMengembalikanListKosongSaatBerkasBelumAda() throws Exception {
        Path berkas = direktoriSementara.resolve("belum-ada.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);

        List<Pembayaran> hasil = riwayat.muat();

        assertTrue(hasil.isEmpty());
        assertFalse(Files.exists(berkas));
    }

    @Test
    void muatMelemparPenyimpananExceptionUntukBerkasRusakDanMembuatCadangan()
            throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        String isiRusak = "bukan data serialisasi";
        Files.writeString(berkas, isiRusak);
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);

        PenyimpananException exception = assertThrows(PenyimpananException.class, riwayat::muat);

        assertTrue(exception.getMessage().contains("rusak"));
        assertInstanceOf(IOException.class, exception.getCause());
        assertFalse(Files.exists(berkas));
        try (Stream<Path> daftar = Files.list(direktoriSementara)) {
            List<Path> cadangan = daftar
                    .filter(p -> p.getFileName().toString().startsWith("riwayat.ser.rusak-"))
                    .toList();
            assertEquals(1, cadangan.size());
            assertEquals(isiRusak, Files.readString(cadangan.get(0)));
        }
    }

    @Test
    void simpanMenolakDaftarNullDanElemenNull() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
        List<Pembayaran> berisiNull = new ArrayList<>();
        berisiNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> riwayat.simpan(null));
        assertThrows(IllegalArgumentException.class, () -> riwayat.simpan(berisiNull));
        assertFalse(Files.exists(berkas));
    }

    @Test
    void transaksiTidakValidTidakMenimpaRiwayatLama() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
        riwayat.simpan(List.of(new Transfer("TRX-OK", 50_000, "BCA")));
        List<Pembayaran> tidakValid = List.of(
                new Transfer("TRX-BAD", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA"));

        assertThrows(TransaksiTidakValidException.class, () -> riwayat.simpan(tidakValid));

        List<Pembayaran> hasil = riwayat.muat();
        assertEquals(1, hasil.size());
        assertEquals("TRX-OK", hasil.get(0).getNomor());
    }

    @Test
    void konstruktorMenolakPathNull() {
        assertThrows(IllegalArgumentException.class, () -> new RiwayatTransaksi(null));
    }

    @Test
    void muatMenolakPathBukanBerkasReguler() throws Exception {
        Path direktori = direktoriSementara.resolve("folder");
        Files.createDirectory(direktori);
        RiwayatTransaksi riwayat = new RiwayatTransaksi(direktori);

        assertThrows(PenyimpananException.class, riwayat::muat);
        assertTrue(Files.isDirectory(direktori));
    }

    @Test
    void simpanMembuatDirektoriIndukYangBelumAda() throws Exception {
        Path berkas = direktoriSementara.resolve("data").resolve("riwayat.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
        assertFalse(Files.exists(berkas.getParent()));

        riwayat.simpan(List.of(new COD("TRX-D1", 90_000, "Jl. Merdeka")));

        assertTrue(Files.exists(berkas));
        assertEquals(1, riwayat.muat().size());
    }

    @Test
    void simpanDaftarKosongMenghasilkanRiwayatKosong() throws Exception {
        Path berkas = direktoriSementara.resolve("kosong.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);

        riwayat.simpan(List.of());

        assertTrue(Files.exists(berkas));
        assertTrue(riwayat.muat().isEmpty());
    }

    @Test
    void riwayatBaruDapatDisimpanSetelahBerkasRusakDicadangkan() throws Exception {
        Path berkas = direktoriSementara.resolve("pulih.ser");
        Files.writeString(berkas, "rusak");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);

        assertThrows(PenyimpananException.class, riwayat::muat);
        riwayat.simpan(List.of(new EWallet("TRX-PULIH", 100_000, "OVO")));

        List<Pembayaran> hasil = riwayat.muat();
        assertEquals(1, hasil.size());
        assertEquals("TRX-PULIH", hasil.get(0).getNomor());
        try (Stream<Path> daftar = Files.list(direktoriSementara)) {
            assertTrue(daftar.anyMatch(
                    p -> p.getFileName().toString().startsWith("pulih.ser.rusak-")));
        }
    }

    @Test
    void customExceptionMerupakanCheckedException() {
        assertTrue(IOException.class.isAssignableFrom(PenyimpananException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(PenyimpananException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(
                TransaksiTidakValidException.class));
    }

    @Test
    void kegagalanMenulisTujuanTidakMeninggalkanBerkasSementara() throws Exception {
        Path tujuan = direktoriSementara.resolve("tujuan");
        Files.createDirectory(tujuan);
        Files.writeString(tujuan.resolve("isi.txt"), "jangan dihapus");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(tujuan);

        PenyimpananException exception = assertThrows(
                PenyimpananException.class,
                () -> riwayat.simpan(List.of(new Transfer("TRX-GAGAL", 50_000, "BCA"))));

        assertNotNull(exception.getCause());
        assertTrue(Files.exists(tujuan.resolve("isi.txt")));
        try (Stream<Path> daftar = Files.list(direktoriSementara)) {
            assertTrue(daftar.noneMatch(
                    p -> p.getFileName().toString().startsWith("tujuan-")
                            && p.getFileName().toString().endsWith(".tmp")));
        }
    }
}
