public class KurangiDurasi implements KebijakanHemat {
    private double jamPengurangan;

    public KurangiDurasi(double jamPengurangan) {
        this.jamPengurangan = jamPengurangan;
    }

    @Override
    public double terapkan(Perangkat p, double jam) {
        double jamBaru = Math.max(0, jam - jamPengurangan);
        return p.hitungKonsumsiKwh(jamBaru);
    }

    @Override
    public String getNama() {
        return "Kurangi durasi pakai " + jamPengurangan + " jam per pencatatan";
    }
}
