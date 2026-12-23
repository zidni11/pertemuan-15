# Logbook Pengerjaan Capstone Project

Lengkapi `[tanggal]`, `[nama anggota]`, dan detail kontribusi aktual sebelum pengumpulan. Logbook ini disusun dari riwayat pengembangan proyek dan pekerjaan finalisasi Pertemuan 15.

## Identitas kelompok

- **Mata kuliah:** Pemrograman Berorientasi Objek
- **Topik:** Aplikasi Pembayaran (Transfer Bank, E-Wallet, COD)
- **Anggota:** `[Nama Anggota 1]`, `[Nama Anggota 2]`, `[Nama Anggota 3]`, `[Nama Anggota 4]`
- **Kelas:** `[Kelas]`

## Catatan kegiatan

| No | Tanggal | Pertemuan / Sesi | Kegiatan | Kontributor | Bukti / Artefak | Status |
|---|---|---|---|---|---|---|
| 1 | `[tanggal]` | Pertemuan 11–12 | Membangun model OOP dasar: class, enkapsulasi, inheritance, interface, abstract class, dan polimorfisme pembayaran | `[nama]` | `model/Pembayaran.java`, `Transfer`, `EWallet`, `COD`, interface | Selesai |
| 2 | `[tanggal]` | Pertemuan 13 | Menambahkan validasi transaksi, custom exception, collection, generic, `equals`/`hashCode`, dan serialization riwayat | `[nama]` | `exception/TransaksiTidakValidException.java`, `repository/RiwayatTransaksi.java`, `model/Produk.java` | Selesai |
| 3 | `[tanggal]` | Pertemuan 13 | Menyusun test awal untuk total pembayaran, validasi, status, dan round-trip serialization | `[nama]` | test awal (5 kasus), kemudian diperluas pada Pertemuan 15 | Selesai |
| 4 | `[tanggal]` | Pertemuan 14 | Menambahkan demo konkurensi: unduhan paralel, race condition, dan thread pool | `[nama]` | `app/UnduhanParalel.java`, `DemoRaceCondition.java`, `DemoThreadPool.java`, `Latihan14Main.java` | Selesai |
| 5 | `[tanggal]` | Pertemuan 15 — Sesi 1 | Audit struktur dan gap capstone; memindahkan sumber ke package `app`, `model`, `service`, `repository`, `exception`, dan `test.app` | `[nama]` | Struktur `src/main/java`, `test/app`, `README.md` | Selesai |
| 6 | `[tanggal]` | Pertemuan 15 — Sesi 2 | Menambah `PenyimpananException`, penulisan atomik, pemulihan berkas rusak, dan penanganan exception di `Main` | `[nama]` | `exception/PenyimpananException.java`, `repository/RiwayatTransaksi.java`, `app/Main.java` | Selesai |
| 7 | `[tanggal]` | Pertemuan 15 — Sesi 3 | Memperluas pengujian menjadi 25 test JUnit 5 dan memverifikasi seluruh kasus lulus | `[nama]` | `test/app/DomainTest.java` (13 test), `test/app/PersistenceTest.java` (12 test) | Selesai |
| 8 | `[tanggal]` | Pertemuan 15 — Sesi 4 | Melengkapi Javadoc, README, Class Diagram, panduan demo, logbook, dan Lampiran E | `[nama]` | `README.md`, `docs/class-diagram.md`, `docs/panduan-demo.md`, `docs/lampiran-e-ai.md` | Selesai |
| 9 | `[tanggal]` | Pertemuan 15 — Verifikasi | Kompilasi ulang, menjalankan 25 test, uji Javadoc `-Xdoclint:all`, dan uji manual skenario berkas hilang/rusak | `[nama]` | Ringkasan verifikasi di bawah | Selesai |

## Ringkasan verifikasi akhir

| Pemeriksaan | Perintah / cara | Hasil |
|---|---|---|
| Kompilasi sumber | `javac -Xlint:all -d build/classes $(find src/main/java -name "*.java")` | Berhasil, tanpa warning |
| Kompilasi test | `javac -Xlint:all -cp build/classes:lib/junit-platform-console-standalone-1.11.4.jar -d build/test-classes $(find test -name "*.java")` | Berhasil |
| Unit test | JUnit Platform Console `execute --scan-class-path` | 25 ditemukan, 25 berhasil, 0 gagal |
| Javadoc | `javadoc -Xdoclint:all ... -subpackages app:model:service:repository:exception` | Exit code 0, tanpa warning |
| Demo normal | `java -cp build/classes app.Main` | Exit code 0; riwayat tersimpan dan dimuat ulang |
| Demo berkas rusak | Tulis data rusak ke `data/riwayat.ser`, lalu jalankan `app.Main` | Exit code 0; berkas dicadangkan, pesan error ditampilkan |

## Keputusan teknis penting

1. **Struktur package:** domain di `model`, orkestrasi di `service`, persistensi di `repository`, kesalahan domain di `exception`, dan demo di `app`.
2. **Abstract class + interface:** `Pembayaran` menjadi abstract class karena memiliki state dan template method; interface digunakan untuk kontrak kemampuan (`DapatDibayar`, `DapatDiskon`, `CetakBukti`, `Struk`, `Invoice`).
3. **Checked exception:** `TransaksiTidakValidException` untuk aturan bisnis dan `PenyimpananException extends IOException` untuk kegagalan I/O domain.
4. **Persistensi aman:** berkas hilang menghasilkan list kosong; berkas rusak dicadangkan ke `.rusak-<timestamp>`; penulisan memakai berkas sementara dan `Files.move` atomik.
5. **Kompatibilitas data:** perubahan package membuat berkas `.ser` lama tidak terbaca; mulai dengan `data/riwayat.ser` baru.

## Kendala dan tindak lanjut

| Kendala | Solusi | Tindak lanjut |
|---|---|---|
| Berkas rusak sebelumnya hanya melempar `IOException` mentah | Dibungkus `PenyimpananException` dan berkas dipindahkan ke cadangan | Sudah diuji di `PersistenceTest` |
| Test awal hanya 5 kasus | Ditambah kasus gagal, batas, null, berkas rusak, dan kegagalan tulis | Total 25 test lulus |
| Javadoc awal masih memiliki warning | Ditambah dokumentasi kelas, field, constructor, dan method | `-Xdoclint:all` bersih |
| Nama anggota dan tanggal belum tersedia | Disediakan placeholder | Isi sebelum pengumpulan |
