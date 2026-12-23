package app;

/**
 * Mendemonstrasikan unduhan beberapa berkas secara paralel dengan
 * {@link Thread} dan {@link Runnable}.
 */
public final class UnduhanParalel {
    private static final String[] DAFTAR_BERKAS = {
            "laporan-keuangan.pdf",
            "foto-produk.zip",
            "video-tutorial.mp4",
            "data-pelanggan.csv"
    };
    private static final long LAMA_UNDUH_MS = 400;

    private UnduhanParalel() {
    }

    /**
     * Menjalankan unduhan paralel dan mencetak total waktu eksekusi.
     */
    public static void jalankan() {
        System.out.println("=== [1] Unduhan Paralel (Runnable + Thread) ===");
        long mulai = System.currentTimeMillis();
        Thread[] threads = new Thread[DAFTAR_BERKAS.length];

        for (int i = 0; i < DAFTAR_BERKAS.length; i++) {
            threads[i] = new Thread(new TugasUnduh(DAFTAR_BERKAS[i]), "unduh-" + (i + 1));
            threads[i].start();
        }

        try {
            for (Thread thread : threads) {
                thread.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  Proses menunggu unduhan terganggu.");
            return;
        }

        long totalMs = System.currentTimeMillis() - mulai;
        System.out.println("  Semua " + DAFTAR_BERKAS.length + " unduhan selesai dalam "
                + totalMs + " ms.");
    }

    private static final class TugasUnduh implements Runnable {
        private final String namaBerkas;
        private final long mulaiMs;

        private TugasUnduh(String namaBerkas) {
            this.namaBerkas = namaBerkas;
            this.mulaiMs = System.currentTimeMillis();
        }

        @Override
        public void run() {
            System.out.println("  [" + Thread.currentThread().getName() + "] mulai  " + namaBerkas);
            try {
                Thread.sleep(LAMA_UNDUH_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("  [" + Thread.currentThread().getName()
                        + "] dihentikan saat mengunduh " + namaBerkas);
                return;
            }

            long durasiMs = System.currentTimeMillis() - mulaiMs;
            System.out.println("  [" + Thread.currentThread().getName() + "] selesai "
                    + namaBerkas + " (" + durasiMs + " ms)");
        }
    }
}
