package king_mejava;

import javax.swing.*;
import java.awt.*;

public class CheckersGUI extends JFrame {

    private JButton[][] buttons = new JButton[8][8];
    private Board board = new Board();

    private int selectedRow = -1, selectedCol = -1;
    private int currentPlayer = 1;

    public CheckersGUI() {
        setTitle("Checkers Game (Swing GUI)");
        setSize(600, 600);
        setLayout(new GridLayout(8, 8));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        initializeBoard();
        setVisible(true);
    }

    private void initializeBoard() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                JButton btn = new JButton();
                btn.setFont(new Font("Arial", Font.BOLD, 20));
                btn.setFocusPainted(false);

                buttons[r][c] = btn;

                int row = r, col = c;
                btn.addActionListener(e -> handleClick(row, col));

                add(btn);
            }
        }
        refreshBoard();
    }

    private void handleClick(int r, int c) {
        try {
            if (selectedRow == -1) {
                Piece p = board.getPiece(r, c);

                if (p != null && p.getPlayer() == currentPlayer) {
                    selectedRow = r;
                    selectedCol = c;
                }
            } else {
                board.move(selectedRow, selectedCol, r, c);

                selectedRow = -1;
                selectedCol = -1;

                currentPlayer = 3 - currentPlayer;
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            selectedRow = -1;
        }

        refreshBoard();
    }

    private void refreshBoard() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                JButton btn = buttons[r][c];

                // 🎨 Checkerboard colors
                if ((r + c) % 2 == 0) {
                    btn.setBackground(new Color(240, 217, 181)); // light
                } else {
                    btn.setBackground(new Color(181, 136, 99)); // dark
                }

                Piece p = board.getPiece(r, c);

                if (p == null) {
                    btn.setText("");
                } else {
                    if (p.getPlayer() == 1) {
                        btn.setForeground(Color.RED);
                        btn.setText(p.isKing() ? "♔" : "●");
                    } else {
                        btn.setForeground(Color.BLACK);
                        btn.setText(p.isKing() ? "♚" : "●");
                    }
                }

                // Highlight selected
                if (r == selectedRow && c == selectedCol) {
                    btn.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
                } else {
                    btn.setBorder(null);
                }
            }
        }
    }
}