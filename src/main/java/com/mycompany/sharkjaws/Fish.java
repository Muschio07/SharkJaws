package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;

public class Fish implements Runnable {
    private final GamePanel gamePanel;

    private int x, y;
    private int dx;  // velocità orizzontale

    private static final int WIDTH = 40;
    private static final int HEIGHT = 30;

    private static final Image fishRightImage = new ImageIcon(Fish.class.getResource("/FishRight.gif")).getImage();
    private static final Image fishLeftImage = new ImageIcon(Fish.class.getResource("/FishLeft.gif")).getImage();
    private static final Image collectedImage = new ImageIcon(Fish.class.getResource("/Raccolgo.png")).getImage();

    private Image currentImage;

    private int collectedTimer = 0;
    private static final int COLLECTED_DURATION_FRAMES = 10;

    private volatile boolean toRemove = false;
    private volatile boolean running = true;

    public Fish(int x, int y, int dx, GamePanel gamePanel) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.gamePanel = gamePanel;
        updateCurrentImage();
    }

    private synchronized void updateCurrentImage() {
        if (collectedTimer > 0) {
            currentImage = collectedImage;
        } else {
            currentImage = dx > 0 ? fishRightImage : fishLeftImage;
        }
    }

    // Aggiorna posizione e stato del pesce
    public synchronized void update() {
        if (collectedTimer > 0) {
            collectedTimer--;
            if (collectedTimer == 0) {
                toRemove = true;
            }
        } else {
            x += dx;
            int panelWidth = gamePanel.getWidth();
            int panelHeight = gamePanel.getHeight();

            // Wrap-around orizzontale con reset y casuale dentro i limiti del pannello
            if (x > panelWidth) {
                x = -WIDTH;
                y = (int) (Math.random() * (panelHeight - HEIGHT));
            } else if (x < -WIDTH) {
                x = panelWidth;
                y = (int) (Math.random() * (panelHeight - HEIGHT));
            }
        }
        updateCurrentImage();
    }

    public void draw(Graphics g) {
        // Il disegno non ha bisogno di sincronizzazione, la posizione può cambiare ma è accettabile
        g.drawImage(currentImage, x, y, WIDTH, HEIGHT, null);
    }

    public Rectangle getBounds() {
        // Leggermente rischioso senza sincronizzazione se posizione cambia, ma per collisioni è OK
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }

    public synchronized void collect() {
        if (collectedTimer == 0) {
            collectedTimer = COLLECTED_DURATION_FRAMES;
        }
    }

    public synchronized boolean isCollected() {
        return collectedTimer > 0;
    }

    public synchronized boolean isToRemove() {
        return toRemove;
    }

    public synchronized int getX() {
        return x;
    }

    public synchronized int getY() {
        return y;
    }

    public void stop() {
        running = false;
        Thread.currentThread().interrupt();
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            // Attendi se il gioco è in pausa
            while (gamePanel.isPaused()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            update();

            try {
                Thread.sleep(16); // circa 60fps
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
