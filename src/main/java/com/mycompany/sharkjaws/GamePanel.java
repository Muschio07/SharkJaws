package com.mycompany.sharkjaws;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {
    private final GameWindow window;
    private Player player;
    private final ArrayList<Shark> sharks = new ArrayList<>();
    private final ArrayList<Thread> sharkThreads = new ArrayList<>();
    private final ArrayList<Fish> fishes = new ArrayList<>();
    private final ArrayList<Thread> fishThreads = new ArrayList<>();

    private final SoundPlayer bgMusic = new SoundPlayer();
    private final SoundPlayer eatFishSound = new SoundPlayer();
    private final SoundPlayer sharkBiteSound = new SoundPlayer();
    private final SoundPlayer sharkNearSound = new SoundPlayer();
    private final SoundPlayer gameOverSound = new SoundPlayer();

    private boolean sharkNearSoundPlaying = false;
    private final Image background;
    private final Image deathImage;

    private boolean paused = false;
    private boolean gameOver = false;
    private boolean dying = false;
    private boolean running = false;

    private int score = 0;
    private int maxFish = 1;
    private int spawnCooldown = 0;
    private final int SPAWN_DELAY = 1000;
    private long lastIncreaseTime = 0;
    private long deathTime = 0;

    private JPanel pauseMenu;
    private Thread gameThread;

    public GamePanel(GameWindow window) {
        this.window = window;
        setFocusable(true);
        setDoubleBuffered(true);
        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        background = new ImageIcon(getClass().getResource("/background.jpg")).getImage();
        deathImage = new ImageIcon(getClass().getResource("/Morte.png"))
                .getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);

        initSounds();
        initPauseMenu();
        setupKeyListeners();

        resetGame();
    }

    public void startGameThread() {
        running = true;
        gameThread = new Thread(() -> {
            long lastTime = System.nanoTime();
            final double nsPerFrame = 1000000000.0 / 60.0;

            while (running) {
                long now = System.nanoTime();
                if (now - lastTime >= nsPerFrame) {
                    if (!gameOver && !paused) updateGame();
                    repaint();
                    lastTime = now;
                }
                try {
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        gameThread.start();
    }

    public void startGame() {
        resetGame();
        bgMusic.loop();
        Shark firstShark = new Shark(700, 300, this);
        firstShark.setTarget(player.getCenter());
        sharks.add(firstShark);
        Thread t1 = new Thread(firstShark);
        sharkThreads.add(t1);
        t1.start();
        startGameThread();
        requestFocusInWindow();
    }

    private void initSounds() {
        bgMusic.loadSound("/background.wav");
        bgMusic.setVolume(0.1f);
        gameOverSound.loadSound("/GameOver.wav");
        gameOverSound.setVolume(0.5f);
        eatFishSound.loadSound("/Points.wav");
        eatFishSound.setVolume(1.0f);
        sharkBiteSound.loadSound("/Bite.wav");
        sharkBiteSound.setVolume(1.0f);
        sharkNearSound.loadSound("/Target2.wav");
        sharkNearSound.setVolume(0.8f);
    }

    private void initPauseMenu() {
        pauseMenu = new JPanel(null);
        pauseMenu.setBounds(0, 0, 800, 600);
        pauseMenu.setBackground(new Color(0, 0, 0, 180));
        pauseMenu.setVisible(false);

        Color buttonBgColor = new Color(10, 25, 70);
        Color buttonTextColor = Color.WHITE;

        RoundedButton btnResume = new RoundedButton("Riprendi", buttonBgColor, buttonTextColor);
        RoundedButton btnMenu = new RoundedButton("Menu", buttonBgColor, buttonTextColor);

        btnResume.setBounds(300, 200, 200, 50);
        btnMenu.setBounds(300, 270, 200, 50);

        btnResume.addActionListener(e -> resumeGame());
        btnMenu.addActionListener(e -> {
            paused = false;
            pauseMenu.setVisible(false);
            window.showMainMenu();
        });

        pauseMenu.add(btnResume);
        pauseMenu.add(btnMenu);
        add(pauseMenu);
    }

    private void setupKeyListeners() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    togglePause();
                } else if (!paused) {
                    player.keyPressed(e);
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (!paused) player.keyReleased(e);
            }
        });
        requestFocusInWindow();
    }

    private void updateGame() {
        player.update();
        fishes.removeIf(Fish::isToRemove);

        for (Fish fish : fishes) {
            if (player.getBounds().intersects(fish.getBounds()) && !fish.isCollected()) {
                score += 10;
                eatFishSound.play();
                fish.collect();
                sharks.forEach(Shark::increaseDifficulty);
            }
        }

        long now = System.currentTimeMillis();
        if (now - lastIncreaseTime > 5000) {
            maxFish++;
            lastIncreaseTime = now;
        }

        if (fishes.size() < maxFish && spawnCooldown <= 0) {
            spawnFish(1);
            spawnCooldown = SPAWN_DELAY;
        }
        if (spawnCooldown > 0) spawnCooldown -= 16;

        if (score >= 150 && sharks.size() == 1) {
            Shark secondShark = new Shark(750, 100, this);
            secondShark.setTarget(player.getCenter());
            sharks.add(secondShark);
            Thread t2 = new Thread(secondShark);
            sharkThreads.add(t2);
            t2.start();
        }

        Rectangle playerBounds = shrink(player.getBounds(), 10);
        boolean anySharkNear = false;

        for (Shark s : sharks) {
            Point target = new Point(
                    playerBounds.x + playerBounds.width / 2,
                    playerBounds.y + (int) (playerBounds.height * 0.35)
            );
            synchronized (s) {
                s.setTarget(target);
                if (s.isNearTarget()) anySharkNear = true;
                if (s.getBounds().intersects(playerBounds) && !dying) {
                    dying = true;
                    sharkBiteSound.play();
                    deathTime = System.currentTimeMillis();
                    player.setDead(true);
                    break;
                }
            }
        }

        if (anySharkNear && !sharkNearSoundPlaying) {
            sharkNearSound.loop();
            sharkNearSoundPlaying = true;
        } else if (!anySharkNear && sharkNearSoundPlaying) {
            sharkNearSound.stop();
            sharkNearSoundPlaying = false;
        }

        if (dying && System.currentTimeMillis() - deathTime >= 500) {
            dying = false;
            gameOver = true;
            gameOverSound.play();
            if (sharkNearSoundPlaying) sharkNearSound.stop();
            window.showGameOver();
        }
    }

    private void spawnFish(int count) {
        Random rand = new Random();
        int w = getWidth() - 40;
        int h = getHeight() - 30;
        if (w <= 0 || h <= 0) return;

        for (int i = 0; i < count; i++) {
            int x = rand.nextInt(w);
            int y = rand.nextInt(h);
            int dx;
            do {
                dx = rand.nextInt(7) - 3;
            } while (dx == 0);

            Fish fish = new Fish(x, y, dx, this);
            fishes.add(fish);
            Thread fishThread = new Thread(fish);
            fishThreads.add(fishThread);
            fishThread.start();
        }
    }

    private Rectangle shrink(Rectangle r, int margin) {
        return new Rectangle(
                r.x + margin,
                r.y + margin,
                r.width - 2 * margin,
                r.height - 2 * margin
        );
    }

    private void togglePause() {
        paused = !paused;
        pauseMenu.setVisible(paused);
        if (!paused) requestFocusInWindow();
        repaint();
    }

    private void resumeGame() {
        paused = false;
        pauseMenu.setVisible(false);
        requestFocusInWindow();
        repaint();
    }

    public void resetGame() {
        stopGame();
        score = 0;
        paused = false;
        dying = false;
        gameOver = false;
        maxFish = 1;
        spawnCooldown = 0;
        lastIncreaseTime = System.currentTimeMillis();
        player = new Player(100, 100);
        pauseMenu.setVisible(false);
        requestFocusInWindow();
    }

    public void stopGame() {
        running = false;
        try {
            if (gameThread != null && gameThread.isAlive()) {
                gameThread.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        for (Shark s : sharks) s.stop();
        sharks.clear();
        sharkThreads.clear();

        for (Thread t : fishThreads) t.interrupt();
        fishThreads.clear();
        fishes.clear();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        if (dying) {
            g.drawImage(deathImage, player.getX(), player.getY(), this);
        } else {
            player.draw(g);
        }
        fishes.forEach(fish -> fish.draw(g));
        sharks.forEach(shark -> shark.draw(g));
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Punteggio: " + score, 10, 30);
    }

    public synchronized boolean isPaused() {
        return paused;
    }

    public int getScore() {
        return score;
    }
}
