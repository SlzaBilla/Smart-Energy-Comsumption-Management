public class GantiPerangkatHemat implements KebijakanHemat {
    private double persenHemat;

    public GantiPerangkatHemat(double persenHemat) {
        this.persenHemat = persenHemat;
    }

    @Override
    public double terapkan(Perangkat p, double jam) {
        return p.hitungKonsumsiKwh(jam) * (1 - persenHemat / 100.0);
    }

    @Override
    public String getNama() {
        return "Ganti ke perangkat hemat energi (hemat " + persenHemat + "%)";
    }
}
