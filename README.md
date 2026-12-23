# Capstone Project PBO — Aplikasi Pembayaran

Proyek Java OOP untuk memodelkan transaksi pembayaran melalui **Transfer Bank**, **E-Wallet**, dan **COD**, lengkap dengan diskon produk, pelacakan status pesanan, pencetakan bukti, serta riwayat transaksi yang persisten.

## Fitur utama

- **OOP:** abstract class `Pembayaran`, 5 interface (`DapatDibayar`, `DapatDiskon`, `CetakBukti`, `Struk`, `Invoice`), enum `StatusPesanan`, 3 subclass dengan `@Override`, serta `static`, `final`, dan enkapsulasi.
- **Polimorfisme:** total pembayaran berbeda per metode, bukti transaksi dipilih melalui `CetakBukti`, dan diskon diterapkan lewat `Checkout`/`Produk`.
- **CLI interaktif:** `Main` menjalankan menu 0–10 untuk menambah transaksi, melihat daftar, checkout, mencetak bukti, memajukan status, mengelola produk/diskon, menyimpan/memuat riwayat, menghapus semua riwayat, dan menjalankan demo lama.
- **Auto-save:** Menu 1 (Tambah Transaksi), Menu 5 (Majukan Status), dan Menu 9 (Hapus Semua Riwayat) menyimpan otomatis. Jika gagal, perubahan tetap di memori dan ditandai belum tersimpan.
- **Input ketat:** nominal harus bilangan bulat Rupiah positif tanpa titik ribuan, koma, maupun desimal (contoh `150000`), serta tidak melebihi `1_000_000_000`. Notasi ilmiah, `NaN`, `Infinity`, dan nilai `<= 0` ditolak.
- **Produk sesi:** produk dan simulasi diskon hanya hidup selama sesi berjalan dan tidak dipersistensi ke berkas riwayat.
- **Ketahanan:** 2 custom checked exception (`TransaksiTidakValidException`, `PenyimpananException`); input salah, EOF, dan berkas rusak ditangani tanpa menghentikan aplikasi.
- **Persistensi:** `RiwayatTransaksi` menyimpan ke `data/riwayat.ser` secara atomik; berkas hilang menghasilkan list kosong, berkas rusak dicadangkan ke `<nama>.rusak-<timestamp>` lalu dilaporkan sebagai `PenyimpananException`. Riwayat dimuat otomatis saat aplikasi dimulai.
- **Pengujian:** 43 unit test JUnit 5 (Jupiter 5.11.4): 25 test lama tidak diubah + 18 test baru.
- **Dokumentasi:** Javadoc bersih dengan `-Xdoclint:all`, README, Class Diagram, logbook, panduan demo, dan Lampiran E.

## Struktur proyek

```text
pertemuan-15/
├── src/main/java/
│   ├── app/          Main, AplikasiKonsol, DemoPembayaran, Latihan14Main, demo konkurensi
│   ├── model/        Pembayaran, Transfer, EWallet, COD, Produk, StatusPesanan, interface
│   ├── service/      Checkout, AplikasiPembayaran
│   ├── repository/   RiwayatTransaksi
│   └── exception/    TransaksiTidakValidException, PenyimpananException
├── test/app/         DomainTest (13), PersistenceTest (12),
│                     AplikasiPembayaranTest (11), AplikasiKonsolTest (7)
├── data/             lokasi berkas riwayat saat aplikasi berjalan (data/.gitkeep ikut repo)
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

### 2. Jalankan aplikasi CLI

```bash
java -cp build/classes app.Main
```

Saat mulai, aplikasi memuat `data/riwayat.ser` secara otomatis:

- berkas belum ada → mulai dengan riwayat kosong tanpa error;
- berkas rusak → pesan `PenyimpananException` ditampilkan (berkas sudah dicadangkan), lalu menu utama tetap terbuka dengan riwayat kosong.

Menu yang tersedia:

```text
=== APLIKASI PEMBAYARAN ===
1. Tambah Transaksi
2. Lihat Semua Transaksi
3. Proses Checkout
4. Cetak Bukti
5. Majukan Status Pesanan
6. Kelola Produk & Diskon
7. Simpan Riwayat
8. Muat Ulang Riwayat
9. Hapus Semua Riwayat
10. Jalankan Demo Lama
0. Keluar
```

Catatan perilaku:

- Menu 1, 5, dan 9 memicu auto-save. Menu 3 hanya mencetak detail checkout (tidak mengubah state `Pembayaran`) sehingga tidak memicu auto-save.
- Menu 2 menampilkan nomor, jenis, nominal, biaya, total, status, dan total keseluruhan.
- Menu 4 dan 5 memilih transaksi berdasarkan nomor unik (trim + case-insensitive).
- Menu 6 memiliki submenu tambah produk, lihat produk, hitung diskon satu produk, dan terapkan diskon ke semua produk. Perhitungan diskon hanya simulasi; harga `Produk` tidak berubah dan tidak ditandai belum tersimpan.
- Menu 9 menyimpan list kosong ke berkas (tidak menghapus berkasnya).
- Menu 10 menjalankan demo 11 bagian lama memakai direktori sementara; tidak pernah menyentuh `data/riwayat.ser`.

### 3. Kompilasi dan jalankan seluruh test

```bash
mkdir -p build/test-classes
javac -Xlint:all -cp build/classes:lib/junit-platform-console-standalone-1.11.4.jar \
  -d build/test-classes $(find test -name "*.java")

java -jar lib/junit-platform-console-standalone-1.11.4.jar execute \
  --class-path build/classes:build/test-classes \
  --scan-class-path --details=tree
