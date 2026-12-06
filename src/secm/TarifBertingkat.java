// POLYMORPHISM: tarif dua tingkat (di atas batas kWh, tarif lebih mahal)
public class TarifBertingkat implements KebijakanTarif {
    private double batasKwh;
    private double tarif1;
    private double tarif2;

    public TarifBertingkat(double batasKwh, double tarif1, double tarif2) {
        this.batasKwh = batasKwh;
        this.tarif1 = tarif1;
        this.tarif2 = tarif2;
    }

    public double getBatasKwh() { return batasKwh; }
    public double getTarif1() { return tarif1; }
    public double getTarif2() { return tarif2; }

    @Override
    public double hitungBiaya(double kwh) {
        if (kwh <= batasKwh) {
            return kwh * tarif1;
        }
        return batasKwh * tarif1 + (kwh - batasKwh) * tarif2;
    }
}
