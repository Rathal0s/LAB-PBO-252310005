package com.smartroute.ui;

import com.smartroute.dao.VehicleDAO;
import com.smartroute.model.Vehicle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/** Kelola data kendaraan (CRUD) beserta tarifnya. */
public class VehiclePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final VehicleDAO dao = new VehicleDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Jenis Kendaraan", "Biaya per km (Rp)", "Biaya per jam (Rp)" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField txtJenis = new JTextField();
    private final JTextField txtKm = new JTextField();
    private final JTextField txtJam = new JTextField();
    private Long selectedId = null;

    public VehiclePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (e.getValueIsAdjusting() || r < 0) return;
            selectedId = Long.valueOf(String.valueOf(model.getValueAt(r, 0)));
            txtJenis.setText(String.valueOf(model.getValueAt(r, 1)));
            txtKm.setText(String.valueOf(model.getValueAt(r, 2)));
            txtJam.setText(String.valueOf(model.getValueAt(r, 3)));
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Jenis kendaraan"));
        form.add(txtJenis);
        form.add(new JLabel("Biaya per km (Rp)"));
        form.add(txtKm);
        form.add(new JLabel("Biaya per jam (Rp)"));
        form.add(txtJam);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnAdd = new JButton("Tambah");
        JButton btnUpdate = new JButton("Ubah");
        JButton btnDelete = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");
        btnAdd.addActionListener(e -> add());
        btnUpdate.addActionListener(e -> update());
        btnDelete.addActionListener(e -> delete());
        btnClear.addActionListener(e -> clearForm());
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        reload();
    }

    private void reload() {
        try {
            model.setRowCount(0);
            List<Vehicle> list = dao.findAll();
            for (Vehicle v : list) {
                model.addRow(new Object[] { v.id(), v.jenis(), v.biayaPerKm(), v.biayaPerJam() });
            }
        } catch (SQLException ex) {
            error(ex.getMessage());
        }
    }

    /** @return kendaraan dari form, atau null jika tidak valid (pesan sudah ditampilkan). */
    private Vehicle readForm(long id) {
        String jenis = txtJenis.getText().trim();
        if (jenis.isEmpty()) {
            warn("Jenis kendaraan wajib diisi.");
            return null;
        }
        try {
            double km = Double.parseDouble(txtKm.getText().trim());
            double jam = Double.parseDouble(txtJam.getText().trim());
            if (km < 0 || jam < 0) {
                warn("Biaya tidak boleh negatif.");
                return null;
            }
            return new Vehicle(id, jenis, km, jam);
        } catch (NumberFormatException ex) {
            warn("Biaya per km dan per jam harus berupa angka (contoh: 3500 atau 3500.50).");
            return null;
        }
    }

    private void add() {
        Vehicle v = readForm(0);
        if (v == null) return;
        try {
            dao.insert(v);
            reload();
            clearForm();
        } catch (SQLException ex) {
            error("23505".equals(ex.getSQLState()) ? "Jenis kendaraan sudah ada." : ex.getMessage());
        }
    }

    private void update() {
        if (selectedId == null) {
            warn("Pilih kendaraan pada tabel terlebih dahulu.");
            return;
        }
        Vehicle v = readForm(selectedId);
        if (v == null) return;
        try {
            dao.update(v);
            reload();
            clearForm();
        } catch (SQLException ex) {
            error("23505".equals(ex.getSQLState()) ? "Jenis kendaraan sudah ada." : ex.getMessage());
        }
    }

    private void delete() {
        if (selectedId == null) {
            warn("Silakan pilih data terlebih dahulu");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Hapus kendaraan terpilih?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(selectedId);
            reload();
            clearForm();
        } catch (SQLException ex) {
            error("23503".equals(ex.getSQLState())
                    ? "Kendaraan ini sudah dipakai di riwayat optimasi sehingga tidak bisa dihapus."
                    : ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = null;
        txtJenis.setText("");
        txtKm.setText("");
        txtJam.setText("");
        table.clearSelection();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, "Gagal: " + msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
