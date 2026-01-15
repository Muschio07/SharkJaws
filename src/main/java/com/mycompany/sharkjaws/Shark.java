package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Shark implements Runnable {
    private final GamePanel gamePanel;

    private double x, y;
    private double velX = 0, velY = 0;
    private final double BASE_SPEED = 1;
    private double speed = BASE_SPEED;
    private double maxSpeed = 5;
    private final double ACCELERATION = 0.1;
    private final int CHASE_MAX_RANGE = 400;
    private int chaseRange = 200;

    private final Image imageLeft;
    private final Image imageRight;
    private Image currentImage;

    private final Random rand = new Random();
    private boolean patrolMode = true;
    private double patrolTargetX, patrolTargetY;
    private boolean nearTarget = false;
    private boolean running = true;

    private static final int PANEL_WIDTH = 800;
    private static final int PANEL_HEIGHT = 600;
    private static final int BORDER_MARGIN = 50;

    private Point target = new Point(0, 0);

    public Shark(int x, int y, GamePanel gamePanel) {
        this.x = clamp(x, BORDER_MARGIN, PANEL_WIDTH - BORDER_MARGIN);
        this.y = clamp(y, BORDER_MARGIN, PANEL_HEIGHT - BORDER_MARGIN);
        this.gamePanel = gamePanel;

        imageLeft = new ImageIcon(getClass().getResource("/SharkLeft.gif")).getImage();
        imageRight = new ImageIcon(getClass().getResource("/SharkRight.gif")).getImage();
        currentImage = imageRight;

        velX = rand.nextDouble() * 2 - 1;
        velY = rand.nextDouble() * 2 - 1;

        setNewPatrolTarget();
    }

    public synchronized void setTarget(Point t) {
        this.target = new Point(t);
    }

    private synchronized Point getTarget() {
        return new Point(target);
    }

    public void stop() {
        running = false;
        Thread.currentThread().interrupt();
    }

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(val, max));
    }

    private void setNewPatrolTarget() {
        int range = 200;
        double newX, newY;

        do {
            if (isNearBorder()) {
                newX = PANEL_WIDTH / 2 + rand.nextInt(100) - 50;
                newY = PANEL_HEIGHT / 2 + rand.nextInt(100) - 50;
            } else {
                newX = x + rand.nextInt(range * 2) - range;
                newY = y + rand.nextInt(range * 2) - range;
            }
        } while (distanceBetween(x, y, newX, newY) < 50);

        patrolTargetX = clamp(newX, 0, PANEL_WIDTH - imageRight.getWidth(null));
        patrolTargetY = clamp(newY, 0, PANEL_HEIGHT - imageRight.getHeight(null));
    }

    private double distanceBetween(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public synchronized void update(int targetX, int targetY) {
        Point center = getCenter();
        double diffX = targetX - center.x;
        double diffY = targetY - center.y;
        double distance = Math.sqrt(diffX * diffX + diffY * diffY);

        if (distance > chaseRange) {
            patrolMode = true;
            speed = BASE_SPEED;

            double dx = patrolTargetX - x;
            double dy = patrolTargetY - y;
            double dist = Math.sqrt(dx * dx + dy * dy);

            if (dist < 5 || isNearBorder()) {
                setNewPatrolTarget();
            }

            double angle = Math.atan2(patrolTargetY - y, patrolTargetX - x);
            x += speed * Math.cos(angle);
            y += speed * Math.sin(angle);
        } else {
            patrolMode = false;
            speed = Math.max(BASE_SPEED, maxSpeed * (1 - distance / chaseRange));

            if (distance > 1e-3) {
                double targetVelX = speed * diffX / distance;
                double targetVelY = speed * diffY / distance;

                velX += (targetVelX - velX) * ACCELERATION;
                velY += (targetVelY - velY) * ACCELERATION;
            }

            x += velX;
            y += velY;
        }

        currentImage = (x - center.x > 0) ? imageRight : imageLeft;
        nearTarget = distance <= chaseRange;
    }

    public void draw(Graphics g) {
        g.drawImage(currentImage, (int) x, (int) y, null);
    }

    public synchronized Rectangle getBounds() {
        int width = currentImage.getWidth(null);
        int height = currentImage.getHeight(null);
        int marginX = (int) (width * 0.15);
        int marginY = (int) (height * 0.40);

        return new Rectangle((int) x + marginX, (int) y + marginY, width - 2 * marginX, height - 2 * marginY);
    }

    public Point getCenter() {
        int width = currentImage.getWidth(null);
        int height = currentImage.getHeight(null);
        return new Point((int) x + width / 2, (int) y + height / 2);
    }

    public void increaseDifficulty() {
        maxSpeed = Math.min(maxSpeed + 0.2, 10);
        chaseRange = Math.min(chaseRange + 10, CHASE_MAX_RANGE);
        speed += 0.05;
    }

    public boolean isNearTarget() {
        return nearTarget;
    }

    private boolean isNearBorder() {
        return x < BORDER_MARGIN || x > PANEL_WIDTH - BORDER_MARGIN ||
               y < BORDER_MARGIN || y > PANEL_HEIGHT - BORDER_MARGIN;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            while (gamePanel.isPaused()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    return;
                }
            }

            Point t = getTarget();
            update(t.x, t.y);

            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
