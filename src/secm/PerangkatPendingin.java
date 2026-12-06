// INHERITANCE + POLYMORPHISM: pendingin (AC/kulkas) memakai faktor efisiensi
public class PerangkatPendingin extends Perangkat {
    private double faktorEfisiensi; // makin besar = makin boros

    public PerangkatPendingin(String id, String nama, double dayaWatt, double faktorEfisiensi)
            throws DayaTidakValidException {
        super(id, nama, dayaWatt);
        this.faktorEfisiensi = (faktorEfisiensi > 0) ? faktorEfisiensi : 1.0;
    }

    public double getFaktorEfisiensi() { return faktorEfisiensi; }

    @Override
    public double hitungKonsumsiKwh(double jam) {
        return getDayaWatt() * jam / 1000.0 * faktorEfisiensi;
    }

    @Override
    public String getKategori() { return "PENDINGIN"; }

    @Override
    public String getExtra() { return String.valueOf(faktorEfisiensi); }
}
