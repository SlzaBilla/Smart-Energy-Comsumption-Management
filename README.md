# Smart Energy Comsumption Management (SECM)

Proyek UAS Pemrograman Berorientasi Objek (Tema D14), Program Studi Informatika, Universitas Siliwangi, Semester Ganjil 2026/2027.

## Anggota Kelompok

**Kelas:** E

**Tema:** D14, Smart Energy Consumption Management

**Dosen Pengampu:** Rohmat Gunawan, M.T.

| No | Nama | NIM |
|----|------|-----|
| 1 | Luthfiyyah Rama Sausan | 257006111177 |
| 2 | Raisya Zahra Salsabila | 257006111179 |
| 3 | Salsa Billa Setiawan Putri | 257006111183 |


## Studi Kasus

Di rumah tangga, banyak perangkat listrik digunakan setiap hari (AC, TV, kulkas, lampu, dan lainnya). Konsumsi energinya sulit dipantau sehingga tagihan listrik sering melebihi perkiraan dan pengguna tidak tahu perangkat mana yang paling boros.

**SECM** adalah aplikasi desktop (Java Swing) yang membantu mengelola konsumsi energi listrik rumah tangga. Aplikasi ini memungkinkan pengguna untuk:

- Mencatat perangkat listrik beserta dayanya,
- Mencatat lama pemakaian tiap perangkat,
- Menghitung konsumsi energi (kWh) dan estimasi biaya listrik,
- Mengetahui perangkat dengan konsumsi tertinggi,
- Mensimulasikan kebijakan penghematan energi sebelum benar-benar diterapkan,
- Mendapat peringatan jika estimasi biaya melebihi anggaran.

### Fitur (tab pada aplikasi)

| Tab | Fungsi |
|-----|--------|
| Perangkat | Tambah perangkat (jenis Rumah, Elektronik, atau Pendingin), hapus perangkat, tabel perangkat yang otomatis terurut dari konsumsi terbesar |
| Penggunaan | Catat durasi pemakaian perangkat dan lihat riwayat catatan |
| Laporan & Simulasi | Laporan ranking konsumsi dan simulasi penghematan (kurangi durasi atau ganti perangkat hemat energi) |
| Tarif & Anggaran | Atur tarif (flat atau bertingkat) dan anggaran bulanan |

Bagian atas jendela selalu menampilkan total kWh, estimasi biaya, anggaran, dan status (Aman atau Melebihi Anggaran).

### Aturan perhitungan
- Konsumsi (kWh) = daya (watt) x durasi (jam) / 1000
- Perangkat **elektronik** yang sering standby: konsumsi ditambah 10%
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

Logika bisnis (kelas model) dipisah dari tampilan, sehingga tampilan `MainGUI` (Swing) dan `Main` (console) memakai kelas yang sama.

---
## Cara Instalasi dan Penggunaan

### Kebutuhan
- **JDK 17 atau lebih baru** (Swing sudah termasuk di dalam JDK, tidak perlu library tambahan)
- Apache NetBeans, VS Code (dengan *Extension Pack for Java*), atau terminal

### Cara 1: NetBeans
1. Pilih **File > New Project > Java with Ant > Java Application**.
2. Beri nama project dan **hilangkan centang "Create Main Class"**, lalu Finish.
3. Salin semua file `.java` dari folder `src` repository ini ke folder `src` project.
4. Klik kanan **`MainGUI.java`**, pilih **Run File** (atau `Shift + F6`). Jendela aplikasi akan terbuka.

### Cara 2: VS Code
1. Install **JDK** dan ekstensi **Extension Pack for Java**.
2. Buka folder repository ini lewat **File > Open Folder**.
3. Buka `MainGUI.java`, lalu klik **Run** di atas method `main`.

### Cara 3: Terminal
Dari folder utama repository:

```
mkdir out
javac -d out src/*.java
java -cp out MainGUI
```

Versi console tetap tersedia: `java -cp out Main`.

### Contoh penggunaan
1. Tab **Perangkat**: pilih jenis `PENDINGIN`, isi ID `A01`, nama `AC Kamar`, daya `750`, faktor `1.2`, lalu klik **Tambah Perangkat**.
2. Tab **Penggunaan**: pilih `A01 - AC Kamar`, isi durasi `8`, klik **Catat Penggunaan**.
3. Lihat ringkasan di bagian atas jendela (sekitar 7,20 kWh dan Rp 10.402).
4. Tab **Laporan & Simulasi**: lihat ranking, lalu pilih "Kurangi durasi (jam)", isi `2`, klik **Simulasikan**.
5. Tab **Tarif & Anggaran**: ubah anggaran, lalu catat penggunaan lagi untuk memunculkan peringatan jika biaya melebihi anggaran.

### Penyimpanan data
Data tersimpan otomatis di file `data_energi.csv` (dibuat di folder tempat aplikasi dijalankan) setiap ada perubahan, dan dimuat kembali saat aplikasi dibuka. Untuk memulai dari data kosong, tutup aplikasi lalu hapus file tersebut.

---

