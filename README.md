# Capstone Project PBO — Aplikasi Pembayaran

Proyek Java OOP untuk memodelkan transaksi pembayaran melalui **Transfer Bank**, **E-Wallet**, dan **COD**, lengkap dengan diskon produk, pelacakan status pesanan, pencetakan bukti, serta riwayat transaksi yang persisten.

## Fitur utama

- **OOP:** abstract class `Pembayaran`, 5 interface (`DapatDibayar`, `DapatDiskon`, `CetakBukti`, `Struk`, `Invoice`), enum `StatusPesanan`, 3 subclass dengan `@Override`, serta `static`, `final`, dan enkapsulasi.
- **Polimorfisme:** total pembayaran berbeda per metode, bukti transaksi dipilih melalui `CetakBukti`, dan diskon diterapkan lewat `Checkout`.
- **Ketahanan:** 2 custom checked exception (`TransaksiTidakValidException`, `PenyimpananException`); input salah ditangani tanpa menghentikan aplikasi.
- **Persistensi:** `RiwayatTransaksi` menyimpan ke `data/riwayat.ser` secara atomik; berkas hilang menghasilkan list kosong, berkas rusak dicadangkan lalu dilaporkan sebagai `PenyimpananException`.
- **Pengujian:** 25 unit test JUnit 5 (Jupiter 5.11.4), mencakup kasus sukses dan gagal.
- **Dokumentasi:** Javadoc bersih dengan `-Xdoclint:all`, README, Class Diagram, logbook, panduan demo, dan Lampiran E.

## Struktur proyek

```text
pertemuan-15/
├── src/main/java/
│   ├── app/          Main, Latihan14Main, demo konkurensi
│   ├── model/        Pembayaran, Transfer, EWallet, COD, Produk, StatusPesanan, interface
│   ├── service/      Checkout
│   ├── repository/   RiwayatTransaksi
│   └── exception/    TransaksiTidakValidException, PenyimpananException
├── test/app/         DomainTest (13 test), PersistenceTest (12 test)
├── data/             lokasi berkas riwayat saat aplikasi berjalan
├── docs/             Class Diagram, logbook, panduan demo, Lampiran E
├── lib/              JUnit Platform Console Standalone 1.11.4 (JUnit 5)
├── README.md
└── .gitignore
```

## Prasyarat

- JDK 17 atau lebih baru (proyek diuji dengan OpenJDK 25).
- Tidak memerlukan Maven/Gradle. JUnit tersedia di `lib/junit-platform-console-standalone-1.11.4.jar`.
- Perintah di bawah untuk Linux/macOS/Git Bash. Di Windows, ganti pemisah classpath `:` menjadi `;`.

## Kompilasi dan menjalankan

### 1. Kompilasi sumber utama

```bash
mkdir -p build/classes
javac -Xlint:all -d build/classes $(find src/main/java -name "*.java")
```

### 2. Jalankan aplikasi demo

```bash
java -cp build/classes app.Main
```

Saat pertama kali dijalankan, aplikasi membuat `data/riwayat.ser` berisi 4 transaksi. Jalankan ulang untuk melihat riwayat dimuat kembali.

### 3. Kompilasi dan jalankan seluruh test

```bash
mkdir -p build/test-classes
javac -Xlint:all -cp build/classes:lib/junit-platform-console-standalone-1.11.4.jar \
  -d build/test-classes $(find test -name "*.java")

java -jar lib/junit-platform-console-standalone-1.11.4.jar execute \
  --class-path build/classes:build/test-classes \
  --scan-class-path --details=tree
```

Hasil verifikasi terakhir: **25 tests found, 25 tests successful, 0 tests failed**.

### 4. Bangun Javadoc

```bash
javadoc -Xdoclint:all -d build/docs -sourcepath src/main/java \
  -subpackages app:model:service:repository:exception
```

Hasil verifikasi terakhir: exit code `0`, tanpa warning.

### 5. Demo konkurensi (opsional)

