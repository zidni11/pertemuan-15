package app;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;
import repository.RiwayatTransaksi;
import service.AplikasiPembayaran;

/**
 * Titik masuk aplikasi CLI pembayaran Capstone Project.
 *
 * <p>Program menyiapkan repositori riwayat pada {@code data/riwayat.ser},
 * layanan aplikasi, pembaca input standar, dan konsol interaktif. Riwayat
 * dimuat otomatis saat konsol dijalankan.</p>
 */
public class Main {
    private static final Path BERKAS_RIWAYAT = Path.of("data", "riwayat.ser");

    /**
     * Membuat objek titik masuk.
     */
    public Main() {
    }

    /**
     * Menjalankan aplikasi CLI interaktif.
     *
     * @param args argumen baris perintah, tidak digunakan
     */
    public static void main(String[] args) {
        RiwayatTransaksi riwayat = new RiwayatTransaksi(BERKAS_RIWAYAT);
        AplikasiPembayaran aplikasi = new AplikasiPembayaran(riwayat);
        Scanner input = new Scanner(System.in);
        PrintStream output = System.out;
        new AplikasiKonsol(aplikasi, input, output).jalankan();
    }
}
