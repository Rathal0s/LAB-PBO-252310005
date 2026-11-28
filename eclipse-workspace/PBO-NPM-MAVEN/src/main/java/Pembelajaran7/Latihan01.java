package Pembelajaran7;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Latihan01 extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Latihan01 frame = new Latihan01();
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
	public Latihan01() {
		setTitle("Latihan 01");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 420, 130);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// Button 1 : ハロー
		JButton btnHaro = new JButton("ハロー");
		btnHaro.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(Latihan01.this,
						"ハロー is a word for 'Hello'",
						"You just click ハロー",
						JOptionPane.INFORMATION_MESSAGE);
			}
		});
		btnHaro.setBounds(80, 15, 110, 30);
		contentPane.add(btnHaro);

		// Button 2 : ทุกคน
		JButton btnTukkhon = new JButton("ทุกคน");
		btnTukkhon.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(Latihan01.this,
						"ทุกคน is a word for 'Everyone'",
						"You just click ทุกคน",
						JOptionPane.INFORMATION_MESSAGE);
			}
		});
		btnTukkhon.setBounds(230, 15, 110, 30);
		contentPane.add(btnTukkhon);

		// Button 3 : IBIK
		JButton btnIBIK = new JButton("IBIK");
		btnIBIK.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(Latihan01.this,
						"IBIK is an acronym for 'Institute Bisnis dan Informatika Kesatuan'",
						"You just click IBIK",
						JOptionPane.INFORMATION_MESSAGE);
			}
		});
		btnIBIK.setBounds(155, 55, 110, 30);
		contentPane.add(btnIBIK);
	}
}