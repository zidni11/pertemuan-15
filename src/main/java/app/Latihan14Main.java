package app;

/**
 * Menjalankan ketiga demo konkurensi Java: unduhan paralel, race condition,
 * dan thread pool.
 */
public class Latihan14Main {

    /**
     * Membuat objek demo konkurensi.
     */
    public Latihan14Main() {
    }

    /**
     * Titik masuk demo konkurensi.
     *
     * @param args argumen baris perintah, tidak digunakan
     */
    public static void main(String[] args) {
        UnduhanParalel.jalankan();
        System.out.println();
        DemoRaceCondition.jalankan();
        System.out.println();
        DemoThreadPool.jalankan();
    }
}
