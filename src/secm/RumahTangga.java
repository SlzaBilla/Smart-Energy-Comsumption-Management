import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RumahTangga {
    private String namaPemilik;
    private double anggaranBulanan;
    private KebijakanTarif tarif;
    // COLLECTION: ArrayList
    // COMPOSITION: daftar perangkat dimiliki penuh oleh RumahTangga
    private List<Perangkat> daftarPerangkat = new ArrayList<>();
    // AGGREGATION: catatan penggunaan
    private List<CatatanPenggunaan> daftarCatatan = new ArrayList<>();

    public RumahTangga(String namaPemilik, double anggaranBulanan, KebijakanTarif tarif) {
        this.namaPemilik = namaPemilik;
        this.anggaranBulanan = anggaranBulanan;
        this.tarif = tarif;
    }

    public String getNamaPemilik() { return namaPemilik; }
    public double getAnggaranBulanan() { return anggaranBulanan; }
    public void setAnggaranBulanan(double a) { this.anggaranBulanan = a; }
    public KebijakanTarif getTarif() { return tarif; }
    public void setTarif(KebijakanTarif tarif) { this.tarif = tarif; }

    public List<Perangkat> getDaftarPerangkat() {
        return Collections.unmodifiableList(daftarPerangkat);
    }

    public List<CatatanPenggunaan> getDaftarCatatan() {
        return Collections.unmodifiableList(daftarCatatan);
    }

    public void tambahPerangkat(Perangkat p) {
        if (cariPerangkat(p.getId()) != null) {
            throw new IllegalArgumentException("ID perangkat '" + p.getId() + "' sudah dipakai.");
        }
        daftarPerangkat.add(p);
    }

    public boolean hapusPerangkat(String id) {
        Perangkat p = cariPerangkat(id);
        if (p == null) return false;
        daftarPerangkat.remove(p);
        daftarCatatan.removeIf(c -> c.getPerangkat() == p);
        return true;
    }

    public Perangkat cariPerangkat(String id) {
        for (Perangkat p : daftarPerangkat) {
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    public void tambahCatatan(CatatanPenggunaan c) {
        daftarCatatan.add(c);
    }

    public double hitungTotalKwh() {
        double total = 0;
        for (CatatanPenggunaan c : daftarCatatan) {
            total += c.getKonsumsiKwh();
        }
        return total;
    }

    public double hitungTotalBiaya() {
        return tarif.hitungBiaya(hitungTotalKwh());
    }

    // Mencatat penggunaan, lalu mengecek anggaran
    public void catatPenggunaan(String idPerangkat, double jam) throws AnggaranTerlampauiException {
        Perangkat p = cariPerangkat(idPerangkat);
        if (p == null) {
            throw new IllegalArgumentException("Perangkat dengan ID '" + idPerangkat + "' tidak ditemukan.");
        }
        daftarCatatan.add(new CatatanPenggunaan(p, LocalDate.now(), jam));
        cekAnggaran(hitungTotalBiaya());
    }

    public void cekAnggaran(double biaya) throws AnggaranTerlampauiException {
        if (biaya > anggaranBulanan) {
            throw new AnggaranTerlampauiException(String.format(
                "Estimasi biaya Rp %,.0f melebihi anggaran Rp %,.0f", biaya, anggaranBulanan));
        }
    }
}
