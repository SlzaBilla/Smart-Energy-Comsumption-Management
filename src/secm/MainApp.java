import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class MainApp {
    private static final Scanner sc = new Scanner(System.in);
    private static RumahTangga rumah;
    private static final LaporanEnergi laporan = new LaporanEnergi();
    private static final PenyimpananData penyimpanan = new PenyimpananData("data_energi.csv");

    public static void main(String[] args) {
        try {
            rumah = penyimpanan.muat();
            System.out.println("Data dimuat dari data_energi.csv");
        } catch (IOException e) {
            System.out.println("Gagal memuat data: " + e.getMessage());
            rumah = new RumahTangga("Pengguna", 500000, new TarifFlat(1444.70));
        }

        boolean jalan = true;
        while (jalan) {
            tampilMenu();
            String pilihan = bacaTeks("Pilih menu: ");
            try {
                switch (pilihan) {
                    case "1": tambahPerangkat(); break;
                    case "2": hapusPerangkat(); break;
                    case "3": daftarPerangkat(); break;
                    case "4": catatPenggunaan(); break;
                    case "5": tampilLaporan(); break;
                    case "6": tampilRanking(); break;
                    case "7": simulasiHemat(); break;
                    case "8": aturTarifAnggaran(); break;
                    case "9": simpan(); break;
                    case "0":
                        simpan();
                        jalan = false;
                        break;
                    default:
                        System.out.println("Menu tidak dikenal.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Input harus berupa angka.");
            } catch (DayaTidakValidException e) {
                System.out.println("[ERROR] " + e.getMessage());
            } catch (AnggaranTerlampauiException e) {
                System.out.println("[PERINGATAN] " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        System.out.println("Terima kasih!");
    }

    private static void tampilMenu() {
        System.out.println("\n=== SMART ENERGY CONSUMPTION MANAGEMENT ===");
        System.out.println("1. Tambah perangkat");
        System.out.println("2. Hapus perangkat");
        System.out.println("3. Daftar perangkat");
        System.out.println("4. Catat penggunaan");
        System.out.println("5. Laporan konsumsi dan biaya");
        System.out.println("6. Ranking perangkat paling boros");
        System.out.println("7. Simulasi penghematan");
        System.out.println("8. Atur tarif dan anggaran");
        System.out.println("9. Simpan data");
        System.out.println("0. Simpan dan keluar");
    }

    private static String bacaTeks(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static double bacaAngka(String prompt) {
        return Double.parseDouble(bacaTeks(prompt).replace(",", "."));
    }

    private static String rp(double x) {
        return String.format(Locale.US, "Rp %,.0f", x);
    }

    private static void tambahPerangkat() throws DayaTidakValidException {
        System.out.println("Jenis: 1) Rumah (lampu/kipas)  2) Elektronik  3) Pendingin (AC/kulkas)");
        String jenis = bacaTeks("Pilih jenis: ");
        String id = bacaTeks("ID perangkat (mis. P01): ").replace(",", " ");
        String nama = bacaTeks("Nama perangkat: ").replace(",", " ");
        double daya = bacaAngka("Daya (watt): ");

        Perangkat p;
        if (jenis.equals("2")) {
            boolean standby = bacaTeks("Sering standby? (y/n): ").equalsIgnoreCase("y");
            p = new PerangkatElektronik(id, nama, daya, standby);
        } else if (jenis.equals("3")) {
            double faktor = bacaAngka("Faktor efisiensi (mis. 1.2, makin besar makin boros): ");
            p = new PerangkatPendingin(id, nama, daya, faktor);
        } else {
            p = new PerangkatRumah(id, nama, daya);
        }
        rumah.tambahPerangkat(p);
        System.out.println("Perangkat ditambahkan: " + p);
    }

    private static void hapusPerangkat() {
        String id = bacaTeks("ID perangkat yang dihapus: ");
        if (rumah.hapusPerangkat(id)) {
            System.out.println("Perangkat dihapus.");
        } else {
            System.out.println("Perangkat tidak ditemukan.");
        }
    }

    private static void daftarPerangkat() {
        List<Perangkat> list = rumah.getDaftarPerangkat();
        if (list.isEmpty()) {
            System.out.println("Belum ada perangkat.");
            return;
        }
        System.out.println("--- Daftar Perangkat ---");
        for (Perangkat p : list) {
            System.out.println(p);
        }
    }

    private static void catatPenggunaan() throws AnggaranTerlampauiException {
        String id = bacaTeks("ID perangkat: ");
        double jam = bacaAngka("Durasi pemakaian (jam): ");
        rumah.catatPenggunaan(id, jam);
        System.out.println("Penggunaan tercatat.");
    }

    private static void tampilLaporan() {
        double kwh = laporan.totalKwh(rumah);
        double biaya = laporan.totalBiaya(rumah);
        System.out.println("--- Laporan Energi: " + rumah.getNamaPemilik() + " ---");
        System.out.println("Jumlah catatan   : " + rumah.getDaftarCatatan().size());
        System.out.println(String.format(Locale.US, "Total konsumsi   : %.2f kWh", kwh));
        System.out.println("Estimasi biaya   : " + rp(biaya));
        System.out.println("Anggaran bulanan : " + rp(rumah.getAnggaranBulanan()));
        try {
            rumah.cekAnggaran(biaya);
            System.out.println("Status           : Aman, masih dalam anggaran.");
        } catch (AnggaranTerlampauiException e) {
            System.out.println("Status           : [PERINGATAN] " + e.getMessage());
        }
    }

    private static void tampilRanking() {
        List<Perangkat> ranking = laporan.rankingPerangkat(rumah);
        if (ranking.isEmpty()) {
            System.out.println("Belum ada perangkat.");
            return;
        }
        Map<Perangkat, Double> data = laporan.kwhPerPerangkat(rumah);
        System.out.println("--- Ranking Konsumsi Tertinggi ---");
        int no = 1;
        for (Perangkat p : ranking) {
            System.out.println(String.format(Locale.US, "%d. %-15s %8.2f kWh  (%s)",
                    no++, p.getNama(), data.get(p), rp(rumah.getTarif().hitungBiaya(data.get(p)))));
        }
    }

    private static void simulasiHemat() {
        if (rumah.getDaftarCatatan().isEmpty()) {
            System.out.println("Belum ada catatan penggunaan untuk disimulasikan.");
            return;
        }
        System.out.println("Kebijakan: 1) Kurangi durasi pakai  2) Ganti perangkat hemat energi");
        String pilih = bacaTeks("Pilih kebijakan: ");
        KebijakanHemat k;
        if (pilih.equals("1")) {
            k = new KurangiDurasi(bacaAngka("Pengurangan durasi (jam per pencatatan): "));
        } else if (pilih.equals("2")) {
            k = new GantiPerangkatHemat(bacaAngka("Persentase hemat (0-100): "));
        } else {
            System.out.println("Pilihan tidak valid.");
            return;
        }
        double[] h = laporan.simulasi(rumah, k);
        System.out.println("--- Hasil Simulasi: " + k.getNama() + " ---");
        System.out.println("Biaya sebelum : " + rp(h[0]));
        System.out.println("Biaya sesudah : " + rp(h[1]));
        System.out.println("Penghematan   : " + rp(h[2]));
    }

    private static void aturTarifAnggaran() {
        System.out.println("1) Tarif flat  2) Tarif bertingkat  3) Ubah anggaran saja");
        String pilih = bacaTeks("Pilih: ");
        if (pilih.equals("1")) {
            rumah.setTarif(new TarifFlat(bacaAngka("Tarif per kWh (Rp): ")));
        } else if (pilih.equals("2")) {
            double batas = bacaAngka("Batas kWh tingkat 1: ");
            double t1 = bacaAngka("Tarif tingkat 1 (Rp/kWh): ");
            double t2 = bacaAngka("Tarif tingkat 2 (Rp/kWh): ");
            rumah.setTarif(new TarifBertingkat(batas, t1, t2));
        }
        if (pilih.equals("1") || pilih.equals("2") || pilih.equals("3")) {
            rumah.setAnggaranBulanan(bacaAngka("Anggaran bulanan (Rp): "));
            System.out.println("Pengaturan disimpan.");
        }
    }

    private static void simpan() {
        try {
            penyimpanan.simpan(rumah);
            System.out.println("Data tersimpan ke data_energi.csv");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan: " + e.getMessage());
        }
    }
}
