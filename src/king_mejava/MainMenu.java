package king_mejava;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {

    private Style selectedStyle = Style.CLASSIC;

    public MainMenu() {
        setTitle("Checkers Menu");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setContentPane(new CheckerPanel());
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        // =========================
        // TITLE
        // =========================
        JLabel title = new JLabel("CHECKERS GAME");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        add(title, gbc);

        // =========================
        // STYLE SELECTOR
        // =========================
        String[] styles = {"Classic", "Chess", "Shogi"};
        JComboBox<String> styleBox = new JComboBox<>(styles);

        styleBox.addActionListener(e -> {
            int i = styleBox.getSelectedIndex();
            selectedStyle = Style.values()[i];
        });

        gbc.gridy++;
        add(styleBox, gbc);

        // =========================
        // NEW GAME BUTTON
        // =========================
        JButton newGame = new JButton("New Game");
        newGame.addActionListener(e -> {
            new GameFrame(selectedStyle);
            dispose();
        });

        gbc.gridy++;
        add(newGame, gbc);

        // =========================
        // LOAD GAME BUTTON
        // =========================
        JButton load = new JButton("Continue Saved Game");
        load.addActionListener(e -> {
            try {
                Board b = Board.loadGame("savegame.dat");
                // Note: The board isn't currently being passed into GameFrame, 
                // you might want to add a GameFrame constructor that accepts the loaded Board.
                new GameFrame(selectedStyle); 
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No saved game found.");
            }
        });

        gbc.gridy++;
        add(load, gbc);

        setVisible(true);
    }

    // =========================
    // BACKGROUND PANEL
    // =========================
    class CheckerPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int size = 50;

            for (int r = 0; r < getHeight(); r += size) {
                for (int c = 0; c < getWidth(); c += size) {
                    if (((r + c) / size) % 2 == 0)
                        g.setColor(new Color(181, 136, 99));
                    else
                        g.setColor(new Color(240, 217, 181));

                    g.fillRect(c, r, size, size);
                }
            }
        }
    }
}