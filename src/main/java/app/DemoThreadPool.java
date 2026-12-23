package app;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Mendemonstrasikan penggunaan thread pool dan pengambilan hasil melalui
 * {@link Future}.
 */
public final class DemoThreadPool {
    private static final int UKURAN_POOL = 3;
    private static final int JUMLAH_TUGAS = 6;
    private static final long LAMA_TUGAS_MS = 300;

    private DemoThreadPool() {
    }

    /**
     * Menjalankan sejumlah tugas pada thread pool dan mencetak hasilnya.
     */
    public static void jalankan() {
        System.out.println("=== [3] Thread Pool (ExecutorService + Future) ===");
        ExecutorService executor = Executors.newFixedThreadPool(UKURAN_POOL);
        List<Future<String>> futures = new ArrayList<>();
        long mulai = System.currentTimeMillis();

        try {
            for (int i = 1; i <= JUMLAH_TUGAS; i++) {
                final int nomor = i;
                futures.add(executor.submit(() -> {
                    long mulaiTugas = System.currentTimeMillis();
                    try {
                        Thread.sleep(LAMA_TUGAS_MS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw e;
                    }
                    long durasiTugas = System.currentTimeMillis() - mulaiTugas;
                    return "Tugas-" + nomor + " selesai di "
                            + Thread.currentThread().getName()
                            + " (" + durasiTugas + " ms)";
                }));
            }

            System.out.println("  Pool size: " + UKURAN_POOL + ", jumlah tugas: " + JUMLAH_TUGAS);
            for (int i = 0; i < futures.size(); i++) {
                try {
                    System.out.println("  Future.get() -> " + futures.get(i).get());
                } catch (ExecutionException e) {
                    System.out.println("  Tugas gagal: " + e.getCause());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  Pengambilan hasil Future terganggu.");
        } finally {
            executor.shutdown();
            try {
                if (executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.out.println("  Thread pool ditutup aman lewat shutdown() + awaitTermination().");
                } else {
                    executor.shutdownNow();
                    System.out.println("  Timeout: thread pool dihentikan paksa dengan shutdownNow().");
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
                System.out.println("  Penantian penutupan terganggu; shutdownNow() dipanggil.");
            }
        }

        long totalMs = System.currentTimeMillis() - mulai;
        System.out.println("  Total waktu eksekusi: " + totalMs + " ms.");
    }
}
