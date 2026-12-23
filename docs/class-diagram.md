# Class Diagram dan Pemetaan ke Kode

Diagram berikut menggunakan Mermaid sehingga dapat dirender di GitHub, VS Code, atau Mermaid Live Editor.

```mermaid
classDiagram
    direction LR

    class Pembayaran {
        <<abstract>>
        +String GARIS_PEMISAH
        +double BATAS_MAKSIMAL_TRANSAKSI
        #String nomor
        #double jumlah
        -StatusPesanan status
        +Pembayaran(String nomor, double jumlah)
        +getNomor() String
        +getJumlah() double
        +getStatus() StatusPesanan
        +getJumlahTransaksi() int
        +validasiTransaksi() void
        +majukanStatus() StatusPesanan
        +hitungTotalBayar() double
        +hitungBiaya()* long
        #detailPembayaran() String
        +proses() void
        +formatRupiah(double nilai) String
    }

    class DapatDibayar {
        <<interface>>
        +hitungTotalBayar() double
    }

    class DapatDiskon {
        <<interface>>
        +double PERSEN_MIN
        +double PERSEN_MAKS
        +hitungDiskon(double persenDiskon) double
        +hitungHargaSetelahDiskon(double persenDiskon) double
        +validasiPersenDiskon(double persenDiskon) void
    }

    class CetakBukti {
        <<interface>>
        +cetakBukti() void
    }

    class Struk {
        <<interface>>
        +cetakStruk() void
        +cetakBukti() void
    }

    class Invoice {
        <<interface>>
        +cetakInvoice() void
        +cetakBukti() void
    }

    class Transfer {
        -long BIAYA_ADMIN
        -String bank
        +Transfer(String nomor, double jumlah, String bank)
        +getBank() String
        +hitungBiaya() long
        #detailPembayaran() String
        +cetakInvoice() void
    }

    class EWallet {
        -double PERSEN_BIAYA
        -String namaAkun
        +EWallet(String nomor, double jumlah, String namaAkun)
        +getNamaAkun() String
        +hitungBiaya() long
        #detailPembayaran() String
        +cetakStruk() void
    }

    class COD {
        -double AMBANG_BIAYA_GRATIS
        -long BIAYA_ONGKIR
        -String alamatPengiriman
        +COD(String nomor, double jumlah, String alamatPengiriman)
        +getAlamatPengiriman() String
        +hitungBiaya() long
        #detailPembayaran() String
        +cetakStruk() void
    }

    class Produk {
        -String kodeProduk
        -String namaProduk
        -double harga
        +Produk(String kodeProduk, String namaProduk, double harga)
        +getKodeProduk() String
        +getNamaProduk() String
        +getHarga() double
        +hitungDiskon(double persenDiskon) double
        +hitungHargaSetelahDiskon(double persenDiskon) double
        +toString() String
        +equals(Object obj) boolean
        +hashCode() int
    }

    class StatusPesanan {
        <<enumeration>>
        BARU
        DIBAYAR
        DIKIRIM
        SELESAI
        -String keterangan
        +getKeterangan() String
        +berikutnya() StatusPesanan
    }

    class Checkout {
        +Checkout()
        +prosesCheckout(List~Pembayaran~ daftarPembayaran) void
        +cetakDaftarBukti(List~CetakBukti~ daftarBukti) void
        +terapkanDiskon(List~DapatDiskon~ daftar, double persenDiskon) void
    }

    class RiwayatTransaksi {
        -Path berkas
        +RiwayatTransaksi(Path berkas)
        +simpan(List~Pembayaran~ daftarTransaksi) void
        +muat() List~Pembayaran~
        +getBerkas() Path
    }

    class TransaksiTidakValidException {
        <<checked exception>>
    }

    class PenyimpananException {
        <<checked exception>>
    }

    class AplikasiPembayaran {
        -RiwayatTransaksi riwayat
        -List~Pembayaran~ daftarTransaksi
        -List~Produk~ daftarProduk
        -boolean dirty
        +AplikasiPembayaran(RiwayatTransaksi riwayat)
        +getTransaksi() List~Pembayaran~
        +getProduk() List~Produk~
        +adaPerubahanBelumTersimpan() boolean
        +tambahTransfer(String nomor, double jumlah, String bank) Pembayaran
        +tambahEWallet(String nomor, double jumlah, String namaAkun) Pembayaran
        +tambahCOD(String nomor, double jumlah, String alamatPengiriman) Pembayaran
        +cariTransaksi(String nomor) Optional~Pembayaran~
        +majukanStatus(String nomor) StatusPesanan
        +hapusSemuaTransaksi() void
        +tambahProduk(String kode, String nama, double harga) Produk
        +cariProduk(String kode) Optional~Produk~
        +simpanRiwayat() void
        +muatRiwayat() void
    }

    class AplikasiKonsol {
        -AplikasiPembayaran aplikasi
        -Scanner input
        -PrintStream out
        -Checkout checkout
        +AplikasiKonsol(AplikasiPembayaran aplikasi, Scanner input, PrintStream out)
        +jalankan() void
        +parseNominal(String teks) double
    }

    class DemoPembayaran {
        +jalankan() void
    }

    class Main {
        +main(String[] args) void
    }

    Pembayaran ..|> DapatDibayar : implements
    Pembayaran ..> StatusPesanan : memiliki status
    Pembayaran ..> TransaksiTidakValidException : melempar
    Pembayaran <|-- Transfer
    Pembayaran <|-- EWallet
    Pembayaran <|-- COD

    Transfer ..|> Invoice : implements
    EWallet ..|> Struk : implements
    COD ..|> Struk : implements
    Struk --|> CetakBukti : extends
    Invoice --|> CetakBukti : extends
    Produk ..|> DapatDiskon : implements

    Checkout ..> Pembayaran : memproses
    Checkout ..> CetakBukti : mencetak
    Checkout ..> DapatDiskon : memberi diskon
    RiwayatTransaksi ..> Pembayaran : menyimpan/memuat
    RiwayatTransaksi ..> PenyimpananException : melempar
    AplikasiPembayaran ..> RiwayatTransaksi : menyimpan/memuat
    AplikasiPembayaran ..> Pembayaran : mengelola
    AplikasiPembayaran ..> Produk : mengelola sesi
    AplikasiKonsol ..> AplikasiPembayaran : memanggil operasi
    AplikasiKonsol ..> Checkout : mencetak/memproses
    AplikasiKonsol ..> DemoPembayaran : menjalankan demo
    Main ..> RiwayatTransaksi : menyiapkan
    Main ..> AplikasiPembayaran : menyiapkan
    Main ..> AplikasiKonsol : menjalankan
```

