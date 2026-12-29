package com.smartroute.ui;

import com.smartroute.model.User;
import com.smartroute.service.AuthService;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.Color;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private final AuthService auth = new AuthService();
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("SmartRoute - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 420, 330);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setLayout(null);

        JLabel lblTitle = new JLabel("SmartRoute", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Dialog", Font.BOLD, 24));
        lblTitle.setBounds(20, 18, 380, 32);
        getContentPane().add(lblTitle);

        JLabel lblSub = new JLabel("Optimasi Rute & Biaya Pengiriman (Dijkstra + Tabu Search)", SwingConstants.CENTER);
        lblSub.setFont(new Font("Dialog", Font.PLAIN, 11));
        lblSub.setBounds(20, 50, 380, 18);
        getContentPane().add(lblSub);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setBounds(40, 95, 90, 20);
        getContentPane().add(lblUsername);
        txtUsername = new JTextField();
        txtUsername.setBounds(135, 92, 235, 28);
        getContentPane().add(txtUsername);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(40, 140, 90, 20);
        getContentPane().add(lblPassword);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(135, 137, 235, 28);
        getContentPane().add(txtPassword);

        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(135, 188, 110, 32);
        btnRegister.addActionListener(e -> doRegister());
        getContentPane().add(btnRegister);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(260, 188, 110, 32);
        btnLogin.addActionListener(e -> doLogin());
        getContentPane().add(btnLogin);
        getRootPane().setDefaultButton(btnLogin);

        JLabel lblHint = new JLabel("Akun bawaan: admin / admin123", SwingConstants.CENTER);
        lblHint.setForeground(Color.GRAY);
        lblHint.setFont(new Font("Dialog", Font.PLAIN, 11));
        lblHint.setBounds(20, 245, 380, 18);
        getContentPane().add(lblHint);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password harus diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User user = auth.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal akses database:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doRegister() {
        JTextField nama = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] form = { "Nama lengkap:", nama, "Username:", username, "Password (min. 6 karakter):", password };
        int ok = JOptionPane.showConfirmDialog(this, form, "Register", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            auth.register(nama.getText(), username.getText(), new String(password.getPassword()));
            JOptionPane.showMessageDialog(this, "Registrasi berhasil. Silakan login.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            txtUsername.setText(username.getText().trim());
            txtPassword.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            String msg = "23505".equals(ex.getSQLState()) ? "Username sudah dipakai"
                    : "Gagal menyimpan ke database:\n" + ex.getMessage();
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
