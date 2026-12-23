# Panduan Demo Capstone (25 Menit)

Panduan ini dipakai untuk persiapan dan pelaksanaan demo di depan penguji. Ganti placeholder nama anggota dengan data kelompok sebelum presentasi.

## Persiapan sebelum demo

```bash
# Dari root proyek
mkdir -p build/classes build/test-classes
javac -Xlint:all -d build/classes $(find src/main/java -name "*.java")
javac -Xlint:all -cp build/classes:lib/junit-platform-console-standalone-1.11.4.jar \
  -d build/test-classes $(find test -name "*.java")
```

Untuk demo kasus berkas hilang/rusak, gunakan direktori kerja sementara agar `data/riwayat.ser` asli tidak tersentuh:

```bash
mkdir -p /tmp/demo-cli
(cd /tmp/demo-cli && java -cp /home/zidan/pertemuan-15/build/classes app.Main)
```

Opsional: siapkan terminal kedua untuk menjalankan test saat sesi tanya jawab.

## Alokasi waktu

| Menit | Segmen | Isi |
|---|---|---|
| 0–4 | Arsitektur & OOP | Struktur package, Class Diagram, abstract class vs interface |
| 4–8 | Persistensi | `RiwayatTransaksi`, berkas rusak/hilang, pemulihan |
| 8–16 | Demo CLI | Menu 1–6: tambah, lihat, checkout, bukti, status, produk/diskon |
| 16–20 | Demo persistensi & demo lama | Menu 7–10, auto-save, muat ulang, demo 11 bagian |
| 20–23 | Pengujian & Javadoc | Jalankan 43 test, tunjukkan Javadoc bersih |
| 23–25 | Penutup & tanya jawab | Ringkasan dan pertanyaan penguji |

## Skenario normal

Jalankan:

```bash
java -cp build/classes app.Main
```

Saat mulai, aplikasi memuat `data/riwayat.ser` otomatis. Poin yang ditunjukkan:

1. **Menu 1 — Tambah Transaksi:** tambahkan Transfer (nominal `150000`, bank `BCA`), E-Wallet (`75000`, `GoPay`), dan COD (`90000`, alamat). Tunjukkan total berbeda: Rp154.000, Rp76.125, Rp100.000.
2. **Menu 2 — Lihat Semua Transaksi:** tunjukkan nomor, jenis, nominal, biaya, total, status, dan total keseluruhan.
3. **Menu 3 — Proses Checkout:** pilih satu transaksi berdasarkan nomor atau semua transaksi. Jelaskan `Checkout.prosesCheckout()` memanggil `p.proses()` dan hanya mencetak, sehingga tidak memicu auto-save.
4. **Menu 4 — Cetak Bukti:** tunjukkan polimorfisme `CetakBukti`: Transfer memakai invoice, E-Wallet/COD memakai struk.
5. **Menu 5 — Majukan Status Pesanan:** tunjukkan transisi `BARU → DIBAYAR → DIKIRIM → SELESAI`, lalu coba majukan lagi untuk menunjukkan `TransaksiTidakValidException`.
6. **Menu 6 — Kelola Produk & Diskon:** tambah produk, lihat produk, hitung diskon satu produk, dan terapkan diskon ke semua produk. Tekankan catatan output bahwa perhitungan hanya simulasi, harga `Produk` tidak berubah, dan produk tidak dipersistensi.
7. **Menu 7/8 — Simpan dan Muat Ulang:** simpan riwayat, lalu muat ulang. Jelaskan auto-save pada Menu 1, 5, dan 9.
8. **Menu 10 — Jalankan Demo Lama:** demo 11 bagian berjalan memakai direktori sementara; tidak menyentuh `data/riwayat.ser`.
9. **Restart aplikasi:** keluar dengan `0`, jalankan ulang, tunjukkan riwayat dimuat otomatis.

Contoh keluaran startup saat riwayat valid:

```text
Riwayat dimuat: 4 transaksi.
=== APLIKASI PEMBAYARAN ===
...
```

## Skenario gagal

### 1. Nominal tidak valid

Di Menu 1, coba masukkan `150.000`, `150,000`, `1e5`, `0`, `-5`, atau `1000000001`. Yang dijelaskan:

