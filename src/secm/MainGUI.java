import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

// Tampilan GUI (Java Swing). Memakai kelas logika yang sudah ada tanpa mengubahnya.
public class MainGUI extends JFrame {
    interface Aksi { String run() throws Exception; }

    RumahTangga rumah;
    final LaporanEnergi lap = new LaporanEnergi();
    final PenyimpananData db = new PenyimpananData("data_energi.csv");

    final JLabel status = new JLabel();
    final DefaultTableModel mP = model("ID", "Nama", "Jenis", "Daya (W)", "kWh", "Biaya");
    final DefaultTableModel mC = model("Tanggal", "Perangkat", "Durasi (jam)", "kWh");
    final JTable tP = new JTable(mP);
    final JComboBox<String> cbJenis = new JComboBox<>(new String[]{"RUMAH", "ELEKTRONIK", "PENDINGIN"});
    final JComboBox<String> cbCatat = new JComboBox<>();
    final JComboBox<String> cbSim = new JComboBox<>(new String[]{"Kurangi durasi (jam)", "Perangkat hemat (%)"});
    final JTextField tfId = new JTextField(), tfNama = new JTextField(), tfDaya = new JTextField(),
            tfExtra = new JTextField("1.2"), tfJam = new JTextField(), tfSim = new JTextField();
    final JTextField tfTarif = new JTextField(), tfBatas = new JTextField("100"), tfT1 = new JTextField("1444.7"),
            tfT2 = new JTextField("1699.53"), tfAng = new JTextField();
    final JComboBox<String> cbTarif = new JComboBox<>(new String[]{"Flat", "Bertingkat"});
    final JTextArea taLap = new JTextArea(), taSim = new JTextArea();
    final JLabel lblExtra = new JLabel("Faktor efisiensi");

    static DefaultTableModel model(String... c) {
        return new DefaultTableModel(c, 0) { public boolean isCellEditable(int r, int k) { return false; } };
    }
    static String rp(double x) { return String.format(Locale.US, "Rp %,.0f", x); }

