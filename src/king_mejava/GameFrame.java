package king_mejava;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameFrame extends JFrame {

    private Board board = new Board();

    private int selectedRow = -1;
    private int selectedCol = -1;

    private boolean fullscreen = false;

    private int TILE = 70; 
    
    // NEW: Offsets to center the board
    private int xOffset = 0; 
    private int yOffset = 0;

    private Style style = Style.CLASSIC;

    public GameFrame(Style style) {
        this.style = style;

        setTitle("Checkers Game");
        setSize(650, 700);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =========================
        // TOP PANEL
        // =========================
        JPanel top = new JPanel();

        JButton exitBtn = new JButton("Exit");
        JButton fsBtn = new JButton("Fullscreen");

        top.add(exitBtn);
        top.add(fsBtn);

        add(top, BorderLayout.NORTH);

        // =========================
        // BOARD
        // =========================
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Calculate tile size
                TILE = Math.min(getWidth(), getHeight()) / 8; 
                
                // NEW: Calculate exactly how much empty space is left over and divide by 2 to center it
                xOffset = (getWidth() - (8 * TILE)) / 2;
                yOffset = (getHeight() - (8 * TILE)) / 2;
                
                drawBoard(g);
            }
        };

        add(panel, BorderLayout.CENTER);

        // =========================
        // CLICK SYSTEM
        // =========================
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (TILE == 0) return;

                // NEW: Ignore clicks in the empty margins around the centered board
                if (e.getX() < xOffset || e.getY() < yOffset) return;

                // NEW: Subtract the offset so the mouse clicks match the centered squares
                int c = (e.getX() - xOffset) / TILE;
                int r = (e.getY() - yOffset) / TILE;

                if (r >= 8 || c >= 8) return; 

                try {
                    Piece p = board.getPiece(r, c);

                    if (selectedRow == -1) {
                        if (p != null) {
                            selectedRow = r;
                            selectedCol = c;
                        }
                    } else {
                        board.move(selectedRow, selectedCol, r, c);
                        selectedRow = -1;
                        selectedCol = -1;
                    }
                    panel.repaint();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                    selectedRow = -1;
                    selectedCol = -1;
                    panel.repaint();
                }
            }
        });

        // =========================
        // EXIT → BACK TO MENU
        // =========================
        exitBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Save game before returning to menu?",
                    "Exit",
                    JOptionPane.YES_NO_CANCEL_OPTION
            );

            try {
                if (choice == JOptionPane.YES_OPTION) {
                    board.saveGame("savegame.dat");
                }
                if (choice != JOptionPane.CANCEL_OPTION) {
                    new MainMenu();
                    dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Save failed!");
            }
        });

        // =========================
        // FULLSCREEN FIX
        // =========================
        fsBtn.addActionListener(e -> toggleFullscreen());

        setVisible(true);
    }

    private void toggleFullscreen() {
        dispose();
        fullscreen = !fullscreen;
        setUndecorated(fullscreen);

        if (fullscreen) {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            setExtendedState(JFrame.NORMAL);
            setSize(650, 700);
            setLocationRelativeTo(null);
        }
        setVisible(true);
    }

    // =========================
    // DRAW BOARD
    // =========================
    private void drawBoard(Graphics g) {
        int fontSize = Math.max(12, TILE / 2);
        g.setFont(new Font("Segoe UI Symbol", Font.BOLD, fontSize));
        FontMetrics fm = g.getFontMetrics();

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if ((r + c) % 2 == 0)
                    g.setColor(new Color(222, 184, 135));
                else
                    g.setColor(new Color(139, 69, 19));

                // NEW: Added xOffset and yOffset to all drawing coordinates
                g.fillRect(xOffset + c * TILE, yOffset + r * TILE, TILE, TILE);

                Piece p = board.getPiece(r, c);
                if (p != null) {
                    g.setColor(Color.WHITE);
                    String symbol = getSymbol(p);
                    
                    int textX = xOffset + (c * TILE) + ((TILE - fm.stringWidth(symbol)) / 2);
                    int textY = yOffset + (r * TILE) + ((TILE - fm.getHeight()) / 2) + fm.getAscent();
                    
                    g.drawString(symbol, textX, textY);
                }
            }
        }

        // =========================
        // SELECTION HIGHLIGHT
        // =========================
        if (selectedRow != -1) {
            g.setColor(Color.YELLOW);
            // NEW: Added offsets to highlights
            g.drawRect(xOffset + selectedCol * TILE, yOffset + selectedRow * TILE, TILE - 1, TILE - 1); 

            for (Move m : board.getValidMoves(selectedRow, selectedCol)) {
                g.setColor(new Color(0, 255, 0, 120));
                g.fillRect(xOffset + m.c * TILE, yOffset + m.r * TILE, TILE, TILE);
            }
        }
    }

    private String getSymbol(Piece p) {
        switch (style) {
            case CLASSIC:
                return p.getPlayer() == 1 ? "●" : "○";
            case CHESS:
                if (!p.isKing())
                    return p.getPlayer() == 1 ? "♙" : "♟";
                else
                    return p.getPlayer() == 1 ? "♕" : "♛";
            case SHOGI:
                if (!p.isKing())
                    return p.getPlayer() == 1 ? "歩" : "と";
                else
                    return p.getPlayer() == 1 ? "王" : "玉";
        }
        return "?";
    }
}