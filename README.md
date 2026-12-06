# Smart-Energy-Comsumption-Management (SECM)

Proyek UAS Pemrograman Berorientasi Objek (Tema D14), Program Studi Informatika, Universitas Siliwangi, Semester Ganjil 2026/2027.

## Anggota Kelompok

**Kelas:** E

**Tema:** D14, Smart Energy Consumption Management

| No | Nama | NIM |
|----|------|-----|
| 1 | Luthfiyyah Rama Sausan | 257006111177 |
| 2 | Raisya Zahra Salsabila | 257006111179 |
| 3 | Salsa Billa Setiawan Putri | 257006111183 |

**Dosen Pengampu:** Rohmat Gunawan, M.T.

## Studi Kasus

Di rumah tangga, banyak perangkat listrik digunakan setiap hari (AC, TV, kulkas, lampu, dan lainnya). Konsumsi energinya sulit dipantau sehingga tagihan listrik sering melebihi perkiraan dan pengguna tidak tahu perangkat mana yang paling boros.

**SECM** adalah aplikasi desktop (Java Swing) yang membantu mengelola konsumsi energi listrik rumah tangga. Aplikasi ini memungkinkan pengguna untuk:

- Mencatat perangkat listrik beserta dayanya,
- Mencatat lama pemakaian tiap perangkat,
- Menghitung konsumsi energi (kWh) dan estimasi biaya listrik,
- Mengetahui perangkat dengan konsumsi tertinggi,
- Mensimulasikan kebijakan penghematan energi sebelum benar-benar diterapkan,
- Mendapat peringatan jika estimasi biaya melebihi anggaran.

### Fitur utama

| Menu | Fitur |
|------|-------|
| 1 | Tambah perangkat (jenis Rumah, Elektronik, atau Pendingin) |
| 2 | Hapus perangkat |
| 3 | Daftar perangkat |
| 4 | Catat penggunaan perangkat (durasi jam) |
| 5 | Laporan total konsumsi (kWh) dan estimasi biaya |
| 6 | Ranking perangkat paling boros |
| 7 | Simulasi penghematan (kurangi durasi atau ganti perangkat hemat energi) |
| 8 | Atur tarif (flat atau bertingkat) dan anggaran bulanan |
| 9 | Simpan data |
| 0 | Simpan dan keluar |


### Aturan perhitungan
- Konsumsi (kWh) = daya (watt) x durasi (jam) / 1000
- Perangkat **elektronik** dalam mode standby: konsumsi ditambah 10%
- Perangkat **pendingin**: konsumsi dikalikan faktor efisiensi
- Biaya = kWh x tarif. Pada tarif bertingkat, kWh di atas batas dikenai tarif tingkat 2
- Daya harus lebih dari 0 watt, ID perangkat harus unik, durasi harus lebih dari 0 dan maksimal 24 jam

Contoh: AC 750 W, faktor efisiensi 1,2, dipakai 8 jam
-> 750 x 8 / 1000 x 1,2 = **7,2 kWh**, dengan tarif bawaan Rp 1.444,70 per kWh biayanya sekitar **Rp 10.402**.

### Konsep PBO yang diterapkan

| Konsep | Penerapan |
|--------|-----------|
| Encapsulation | Atribut `private` dengan getter dan setter |
| Inheritance | `PerangkatRumah`, `PerangkatElektronik`, `PerangkatPendingin` mewarisi `Perangkat` |
| Polymorphism | `hitungKonsumsiKwh()` berbeda tiap jenis perangkat; tarif dan kebijakan hemat dapat diganti-ganti |
| Abstraction | `Perangkat` (abstract class), `KebijakanTarif` dan `KebijakanHemat` (interface) |
| Association, Aggregation, Composition | `CatatanPenggunaan` ke `Perangkat`; `RumahTangga` memiliki daftar perangkat dan catatan |
| Exception Handling | `DayaTidakValidException`, `AnggaranTerlampauiException`, serta penanganan `NumberFormatException` dan `IOException` |
| Collection | `ArrayList` dan `Map` |


## Instalasi dan Penggunaan

### Prasyarat

- **JDK 17 atau lebih baru** (minimal JDK 11). Cek dengan `javac -version`.
- Tidak membutuhkan library tambahan atau database.

### Cara 1: Lewat IDE (VS Code, IntelliJ, dll.)

1. Clone atau unduh repository ini.
2. Buka folder proyek (yang berisi folder `src`) di IDE.
3. Buka `src/secm/MainApp.java`, lalu klik **Run**.

### Cara 2: Lewat skrip

- **Windows:** klik dua kali `run.bat`.
- **Linux/Mac:** jalankan `./run.sh`.

### Cara 3: Lewat terminal

Jalankan dari folder root repository:

```bash
mkdir out
javac -d out src/secm/*.java
java -cp out secm.MainApp
```

### Menjalankan pengujian

```bash
java -cp out secm.TestRunner
```

Pengujian otomatis memeriksa rumus konsumsi, validasi input, biaya, peringkat, peringatan anggaran, simulasi, dan penyimpanan data.

### Contoh penggunaan
1. Pilih menu `1` untuk menambah perangkat, lalu isi data, misalnya:
   - jenis `3` (Pendingin), ID `A01`, nama `AC Kamar`, daya `750`, faktor efisiensi `1.2`
2. Pilih menu `4` untuk mencatat penggunaan: ID `A01`, durasi `8`.
3. Pilih menu `5` untuk melihat laporan konsumsi dan biaya.
4. Pilih menu `6` untuk melihat ranking perangkat paling boros.
5. Pilih menu `7` untuk simulasi penghematan, misalnya kurangi durasi 2 jam.
6. Pilih menu `0` untuk menyimpan dan keluar.

### Penyimpanan data
Data tersimpan otomatis di file `data_energi.csv` (dibuat di folder tempat aplikasi dijalankan) saat memilih menu `9` atau `0`, dan dimuat kembali otomatis saat aplikasi dibuka. Untuk memulai dari data kosong, hapus file tersebut.

---


