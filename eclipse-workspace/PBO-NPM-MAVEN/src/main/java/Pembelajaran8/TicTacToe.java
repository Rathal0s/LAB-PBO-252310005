package Pembelajaran8;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class TicTacToe extends JFrame implements MouseListener {

    private static final long serialVersionUID = 1L;

    private final JButton[] cells = new JButton[9];
    private JLabel lblScore;
    private String currentPlayer = "X";
    private int scoreX = 0;
    private int scoreO = 0;
    private int moveCount = 0;

    // kombinasi kemenangan (indeks sel 0-8)
    private static final int[][] WIN_LINES = {
        { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 },   // baris
        { 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 },   // kolom
        { 0, 4, 8 }, { 2, 4, 6 }                 // diagonal
    };

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                new TicTacToe().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public TicTacToe() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 330, 360);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(0, 0));

        lblScore = new JLabel();
        lblScore.setHorizontalAlignment(SwingConstants.CENTER);
        updateScore();
        getContentPane().add(lblScore, BorderLayout.NORTH);

        JPanel board = new JPanel(new GridLayout(3, 3, 5, 5));
        getContentPane().add(board, BorderLayout.CENTER);

        for (int i = 0; i < cells.length; i++) {
            cells[i] = new JButton("");
            cells[i].setFont(new Font("Dialog", Font.PLAIN, 28));
            cells[i].setFocusPainted(false);
            cells[i].addMouseListener(this);   // MouseListener dipasang di tiap sel
            board.add(cells[i]);
        }
    }

    // ================= MouseListener =================

    @Override
    public void mouseClicked(MouseEvent e) {
        JButton clicked = (JButton) e.getSource();

        // abaikan jika sel sudah terisi
        if (!clicked.getText().isEmpty()) {
            return;
        }

        clicked.setText(currentPlayer);
        moveCount++;

        if (isWinner(currentPlayer)) {
            if (currentPlayer.equals("X")) {
                scoreX++;
            } else {
                scoreO++;
            }
            updateScore();
            int point = currentPlayer.equals("X") ? scoreX : scoreO;
            JOptionPane.showMessageDialog(this, currentPlayer + " got point " + point);
            resetBoard();
        } else if (moveCount == 9) {
            JOptionPane.showMessageDialog(this, "Draw, tidak ada pemenang");
            resetBoard();
        } else {
            currentPlayer = currentPlayer.equals("X") ? "O" : "X";
        }
    }

    @Override
    public void mousePressed(MouseEvent e) { }

    @Override
    public void mouseReleased(MouseEvent e) { }

    @Override
    public void mouseEntered(MouseEvent e) { }

    @Override
    public void mouseExited(MouseEvent e) { }

    // ================= Logika game =================

    private boolean isWinner(String player) {
        for (int[] line : WIN_LINES) {
            if (cells[line[0]].getText().equals(player)
                    && cells[line[1]].getText().equals(player)
                    && cells[line[2]].getText().equals(player)) {
                return true;
            }
        }
        return false;
    }

    private void resetBoard() {
        for (JButton cell : cells) {
            cell.setText("");
        }
        moveCount = 0;
        currentPlayer = "X";
    }

    private void updateScore() {
        lblScore.setText("Score X:" + scoreX + " O:" + scoreO);
    }
}