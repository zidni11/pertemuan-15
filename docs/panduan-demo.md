# Panduan Demo Capstone (25 Menit)

Panduan ini dipakai untuk persiapan dan pelaksanaan demo di depan penguji. Ganti placeholder nama anggota dengan data kelompok sebelum presentasi.

## Persiapan sebelum demo

```bash
# Dari root proyek
mkdir -p build/classes build/test-classes
javac -Xlint:all -d build/classes $(find src/main/java -name "*.java")
javac -Xlint:all -cp build/classes:lib/junit-platform-console-standalone-1.11.4.jar \
  -d build/test-classes $(find test -name "*.java")

# Pastikan kondisi awal bersih
rm -f data/riwayat.ser data/riwayat.ser.rusak-*
```

Opsional: siapkan terminal kedua untuk menjalankan test saat sesi tanya jawab.

## Alokasi waktu

| Menit | Segmen | Isi |
|---|---|---|
| 0–2 | Pembukaan | Tujuan aplikasi, pembagian peran anggota |
| 2–7 | Arsitektur & OOP | Struktur package, Class Diagram, abstract class vs interface |
| 7–13 | Demo normal OOP | Bagian 1–9 `app.Main`: total, diskon, checkout, bukti, status |
| 13–17 | Demo gagal | Bagian 10 `app.Main` + berkas rusak/hilang |
| 17–21 | Persistensi | Bagian 11, jalankan ulang aplikasi, tunjukkan berkas cadangan |
| 21–23 | Pengujian & Javadoc | Jalankan test (25 lulus), tunjukkan Javadoc bersih |
| 23–25 | Penutup & tanya jawab | Ringkasan dan pertanyaan penguji |

## Skenario normal

Jalankan:

```bash
java -cp build/classes app.Main
```

Poin yang ditunjukkan:

1. **Bagian 1 — `DapatDibayar`:** total Transfer Rp154.000, E-Wallet Rp76.125, COD Rp100.000/ Rp150.000.
2. **Bagian 2 — `DapatDiskon`:** Produk Rp450.000 dengan diskon 15% menghasilkan potongan Rp67.500 dan harga akhir Rp382.500.
3. **Bagian 3 — template method:** `Checkout.prosesCheckout()` memanggil `p.proses()` dan hasilnya mengikuti subclass.
4. **Bagian 4–6 — interface turunan:** bukti dicetak polimorfik melalui `CetakBukti`; Transfer memakai invoice, E-Wallet/COD memakai struk.
5. **Bagian 7–9 — static, enum, wrapper:** counter transaksi, transisi `BARU → DIBAYAR → DIKIRIM → SELESAI`, autoboxing/unboxing.
6. **Bagian 11 — persistensi:** pertama kali dijalankan, berkas belum ada sehingga muncul 0 transaksi; aplikasi membuat `data/riwayat.ser` dan memuat 4 transaksi. Jalankan ulang untuk menunjukkan data dimuat dari berkas.

```bash
# Jalankan sekali lagi untuk menunjukkan persistensi antar-run
java -cp build/classes app.Main
```

Keluaran yang diharapkan pada bagian 11:

```text
Riwayat dimuat dari data/riwayat.ser
Jumlah transaksi dimuat: 4
```

## Skenario gagal

### 1. Nominal melebihi batas dan status sudah selesai

Sudah termasuk dalam `app.Main` bagian 10. Yang dijelaskan:

- `validasiTransaksi()` melempar `TransaksiTidakValidException` untuk nominal di atas `BATAS_MAKSIMAL_TRANSAKSI`.
- `majukanStatus()` melempar exception yang sama saat status sudah `SELESAI`.
- Exception ditangkap dan dicetak, aplikasi tetap berjalan sampai akhir.

### 2. Berkas belum ada

```bash
rm -f data/riwayat.ser
java -cp build/classes app.Main
```

Yang dijelaskan: `muat()` memeriksa `Files.notExists(berkas)` dan mengembalikan `ArrayList` kosong, bukan melempar exception. Aplikasi lalu membuat data awal.

### 3. Berkas rusak

```bash
printf 'data-rusak' > data/riwayat.ser
java -cp build/classes app.Main
ls data
```

Yang dijelaskan:

- `ObjectInputStream` gagal membaca berkas.
- `RiwayatTransaksi.muat()` memindahkan berkas ke `data/riwayat.ser.rusak-<timestamp>`.
- Method melempar `PenyimpananException` dengan cause asli.
- `Main` menangkap exception, mencetak pesan, dan selesai dengan exit code `0`.
- Berkas rusak tidak hilang dan tidak ditimpa.

### 4. Gagal menulis tidak merusak berkas lama

