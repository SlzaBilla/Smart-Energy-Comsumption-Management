public class TarifFlat implements KebijakanTarif {
    private double tarifPerKwh;

    public TarifFlat(double tarifPerKwh) {
        this.tarifPerKwh = tarifPerKwh;
    }

    public double getTarifPerKwh() { return tarifPerKwh; }

    @Override
    public double hitungBiaya(double kwh) {
        return kwh * tarifPerKwh;
    }
}