Catatan: `Pembayaran`, `Transfer`, `EWallet`, `COD`, dan `StatusPesanan` juga mengimplementasikan `java.io.Serializable` agar dapat disimpan di riwayat. Relasi ke `Serializable` tidak digambar agar fokus pada domain.

## Pemetaan diagram ke berkas

| Elemen diagram | Berkas sumber | Peran |
|---|---|---|
| `Pembayaran` | `src/main/java/model/Pembayaran.java` | Abstract class, template method `proses()`, validasi, status, counter statis |
| `DapatDibayar` | `src/main/java/model/DapatDibayar.java` | Interface kontrak total pembayaran |
| `DapatDiskon` | `src/main/java/model/DapatDiskon.java` | Interface diskon + validasi persen statis |
| `CetakBukti` | `src/main/java/model/CetakBukti.java` | Interface dasar pencetakan bukti |
| `Struk` | `src/main/java/model/Struk.java` | Interface turunan `CetakBukti`, default method ke `cetakStruk()` |
| `Invoice` | `src/main/java/model/Invoice.java` | Interface turunan `CetakBukti`, default method ke `cetakInvoice()` |
| `Transfer` | `src/main/java/model/Transfer.java` | Subclass dengan biaya admin tetap dan invoice |
| `EWallet` | `src/main/java/model/EWallet.java` | Subclass dengan biaya 1,5% dan struk |
| `COD` | `src/main/java/model/COD.java` | Subclass dengan ongkir bersyarat dan struk |
| `Produk` | `src/main/java/model/Produk.java` | Implementasi `DapatDiskon`, `equals`/`hashCode` berbasis kode |
| `StatusPesanan` | `src/main/java/model/StatusPesanan.java` | Enum status dan transisi `berikutnya()` |
| `Checkout` | `src/main/java/service/Checkout.java` | Layanan pemrosesan transaksi, bukti, dan diskon |
| `RiwayatTransaksi` | `src/main/java/repository/RiwayatTransaksi.java` | Repositori serialization atomik dan pemulihan berkas rusak |
| `TransaksiTidakValidException` | `src/main/java/exception/TransaksiTidakValidException.java` | Checked exception aturan bisnis |
| `PenyimpananException` | `src/main/java/exception/PenyimpananException.java` | Checked exception I/O domain, turunan `IOException` |
| `AplikasiPembayaran` | `src/main/java/service/AplikasiPembayaran.java` | State transaksi/produk sesi, flag dirty, integrasi riwayat, tanpa I/O konsol |
| `AplikasiKonsol` | `src/main/java/app/AplikasiKonsol.java` | Menu interaktif, parsing input ketat, konfirmasi `y/n`, auto-save, peringatan dirty |
| `DemoPembayaran` | `src/main/java/app/DemoPembayaran.java` | Demo 11 bagian lama dengan direktori sementara untuk persistensi |
| `Main` | `src/main/java/app/Main.java` | Titik masuk CLI: menyiapkan repositori, layanan, scanner, lalu menjalankan konsol |
| `DomainTest` | `test/app/DomainTest.java` | 13 test domain, OOP, dan validasi |
| `PersistenceTest` | `test/app/PersistenceTest.java` | 12 test persistensi, berkas rusak, dan exception |
| `AplikasiPembayaranTest` | `test/app/AplikasiPembayaranTest.java` | 11 test layanan, dirty flag, duplikat, parsing nominal, dan gagal muat |
| `AplikasiKonsolTest` | `test/app/AplikasiKonsolTest.java` | 7 test simulasi konsol: EOF, auto-save, `y/n`, berkas rusak, diskon, demo |

