package Pembelajaran8;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Roket extends JFrame {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Roket().setVisible(true));
    }

    public Roket() {
        setTitle("Contoh Key Listener");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 250);
        setLocationRelativeTo(null);

        GamePanel panel = new GamePanel();
        setContentPane(panel);

        // fokus harus ada di panel supaya KeyListener menerima event keyboard
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                panel.requestFocusInWindow();
            }
        });
    }

    // ================= Panel + KeyListener =================

    private static class GamePanel extends JPanel implements KeyListener {

        private static final long serialVersionUID = 1L;
        private static final int OBJ_W = 80;
        private static final int OBJ_H = 40;
        private static final int STEP = 10;

        private enum Dir { LEFT, RIGHT, UP, DOWN }

        // posisi dihitung dari TITIK TENGAH roket
        private int cx = 260;
        private int cy = 110;
        private Dir dir = Dir.RIGHT;
        private boolean wasAtEdge = false;

        public GamePanel() {
            setBackground(Color.BLUE);
            setFocusable(true);
            addKeyListener(this);
        }

        // ---------- KeyListener ----------

        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();

            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) {
                dir = Dir.LEFT;
                cx -= STEP;
            } else if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) {
                dir = Dir.RIGHT;
                cx += STEP;
            } else if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                dir = Dir.UP;
                cy -= STEP;
            } else if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                dir = Dir.DOWN;
                cy += STEP;
            } else {
                return;
            }

            checkEdge();
            repaint();
        }

        @Override
        public void keyReleased(KeyEvent e) { }

        @Override
        public void keyTyped(KeyEvent e) { }

        // ---------- Logika ----------

        /** Jika roket menyentuh ujung frame, tahan di tepi dan balik arah hadapnya. */
        private void checkEdge() {
            // ukuran roket berbeda saat horizontal dan vertikal
            boolean horizontal = (dir == Dir.LEFT || dir == Dir.RIGHT);
            int halfW = (horizontal ? OBJ_W : OBJ_H) / 2;
            int halfH = (horizontal ? OBJ_H : OBJ_W) / 2;

            boolean atEdge = false;
            if (cx - halfW <= 0)            { cx = halfW;                atEdge = true; }
            if (cx + halfW >= getWidth())   { cx = getWidth() - halfW;   atEdge = true; }
            if (cy - halfH <= 0)            { cy = halfH;                atEdge = true; }
            if (cy + halfH >= getHeight())  { cy = getHeight() - halfH;  atEdge = true; }

            // ganti arah hanya saat BARU menyentuh tepi (tidak berulang-ulang)
            if (atEdge && !wasAtEdge) {
                switch (dir) {
                    case LEFT:  dir = Dir.RIGHT; break;
                    case RIGHT: dir = Dir.LEFT;  break;
                    case UP:    dir = Dir.DOWN;  break;
                    case DOWN:  dir = Dir.UP;    break;
                }
            }
            wasAtEdge = atEdge;
        }

        // ---------- Gambar ----------

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // pindah ke titik tengah roket, lalu putar/cerminkan sesuai arah
            g2.translate(cx, cy);
            switch (dir) {
                case RIGHT:                                    break;
                case LEFT:  g2.scale(-1, 1);                   break;  // dicerminkan
                case UP:    g2.rotate(-Math.PI / 2);           break;  // putar 90° ke atas
                case DOWN:  g2.rotate(Math.PI / 2);            break;  // putar 90° ke bawah
            }
            g2.translate(-OBJ_W / 2, -OBJ_H / 2);

            drawObject(g2);
            g2.dispose();
        }

        /** Menggambar roket (menghadap kanan) di area 80 x 40. */
        private void drawObject(Graphics2D g2) {
            // api di belakang
            g2.setColor(Color.RED);
            g2.fillPolygon(new int[] { 16, 0, 8, 0, 16 },
                           new int[] { 12, 6, 20, 34, 28 }, 5);

            // badan
            g2.setColor(new Color(40, 40, 40));
            g2.fillOval(12, 2, 66, 36);
            g2.fillRoundRect(12, 8, 30, 24, 10, 10);

            // mata
            g2.setColor(Color.WHITE);
            g2.fillOval(42, 9, 28, 22);
            g2.setColor(Color.BLACK);
            g2.fillOval(52, 15, 10, 10);
        }
    }
}