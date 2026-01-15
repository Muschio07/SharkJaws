package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private final GameWindow window;
    private final Image background;

    public MenuPanel(GameWindow window) {
        this.window = window;
        background = new ImageIcon(getClass().getResource("/Inizio1.png")).getImage();

        setLayout(new BorderLayout());

        // Titolo del gioco
        JLabel title = new JLabel("SHARK JAWS", SwingConstants.CENTER);
        title.setFont(new Font("Arial Black", Font.BOLD, 48));
        title.setForeground(new Color(139, 0, 0));
        title.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
        add(title, BorderLayout.NORTH);

        // Pannello centrale con i pulsanti
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setOpaque(false);
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));

        JButton startButton = createMenuButton("Start Game", new Color(12, 36, 61));
        startButton.addActionListener(e -> window.showNameInputPanel());

        JButton scoreButton = createMenuButton("Classifica", new Color(12, 36, 61));
        scoreButton.addActionListener(e -> window.showScorePanel());

        JButton exitButton = createMenuButton("Exit", new Color(80, 0, 0));
        exitButton.addActionListener(e -> System.exit(0));

        // Aggiunta pulsanti al pannello
        buttonsPanel.add(startButton);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonsPanel.add(scoreButton);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonsPanel.add(exitButton);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(buttonsPanel);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color color = getModel().isRollover() ? baseColor.brighter() : baseColor;
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();

                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                // Nessun bordo
            }
        };

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Disegna sfondo scalato
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }
}
