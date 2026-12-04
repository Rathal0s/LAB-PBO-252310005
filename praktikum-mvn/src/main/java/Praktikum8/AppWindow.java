package Praktikum8;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JSplitPane;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AppWindow extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField textField;
	private JPasswordField passwordField;
	private String username = "admin";
	private String password = "anjay";

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					AppWindow frame = new AppWindow();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public AppWindow() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(255, 255, 255));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("Nema");
		lblNewLabel.setBounds(28, 36, 44, 12);
		contentPane.add(lblNewLabel);
		
		textField = new JTextField();
		textField.setBounds(82, 33, 96, 18);
		contentPane.add(textField);
		textField.setColumns(10);
		
		JLabel lblNewLabel_1 = new JLabel("Passwort");
		lblNewLabel_1.setBounds(28, 58, 44, 12);
		contentPane.add(lblNewLabel_1);
		
		passwordField = new JPasswordField();
		passwordField.setBounds(82, 55, 96, 18);
		contentPane.add(passwordField);
		
		JButton btnNewButton = new JButton("Logid");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				HandleLogin();
				
			}
		});
		btnNewButton.setBounds(38, 88, 84, 20);
		contentPane.add(btnNewButton);

	}
	
	
	
	private void HandleLogin() {
		String inputUsername = textField.getText();
		String inputPassword = new String(passwordField.getPassword());
		
		JOptionPane jOptionPane = new JOptionPane();
		if ( inputUsername.equals(inputUsername) && password.equals(inputPassword)) {
			JOptionPane.showMessageDialog(this, "Login Sukses");
			return;
			
			
		} JOptionPane.showMessageDialog(this, "Dungu");
		
			
		
	}
}
