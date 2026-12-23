package service;

import java.util.List;
import model.CetakBukti;
import model.DapatDiskon;
import model.Pembayaran;

/**
 * Layanan yang mengoordinasikan pemrosesan transaksi, pencetakan bukti,
 * dan penerapan diskon secara polimorfik.
 */
public class Checkout {

    /**
     * Membuat layanan checkout baru.
     */
    public Checkout() {
    }

    /**
     * Memproses seluruh transaksi dengan memanggil template method
     * {@link Pembayaran#proses()}.
     *
     * @param daftarPembayaran daftar transaksi; elemen {@code null} dilewati
     */
    public void prosesCheckout(List<Pembayaran> daftarPembayaran) {
        if (daftarPembayaran == null || daftarPembayaran.isEmpty()) {
            System.out.println("Tidak ada transaksi untuk diproses.");
            return;
        }
        for (Pembayaran p : daftarPembayaran) {
            if (p == null) {
                continue;
            }
            p.proses();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
    }

    /**
     * Mencetak seluruh bukti transaksi secara polimorfik.
     *
     * @param daftarBukti daftar objek yang mengimplementasikan CetakBukti
     */
    public void cetakDaftarBukti(List<? extends CetakBukti> daftarBukti) {
        if (daftarBukti == null || daftarBukti.isEmpty()) {
            System.out.println("Tidak ada bukti untuk dicetak.");
            return;
        }
        for (CetakBukti bukti : daftarBukti) {
            if (bukti == null) {
                continue;
            }
            bukti.cetakBukti();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
    }

    /**
     * Menerapkan diskon pada seluruh objek yang dapat menerima diskon.
     *
     * @param daftar objek yang mengimplementasikan DapatDiskon
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @throws IllegalArgumentException jika persen diskon di luar rentang 0 sampai 100
     */
    public void terapkanDiskon(List<? extends DapatDiskon> daftar, double persenDiskon) {
        DapatDiskon.validasiPersenDiskon(persenDiskon);
        if (daftar == null || daftar.isEmpty()) {
            System.out.println("Tidak ada objek untuk diberi diskon.");
            return;
        }
        for (DapatDiskon item : daftar) {
            if (item == null) {
                continue;
            }
            double diskon = item.hitungDiskon(persenDiskon);
            double hargaAkhir = item.hitungHargaSetelahDiskon(persenDiskon);
            System.out.println("Objek       : " + item);
            System.out.println("Diskon      : " + persenDiskon + "%");
            System.out.println("Potongan    : " + Pembayaran.formatRupiah(diskon));
            System.out.println("Harga Akhir : " + Pembayaran.formatRupiah(hargaAkhir));
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
    }
}
