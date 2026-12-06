// ABSTRACTION: interface kebijakan penghematan energi untuk simulasi
public interface KebijakanHemat {
    // Mengembalikan konsumsi kWh setelah kebijakan diterapkan
    double terapkan(Perangkat p, double jam);

    String getNama();
}