- `parseNominal()` memvalidasi digit polos (`^\d+$`) sebelum `Double.parseDouble`.
- Titik ribuan, koma, desimal, notasi ilmiah, `NaN`/`Infinity`, nilai `<= 0`, dan nilai di atas `1_000_000_000` ditolak dengan pesan jelas.
- Menu utama tetap berjalan; transaksi tidak ditambahkan.

### 2. EOF

Tekan `Ctrl+D` di menu mana pun. `hasNextLine()` mendeteksi akhir input, aplikasi mencetak pesan dan keluar rapi tanpa `NoSuchElementException`, tanpa menutup `Scanner`, dan tanpa `System.exit`.

### 3. Berkas belum ada

Jalankan aplikasi di direktori kerja sementara yang belum memiliki `data/riwayat.ser`:

```bash
mkdir -p /tmp/demo-hilang
(cd /tmp/demo-hilang && java -cp /home/zidan/pertemuan-15/build/classes app.Main)
```

Yang dijelaskan: `muat()` memeriksa `Files.notExists(berkas)` dan mengembalikan `ArrayList` kosong, bukan melempar exception. Aplikasi mulai dengan riwayat kosong.

### 4. Berkas rusak saat startup

```bash
mkdir -p /tmp/demo-rusak/data
printf 'data-rusak' > /tmp/demo-rusak/data/riwayat.ser
(cd /tmp/demo-rusak && java -cp /home/zidan/pertemuan-15/build/classes app.Main)
ls /tmp/demo-rusak/data
```

Yang dijelaskan:

- `ObjectInputStream` gagal membaca berkas.
- `RiwayatTransaksi.muat()` memindahkan berkas ke `data/riwayat.ser.rusak-<timestamp>`.
- Method melempar `PenyimpananException` dengan cause asli.
- `AplikasiKonsol` menangkap exception, mencetak pesan `[GAGAL MEMUAT]`, lalu tetap masuk menu utama dengan riwayat kosong.
- Berkas rusak tidak hilang dan tidak ditimpa; cadangan berakhiran `.rusak-*`.

### 5. Auto-save gagal

Jalankan aplikasi dengan path `data/riwayat.ser` berupa direktori (di direktori sementara). Saat Menu 1/5/9 memicu auto-save, pesan `[GAGAL SIMPAN]` muncul, perubahan tetap di memori, dan status dirty (`[!] Ada perubahan belum tersimpan.`) dipertahankan agar bisa disimpan ulang lewat Menu 7.

### 6. Gagal menulis tidak merusak berkas lama

Tunjukkan test `transaksiTidakValidTidakMenimpaRiwayatLama` dan `kegagalanMenulisTujuanTidakMeninggalkanBerkasSementara` di `PersistenceTest`. Jelaskan bahwa `simpan()` memvalidasi semua data, menulis ke berkas sementara, lalu memindahkannya dengan `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`.

## Menjalankan test dan Javadoc

```bash
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute \
  --class-path build/classes:build/test-classes \
  --scan-class-path --details=tree
```

Tunjukkan ringkasan: 43 test ditemukan, 43 berhasil, 0 gagal (25 test lama + 18 test baru).

```bash
javadoc -Xdoclint:all -d build/docs -sourcepath src/main/java \
  -subpackages app:model:service:repository:exception
```

Tunjukkan bahwa perintah selesai dengan exit code `0` tanpa warning.

## Ringkasan tanya jawab per anggota

Placeholder peran dapat disesuaikan dengan jumlah anggota kelompok.

