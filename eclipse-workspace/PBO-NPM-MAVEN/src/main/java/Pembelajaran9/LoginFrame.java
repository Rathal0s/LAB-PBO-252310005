package Pembelajaran9;

import java.awt.EventQueue;
import java.awt.Font;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JTextField txtEmail;
    private JPasswordField txtPassword; // diisi NPM
    private JCheckBox chkRemember;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                LoginFrame frame = new LoginFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public LoginFrame() {
        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 420, 270);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setLayout(null);

        JLabel lblEmail = new JLabel("Email");
        lblEmail.setBounds(25, 30, 80, 20);
        getContentPane().add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setBounds(125, 28, 250, 26);
        getContentPane().add(txtEmail);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setBounds(25, 70, 80, 20);
        getContentPane().add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(125, 68, 250, 26);
        getContentPane().add(txtPassword);

        chkRemember = new JCheckBox("Remember password ?");
        chkRemember.setBounds(120, 100, 200, 24);
        getContentPane().add(chkRemember);

        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(120, 135, 100, 30);
        btnRegister.addActionListener(e -> {
            new RegisterFrame(this).setVisible(true);
            setVisible(false);
        });
        getContentPane().add(btnRegister);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(230, 135, 100, 30);
        btnLogin.addActionListener(e -> doLogin());
        getContentPane().add(btnLogin);

        getRootPane().setDefaultButton(btnLogin);

        JLabel lblCopyright = new JLabel("copyright IBIK @ 2022");
        lblCopyright.setHorizontalAlignment(SwingConstants.CENTER);
        lblCopyright.setFont(new Font("Dialog", Font.PLAIN, 11));
        lblCopyright.setBounds(100, 190, 220, 20);
        getContentPane().add(lblCopyright);
    }

    private void doLogin() {
        String email = txtEmail.getText().trim();
        String npm = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || npm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email dan password harus diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = User.find(email, npm);
            if (user != null) {
                JOptionPane.showMessageDialog(this, "Selamat datang " + user.getFullname(),
                        "Data ditemukan", JOptionPane.INFORMATION_MESSAGE);
                if (!chkRemember.isSelected()) {
                    txtPassword.setText("");
                }
                new MainFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Email atau password salah",
                        "Data tidak ditemukan", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal akses database:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