Tidak perlu demo manual; tunjukkan test `transaksiTidakValidTidakMenimpaRiwayatLama` dan `kegagalanMenulisTujuanTidakMeninggalkanBerkasSementara` di `PersistenceTest`. Jelaskan bahwa `simpan()` memvalidasi semua data, menulis ke berkas sementara, lalu memindahkannya dengan `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`.

## Menjalankan test dan Javadoc

```bash
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute \
  --class-path build/classes:build/test-classes \
  --scan-class-path --details=tree
```

Tunjukkan ringkasan: 25 test ditemukan, 25 berhasil, 0 gagal.

```bash
javadoc -Xdoclint:all -d build/docs -sourcepath src/main/java \
  -subpackages app:model:service:repository:exception
```

Tunjukkan bahwa perintah selesai dengan exit code `0` tanpa warning.

## Ringkasan tanya jawab per anggota

Placeholder peran dapat disesuaikan dengan jumlah anggota kelompok.

| Anggota | Fokus | Poin jawaban kunci |
|---|---|---|
| Anggota 1 `[Nama]` | Arsitektur & OOP | **Abstract class vs interface:** `Pembayaran` abstrak karena menyimpan state dan perilaku bersama serta template method; interface untuk kemampuan yang bisa dimiliki objek lintas hierarki. **Package:** `model` domain, `service` orkestrasi, `repository` I/O, `exception` kesalahan domain, `app` demo. |
| Anggota 2 `[Nama]` | Domain & polimorfisme | **Titik polimorfisme:** `hitungBiaya()`/`proses()`, `Checkout.cetakDaftarBukti()`, `Checkout.terapkanDiskon()`, `RiwayatTransaksi.muat()` mengembalikan `List<Pembayaran>`. **Enkapsulasi:** field `private`/`protected` dengan getter dan validasi konstruktor. **`static`/`final`/`enum`:** counter `jumlahTransaksi`, `formatRupiah`, `proses()` final, `StatusPesanan`. |
| Anggota 3 `[Nama]` | Persistensi & exception | **Berkas hilang:** `muat()` mengembalikan list kosong. **Berkas rusak:** dipindah ke `.rusak-<timestamp>`, lalu `PenyimpananException`. **Checked exception:** `TransaksiTidakValidException` dan `PenyimpananException` memaksa pemanggil menangani; `PenyimpananException` turunan `IOException` agar kompatibel dengan I/O standar. **Aman saat menulis:** validasi dulu, tulis ke `.tmp`, lalu move atomik. |
| Anggota 4 `[Nama]` | Pengujian & dokumentasi | **JUnit 5:** 25 test (13 `DomainTest`, 12 `PersistenceTest`), mencakup sukses dan gagal dengan `assertThrows`, `@TempDir` untuk isolasi berkas. **Mengapa uji gagal:** memastikan exception dan jalur pemulihan benar, bukan hanya jalur bahagia. **Javadoc:** seluruh kelas/field/method publik terdokumentasi, `-Xdoclint:all` tanpa warning. |

## Pertanyaan penguji yang sering muncul

1. **Mengapa tidak memakai satu interface saja untuk semua pembayaran?**
   Interface tidak dapat menyimpan state (`nomor`, `jumlah`, `status`) dan tidak cocok untuk perilaku bersama dengan urutan tetap (`proses()`). Abstract class tepat untuk kerangka bersama; interface tetap dipakai untuk kontrak kemampuan.
2. **Di mana `@Override` terlihat?**
   `Transfer`, `EWallet`, dan `COD` meng-override `hitungBiaya()`, `detailPembayaran()`, serta metode bukti (`cetakInvoice`/`cetakStruk`); `Produk` meng-override `hitungDiskon`, `hitungHargaSetelahDiskon`, `equals`, `hashCode`, `toString`.
3. **Apa yang terjadi jika `data/` belum ada?**
   `simpan()` memanggil `Files.createDirectories(induk)` sebelum membuat berkas sementara.
4. **Mengapa `PenyimpananException` mewarisi `IOException`?**
   Kegagalan baca/tulis adalah masalah I/O; dengan pewarisan ini kode lama yang menangani `IOException` tetap kompatibel, sementara pesan domain lebih spesifik.
5. **Apakah exception input salah membuat aplikasi berhenti?**
   Tidak. `Main` menangkap `TransaksiTidakValidException` dan `PenyimpananException` di level atas; demo tetap selesai dengan exit code `0`.
6. **Mengapa berkas `.ser` lama tidak bisa dibaca setelah package diubah?**
   Java serialization menyimpan nama class lengkap termasuk package. Berkas dari versi default-package tidak kompatibel; ini didokumentasikan dan data baru dibuat pada `data/riwayat.ser`.
