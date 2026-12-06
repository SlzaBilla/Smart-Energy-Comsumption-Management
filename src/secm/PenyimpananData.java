import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PenyimpananData {
    private String namaFile;

    public PenyimpananData(String namaFile) {
        this.namaFile = namaFile;
    }

    public void simpan(RumahTangga r) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(namaFile))) {
            out.println("RT," + r.getNamaPemilik() + "," + r.getAnggaranBulanan());
            KebijakanTarif t = r.getTarif();
            if (t instanceof TarifFlat) {
                out.println("TARIF,FLAT," + ((TarifFlat) t).getTarifPerKwh());
            } else if (t instanceof TarifBertingkat) {
                TarifBertingkat tb = (TarifBertingkat) t;
                out.println("TARIF,BERTINGKAT," + tb.getBatasKwh() + "," + tb.getTarif1() + "," + tb.getTarif2());
            }
            for (Perangkat p : r.getDaftarPerangkat()) {
                out.println("P," + p.getKategori() + "," + p.getId() + "," + p.getNama()
                        + "," + p.getDayaWatt() + "," + p.getExtra());
            }
            for (CatatanPenggunaan c : r.getDaftarCatatan()) {
                out.println("C," + c.getPerangkat().getId() + "," + c.getTanggal() + "," + c.getDurasiJam());
            }
        }
    }

    public RumahTangga muat() throws IOException {
        String nama = "Pengguna";
        double anggaran = 500000;
        KebijakanTarif tarif = new TarifFlat(1444.70);

        File f = new File(namaFile);
        if (!f.exists()) {
            return new RumahTangga(nama, anggaran, tarif);
        }

        List<String> baris = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.isBlank()) baris.add(line);
            }
        }

        try {
            // Tahap 1: konfigurasi
            for (String line : baris) {
                String[] t = line.split(",");
                if (t[0].equals("RT")) {
                    nama = t[1];
                    anggaran = Double.parseDouble(t[2]);
                } else if (t[0].equals("TARIF")) {
                    if (t[1].equals("FLAT")) {
                        tarif = new TarifFlat(Double.parseDouble(t[2]));
                    } else {
                        tarif = new TarifBertingkat(Double.parseDouble(t[2]),
                                Double.parseDouble(t[3]), Double.parseDouble(t[4]));
                    }
                }
            }
            RumahTangga r = new RumahTangga(nama, anggaran, tarif);

            // Tahap 2: perangkat dan catatan
            for (String line : baris) {
                String[] t = line.split(",");
                if (t[0].equals("P")) {
                    String kat = t[1], id = t[2], nm = t[3];
                    double daya = Double.parseDouble(t[4]);
                    Perangkat p;
                    if (kat.equals("ELEKTRONIK")) {
                        p = new PerangkatElektronik(id, nm, daya, Boolean.parseBoolean(t[5]));
                    } else if (kat.equals("PENDINGIN")) {
                        p = new PerangkatPendingin(id, nm, daya, Double.parseDouble(t[5]));
                    } else {
                        p = new PerangkatRumah(id, nm, daya);
                    }
                    r.tambahPerangkat(p);
                } else if (t[0].equals("C")) {
                    Perangkat p = r.cariPerangkat(t[1]);
                    if (p != null) {
                        r.tambahCatatan(new CatatanPenggunaan(p, LocalDate.parse(t[2]),
                                Double.parseDouble(t[3])));
                    }
                }
            }
            return r;
        } catch (DayaTidakValidException | RuntimeException e) {
            throw new IOException("File data rusak: " + e.getMessage());
        }
    }
}
