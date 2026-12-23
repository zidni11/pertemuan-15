# Lampiran E — Deklarasi Penggunaan Kecerdasan Artifisial

> **Petunjuk:** dokumen ini adalah draf. Isi identitas, sesuaikan rincian dengan penggunaan aktual kelompok, dan tanda tangani sebelum dilampirkan pada laporan. Jangan mencantumkan nama atau NIM yang belum diverifikasi.

## 1. Identitas kelompok

| Field | Keterangan |
|---|---|
| Mata kuliah | Pemrograman Berorientasi Objek |
| Judul proyek | Capstone Project — Aplikasi Pembayaran |
| Kelas | `[Kelas]` |
| Anggota | `[Nama Anggota 1]` / `[Nama Anggota 2]` / `[Nama Anggota 3]` / `[Nama Anggota 4]` |
| NIM | `[NIM masing-masing]` |
| Dosen pengampu | `[Nama Dosen]` |

## 2. Jenis AI yang digunakan

| Jenis | Nama / versi | Cara akses |
|---|---|---|
| Asisten pemrograman AI | `opencode` (model asisten bahasa) | CLI di lingkungan kerja kelompok |

## 3. Rincian penggunaan

| No | Bagian pekerjaan | Bentuk bantuan AI | Hasil yang digunakan | Verifikasi yang dilakukan kelompok |
|---|---|---|---|---|
| 1 | Audit struktur proyek | Membandingkan struktur awal dengan daftar periksa capstone | Daftar gap package, test, exception, persistensi, dan dokumentasi | Kelompok memeriksa langsung isi folder dan kode yang ada |
| 2 | Restrukturisasi package | Saran pemetaan class ke `app`, `model`, `service`, `repository`, `exception` | Perubahan `package`, `import`, dan pemindahan berkas tanpa mengubah logika inti | Kompilasi ulang dengan `javac -Xlint:all` dan menjalankan test |
| 3 | Ketahanan aplikasi | Saran `PenyimpananException`, cadangan berkas rusak, dan penulisan atomik | Pembaruan `RiwayatTransaksi` dan penanganan exception di `Main` | Uji unit berkas hilang/rusak dan uji manual aplikasi |
| 4 | Pengujian | Saran skenario sukses/gagal untuk JUnit 5 | Penambahan kasus uji pada `DomainTest` dan `PersistenceTest` | Menjalankan seluruh test: 25 lulus, 0 gagal |
| 5 | Dokumentasi | Bantuan menyusun Javadoc, README, Class Diagram, panduan demo, dan draf Lampiran E | Draf dokumentasi di `README.md`, `docs/`, dan komentar Javadoc | Menyesuaikan isi dengan kode aktual, mengisi data kelompok, dan memeriksa ulang pernyataan |
| 6 | CLI interaktif | Saran desain pemisahan `AplikasiPembayaran`/`AplikasiKonsol`, auto-save, dirty flag, parsing nominal ketat, dan konfirmasi `y/n` | Implementasi menu 0–10, `DemoPembayaran` dengan direktori sementara | Kompilasi `-Xlint:all`, 43 test JUnit, dan smoke test CLI di direktori sementara |
| 7 | Pengujian tambahan | Saran skenario `AplikasiPembayaranTest` dan `AplikasiKonsolTest` | 18 test baru (duplikat, parsing, dirty flag, EOF, berkas rusak, diskon, demo) | Menjalankan seluruh test: 43 lulus, 0 gagal; 25 test lama tidak diubah |
| 8 | Pemeriksaan akhir | Saran perintah kompilasi, JUnit, `javadoc -Xdoclint:all`, dan regenerasi zip | Perintah verifikasi dan ringkasan hasil | Perintah dijalankan dan hasilnya diperiksa langsung oleh kelompok |

## 4. Bagian yang tidak menggunakan AI

- Pengambilan keputusan akhir mengenai desain, cakupan fitur, dan pembagian tugas kelompok.
- Pengujian langsung aplikasi dan interpretasi hasil demo di depan penguji.
- Pengisian data identitas, tanggal, kontribusi anggota, serta penandatanganan deklarasi.
- Pernyataan lisan saat presentasi dan sesi tanya jawab.

## 5. Batasan dan tanggung jawab

1. Kelompok **tidak** menggunakan AI untuk mengarang data hasil pengujian, nama anggota, referensi, atau klaim yang tidak dapat dibuktikan.
2. Setiap saran AI diperlakukan sebagai usulan yang harus diperiksa terhadap kode dan kebutuhan proyek. Perubahan hanya dipertahankan jika lolos kompilasi dan pengujian.
3. Seluruh kode yang diserahkan telah dibaca, dipahami, dan diverifikasi oleh anggota kelompok. Kelompok bertanggung jawab penuh atas kebenaran, keamanan, dan orisinalitas karya.
4. Ringkasan penggunaan AI ini dilaporkan secara jujur dan dapat diperbarui apabila terdapat penggunaan alat AI lain selama pengerjaan.

## 6. Pernyataan

Kami yang bertanda tangan di bawah ini menyatakan bahwa deklarasi penggunaan kecerdasan artifisial di atas benar dan lengkap sesuai pengetahuan kami. Kami memahami bahwa ketidakjujuran akademik dapat dikenai sanksi sesuai peraturan yang berlaku.

| Nama | NIM | Peran | Tanda tangan | Tanggal |
|---|---|---|---|---|
| `[Nama Anggota 1]` | `[NIM]` | Arsitektur, CLI `Main`/`AplikasiKonsol`, integrasi | | |
| `[Nama Anggota 2]` | `[NIM]` | Domain/OOP, `Pembayaran` dan subclass | | |
| `[Nama Anggota 3]` | `[NIM]` | Persistensi, `AplikasiPembayaran`, exception | | |
| `[Nama Anggota 4]` | `[NIM]` | Pengujian, dokumentasi, demo | | |

## 7. Bukti verifikasi yang dapat dilampirkan

- Ringkasan JUnit: 43 test ditemukan, 43 berhasil, 0 gagal (25 test lama + 18 test baru).
- Javadoc: `javadoc -Xdoclint:all` selesai tanpa warning.
- Smoke test CLI dan status `data/riwayat.ser`: lihat `README.md` dan `docs/logbook.md`.
- Logbook dan pembagian kontribusi: `docs/logbook.md`.
- Panduan demo dan poin tanya jawab: `docs/panduan-demo.md`.
- Class Diagram dan pemetaan kode: `docs/class-diagram.md`.
