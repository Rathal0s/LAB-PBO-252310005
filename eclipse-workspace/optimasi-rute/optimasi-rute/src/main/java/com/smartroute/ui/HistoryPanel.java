package com.smartroute.ui;

import com.smartroute.dao.OptimizationDAO;
import com.smartroute.model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

/** Riwayat optimasi milik user yang sedang login. */
public class HistoryPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final User user;
    private final OptimizationDAO dao = new OptimizationDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.forLanguageTag("id-ID"));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "Tanggal", "Kendaraan", "Asal", "Tujuan", "Jarak (km)", "Waktu (mnt)", "Biaya", "Status" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public HistoryPanel(User user) {
        this.user = user;
        rupiah.setMaximumFractionDigits(0);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.addActionListener(e -> reload());
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        reload();
    }

    public void reload() {
        try {
            model.setRowCount(0);
            for (Object[] row : dao.findHistory(user.id())) {
                model.addRow(new Object[] {
                    dateFormat.format((Timestamp) row[0]), row[1], row[2], row[3],
                    row[4] == null ? "-" : ((BigDecimal) row[4]).setScale(1, java.math.RoundingMode.HALF_UP).toPlainString(),
                    row[5] == null ? "-" : row[5],
                    row[6] == null ? "-" : rupiah.format(row[6]),
                    row[7] });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
