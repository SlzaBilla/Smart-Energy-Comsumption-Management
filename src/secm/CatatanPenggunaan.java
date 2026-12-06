import java.time.LocalDate;

public class CatatanPenggunaan {
    private Perangkat perangkat;   // ASSOCIATION ke Perangkat
    private LocalDate tanggal;
    private double durasiJam;

    public CatatanPenggunaan(Perangkat perangkat, LocalDate tanggal, double durasiJam) {
        if (durasiJam <= 0 || durasiJam > 24) {
            throw new IllegalArgumentException("Durasi harus lebih dari 0 dan maksimal 24 jam.");
        }
        this.perangkat = perangkat;
        this.tanggal = tanggal;
        this.durasiJam = durasiJam;
    }

    public Perangkat getPerangkat() { return perangkat; }
    public LocalDate getTanggal() { return tanggal; }
    public double getDurasiJam() { return durasiJam; }

    public double getKonsumsiKwh() {
        return perangkat.hitungKonsumsiKwh(durasiJam); // POLYMORPHISM
    }
}
