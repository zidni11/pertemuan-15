package app;

/**
 * Mendemonstrasikan race condition pada increment tanpa kunci dan hasil benar
 * dengan {@code synchronized}.
 */
public final class DemoRaceCondition {
    private static final int JUMLAH_THREAD = 8;
    private static final int INCREMENT_PER_THREAD = 5_000;
    private static final int MAKS_PERCOBAAN = 5;

    private DemoRaceCondition() {
    }

    /**
     * Menjalankan perbandingan penghitung tanpa kunci dan dengan kunci.
     */
    public static void jalankan() {
        System.out.println("=== [2] Race Condition vs synchronized ===");
        int nilaiDiharapkan = JUMLAH_THREAD * INCREMENT_PER_THREAD;
        int nilaiTanpaKunci = nilaiDiharapkan;
        int percobaanTerakhir = 0;

        for (int percobaan = 1; percobaan <= MAKS_PERCOBAAN; percobaan++) {
            percobaanTerakhir = percobaan;
            nilaiTanpaKunci = jalankanPenghitung(false);
            if (nilaiTanpaKunci != nilaiDiharapkan) {
                break;
            }
        }

        int nilaiDenganKunci = jalankanPenghitung(true);

        System.out.println("  Thread x increment          : " + JUMLAH_THREAD + " x "
                + INCREMENT_PER_THREAD);
        System.out.println("  Nilai diharapkan            : " + nilaiDiharapkan);
        System.out.println("  Tanpa synchronized          : " + nilaiTanpaKunci
                + (nilaiTanpaKunci != nilaiDiharapkan
                        ? " (hilang " + (nilaiDiharapkan - nilaiTanpaKunci)
                                + ", terdeteksi pada percobaan " + percobaanTerakhir + ")"
                        : " (race tidak terdeteksi)"));

        System.out.println("  Dengan synchronized         : " + nilaiDenganKunci
                + (nilaiDenganKunci == nilaiDiharapkan ? " (sesuai)" : " (TIDAK sesuai)"));
        System.out.println("  Perbedaan: tanpa kunci, baca-ubah-tulis tidak atomik sehingga update"
                + " antar-thread dapat saling menimpa.");
        System.out.println("  synchronized membuat increment berjalan bergantian (mutual exclusion)"
                + " dan menjamin visibilitas nilai terbaru.");
    }

    private static int jalankanPenghitung(boolean terkunci) {
        Penghitung penghitung = new Penghitung();
        Thread[] threads = new Thread[JUMLAH_THREAD];

        for (int i = 0; i < JUMLAH_THREAD; i++) {
            threads[i] = new Thread(new TugasIncrement(penghitung, terkunci),
                    "penghitung-" + (i + 1));
            threads[i].start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("  Proses menunggu thread penghitung terganggu.");
                return penghitung.ambil();
            }
        }

        return penghitung.ambil();
    }

    private static final class TugasIncrement implements Runnable {
        private final Penghitung penghitung;
        private final boolean terkunci;

        private TugasIncrement(Penghitung penghitung, boolean terkunci) {
            this.penghitung = penghitung;
            this.terkunci = terkunci;
        }

        @Override
        public void run() {
            for (int i = 0; i < INCREMENT_PER_THREAD; i++) {
                if (terkunci) {
                    penghitung.tambahTerkunci();
                } else {
                    penghitung.tambahTanpaKunci();
                }
            }
        }
    }

    private static final class Penghitung {
        private int nilai;

        private void tambahTanpaKunci() {
            int nilaiSementara = nilai;
            Thread.yield();
            nilai = nilaiSementara + 1;
        }

        private synchronized void tambahTerkunci() {
            nilai++;
        }

        private synchronized int ambil() {
            return nilai;
        }
    }
}
