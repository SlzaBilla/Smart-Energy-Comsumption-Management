// INHERITANCE + POLYMORPHISM: elektronik punya tambahan konsumsi saat standby
public class PerangkatElektronik extends Perangkat {
    private boolean modeStandby;

    public PerangkatElektronik(String id, String nama, double dayaWatt, boolean modeStandby)
            throws DayaTidakValidException {
        super(id, nama, dayaWatt);
        this.modeStandby = modeStandby;
    }

    public boolean isModeStandby() { return modeStandby; }

    @Override
    public double hitungKonsumsiKwh(double jam) {
        double dasar = getDayaWatt() * jam / 1000.0;
        // Jika perangkat dibiarkan standby, konsumsi bertambah 10%
        return modeStandby ? dasar * 1.10 : dasar;
    }

    @Override
    public String getKategori() { return "ELEKTRONIK"; }

    @Override
    public String getExtra() { return String.valueOf(modeStandby); }
}
