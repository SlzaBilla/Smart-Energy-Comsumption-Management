// INHERITANCE: PerangkatRumah mewarisi Perangkat (lampu, kipas, dll.)
public class PerangkatRumah extends Perangkat {
    public PerangkatRumah(String id, String nama, double dayaWatt) throws DayaTidakValidException {
        super(id, nama, dayaWatt);
    }

    @Override
    public double hitungKonsumsiKwh(double jam) {
        return getDayaWatt() * jam / 1000.0;
    }

    @Override
    public String getKategori() { return "RUMAH"; }

    @Override
    public String getExtra() { return "-"; }
}
