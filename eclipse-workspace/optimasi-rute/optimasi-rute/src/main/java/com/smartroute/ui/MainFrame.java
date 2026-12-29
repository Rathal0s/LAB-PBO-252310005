package com.smartroute.ui;

import com.smartroute.model.User;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public MainFrame(User user) {
        setTitle("SmartRoute - Optimasi Rute & Biaya Pengiriman");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 780);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();
        JMenu mnFile = new JMenu("File");
        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        JMenuItem miExit = new JMenuItem("Exit");
        miExit.addActionListener(e -> System.exit(0));
        mnFile.add(miLogout);
        mnFile.add(miExit);
        JMenu mnHelp = new JMenu("Help");
        JMenuItem miAbout = new JMenuItem("About");
        miAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Pengembangan Sistem Optimasi Rute dan Biaya Pengiriman Barang\n"
              + "Berdasarkan Jarak dan Estimasi Waktu Tempuh\n"
              + "Algoritma: Dijkstra + Tabu Search\n\n"
              + "Peta: \u00A9 OpenStreetMap contributors",
                "About", JOptionPane.INFORMATION_MESSAGE));
        mnHelp.add(miAbout);
        menuBar.add(mnFile);
        menuBar.add(mnHelp);
        setJMenuBar(menuBar);

        JLabel lblUser = new JLabel("Login sebagai: " + user.nama() + " (" + user.username() + ")");
        lblUser.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(lblUser, BorderLayout.NORTH);

        OptimizationPanel optimization = new OptimizationPanel(user);
        VehiclePanel vehicles = new VehiclePanel();
        HistoryPanel history = new HistoryPanel(user);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Optimasi Rute", optimization);
        tabs.addTab("Data Kendaraan", vehicles);
        tabs.addTab("Riwayat Optimasi", history);
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c == optimization) optimization.reloadVehicles();
            else if (c == history) history.reload();
        });
        add(tabs, BorderLayout.CENTER);
    }
}
