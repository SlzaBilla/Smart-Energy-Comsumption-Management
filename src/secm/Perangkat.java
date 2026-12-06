// ABSTRACTION: kelas abstrak sebagai induk semua jenis perangkat
public abstract class Perangkat {
    // ENCAPSULATION: atribut private, diakses lewat getter/setter
    private String id;
    private String nama;
    private double dayaWatt;

    // CONSTRUCTOR
    public Perangkat(String id, String nama, double dayaWatt) throws DayaTidakValidException {
        this.id = id;
        this.nama = nama;
        setDayaWatt(dayaWatt);
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public double getDayaWatt() { return dayaWatt; }

    public void setDayaWatt(double d) throws DayaTidakValidException {
        if (d <= 0) {
            throw new DayaTidakValidException("Daya harus lebih dari 0 watt.");
        }
        this.dayaWatt = d;
    }

    // Method abstrak: setiap subclass punya cara hitung sendiri (POLYMORPHISM)
    public abstract double hitungKonsumsiKwh(double jam);

    public abstract String getKategori();

    // Data tambahan khusus subclass, dipakai saat menyimpan ke file
    public abstract String getExtra();

    @Override
    public String toString() {
        return String.format("[%s] %-15s %8.1f W  (%s)", id, nama, dayaWatt, getKategori());
    }
}