```bash
java -cp build/classes app.Latihan14Main
```

## Daftar anggota

Lengkapi placeholder berikut sesuai data kelompok sebelum pengumpulan.

| No | Nama | NIM | Peran utama |
|---|---|---|---|
| 1 | `[Nama Anggota 1]` | `[NIM]` | Arsitektur, `Main`, integrasi |
| 2 | `[Nama Anggota 2]` | `[NIM]` | Domain/OOP, `Pembayaran` dan subclass |
| 3 | `[Nama Anggota 3]` | `[NIM]` | Persistensi dan exception |
| 4 | `[Nama Anggota 4]` | `[NIM]` | Pengujian, dokumentasi, demo |

## Skenario demo

Ringkasan alur 25 menit tersedia di [docs/panduan-demo.md](docs/panduan-demo.md).

**Normal**

1. Jalankan `java -cp build/classes app.Main`.
2. Tunjukkan total berbeda untuk Transfer, E-Wallet, dan COD (bagian 1).
3. Tunjukkan diskon dan polimorfisme `CetakBukti`/`Struk`/`Invoice` (bagian 2–6).
4. Tunjukkan transisi `StatusPesanan` dan template method `proses()` (bagian 3 dan 8).
5. Tunjukkan penyimpanan lalu pemuatan ulang riwayat (bagian 11), kemudian jalankan ulang aplikasi.

**Gagal dan pemulihan**

1. **Nominal tidak valid:** bagian 10 menangkap `TransaksiTidakValidException` saat nominal melebihi batas atau status sudah `SELESAI`; aplikasi tetap lanjut.
2. **Berkas belum ada:** hapus `data/riwayat.ser`, lalu jalankan aplikasi. `muat()` mengembalikan list kosong dan aplikasi membuat riwayat awal.
3. **Berkas rusak:** tulis data sembarang ke `data/riwayat.ser`, lalu jalankan aplikasi. Berkas dipindahkan ke `data/riwayat.ser.rusak-<waktu>`, `PenyimpananException` ditangkap, dan aplikasi tetap selesai dengan exit code `0`.

Contoh skenario berkas rusak (Linux/macOS/Git Bash):

```bash
printf 'data-rusak' > data/riwayat.ser
java -cp build/classes app.Main
ls data
```

## Perilaku persistensi

| Kondisi | Perilaku `RiwayatTransaksi` |
|---|---|
| Berkas belum ada | `muat()` mengembalikan `ArrayList` kosong |
| Berkas valid | Data dideserialisasi dan divalidasi tipenya |
| Berkas rusak | Berkas dipindahkan ke `<nama>.rusak-<timestamp>`, lalu melempar `PenyimpananException` |
| Path bukan berkas reguler | Melempar `PenyimpananException` tanpa memindahkan path |
| Gagal menulis | Berkas sementara dibersihkan; berkas lama tidak ditimpa karena penulisan memakai `Files.move` atomik |
| Transaksi tidak valid | Validasi dilakukan sebelum berkas disentuh; `TransaksiTidakValidException` dilempar |

Catatan: Java serialization terikat pada nama package. Berkas `.ser` dari versi default-package lama tidak kompatibel dengan versi ber-package ini; mulai dengan `data/riwayat.ser` baru.

## Dokumentasi

- [docs/class-diagram.md](docs/class-diagram.md) — Class Diagram Mermaid dan pemetaan ke kode.
- [docs/panduan-demo.md](docs/panduan-demo.md) — skenario demo 25 menit, kasus gagal, dan poin tanya jawab per anggota.
- [docs/logbook.md](docs/logbook.md) — logbook pengerjaan (lengkapi tanggal dan kontributor).
- [docs/lampiran-e-ai.md](docs/lampiran-e-ai.md) — draf Lampiran E deklarasi penggunaan AI.

Javadoc HTML dapat dibuka di `build/docs/index.html` setelah perintah `javadoc` dijalankan.
