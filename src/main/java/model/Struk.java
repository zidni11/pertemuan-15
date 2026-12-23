package model;

/**
 * Kontrak untuk pencetakan struk ringkas.
 */
public interface Struk extends CetakBukti {
    /**
     * Mencetak struk ringkas.
     */
    void cetakStruk();

    @Override
    default void cetakBukti() {
        cetakStruk();
    }
}
