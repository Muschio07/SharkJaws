package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;

public class GameOverPanel extends JPanel {
    private final GameWindow window;
    private final Image backgroundImage;

    // Costanti spaziatura
    private static final int TOP_MARGIN = 60;
    private static final int SPACE_BETWEEN_TITLE_AND_RETRY = 30;
    private static final int SPACE_BETWEEN_BUTTONS = 15;

    public GameOverPanel(GameWindow window) {
        this.window = window;

        Image tempImage = null;
        try {
            tempImage = new ImageIcon(getClass().getResource("/GameOver.png")).getImage();
        } catch (Exception e) {
            System.err.println("Immagine GameOver.png non trovata!");
        }
        backgroundImage = tempImage;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        JLabel title = new JLabel("GAME OVER");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setForeground(new Color(139, 0, 0)); // Rosso scuro

        RoundedButton retryButton = new RoundedButton("Riprova");
        retryButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        retryButton.addActionListener(e -> window.restartGame());
        retryButton.setOpaque(false); // Trasparente se RoundedButton lo supporta

        RoundedButton menuButton = new RoundedButton("Menu");
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuButton.addActionListener(e -> window.showMainMenu());
        menuButton.setOpaque(false);

        add(Box.createVerticalGlue()); 
        add(Box.createRigidArea(new Dimension(0, TOP_MARGIN))); 
        add(title);
        add(Box.createRigidArea(new Dimension(0, SPACE_BETWEEN_TITLE_AND_RETRY)));
        add(retryButton);
        add(Box.createRigidArea(new Dimension(0, SPACE_BETWEEN_BUTTONS)));
        add(menuButton);
        add(Box.createVerticalGlue());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
