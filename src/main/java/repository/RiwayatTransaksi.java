package repository;

import exception.PenyimpananException;
import exception.TransaksiTidakValidException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

/**
 * Repositori yang menyimpan dan memuat riwayat transaksi ke/dari berkas
 * serialisasi Java.
 *
 * <p>Penyimpanan dilakukan secara atomik melalui berkas sementara agar berkas
 * lama tidak rusak jika proses penulisan gagal. Saat memuat berkas yang rusak,
 * repositori memindahkan berkas tersebut ke berkas cadangan lalu melaporkan
 * kegagalan melalui {@link PenyimpananException}.</p>
 */
public class RiwayatTransaksi {
    private static final String PESAN_BERKAS_NULL = "Path berkas tidak boleh null";
    private static final String PESAN_DAFTAR_NULL = "Daftar transaksi tidak boleh null";
    private static final String PESAN_TRANSAKSI_NULL = "Daftar transaksi tidak boleh berisi null";
    private static final String PESAN_FORMAT_TIDAK_VALID = "Isi berkas riwayat transaksi tidak valid";
    private static final String PESAN_BUKAN_BERKAS_REGULER = "Path riwayat bukan berkas reguler";
    private static final String PESAN_GAGAL_SIMPAN = "Gagal menyimpan riwayat transaksi ke";
    private static final String PESAN_GAGAL_BACA = "Berkas riwayat transaksi rusak atau tidak dapat dibaca:";
    private static final String PESAN_GAGAL_CADANG = "Berkas rusak tidak dapat dipindahkan ke cadangan.";
    private static final String PESAN_GAGAL_HAPUS_TEMP = "Berkas sementara gagal dihapus:";
    private static final String AKHIRAN_CADANGAN = ".rusak-";

    private final Path berkas;

    /**
     * Membuat pengelola riwayat transaksi untuk berkas tertentu.
     *
     * @param berkas path berkas riwayat
     * @throws IllegalArgumentException jika path bernilai null
     */
    public RiwayatTransaksi(Path berkas) {
        if (berkas == null) {
            throw new IllegalArgumentException(PESAN_BERKAS_NULL);
        }
        this.berkas = berkas;
    }

    /**
     * Menyimpan daftar transaksi ke berkas secara atomik. Validasi seluruh
     * transaksi dilakukan sebelum berkas tujuan disentuh.
     *
     * @param daftarTransaksi daftar transaksi yang akan disimpan
     * @throws PenyimpananException jika terjadi kegagalan penulisan berkas
     * @throws TransaksiTidakValidException jika ada transaksi yang tidak valid
     * @throws IllegalArgumentException jika daftar null atau berisi elemen null
     */
    public void simpan(List<Pembayaran> daftarTransaksi)
            throws PenyimpananException, TransaksiTidakValidException {
        if (daftarTransaksi == null) {
            throw new IllegalArgumentException(PESAN_DAFTAR_NULL);
        }

        List<Pembayaran> salinan = new ArrayList<>();
        for (Pembayaran transaksi : daftarTransaksi) {
            if (transaksi == null) {
                throw new IllegalArgumentException(PESAN_TRANSAKSI_NULL);
            }
            transaksi.validasiTransaksi();
            salinan.add(transaksi);
        }

        Path tujuan = berkas.toAbsolutePath();
        Path induk = tujuan.getParent() == null
                ? Path.of("").toAbsolutePath() : tujuan.getParent();
        Path berkasSementara = null;

        try {
            Files.createDirectories(induk);
            String namaDasar = tujuan.getFileName() == null
                    ? "riwayat" : tujuan.getFileName().toString();
            String prefiks = namaDasar.length() < 2 ? "riwayat-" : namaDasar + "-";
            berkasSementara = Files.createTempFile(induk, prefiks, ".tmp");

            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(berkasSementara))) {
                output.writeObject(salinan);
            }

            pindahkanSecaraAtomik(berkasSementara, tujuan);
            berkasSementara = null;
        } catch (IOException e) {
            throw new PenyimpananException(PESAN_GAGAL_SIMPAN + " " + berkas, e);
        } finally {
            if (berkasSementara != null) {
                try {
                    Files.deleteIfExists(berkasSementara);
                } catch (IOException e) {
                    System.err.println(PESAN_GAGAL_HAPUS_TEMP + " "
                            + berkasSementara + " (" + e.getMessage() + ")");
                }
            }
        }
    }

    /**
     * Memuat daftar transaksi dari berkas. Jika berkas belum ada, kembalikan
     * list kosong. Jika berkas rusak, berkas dipindahkan ke cadangan
     * {@code <nama>.rusak-<waktu>} lalu exception dilempar.
     *
     * @return daftar transaksi hasil pemuatan, atau list kosong jika berkas belum ada
     * @throws PenyimpananException jika berkas rusak, tidak dapat dibaca, atau bukan berkas reguler
     */
    public List<Pembayaran> muat() throws PenyimpananException {
        if (Files.notExists(berkas)) {
            return new ArrayList<>();
        }
        if (!Files.isRegularFile(berkas)) {
            throw new PenyimpananException(PESAN_BUKAN_BERKAS_REGULER + ": " + berkas);
        }

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(berkas))) {
            Object data = input.readObject();
            if (!(data instanceof List<?> daftar)) {
                throw new IOException(PESAN_FORMAT_TIDAK_VALID);
            }

            List<Pembayaran> hasil = new ArrayList<>();
            for (Object item : daftar) {
                if (!(item instanceof Pembayaran transaksi)) {
                    throw new IOException(PESAN_FORMAT_TIDAK_VALID);
                }
                hasil.add(transaksi);
            }
            return hasil;
        } catch (IOException | ClassNotFoundException e) {
            Path cadangan = cadangkanBerkasRusak(e);
            String pesan = PESAN_GAGAL_BACA + " " + berkas;
            if (cadangan != null) {
                pesan += " Berkas rusak dipindahkan ke " + cadangan;
            }
            throw new PenyimpananException(pesan, e);
        }
    }

    /**
     * Mengambil path berkas yang dikelola repositori.
     *
     * @return path berkas riwayat
     */
    public Path getBerkas() {
        return berkas;
    }

    private static void pindahkanSecaraAtomik(Path sumber, Path tujuan) throws IOException {
        try {
            Files.move(sumber, tujuan, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(sumber, tujuan, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private Path cadangkanBerkasRusak(Exception penyebab) {
        Path cadangan = berkas.resolveSibling(
                berkas.getFileName().toString() + AKHIRAN_CADANGAN + System.currentTimeMillis());
        try {
            Files.move(berkas, cadangan, StandardCopyOption.REPLACE_EXISTING);
            return cadangan;
        } catch (IOException e) {
            penyebab.addSuppressed(e);
            System.err.println(PESAN_GAGAL_CADANG + " " + e.getMessage());
            return null;
        }
    }
}
