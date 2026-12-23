package model;

import java.io.Serializable;

/**
 * Pembayaran melalui e-wallet dengan biaya layanan sebesar 1,5 persen.
 */
public class EWallet extends Pembayaran implements Struk, Serializable {
    private static final long serialVersionUID = 1L;

    private static final double PERSEN_BIAYA = 0.015;

    /** Nama akun e-wallet pembayar. */
    private final String namaAkun;

    /**
     * Membuat transaksi e-wallet.
     *
     * @param nomor nomor transaksi
     * @param jumlah nominal pembayaran
     * @param namaAkun nama akun e-wallet, tidak boleh kosong
     * @throws IllegalArgumentException jika data tidak valid
     */
    public EWallet(String nomor, double jumlah, String namaAkun) {
        super(nomor, jumlah);
        if (namaAkun == null || namaAkun.isBlank()) {
            throw new IllegalArgumentException("Nama akun tidak boleh kosong");
        }
        this.namaAkun = namaAkun;
    }

    /**
     * Mengambil nama akun e-wallet.
     *
     * @return nama akun
     */
    public String getNamaAkun() {
        return namaAkun;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long hitungBiaya() {
        return Math.round(jumlah * PERSEN_BIAYA);
    }

    @Override
    protected String detailPembayaran() {
        return "E-Wallet (" + namaAkun + ")";
    }

    /**
     * Mencetak struk ringkas untuk pembayaran e-wallet.
     */
    @Override
    public void cetakStruk() {
        System.out.println("=== STRUK E-WALLET ===");
        System.out.println(GARIS_PEMISAH);
        System.out.println("Nomor  : " + nomor);
        System.out.println("Akun   : " + namaAkun);
        System.out.println("Jumlah : " + formatRupiah(jumlah));
        System.out.println("Biaya  : " + formatRupiah(hitungBiaya()));
        System.out.println("Total  : " + formatRupiah(hitungTotalBayar()));
    }
}
