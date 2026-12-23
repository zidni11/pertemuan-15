package model;

import java.io.Serializable;

/**
 * Pembayaran tunai di tempat (COD) dengan ongkir tetap di bawah ambang tertentu.
 */
public class COD extends Pembayaran implements Struk, Serializable {
    private static final long serialVersionUID = 1L;

    private static final double AMBANG_BIAYA_GRATIS = 100_000;
    private static final long BIAYA_ONGKIR = 10_000L;
    private static final long BIAYA_GRATIS = 0L;

    /** Alamat tujuan pengiriman barang. */
    private final String alamatPengiriman;

    /**
     * Membuat transaksi COD.
     *
     * @param nomor nomor transaksi
     * @param jumlah nominal yang dibayar saat barang diterima
     * @param alamatPengiriman alamat pengiriman, tidak boleh kosong
     * @throws IllegalArgumentException jika data tidak valid
     */
    public COD(String nomor, double jumlah, String alamatPengiriman) {
        super(nomor, jumlah);
        if (alamatPengiriman == null || alamatPengiriman.isBlank()) {
            throw new IllegalArgumentException("Alamat pengiriman tidak boleh kosong");
        }
        this.alamatPengiriman = alamatPengiriman;
    }

    /**
     * Mengambil alamat pengiriman.
     *
     * @return alamat pengiriman
     */
    public String getAlamatPengiriman() {
        return alamatPengiriman;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long hitungBiaya() {
        return jumlah < AMBANG_BIAYA_GRATIS ? BIAYA_ONGKIR : BIAYA_GRATIS;
    }

    @Override
    protected String detailPembayaran() {
        return "COD ke alamat: " + alamatPengiriman;
    }

    /**
     * Mencetak struk ringkas untuk pembayaran COD.
     */
    @Override
    public void cetakStruk() {
        System.out.println("=== STRUK COD ===");
        System.out.println(GARIS_PEMISAH);
        System.out.println("Nomor  : " + nomor);
        System.out.println("Alamat : " + alamatPengiriman);
        System.out.println("Jumlah : " + formatRupiah(jumlah));
        System.out.println("Biaya  : " + formatRupiah(hitungBiaya()));
        System.out.println("Total  : " + formatRupiah(hitungTotalBayar()));
    }
}
