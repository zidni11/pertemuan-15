package test.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import app.AplikasiKonsol;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import model.Pembayaran;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import repository.RiwayatTransaksi;
import service.AplikasiPembayaran;

class AplikasiKonsolTest {

    @TempDir
    Path direktoriSementara;

    private String jalankanKonsol(String input, Path berkas) {
        PrintStream asli = System.out;
        ByteArrayOutputStream domainOut = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(domainOut, true, StandardCharsets.UTF_8));
            ByteArrayOutputStream konsolOut = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(konsolOut, true, StandardCharsets.UTF_8);
            Scanner scanner = new Scanner(
                    new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            AplikasiPembayaran aplikasi = new AplikasiPembayaran(
                    new RiwayatTransaksi(berkas));
            new AplikasiKonsol(aplikasi, scanner, out).jalankan();
            out.flush();
            return konsolOut.toString(StandardCharsets.UTF_8)
                    + domainOut.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(asli);
        }
    }

    @Test
    void menuKosongDanEofKeluarRapi() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");

        String output = jalankanKonsol("2\n", berkas);

        assertTrue(output.contains("Belum ada transaksi."));
        assertTrue(output.contains("Input berakhir (EOF)"));
        assertFalse(output.contains("Exception"));
        assertFalse(Files.exists(berkas));
    }

    @Test
    void tambahLihatDanAutoSave() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        String input = "1\n1\nTRX-C1\n150000\nBCA\n2\n0\n";

        String output = jalankanKonsol(input, berkas);

        assertTrue(output.contains("Transaksi ditambahkan: TRX-C1"));
        assertTrue(output.contains("Total: Rp 154.000"));
        assertTrue(output.contains("Perubahan tersimpan otomatis ke riwayat."));
        assertTrue(output.contains("Nominal: Rp 150.000"));
        assertTrue(output.contains("Biaya: Rp 4.000"));
        assertTrue(output.contains("Status: BARU"));
        assertTrue(output.contains("Total keseluruhan: Rp 154.000"));
        assertTrue(output.contains("Terima kasih"));
        assertFalse(output.contains("Keluar tanpa menyimpan"));

        assertEquals(1, new RiwayatTransaksi(berkas).muat().size());
        Pembayaran tersimpan = new RiwayatTransaksi(berkas).muat().get(0);
        assertEquals("TRX-C1", tersimpan.getNomor());
    }

    @Test
    void inputTidakValidTetapBerjalanDanParsingNominalDitolak() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        String input = "99\n1\n1\nTRX-X\n150.000\n0\n";

        String output = jalankanKonsol(input, berkas);

        assertTrue(output.contains("Pilihan tidak valid"));
        assertTrue(output.contains("tanpa titik ribuan"));
        assertTrue(output.contains("Terima kasih"));
        assertFalse(output.contains("Transaksi ditambahkan"));
        assertFalse(Files.exists(berkas));
    }

    @Test
    void konfirmasiYnMengulangDanKeluarSaatDirty() throws Exception {
        Path direktori = direktoriSementara.resolve("folder");
        Files.createDirectory(direktori);
        String input = "1\n2\nTRX-D1\n100000\nOVO\n0\nmaybe\ny\n";

        String output = jalankanKonsol(input, direktori);

        assertTrue(output.contains("[GAGAL MEMUAT]"));
        assertTrue(output.contains("Transaksi ditambahkan: TRX-D1"));
        assertTrue(output.contains("[GAGAL SIMPAN]"));
        assertTrue(output.contains("belum tersimpan"));
        assertTrue(output.contains("Jawaban tidak valid"));
        assertTrue(output.contains("Keluar tanpa menyimpan"));
        assertTrue(output.contains("Terima kasih"));
    }

    @Test
    void berkasRusakSaatStartupMenampilkanPesanDanTetapMasukMenu() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        Files.writeString(berkas, "data-rusak");

        String output = jalankanKonsol("0\n", berkas);

        assertTrue(output.contains("[GAGAL MEMUAT]"));
        assertTrue(output.contains("rusak"));
        assertTrue(output.contains("=== APLIKASI PEMBAYARAN ==="));
        assertTrue(output.contains("Terima kasih"));
        assertFalse(Files.exists(berkas));
        try (Stream<Path> daftar = Files.list(direktoriSementara)) {
            assertTrue(daftar.anyMatch(
                    p -> p.getFileName().toString().startsWith("riwayat.ser.rusak-")));
        }
    }

    @Test
    void submenuDiskonSemuaProdukTidakMenandaiDirty() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        String input = String.join("\n",
                "6",
                "1", "PRD1", "Keyboard", "450000",
                "1", "prd1", "Mouse", "150000",
                "1", "PRD2", "Mouse", "150000",
                "2",
                "4", "10",
                "3", "PRD1", "15",
                "0",
                "0") + "\n";

        String output = jalankanKonsol(input, berkas);

        assertTrue(output.contains("sudah digunakan"));
        assertTrue(output.contains("simulasi"));
        assertTrue(output.contains("PRD1"));
        assertTrue(output.contains("PRD2"));
        assertTrue(output.contains("Potongan    : Rp 45.000"));
        assertTrue(output.contains("Harga Akhir : Rp 405.000"));
        assertTrue(output.contains("Potongan    : Rp 67.500"));
        assertTrue(output.contains("Harga Akhir : Rp 382.500"));
        assertTrue(output.contains("Terima kasih"));
        assertFalse(output.contains("Keluar tanpa menyimpan"));
        assertFalse(output.contains("[GAGAL SIMPAN]"));
        assertFalse(Files.exists(berkas));
    }

    @Test
    void menuDemoLamaBerjalanDanMemakaiDirektoriSementara() {
        Path berkas = direktoriSementara.resolve("riwayat.ser");

        String output = jalankanKonsol("10\n0\n", berkas);

        assertTrue(output.contains("DEMO PEMBAYARAN - CAPSTONE PROJECT PERTEMUAN 15"));
        assertTrue(output.contains("[11] === Riwayat Transaksi"));
        assertTrue(output.contains("Jumlah transaksi dimuat: 4"));
        assertTrue(output.contains("Demo lama selesai."));
        assertTrue(output.contains("Terima kasih"));
        assertFalse(output.contains("data/riwayat.ser"));

        Matcher matcher = Pattern.compile("Riwayat awal disimpan ke (.+)").matcher(output);
        assertTrue(matcher.find());
        Path berkasDemo = Path.of(matcher.group(1).trim());
        assertFalse(Files.exists(berkasDemo));
        assertFalse(Files.exists(berkasDemo.getParent()));
    }
}
