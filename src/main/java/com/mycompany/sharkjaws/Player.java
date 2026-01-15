package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.EnumMap;

public class Player {
    private int x, y, dx, dy;
    private static final int SPEED = 5;
    private static final int WIDTH = 60, HEIGHT = 60;

    private enum Direction { IDLE, UP, DOWN, LEFT, RIGHT }

    private final EnumMap<Direction, ImageIcon> animations = new EnumMap<>(Direction.class);
    private Direction currentDirection = Direction.IDLE;

    private boolean isDead = false;
    private final Image deathImage;

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;

        animations.put(Direction.UP, loadGif("/up.gif"));
        animations.put(Direction.DOWN, loadGif("/down.gif"));
        animations.put(Direction.LEFT, loadGif("/left.gif"));
        animations.put(Direction.RIGHT, loadGif("/right.gif"));
        animations.put(Direction.IDLE, loadGif("/Stay.gif"));

        deathImage = loadImage("/Morte.png");
    }

    private ImageIcon loadGif(String path) {
        ImageIcon gif = new ImageIcon(getClass().getResource(path));
        Image scaled = gif.getImage().getScaledInstance(WIDTH, HEIGHT, Image.SCALE_DEFAULT);
        return new ImageIcon(scaled);
    }

    private Image loadImage(String path) {
        return new ImageIcon(getClass().getResource(path))
                .getImage().getScaledInstance(WIDTH, HEIGHT, Image.SCALE_SMOOTH);
    }

    public void update() {
        x = clamp(x + dx, 0, 800 - WIDTH);
        y = clamp(y + dy, 0, 600 - HEIGHT);

        if (isDead) return;

        // Imposta la direzione in base alla velocità
        if (dx > 0) currentDirection = Direction.RIGHT;
        else if (dx < 0) currentDirection = Direction.LEFT;
        else if (dy > 0) currentDirection = Direction.DOWN;
        else if (dy < 0) currentDirection = Direction.UP;
        else currentDirection = Direction.IDLE;
    }

    public void draw(Graphics g) {
        if (isDead) {
            g.drawImage(deathImage, x, y, null);
            return;
        }

        ImageIcon current = animations.get(currentDirection);
        if (current != null) current.paintIcon(null, g, x, y);
    }

    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> dy = -SPEED;
            case KeyEvent.VK_DOWN -> dy = SPEED;
            case KeyEvent.VK_LEFT -> dx = -SPEED;
            case KeyEvent.VK_RIGHT -> dx = SPEED;
        }
    }

    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_DOWN -> dy = 0;
            case KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT -> dx = 0;
        }
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(val, max));
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 15, y, 30, HEIGHT); // hitbox centrata
    }

    public Point getCenter() {
        return new Point(x + WIDTH / 2, y + HEIGHT / 2);
    }

    public void setDead(boolean dead) {
        this.isDead = dead;
    }

    public boolean isDead() {
        return isDead;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