## Titik polimorfisme di kode

1. `Pembayaran.proses()` memanggil `hitungBiaya()` dan `detailPembayaran()` yang di-override oleh `Transfer`, `EWallet`, dan `COD`.
2. `Checkout.prosesCheckout(List<Pembayaran>)` memanggil `p.proses()` pada tipe abstrak.
3. `Checkout.cetakDaftarBukti(List<? extends CetakBukti>)` memanggil `cetakBukti()`; default method mengarah ke invoice atau struk sesuai objek.
4. `Checkout.terapkanDiskon(List<? extends DapatDiskon>)` memanggil kontrak diskon pada `Produk`.
5. `RiwayatTransaksi.muat()` mengembalikan `List<Pembayaran>` berisi objek subclass yang dipulihkan dari serialization.

## Alasan desain

- **`abstract class` `Pembayaran`:** berbagi state (`nomor`, `jumlah`, `status`) dan perilaku nyata (`validasiTransaksi`, `majukanStatus`, `proses`) yang tidak mungkin dilakukan interface sebelum Java 8 dan tetap lebih tepat karena ada field serta template method.
- **Interface:** mendefinisikan kemampuan lintas hierarki (`DapatDibayar`, `DapatDiskon`, `CetakBukti`) dan memungkinkan pewarisan ganda perilaku kontrak (`Struk`, `Invoice`).
- **`repository` terpisah:** memisahkan detail I/O dan serialization dari model domain serta layanan.
- **`service` bebas konsol:** `AplikasiPembayaran` mengelola state dan persistensi tanpa `Scanner`/`System.out`, sehingga dapat diuji langsung dan dipakai ulang oleh konsol.
- **Produk bersifat sesi:** `Produk` tidak `Serializable` dan tidak masuk berkas riwayat; submenu diskon hanya menampilkan simulasi tanpa mengubah harga.
- **Demo terisolasi:** `DemoPembayaran` memakai direktori sementara dan membersihkannya di `finally`, sehingga menjalankan menu 10 tidak menyentuh `data/riwayat.ser`.
- **Checked exception:** pelanggaran aturan bisnis dan kegagalan penyimpanan adalah kondisi yang harus ditangani pemanggil; compiler memaksa penanganan eksplisit sehingga aplikasi tidak berhenti dengan stack trace.
