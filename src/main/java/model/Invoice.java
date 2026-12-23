package model;

/**
 * Kontrak untuk pencetakan invoice resmi.
 */
public interface Invoice extends CetakBukti {
    /**
     * Mencetak invoice resmi.
     */
    void cetakInvoice();

    @Override
    default void cetakBukti() {
        cetakInvoice();
    }
}