```

Hasil verifikasi terakhir: **43 tests found, 43 tests successful, 0 tests failed** (25 test lama + 18 test baru).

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
| 1 | `[Nama Anggota 1]` | `[NIM]` | Arsitektur, CLI `Main`/`AplikasiKonsol`, integrasi |
| 2 | `[Nama Anggota 2]` | `[NIM]` | Domain/OOP, `Pembayaran` dan subclass |
| 3 | `[Nama Anggota 3]` | `[NIM]` | Persistensi, `AplikasiPembayaran`, exception |
| 4 | `[Nama Anggota 4]` | `[NIM]` | Pengujian, dokumentasi, demo |

## Skenario demo

Ringkasan alur 25 menit tersedia di [docs/panduan-demo.md](docs/panduan-demo.md).

**Normal**

1. Jalankan `java -cp build/classes app.Main`.
2. Tunjukkan Menu 1 untuk menambahkan Transfer, E-Wallet, dan COD; jelaskan auto-save dan validasi nominal.
3. Tunjukkan Menu 2 (nominal, biaya, total, status, total keseluruhan).
4. Tunjukkan Menu 3 (satu transaksi atau semua), Menu 4 (invoice/struk polimorfik), dan Menu 5 (transisi `StatusPesanan`).
5. Tunjukkan Menu 6 (produk dan simulasi diskon; produk tidak dipersistensi).
6. Tunjukkan Menu 7/8 untuk simpan dan muat ulang, lalu Menu 10 untuk demo 11 bagian lama.
7. Jalankan ulang aplikasi untuk menunjukkan riwayat dimuat otomatis.

**Gagal dan pemulihan**

1. **Nominal tidak valid:** masukkan `150.000`, `150,000`, `1e5`, `0`, `-5`, atau `1000000001` di Menu 1. Pesan jelas ditampilkan dan menu utama tetap berjalan.
2. **EOF:** tekan `Ctrl+D`; aplikasi keluar rapi tanpa `NoSuchElementException`.
3. **Berkas belum ada:** hapus `data/riwayat.ser`, lalu jalankan aplikasi. `muat()` mengembalikan list kosong dan aplikasi mulai dengan riwayat kosong.
4. **Berkas rusak:** tulis data sembarang ke `data/riwayat.ser`, lalu jalankan aplikasi. Berkas dipindahkan ke `data/riwayat.ser.rusak-<waktu>`, `PenyimpananException` ditangkap, dan menu utama tetap terbuka dengan riwayat kosong.

Contoh skenario berkas rusak (jalankan di direktori kerja sementara agar `data/riwayat.ser` asli tidak tersentuh):

```bash
mkdir -p /tmp/uji-cli/data
printf 'data-rusak' > /tmp/uji-cli/data/riwayat.ser
(cd /tmp/uji-cli && java -cp /home/zidan/pertemuan-15/build/classes app.Main)
ls /tmp/uji-cli/data
```

## Perilaku persistensi

| Kondisi | Perilaku `RiwayatTransaksi` / `AplikasiPembayaran` |
|---|---|
| Berkas belum ada | `muat()` mengembalikan `ArrayList` kosong; aplikasi mulai kosong tanpa error |
| Berkas valid | Data dideserialisasi dan divalidasi tipenya; dimuat otomatis saat startup |
| Berkas rusak | Berkas dipindahkan ke `<nama>.rusak-<timestamp>`, lalu melempar `PenyimpananException`; list dan flag dirty lama dipertahankan saat gagal muat |
| Path bukan berkas reguler | Melempar `PenyimpananException` tanpa memindahkan path |
| Gagal menulis | Berkas sementara dibersihkan; berkas lama tidak ditimpa karena penulisan memakai `Files.move` atomik; flag dirty tetap `true` |
| Transaksi tidak valid | Validasi dilakukan sebelum berkas disentuh; `TransaksiTidakValidException` dilempar |
| Hapus semua riwayat | `hapusSemuaTransaksi()` mengosongkan memori + `dirty = true`; konsol menyimpan `List.of()` ke berkas |
| Produk/diskon | Hanya state sesi di memori; tidak pernah disimpan ke `.ser` |

Catatan: Java serialization terikat pada nama package. Berkas `.ser` dari versi default-package lama tidak kompatibel dengan versi ber-package ini; mulai dengan `data/riwayat.ser` baru.

## Status berkas data

- `data/riwayat.ser` adalah artefak runtime, di-ignore git melalui pola `*.ser`, dan **dikecualikan** dari `capstone-pertemuan-15.zip`.
- `data/.gitkeep` tetap disertakan agar direktori `data/` ada di repo dan paket zip.
- Semua test JUnit memakai `@TempDir`; smoke test CLI dijalankan di direktori kerja sementara sehingga `data/riwayat.ser` asli tidak disentuh.
- Berkas cadangan hasil uji berakhiran `.rusak-*` dan tidak disertakan dalam zip.

## Dokumentasi

- [docs/class-diagram.md](docs/class-diagram.md) — Class Diagram Mermaid dan pemetaan ke kode.
- [docs/panduan-demo.md](docs/panduan-demo.md) — skenario demo 25 menit, kasus gagal, dan poin tanya jawab per anggota.
- [docs/logbook.md](docs/logbook.md) — logbook pengerjaan (lengkapi tanggal dan kontributor).
- [docs/lampiran-e-ai.md](docs/lampiran-e-ai.md) — draf Lampiran E deklarasi penggunaan AI.

Javadoc HTML dapat dibuka di `build/docs/index.html` setelah perintah `javadoc` dijalankan.
