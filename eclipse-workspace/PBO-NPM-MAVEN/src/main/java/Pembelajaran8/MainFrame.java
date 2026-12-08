package Pembelajaran8;

import java.awt.Font;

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
        loadSampleData();
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu mnFile = new JMenu("File");
        menuBar.add(mnFile);

        JMenuItem miNew = new JMenuItem("New");
        miNew.addActionListener(e -> {
            model.setRowCount(0);
            clearForm();
        });
        mnFile.add(miNew);

        JMenuItem miSave = new JMenuItem("Save");
        miSave.addActionListener(e -> showSaveSuccess());
        mnFile.add(miSave);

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

    private void loadSampleData() {
        model.addRow(new Object[] { "212310018", "FATHURAHMAN AL FARIDZI", "B" });
        model.addRow(new Object[] { "212310019", "MUHAMMAD RAFI ZUHAIR ARTA", "C" });
        model.addRow(new Object[] { "212310020", "MUHAMAD SUBHAN RIZKI AFIA", "A" });
    }

    // Action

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

    private void saveRow() {
        String npm = txtNpm.getText().trim();
        String nama = txtNama.getText().trim();
        String nilai = getNilai();

        if (npm.isEmpty() || nama.isEmpty() || nilai == null) {
            JOptionPane.showMessageDialog(this, "NPM, Nama, dan Nilai harus diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Update NPM 
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).equals(npm)) {
                model.setValueAt(nama, i, 1);
                model.setValueAt(nilai, i, 2);
                clearForm();
                showSaveSuccess();
                return;
            }
        }
        model.addRow(new Object[] { npm, nama.toUpperCase(), nilai });
        clearForm();
        showSaveSuccess();
    }

    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus data terpilih?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            clearForm();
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
}