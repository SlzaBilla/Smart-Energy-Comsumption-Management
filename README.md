# Smart-Energy-Comsumption-Management (SECM)

Proyek UAS Pemrograman Berorientasi Objek (Tema D14), Program Studi Informatika, Universitas Siliwangi, Semester Ganjil 2026/2027.

## Studi Kasus

Tagihan listrik rumah tangga sering terasa tinggi, tetapi penyebabnya tidak jelas: perangkat mana yang paling boros, berapa biaya sebenarnya, dan apa yang bisa dihemat. Pengguna biasanya hanya tahu total tagihan di akhir bulan, tanpa rincian per perangkat.

**SECM** adalah aplikasi desktop (Java Swing) yang membantu mengelola konsumsi energi listrik rumah tangga. Aplikasi ini memungkinkan pengguna untuk:

- Mengelola perangkat listrik per ruangan (lampu, AC, kulkas, televisi, kipas).
- Mencatat durasi pemakaian perangkat setiap hari.
- Menghitung konsumsi energi (kWh) dan estimasi biaya berdasarkan golongan tarif listrik.
- Melihat peringkat perangkat dengan konsumsi tertinggi.
- Mendapat peringatan bila estimasi biaya melebihi anggaran bulanan.
- Mensimulasikan kebijakan penghematan (ganti lampu ke LED, mode ECO pada AC, pembatasan jam pakai AC) dan melihat berapa biaya yang bisa dihemat.

Rumus dasar yang digunakan:

```
kWh   = (Daya Watt x Jam Pemakaian) / 1000
Biaya = kWh x Tarif per kWh
```

Setiap jenis perangkat punya cara hitung sendiri. Contohnya kulkas hanya aktif sebagian waktu (duty cycle), dan televisi tetap memakai daya standby saat tidak menyala.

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

### Cara memakai aplikasi

1. **Tab Perangkat:** tambah atau hapus perangkat. Isi kolom *Ekstra* sesuai jenis: Lampu = `LED`/`CFL`/`PIJAR`, AC = `true`/`false` (mode ECO), Kulkas = duty cycle seperti `0.4`.
2. **Tab Penggunaan:** pilih perangkat, isi tanggal (`yyyy-MM-dd`) dan durasi jam, lalu klik **Catat Penggunaan**.
3. **Tab Laporan:** isi bulan (`yyyy-MM`), pilih tarif, isi anggaran, lalu klik **Tampilkan Laporan** untuk melihat konsumsi, biaya, perangkat terboros, dan status anggaran.
4. **Tab Simulasi Hemat:** centang kebijakan penghematan yang ingin dicoba, lalu klik **Simulasikan** untuk membandingkan biaya sebelum dan sesudah.

Saat pertama dijalankan, aplikasi memuat data contoh. Data tersimpan otomatis dalam format CSV di folder `data/` ketika aplikasi ditutup.

## Anggota Kelompok

**Kelas:** XX
**Tema:** D14, Smart Energy Consumption Management

| No | Nama | NIM |
|----|------|-----|
| 1 | Luthfiyyah Rama Sausan | 257006111177 |
| 2 | Raisya Zahra Salsabila | 257006111179 |
| 3 | Salsa Billa Setiawan Putri | 257006111183 |

**Dosen Pengampu:** Rohmat Gunawan, M.T.