package Pembelajaran9;

import java.awt.Font;
import java.sql.SQLException;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private final JFrame parent;
    private JTextField txtFullname;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextField txtNpm;
    private JRadioButton rdoFemale;
    private JRadioButton rdoMale;
    private JComboBox<String> cmbCitizenship;
    private final ButtonGroup groupGender = new ButtonGroup();

    public RegisterFrame(JFrame parent) {
        this.parent = parent;
        setTitle("Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 400, 390);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setLayout(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (parent != null) parent.setVisible(true);
            }
        });

        JLabel lblFullname = new JLabel("Fullname");
        lblFullname.setBounds(25, 25, 90, 20);
        getContentPane().add(lblFullname);
        txtFullname = new JTextField();
        txtFullname.setBounds(125, 22, 230, 26);
        getContentPane().add(txtFullname);

        JLabel lblEmail = new JLabel("Email");
        lblEmail.setBounds(25, 65, 90, 20);
        getContentPane().add(lblEmail);
        txtEmail = new JTextField();
        txtEmail.setBounds(125, 62, 230, 26);
        getContentPane().add(txtEmail);

        JLabel lblPhone = new JLabel("Phone");
        lblPhone.setBounds(25, 105, 90, 20);
        getContentPane().add(lblPhone);
        txtPhone = new JTextField();
        txtPhone.setBounds(125, 102, 230, 26);
        getContentPane().add(txtPhone);

        // NPM dipakai sebagai password saat login
        JLabel lblNpm = new JLabel("NPM");
        lblNpm.setBounds(25, 145, 90, 20);
        getContentPane().add(lblNpm);
        txtNpm = new JTextField();
        txtNpm.setBounds(125, 142, 230, 26);
        getContentPane().add(txtNpm);

        JLabel lblGender = new JLabel("Gender");
        lblGender.setBounds(25, 185, 90, 20);
        getContentPane().add(lblGender);
        rdoFemale = new JRadioButton("Female");
        rdoFemale.setBounds(125, 183, 90, 24);
        getContentPane().add(rdoFemale);
        rdoMale = new JRadioButton("Male");
        rdoMale.setSelected(true);
        rdoMale.setBounds(225, 183, 90, 24);
        getContentPane().add(rdoMale);
        groupGender.add(rdoFemale);
        groupGender.add(rdoMale);

        JLabel lblCitizenship = new JLabel("Citizenship");
        lblCitizenship.setBounds(25, 225, 90, 20);
        getContentPane().add(lblCitizenship);
        cmbCitizenship = new JComboBox<>();
        cmbCitizenship.setModel(new DefaultComboBoxModel<>(new String[] {
                "Indonesia", "Malaysia", "Singapura", "Lainnya" }));
        cmbCitizenship.setBounds(125, 222, 230, 26);
        getContentPane().add(cmbCitizenship);

        JButton btnSubmit = new JButton("Submit");
        btnSubmit.setBounds(125, 265, 230, 32);
        btnSubmit.addActionListener(e -> doSubmit());
        getContentPane().add(btnSubmit);

        JLabel lblCopyright = new JLabel("copyright IBIK @ 2022");
        lblCopyright.setHorizontalAlignment(SwingConstants.CENTER);
        lblCopyright.setFont(new Font("Dialog", Font.PLAIN, 11));
        lblCopyright.setBounds(90, 320, 220, 20);
        getContentPane().add(lblCopyright);
    }

    private void doSubmit() {
        String fullname = txtFullname.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String npm = txtNpm.getText().trim();
        String gender = rdoMale.isSelected() ? "Male" : "Female";
        String citizenship = (String) cmbCitizenship.getSelectedItem();

        if (fullname.isEmpty() || email.isEmpty() || phone.isEmpty() || npm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            new User(fullname, email, phone, gender, citizenship, npm).save();
        } catch (SQLException ex) {
            String msg = "23505".equals(ex.getSQLState())
                    ? "Email atau NPM sudah terdaftar"
                    : "Gagal menyimpan ke database:\n" + ex.getMessage();
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String msg = "Data anda adalah:\n"
                + "Fullname: " + fullname + "\n"
                + "Email: " + email + "\n"
                + "Phone: " + phone + "\n"
                + "Gender: " + gender + "\n"
                + "Citizenship: " + citizenship;
        JOptionPane.showMessageDialog(this, msg, "Berhasil ditambahkan",
                JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }
}
