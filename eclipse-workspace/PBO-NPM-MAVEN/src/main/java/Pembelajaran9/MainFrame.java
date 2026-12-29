package Pembelajaran9;

import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String[] NILAI = { "A", "B", "C", "D", "E", "F" };

    private JTextField txtNpm;
    private JTextField txtNama;
    private JRadioButton[] rdoNilai = new JRadioButton[NILAI.length];
    private final ButtonGroup groupNilai = new ButtonGroup();
    private JTable table;
    private DefaultTableModel model;

    public MainFrame() {
        setTitle("Latihan 05");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 900, 520);
        setLocationRelativeTo(null);
        getContentPane().setLayout(null);

        initMenu();
        initForm();
        initTable();
        loadData();
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu mnFile = new JMenu("File");
        menuBar.add(mnFile);

        JMenuItem miOpen = new JMenuItem("Open Student Data");
        miOpen.addActionListener(e -> loadData());
        mnFile.add(miOpen);

        JMenuItem miExit = new JMenuItem("Exit");
        miExit.addActionListener(e -> System.exit(0));
        mnFile.add(miExit);

        JMenu mnEdit = new JMenu("Edit");
        menuBar.add(mnEdit);
        JMenuItem miClear = new JMenuItem("Clear Form");
        miClear.addActionListener(e -> clearForm());
        mnEdit.add(miClear);

        JMenu mnHelp = new JMenu("Help");
        menuBar.add(mnHelp);
        JMenuItem miAbout = new JMenuItem("About");
        miAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Form Penilaian Matakuliah PBO\ncopyright IBIK @ 2022", "About",
                JOptionPane.INFORMATION_MESSAGE));
        mnHelp.add(miAbout);
    }

    private void initForm() {
        JLabel lblTitle = new JLabel("FORM PENILAIAN MATAKULIAH PBO");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setFont(new Font("Dialog", Font.PLAIN, 22));
        lblTitle.setBounds(0, 5, 884, 30);
        getContentPane().add(lblTitle);

        JPanel panel = new JPanel();
        panel.setBorder(new TitledBorder(null, "Data Mahasiswa",
                TitledBorder.LEADING, TitledBorder.TOP, null, null));
        panel.setBounds(10, 40, 380, 400);
        panel.setLayout(null);
        getContentPane().add(panel);

        JLabel lblNpm = new JLabel("NPM");
        lblNpm.setBounds(15, 30, 100, 20);
        panel.add(lblNpm);
        txtNpm = new JTextField();
        txtNpm.setBounds(15, 55, 350, 36);
        panel.add(txtNpm);

        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(15, 110, 100, 20);
        panel.add(lblNama);
        txtNama = new JTextField();
        txtNama.setBounds(15, 135, 350, 36);
        panel.add(txtNama);

        JLabel lblNilai = new JLabel("Nilai");
        lblNilai.setBounds(15, 195, 100, 20);
        panel.add(lblNilai);

        for (int i = 0; i < NILAI.length; i++) {
            rdoNilai[i] = new JRadioButton(NILAI[i]);
            rdoNilai[i].setBounds(25 + i * 58, 225, 55, 24);
            groupNilai.add(rdoNilai[i]);
            panel.add(rdoNilai[i]);
        }

        JButton btnSave = new JButton("Save");
        btnSave.setBounds(10, 330, 110, 45);
        btnSave.addActionListener(e -> saveRow());
        panel.add(btnSave);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(130, 330, 110, 45);
        btnDelete.addActionListener(e -> deleteRow());
        panel.add(btnDelete);

        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(250, 330, 115, 45);
        btnClear.addActionListener(e -> clearForm());
        panel.add(btnClear);
    }

    private void initTable() {
        model = new DefaultTableModel(new Object[][] {}, new String[] { "NPM", "Nama", "Nilai" }) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setPreferredWidth(50);
        // Klik baris JTable -> isi form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtNpm.setText(String.valueOf(model.getValueAt(r, 0)));
                txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
                setNilai(String.valueOf(model.getValueAt(r, 2)));
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(400, 45, 475, 395);
        getContentPane().add(scroll);
    }

    // ===== Database =====

    /** RETRIEVE: ambil semua data dari student_score. */
    private void loadData() {
        String sql = "SELECT npm, nama, nilai FROM student_score ORDER BY npm";
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[] { rs.getString("npm"),
                        rs.getString("nama"), rs.getString("nilai") });
            }
            clearForm();
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    /** Form kosong -> validasi + INSERT. Form terisi dari JTable -> UPDATE. */
    private void saveRow() {
        String npm = txtNpm.getText().trim();
        String nama = txtNama.getText().trim();
        String nilai = getNilai();

        if (npm.isEmpty() || nama.isEmpty() || nilai == null) {
            JOptionPane.showMessageDialog(this, "NPM, Nama, dan Nilai harus diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean isUpdate = table.getSelectedRow() >= 0;
        String sql = isUpdate
                ? "UPDATE student_score SET nama = ?, nilai = ? WHERE npm = ?"
                : "INSERT INTO student_score (nama, nilai, npm) VALUES (?, ?, ?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, nilai);
            ps.setString(3, npm);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                JOptionPane.showMessageDialog(this, "NPM sudah ada di database",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            } else {
                showError(ex);
            }
            return;
        }
        showSaveSuccess();
        loadData();
    }

    /** DELETE berdasarkan item terpilih. */
    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data terlebih dahulu",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus data terpilih?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        String npm = String.valueOf(model.getValueAt(row, 0));
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM student_score WHERE npm = ?")) {
            ps.setString(1, npm);
            ps.executeUpdate();
        } catch (SQLException ex) {
            showError(ex);
            return;
        }
        loadData();
    }

    // ===== Helper =====

    private String getNilai() {
        for (JRadioButton r : rdoNilai) {
            if (r.isSelected()) return r.getText();
        }
        return null;
    }

    private void setNilai(String nilai) {
        for (JRadioButton r : rdoNilai) {
            if (r.getText().equals(nilai)) r.setSelected(true);
        }
    }

    private void clearForm() {
        txtNpm.setText("");
        txtNama.setText("");
        groupNilai.clearSelection();
        table.clearSelection();
        txtNpm.requestFocus();
    }

    private void showSaveSuccess() {
        JOptionPane.showMessageDialog(this, "Data berhasil disimpan",
                "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Gagal akses database:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