    MainGUI() {
        super("Smart Energy Consumption Management - Tema D14");
        try { rumah = db.muat(); } catch (Exception e) { rumah = new RumahTangga("Pengguna", 500000, new TarifFlat(1444.70)); }
        tfAng.setText(String.valueOf((long) rumah.getAnggaranBulanan()));
        if (rumah.getTarif() instanceof TarifFlat) tfTarif.setText(String.valueOf(((TarifFlat) rumah.getTarif()).getTarifPerKwh()));
        else tfTarif.setText("1444.7");

        status.setFont(status.getFont().deriveFont(Font.BOLD, 14f));
        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        taLap.setEditable(false); taSim.setEditable(false);
        taLap.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); taSim.setFont(taLap.getFont());

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Perangkat", tabPerangkat());
        tabs.add("Penggunaan", tabPenggunaan());
        tabs.add("Laporan & Simulasi", tabLaporan());
        tabs.add("Tarif & Anggaran", tabTarif());
        add(status, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        cbJenis.addActionListener(ev -> {
            String j = (String) cbJenis.getSelectedItem();
            tfExtra.setEnabled(!j.equals("RUMAH"));
            lblExtra.setText(j.equals("ELEKTRONIK") ? "Standby? (ya/tidak)" : "Faktor efisiensi");
            tfExtra.setText(j.equals("ELEKTRONIK") ? "tidak" : "1.2");
        });
        tfExtra.setEnabled(false);
        refresh();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    JPanel form(Object... kv) {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        for (int i = 0; i < kv.length; i += 2) {
            p.add(kv[i] instanceof String ? new JLabel((String) kv[i]) : (Component) kv[i]);
            p.add((Component) kv[i + 1]);
        }
        return p;
    }

    JPanel tabPerangkat() {
        JButton tambah = new JButton("Tambah Perangkat"), hapus = new JButton("Hapus Terpilih");
        tambah.addActionListener(ev -> jalankan(() -> {
            String j = (String) cbJenis.getSelectedItem(), id = tfId.getText().trim(), nama = tfNama.getText().trim().replace(",", " ");
            double daya = Double.parseDouble(tfDaya.getText().trim());
            Perangkat p;
            if (j.equals("ELEKTRONIK")) p = new PerangkatElektronik(id, nama, daya, tfExtra.getText().trim().equalsIgnoreCase("ya"));
            else if (j.equals("PENDINGIN")) p = new PerangkatPendingin(id, nama, daya, Double.parseDouble(tfExtra.getText().trim()));
            else p = new PerangkatRumah(id, nama, daya);
            rumah.tambahPerangkat(p);
            tfId.setText(""); tfNama.setText(""); tfDaya.setText("");
            return "Perangkat ditambahkan: " + nama;
        }));
        hapus.addActionListener(ev -> jalankan(() -> {
            int r = tP.getSelectedRow();
            if (r < 0) throw new IllegalArgumentException("Pilih perangkat di tabel dulu.");
            rumah.hapusPerangkat((String) mP.getValueAt(r, 0));
            return "Perangkat dihapus.";
        }));
        JPanel top = form("Jenis", cbJenis, "ID", tfId, "Nama", tfNama, "Daya (watt)", tfDaya, lblExtra, tfExtra, tambah, hapus);
        JPanel p = new JPanel(new BorderLayout());
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tP), BorderLayout.CENTER);
        return p;
    }

    JPanel tabPenggunaan() {
        JButton catat = new JButton("Catat Penggunaan");
        catat.addActionListener(ev -> jalankan(() -> {
            if (cbCatat.getSelectedItem() == null) throw new IllegalArgumentException("Belum ada perangkat.");
            String id = ((String) cbCatat.getSelectedItem()).split(" - ")[0];
            rumah.catatPenggunaan(id, Double.parseDouble(tfJam.getText().trim()));
            tfJam.setText("");
            return "Penggunaan tercatat.";
        }));
        JPanel p = new JPanel(new BorderLayout());
        p.add(form("Perangkat", cbCatat, "Durasi (jam)", tfJam, "", catat), BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(mC)), BorderLayout.CENTER);
        return p;
    }

    JPanel tabLaporan() {
        JButton sim = new JButton("Simulasikan");
        sim.addActionListener(ev -> jalankan(() -> {
            double v = Double.parseDouble(tfSim.getText().trim());
            KebijakanHemat k = cbSim.getSelectedIndex() == 0 ? new KurangiDurasi(v) : new GantiPerangkatHemat(v);
            double[] h = lap.simulasi(rumah, k);
            taSim.setText(k.getNama() + "\nBiaya sebelum : " + rp(h[0]) + "\nBiaya sesudah : " + rp(h[1]) + "\nPenghematan   : " + rp(h[2]));
            return null;
        }));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form("Kebijakan", cbSim, "Nilai", tfSim, "", sim), BorderLayout.NORTH);
        bawah.add(taSim, BorderLayout.CENTER);
        bawah.setPreferredSize(new Dimension(0, 230));
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(taLap), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    JPanel tabTarif() {
        JButton simpan = new JButton("Simpan Pengaturan");
        simpan.addActionListener(ev -> jalankan(() -> {
            if (cbTarif.getSelectedIndex() == 0) rumah.setTarif(new TarifFlat(Double.parseDouble(tfTarif.getText().trim())));
            else rumah.setTarif(new TarifBertingkat(Double.parseDouble(tfBatas.getText().trim()),
                    Double.parseDouble(tfT1.getText().trim()), Double.parseDouble(tfT2.getText().trim())));
            rumah.setAnggaranBulanan(Double.parseDouble(tfAng.getText().trim()));
            return "Pengaturan disimpan.";
        }));
        JPanel p = new JPanel(new BorderLayout());
        p.add(form("Jenis tarif", cbTarif, "Tarif per kWh (flat)", tfTarif, "Batas kWh (bertingkat)", tfBatas,
                "Tarif tingkat 1", tfT1, "Tarif tingkat 2", tfT2, "Anggaran bulanan (Rp)", tfAng, "", simpan), BorderLayout.NORTH);
        return p;
    }

    void jalankan(Aksi a) {
        try {
            String m = a.run();
            db.simpan(rumah); refresh();
            if (m != null) JOptionPane.showMessageDialog(this, m);
        } catch (AnggaranTerlampauiException e) {
            try { db.simpan(rumah); } catch (Exception ignore) { }
            refresh();
            JOptionPane.showMessageDialog(this, e.getMessage(), "Peringatan Anggaran", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input harus berupa angka.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void refresh() {
        mP.setRowCount(0); mC.setRowCount(0);
        Map<Perangkat, Double> per = lap.kwhPerPerangkat(rumah);
        for (Perangkat p : lap.rankingPerangkat(rumah)) {
            double k = per.get(p);
            mP.addRow(new Object[]{p.getId(), p.getNama(), p.getKategori(), p.getDayaWatt(), String.format(Locale.US, "%.2f", k), rp(rumah.getTarif().hitungBiaya(k))});
        }
        for (CatatanPenggunaan c : rumah.getDaftarCatatan())
            mC.addRow(new Object[]{c.getTanggal(), c.getPerangkat().getNama(), c.getDurasiJam(), String.format(Locale.US, "%.2f", c.getKonsumsiKwh())});
        String sel = (String) cbCatat.getSelectedItem();
        cbCatat.removeAllItems();
        for (Perangkat p : rumah.getDaftarPerangkat()) cbCatat.addItem(p.getId() + " - " + p.getNama());
        if (sel != null) cbCatat.setSelectedItem(sel);
        double kwh = lap.totalKwh(rumah), biaya = lap.totalBiaya(rumah);
        boolean lebih = biaya > rumah.getAnggaranBulanan();
        status.setText(String.format(Locale.US, "Total: %.2f kWh   |   Biaya: %s   |   Anggaran: %s   |   %s",
                kwh, rp(biaya), rp(rumah.getAnggaranBulanan()), lebih ? "MELEBIHI ANGGARAN" : "Aman"));
        status.setForeground(lebih ? Color.RED.darker() : new Color(0, 110, 60));
        StringBuilder sb = new StringBuilder("--- Ranking Konsumsi Tertinggi ---\n");
        int n = 1;
        for (Perangkat p : lap.rankingPerangkat(rumah))
            sb.append(String.format(Locale.US, "%d. %-15s %8.2f kWh  (%s)%n", n++, p.getNama(), per.get(p), rp(rumah.getTarif().hitungBiaya(per.get(p)))));
        taLap.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainGUI().setVisible(true));
    }
}
