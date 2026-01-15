package com.mycompany.sharkjaws;

import java.awt.CardLayout;
import javax.swing.*;

public class GameWindow extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private NameInputPanel nameInputPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private GameOverPanel gameOverPanel;
    private ScorePanel scorePanel;

    private String playerName = "";

    public GameWindow() {
        setTitle("Shark Jaws");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);

        // Inizializza una volta sola i pannelli
        nameInputPanel = new NameInputPanel(this);
        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);
        gameOverPanel = new GameOverPanel(this);
        scorePanel = new ScorePanel(this);

        // Aggiungi i pannelli al CardLayout
        mainPanel.add(nameInputPanel, "nameinput");
        mainPanel.add(menuPanel, "menu");
        mainPanel.add(gamePanel, "game");
        mainPanel.add(gameOverPanel, "gameover");
        mainPanel.add(scorePanel, "score");

        // Mostra il menu iniziale
        cardLayout.show(mainPanel, "menu");

        setVisible(true);
    }

    // Navigazione tra pannelli
    public void startGame() {
        gamePanel.startGame();
        cardLayout.show(mainPanel, "game");
        gamePanel.requestFocusInWindow();
    }

    public void restartGame() {
        startGame();
    }

    public void showMainMenu() {
        gamePanel.stopGame();
        cardLayout.show(mainPanel, "menu");
        menuPanel.requestFocusInWindow();
    }

    public void showGameOver() {
        ScoreManager.saveScore(playerName, gamePanel.getScore());
        cardLayout.show(mainPanel, "gameover");
        gameOverPanel.requestFocusInWindow();
    }

    public void showScorePanel() {
        scorePanel.refresh(); // aggiorna i dati senza ricreare il pannello
        cardLayout.show(mainPanel, "score");
        scorePanel.requestFocusInWindow();
    }

    public void showNameInputPanel() {
        nameInputPanel.reset();
        cardLayout.show(mainPanel, "nameinput");
        nameInputPanel.requestFocusInWindow();
    }

    // Gestione nome giocatore
    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public String getPlayerName() {
        return playerName;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameWindow::new);
    }
}