| Anggota | Fokus | Poin jawaban kunci |
|---|---|---|
| Anggota 1 `[Nama]` | Arsitektur & OOP | **Abstract class vs interface:** `Pembayaran` abstrak karena menyimpan state dan perilaku bersama serta template method; interface untuk kemampuan yang bisa dimiliki objek lintas hierarki. **Package:** `model` domain, `service` orkestrasi, `repository` I/O, `exception` kesalahan domain, `app` CLI/demo. **Pemisahan lapisan:** `AplikasiPembayaran` tanpa `Scanner`/`System.out`; `AplikasiKonsol` menangani presentasi. |
| Anggota 2 `[Nama]` | Domain & polimorfisme | **Titik polimorfisme:** `hitungBiaya()`/`proses()`, `Checkout.cetakDaftarBukti()`, `Checkout.terapkanDiskon()`, `RiwayatTransaksi.muat()` mengembalikan `List<Pembayaran>`. **Enkapsulasi:** field `private`/`protected` dengan getter dan validasi konstruktor. **`static`/`final`/`enum`:** counter `jumlahTransaksi`, `formatRupiah`, `proses()` final, `StatusPesanan`. |
| Anggota 3 `[Nama]` | Persistensi & exception | **Berkas hilang:** `muat()` mengembalikan list kosong. **Berkas rusak:** dipindah ke `.rusak-<timestamp>`, lalu `PenyimpananException`; list dan dirty lama dipertahankan. **Auto-save & dirty:** hanya mutasi transaksi yang menandai dirty; produk/diskon tidak. **Checked exception:** `TransaksiTidakValidException` dan `PenyimpananException` memaksa pemanggil menangani; `PenyimpananException` turunan `IOException`. **Aman saat menulis:** validasi dulu, tulis ke `.tmp`, lalu move atomik. |
| Anggota 4 `[Nama]` | Pengujian & dokumentasi | **JUnit 5:** 43 test (13 `DomainTest`, 12 `PersistenceTest`, 11 `AplikasiPembayaranTest`, 7 `AplikasiKonsolTest`), mencakup sukses/gagal, duplikat, parsing nominal, EOF, `y/n`, berkas rusak, diskon, dan demo. Semua test berbasis `@TempDir`. **Mengapa uji gagal:** memastikan exception dan jalur pemulihan benar. **Javadoc:** seluruh kelas/field/constructor/method publik terdokumentasi, `-Xdoclint:all` tanpa warning. |

## Pertanyaan penguji yang sering muncul

1. **Mengapa tidak memakai satu interface saja untuk semua pembayaran?**
   Interface tidak dapat menyimpan state (`nomor`, `jumlah`, `status`) dan tidak cocok untuk perilaku bersama dengan urutan tetap (`proses()`). Abstract class tepat untuk kerangka bersama; interface tetap dipakai untuk kontrak kemampuan.
2. **Di mana `@Override` terlihat?**
   `Transfer`, `EWallet`, dan `COD` meng-override `hitungBiaya()`, `detailPembayaran()`, serta metode bukti (`cetakInvoice`/`cetakStruk`); `Produk` meng-override `hitungDiskon`, `hitungHargaSetelahDiskon`, `equals`, `hashCode`, `toString`.
3. **Apa yang terjadi jika `data/` belum ada?**
   `simpan()` memanggil `Files.createDirectories(induk)` sebelum membuat berkas sementara.
4. **Mengapa `PenyimpananException` mewarisi `IOException`?**
   Kegagalan baca/tulis adalah masalah I/O; dengan pewarisan ini kode lama yang menangani `IOException` tetap kompatibel, sementara pesan domain lebih spesifik.
5. **Apakah input salah membuat aplikasi berhenti?**
   Tidak. Validasi input, `TransaksiTidakValidException`, `PenyimpananException`, dan EOF ditangani di `AplikasiKonsol`; loop menu tetap berjalan atau keluar rapi.
6. **Apakah produk dan diskon tersimpan?**
   Tidak. Produk/diskon hanya hidup selama sesi dan bukan bagian dari serialization `Pembayaran`. Menu 6 menampilkan catatan simulasi bahwa harga `Produk` tidak diubah.
7. **Mengapa Menu 3 tidak auto-save?**
   `Checkout.prosesCheckout()` hanya memanggil `Pembayaran.proses()` yang mencetak detail; tidak ada state transaksi yang berubah. Karena itu `dirty` tidak berubah dan auto-save tidak diperlukan.
8. **Mengapa berkas `.ser` lama tidak bisa dibaca setelah package diubah?**
   Java serialization menyimpan nama class lengkap termasuk package. Berkas dari versi default-package tidak kompatibel; ini didokumentasikan dan data baru dibuat pada `data/riwayat.ser`.
