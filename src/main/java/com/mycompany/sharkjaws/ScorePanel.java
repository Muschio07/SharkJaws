package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ScorePanel extends JPanel {
    private final GameWindow window;

    public ScorePanel(GameWindow window) {
        this.window = window;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.BLACK);

        JLabel title = new JLabel("Classifica Top 10");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.YELLOW);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        List<String> scores = ScoreManager.getTopScores(10);
        for (String s : scores) {
            JLabel label = new JLabel(s);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Monospaced", Font.PLAIN, 20));
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(label);
        }

        RoundedButton menuButton = new RoundedButton("Menu");
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuButton.addActionListener(e -> window.showMainMenu());

        add(Box.createRigidArea(new Dimension(0, 30)));
        add(menuButton);
    }
    public void refresh() {
    // Rimuove tutte le componenti dal pannello per ricostruirlo da zero
    removeAll();

    // Ricrea e aggiunge il titolo
    JLabel title = new JLabel("Classifica Top 10");
    title.setFont(new Font("Arial", Font.BOLD, 30));
    title.setForeground(Color.YELLOW);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    add(title);

    // Recupera la lista aggiornata dei punteggi
    List<String> scores = ScoreManager.getTopScores(10);

    // Per ogni punteggio crea una JLabel, la personalizza e la aggiunge al pannello
    for (String scoreText : scores) {
        JLabel label = new JLabel(scoreText);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Monospaced", Font.PLAIN, 20));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(label);
    }

    // Spazio verticale prima del pulsante
    add(Box.createRigidArea(new Dimension(0, 30)));

    // Ricrea il pulsante Menu e lo aggiunge
    RoundedButton menuButton = new RoundedButton("Menu");
    menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    menuButton.addActionListener(e -> window.showMainMenu());
    add(menuButton);

    // Aggiorna la GUI, ricalcolando il layout e ridipingendo il pannello
    revalidate();
    repaint();
}

}
