package Quiz;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

public class suit extends JFrame {

    private static final String[] PILIHAN = { "Batu", "Gunting", "Kertas" };

    private JLabel lblPilihanPlayer, lblPilihanKomputer, lblHasil;
    private JLabel lblSkorPlayer, lblSkorKomputer, lblSkorSeri;
    private int skorPlayer, skorKomputer, skorSeri;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new suit().setVisible(true));
    }

    public suit() {
        setTitle("Suit Melawan Komputer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 800, 450);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel();
        contentPane.setBackground(new Color(240, 240, 240));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ===================== PANEL KIRI : PLAYER =====================
        JPanel panelPlayer = new JPanel();
        panelPlayer.setBorder(null);
        panelPlayer.setBackground(new Color(240, 240, 240));
        panelPlayer.setBounds(20, 20, 240, 380);
        panelPlayer.setLayout(null);
        contentPane.add(panelPlayer);

        JLabel lblJudulPlayer = new JLabel("PLAYER");
        lblJudulPlayer.setHorizontalAlignment(SwingConstants.CENTER);
        lblJudulPlayer.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblJudulPlayer.setBounds(10, 10, 220, 30);
        panelPlayer.add(lblJudulPlayer);

        lblPilihanPlayer = new JLabel("?");
        lblPilihanPlayer.setHorizontalAlignment(SwingConstants.CENTER);
        lblPilihanPlayer.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblPilihanPlayer.setBorder(new LineBorder(Color.GRAY, 1));
        lblPilihanPlayer.setBounds(40, 55, 160, 70);
        panelPlayer.add(lblPilihanPlayer);

        JButton btnBatu = new JButton("Batu");
        btnBatu.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnBatu.setBounds(40, 160, 160, 45);
        btnBatu.addActionListener(e -> mainkan(0));
        panelPlayer.add(btnBatu);

        JButton btnGunting = new JButton("Gunting");
        btnGunting.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnGunting.setBounds(40, 220, 160, 45);
        btnGunting.addActionListener(e -> mainkan(1));
        panelPlayer.add(btnGunting);

        JButton btnKertas = new JButton("Kertas");
        btnKertas.setFont(new Font("Tahoma", Font.BOLD, 16));
        btnKertas.setBounds(40, 280, 160, 45);
        btnKertas.addActionListener(e -> mainkan(2));
        panelPlayer.add(btnKertas);

        // ===================== PANEL TENGAH : SKOR =====================
        JPanel panelSkor = new JPanel();
        panelSkor.setBorder(null);
        panelSkor.setBackground(new Color(240, 240, 240));
        panelSkor.setBounds(280, 20, 240, 380);
        panelSkor.setLayout(null);
        contentPane.add(panelSkor);

        JLabel lblJudulSkor = new JLabel("SKOR");
        lblJudulSkor.setHorizontalAlignment(SwingConstants.CENTER);
        lblJudulSkor.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblJudulSkor.setBounds(10, 10, 220, 30);
        panelSkor.add(lblJudulSkor);

        lblSkorPlayer = new JLabel("Player : 0");
        lblSkorPlayer.setHorizontalAlignment(SwingConstants.CENTER);
        lblSkorPlayer.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblSkorPlayer.setBounds(10, 60, 220, 30);
        panelSkor.add(lblSkorPlayer);

        lblSkorKomputer = new JLabel("Komputer : 0");
        lblSkorKomputer.setHorizontalAlignment(SwingConstants.CENTER);
        lblSkorKomputer.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblSkorKomputer.setBounds(10, 100, 220, 30);
        panelSkor.add(lblSkorKomputer);

        lblSkorSeri = new JLabel("Seri : 0");
        lblSkorSeri.setBackground(new Color(192, 192, 192));
        lblSkorSeri.setHorizontalAlignment(SwingConstants.CENTER);
        lblSkorSeri.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblSkorSeri.setBounds(10, 140, 220, 30);
        panelSkor.add(lblSkorSeri);

        lblHasil = new JLabel("Silakan pilih!");
        lblHasil.setHorizontalAlignment(SwingConstants.CENTER);
        lblHasil.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblHasil.setBorder(new LineBorder(Color.GRAY, 1));
        lblHasil.setBounds(20, 200, 200, 60);
        panelSkor.add(lblHasil);

        // ===================== PANEL KANAN : KOMPUTER =====================
        JPanel panelKomputer = new JPanel();
        panelKomputer.setBorder(null);
        panelKomputer.setBackground(new Color(240, 240, 240));
        panelKomputer.setBounds(540, 20, 240, 380);
        panelKomputer.setLayout(null);
        contentPane.add(panelKomputer);

        JLabel lblJudulKomputer = new JLabel("KOMPUTER");
        lblJudulKomputer.setHorizontalAlignment(SwingConstants.CENTER);
        lblJudulKomputer.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblJudulKomputer.setBounds(10, 10, 220, 30);
        panelKomputer.add(lblJudulKomputer);

        lblPilihanKomputer = new JLabel("?");
        lblPilihanKomputer.setHorizontalAlignment(SwingConstants.CENTER);
        lblPilihanKomputer.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblPilihanKomputer.setBorder(new LineBorder(Color.GRAY, 1));
        lblPilihanKomputer.setBounds(40, 55, 160, 70);
        panelKomputer.add(lblPilihanKomputer);
    }

    // ===================== LOGIKA PERMAINAN =====================
    // Indeks: 0 = Batu, 1 = Gunting, 2 = Kertas
    private void mainkan(int player) {
        int komputer = (int) (Math.random() * 3);
        int hasil = (komputer - player + 3) % 3; // 0 = seri, 1 = player menang, 2 = komputer menang

        lblPilihanPlayer.setText(PILIHAN[player]);
        lblPilihanKomputer.setText(PILIHAN[komputer]);

        if (hasil == 0) {
            skorSeri++;
            lblHasil.setText("SERI!");
            lblHasil.setForeground(Color.DARK_GRAY);
        } else if (hasil == 1) {
            skorPlayer++;
            lblHasil.setText("KAMU MENANG!");
            lblHasil.setForeground(new Color(0, 128, 0));
        } else {
            skorKomputer++;
            lblHasil.setText("KOMPUTER MENANG!");
            lblHasil.setForeground(Color.RED);
        }

        lblSkorPlayer.setText("Player : " + skorPlayer);
        lblSkorKomputer.setText("Komputer : " + skorKomputer);
        lblSkorSeri.setText("Seri : " + skorSeri);
    }
}