package com.smartroute.ui;

import com.smartroute.algo.Graph;
import com.smartroute.algo.NoRouteException;
import com.smartroute.algo.RouteOptimizer;
import com.smartroute.algo.TabuSearch;
import com.smartroute.dao.LocationDAO;
import com.smartroute.dao.OptimizationDAO;
import com.smartroute.dao.VehicleDAO;
import com.smartroute.model.Edge;
import com.smartroute.model.Location;
import com.smartroute.model.RouteResult;
import com.smartroute.model.User;
import com.smartroute.model.Vehicle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** Tab utama: pilih kendaraan + 2 lokasi (combo atau klik peta), atur parameter, jalankan optimasi. */
public class OptimizationPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] LABELS = {
        "Terdekat (Dijkstra)", "Tercepat (Dijkstra)", "Termurah (Dijkstra)", "Tabu Search (rekomendasi)" };
    private static final Color[] COLORS = {
        new Color(37, 99, 235), new Color(249, 115, 22), new Color(22, 163, 74), new Color(190, 24, 93) };
    private static final int TABU_INDEX = 3;

    private final User user;
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final OptimizationDAO optimizationDAO = new OptimizationDAO();
    private final RouteOptimizer optimizer = new RouteOptimizer();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final Graph graph = new Graph();
    private final Map<Integer, Location> locById = new HashMap<>();
    private final MapPanel map = new MapPanel();

    private final JComboBox<Vehicle> cmbVehicle = new JComboBox<>();
    private final JComboBox<Location> cmbOrigin = new JComboBox<>();
    private final JComboBox<Location> cmbDest = new JComboBox<>();
    private final JSpinner spJarak = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 10.0, 0.5));
    private final JSpinner spWaktu = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 10.0, 0.5));
    private final JSpinner spBiaya = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 10.0, 0.5));
    private final JSpinner spBatas = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100000.0, 5.0));

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "Metode", "Jarak (km)", "Waktu (mnt)", "Biaya" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea txtJalur = new JTextArea(5, 20);
    private final JLabel lblStatus = new JLabel("Pilih kendaraan dan dua lokasi, lalu klik Cari Rute Optimal.");

    private List<RouteResult> lastResults = List.of();
    private double lastBatas = 0;
    private int clickState = 0;

    public OptimizationPanel(User user) {
        this.user = user;
        rupiah.setMaximumFractionDigits(0);
        setLayout(new BorderLayout());

        add(buildControlPanel(), BorderLayout.WEST);
        add(map, BorderLayout.CENTER);

        loadMapData();
        reloadVehicles();

        cmbOrigin.addActionListener(e -> updateEndpoints());
        cmbDest.addActionListener(e -> updateEndpoints());
        map.setOnLocationClick(this::onMapClick);
        updateEndpoints();
    }

    // ---------- UI ----------

    private JPanel buildControlPanel() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        root.setPreferredSize(new Dimension(420, 600));

        JPanel pData = titled("Data Pengiriman", new GridLayout(3, 2, 6, 6));
        pData.add(new JLabel("Kendaraan"));
        pData.add(cmbVehicle);
        pData.add(new JLabel("Lokasi Asal (A)"));
        pData.add(cmbOrigin);
        pData.add(new JLabel("Lokasi Tujuan (B)"));
        pData.add(cmbDest);
        root.add(pData);
        root.add(Box.createVerticalStrut(6));

        JPanel pParam = titled("Parameter Optimasi (Tabu Search)", new GridLayout(4, 2, 6, 6));
        pParam.add(new JLabel("Bobot jarak"));
        pParam.add(spJarak);
        pParam.add(new JLabel("Bobot waktu"));
        pParam.add(spWaktu);
        pParam.add(new JLabel("Bobot biaya"));
        pParam.add(spBiaya);
        JLabel lblBatas = new JLabel("Batas waktu (menit)");
        lblBatas.setToolTipText("0 = tanpa batas waktu");
        pParam.add(lblBatas);
        pParam.add(spBatas);
        root.add(pParam);
        root.add(Box.createVerticalStrut(6));

        JButton btnRun = new JButton("Cari Rute Optimal");
        btnRun.setAlignmentX(LEFT_ALIGNMENT);
        btnRun.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRun.addActionListener(e -> runOptimization());
        root.add(btnRun);
        root.add(Box.createVerticalStrut(6));

        JPanel pHasil = titled("Hasil Optimasi", new BorderLayout(0, 6));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(165);
        table.getColumnModel().getColumn(1).setPreferredWidth(65);
        table.getColumnModel().getColumn(2).setPreferredWidth(75);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onRowSelected();
        });
        JScrollPane spTable = new JScrollPane(table);
        spTable.setPreferredSize(new Dimension(380, 112));
        pHasil.add(spTable, BorderLayout.NORTH);
        txtJalur.setEditable(false);
        txtJalur.setLineWrap(true);
        txtJalur.setWrapStyleWord(true);
        pHasil.add(new JScrollPane(txtJalur), BorderLayout.CENTER);
        root.add(pHasil);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 2));
        lblStatus.setAlignmentX(LEFT_ALIGNMENT);
        root.add(lblStatus);

        JLabel hint = new JLabel("<html><i>Tip: klik titik di peta untuk memilih A lalu B.<br>"
                + "Scroll = zoom, drag = geser peta.</i></html>");
        hint.setForeground(Color.GRAY);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        root.add(hint);
        return root;
    }

    private JPanel titled(String title, java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBorder(BorderFactory.createTitledBorder(null, title, TitledBorder.LEADING, TitledBorder.TOP));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    // ---------- data ----------

    private void loadMapData() {
        try {
            List<Location> locs = locationDAO.findAll();
            List<Edge> edges = locationDAO.findAllEdges();
            for (Location l : locs) {
                locById.put(l.id(), l);
                graph.addNode(l.id());
                cmbOrigin.addItem(l);
                cmbDest.addItem(l);
            }
            for (Edge e : edges) graph.addEdge(e);
            map.setData(locs, edges);
            if (locs.size() > 9) cmbDest.setSelectedIndex(9); else if (locs.size() > 1) cmbDest.setSelectedIndex(1);
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    /** Dipanggil saat tab dibuka agar daftar kendaraan selalu mengikuti perubahan di tab Kendaraan. */
    public void reloadVehicles() {
        try {
            Vehicle selected = (Vehicle) cmbVehicle.getSelectedItem();
            cmbVehicle.removeAllItems();
            for (Vehicle v : vehicleDAO.findAll()) cmbVehicle.addItem(v);
            if (selected != null) {
                for (int i = 0; i < cmbVehicle.getItemCount(); i++) {
                    if (cmbVehicle.getItemAt(i).id() == selected.id()) cmbVehicle.setSelectedIndex(i);
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ---------- interaksi peta ----------

    private void updateEndpoints() {
        map.setEndpoints((Location) cmbOrigin.getSelectedItem(), (Location) cmbDest.getSelectedItem());
    }

    private void onMapClick(Location l) {
        if (clickState == 0) {
            cmbOrigin.setSelectedItem(l);
            clickState = 1;
            lblStatus.setText("Asal (A): " + l.nama() + ". Klik lokasi tujuan (B).");
        } else {
            cmbDest.setSelectedItem(l);
            clickState = 0;
            lblStatus.setText("Tujuan (B): " + l.nama() + ". Klik \"Cari Rute Optimal\".");
        }
    }

    // ---------- optimasi ----------

    private void runOptimization() {
        Vehicle v = (Vehicle) cmbVehicle.getSelectedItem();
        Location a = (Location) cmbOrigin.getSelectedItem();
        Location b = (Location) cmbDest.getSelectedItem();
        if (v == null || a == null || b == null) {
            warn("Pilih kendaraan, lokasi asal, dan lokasi tujuan.");
            return;
        }
        if (a.id() == b.id()) {
            warn("Lokasi asal dan tujuan tidak boleh sama.");
            return;
        }
        double wj = num(spJarak), ww = num(spWaktu), wb = num(spBiaya), batas = num(spBatas);
        if (wj + ww + wb <= 0) {
            warn("Minimal satu bobot (jarak/waktu/biaya) harus lebih dari 0.");
            return;
        }

        TabuSearch.Params params = new TabuSearch.Params(wj, ww, wb, batas, 60, 7, 15);
        try {
            List<RouteResult> results = optimizer.optimize(graph, v, a.id(), b.id(), params);
            optimizationDAO.save(user, v, a, b, results, results.get(TABU_INDEX));
            lastResults = results;
            lastBatas = batas;
            showResults();
            lblStatus.setText("Optimasi selesai dan tersimpan di riwayat.");
        } catch (NoRouteException ex) {
            try {
                optimizationDAO.saveFailed(user, v, a, b);
            } catch (SQLException ignored) {
                // gagal mencatat riwayat tidak menghentikan pesan utama
            }
            warn(ex.getMessage());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void showResults() {
        tableModel.setRowCount(0);
        for (int i = 0; i < lastResults.size(); i++) {
            RouteResult r = lastResults.get(i);
            tableModel.addRow(new Object[] { LABELS[i], String.format(Locale.US, "%.1f", r.jarakKm()),
                    String.format(Locale.US, "%.0f", r.waktuMenit()), rupiah.format(r.biaya()) });
        }
        List<Location> all = new ArrayList<>();
        for (RouteResult r : lastResults) for (int id : r.path()) all.add(locById.get(id));
        map.fitTo(all);
        table.setRowSelectionInterval(TABU_INDEX, TABU_INDEX);
        onRowSelected();
    }

    private void onRowSelected() {
        int sel = table.getSelectedRow();
        if (sel < 0 || lastResults.isEmpty()) return;

        List<MapPanel.RouteLine> lines = new ArrayList<>();
        RouteResult chosen = lastResults.get(sel);
        // sorot rute terpilih: garis tebal transparan di bawah semua rute
        Color c = COLORS[sel];
        lines.add(new MapPanel.RouteLine(toLocations(chosen), new Color(c.getRed(), c.getGreen(), c.getBlue(), 90), 20f, null, 0f));
        for (int i = 0; i < lastResults.size(); i++) {
            lines.add(new MapPanel.RouteLine(toLocations(lastResults.get(i)), COLORS[i], i == sel ? 4.5f : 3f, LABELS[i], (i - 1.5f) * 5f));
        }
        map.setRoutes(lines);

        StringBuilder sb = new StringBuilder(LABELS[sel]).append(":\n")
                .append(chosen.path().stream().map(id -> locById.get(id).nama()).collect(Collectors.joining(" \u2192 ")));
        if (sel == TABU_INDEX && lastBatas > 0 && chosen.waktuMenit() > lastBatas + 1e-6) {
            sb.append("\n\nCatatan: batas waktu ").append((int) lastBatas)
              .append(" menit tidak dapat dipenuhi oleh rute mana pun; ditampilkan rute dengan pelanggaran terkecil.");
        }
        txtJalur.setText(sb.toString());
        txtJalur.setCaretPosition(0);
    }

    private List<Location> toLocations(RouteResult r) {
        List<Location> list = new ArrayList<>();
        for (int id : r.path()) list.add(locById.get(id));
        return list;
    }

    // ---------- helper ----------

    private static double num(JSpinner s) {
        return ((Number) s.getValue()).doubleValue();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Gagal akses database:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
