import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanEnergi {

    public double totalKwh(RumahTangga r) {
        return r.hitungTotalKwh();
    }

    public double totalBiaya(RumahTangga r) {
        return r.hitungTotalBiaya();
    }

    // Konsumsi kWh per perangkat (COLLECTION: Map)
    public Map<Perangkat, Double> kwhPerPerangkat(RumahTangga r) {
        Map<Perangkat, Double> hasil = new LinkedHashMap<>();
        for (Perangkat p : r.getDaftarPerangkat()) {
            hasil.put(p, 0.0);
        }
        for (CatatanPenggunaan c : r.getDaftarCatatan()) {
            hasil.merge(c.getPerangkat(), c.getKonsumsiKwh(), Double::sum);
        }
        return hasil;
    }

    // Ranking perangkat dari konsumsi terbesar
    public List<Perangkat> rankingPerangkat(RumahTangga r) {
        Map<Perangkat, Double> data = kwhPerPerangkat(r);
        List<Perangkat> urut = new ArrayList<>(data.keySet());
        urut.sort(Comparator.comparingDouble((Perangkat p) -> data.get(p)).reversed());
        return urut;
    }

    // Simulasi: hitung penghematan biaya jika kebijakan diterapkan
    // Mengembalikan array {biayaSebelum, biayaSesudah, selisih, kwhSesudah}
    public double[] simulasi(RumahTangga r, KebijakanHemat k) {
        double kwhSebelum = r.hitungTotalKwh();
        double kwhSesudah = 0;
        for (CatatanPenggunaan c : r.getDaftarCatatan()) {
            kwhSesudah += k.terapkan(c.getPerangkat(), c.getDurasiJam());
        }
        double biayaSebelum = r.getTarif().hitungBiaya(kwhSebelum);
        double biayaSesudah = r.getTarif().hitungBiaya(kwhSesudah);
        return new double[] { biayaSebelum, biayaSesudah, biayaSebelum - biayaSesudah, kwhSesudah };
    }
}
