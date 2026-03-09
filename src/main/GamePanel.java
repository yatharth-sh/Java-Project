package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;

import entity.Bullet;
import entity.Enemy;
import entity.Player;

public class GamePanel extends JPanel implements Runnable {

    // Screen Settings
    public final int screenWidth = 800;
    public final int screenHeight = 600;

    // FPS
    int FPS = 60;

    // System
    Thread gameThread;
    KeyHandler keyH = new KeyHandler();

    // Entities and Lists
    Player player;
    public CopyOnWriteArrayList<Bullet> bullets = new CopyOnWriteArrayList<>();
    public CopyOnWriteArrayList<Enemy> enemies = new CopyOnWriteArrayList<>();

    // Game State
    public enum GameState {
        MENU, PLAYING, GAMEOVER
    }

    public GameState gameState = GameState.MENU;

    // Scoring / Spawning
    int score = 0;
    int enemySpawnTimer = 0;
    Random random = new Random();

    // Audio Placeholder
    audio.Sound sound = new audio.Sound();

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        setupGame();
    }

    public void setupGame() {
        player = new Player(this, keyH, screenWidth / 2 - 25, screenHeight - 100, 50, 50, 5.0);
        bullets.clear();
        enemies.clear();
        score = 0;
        sound.playBGM();
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void update() {
        if (gameState == GameState.MENU) {
            if (keyH.spacePressed || keyH.upPressed) {
                gameState = GameState.PLAYING;
                setupGame();
            }
        } else if (gameState == GameState.PLAYING) {
            // Player
            player.update();

            // Bullets
            for (Bullet b : bullets) {
                if (b.isActive()) {
                    b.update();
                } else {
                    bullets.remove(b);
                }
            }

            // Enemies Spawning
            enemySpawnTimer++;
            if (enemySpawnTimer >= 60) { // Spawn every 1 second
                int ex = random.nextInt(screenWidth - 40);
                enemies.add(new Enemy(ex, -50, 40, 40, 3.0));
                enemySpawnTimer = 0;
            }

            // Enemies Update & Collision
            for (Enemy e : enemies) {
                if (e.isActive()) {
                    e.update();

                    // Collision: Enemy vs Player
                    if (e.getBounds().intersects(player.getBounds())) {
                        e.setActive(false);
                        player.setHealth(player.getHealth() - 1);
                        if (player.getHealth() <= 0) {
                            gameState = GameState.GAMEOVER;
                        }
                    }

                    // Collision: Enemy vs Bullets
                    for (Bullet b : bullets) {
                        if (b.isActive() && b.getBounds().intersects(e.getBounds())) {
                            b.setActive(false);
                            e.setActive(false);
                            score += 100;
                            sound.playExplosionSound();
                        }
                    }
                } else {
                    enemies.remove(e);
                }
            }
        } else if (gameState == GameState.GAMEOVER) {
            if (keyH.spacePressed || keyH.upPressed) {
                gameState = GameState.PLAYING;
                setupGame();
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == GameState.MENU) {
            drawMenuScreen(g2);
        } else if (gameState == GameState.PLAYING) {
            player.draw(g2);
            for (Bullet b : bullets)
                b.draw(g2);
            for (Enemy e : enemies)
                e.draw(g2);
            drawHUD(g2);
        } else if (gameState == GameState.GAMEOVER) {
            drawGameOverScreen(g2);
        }

        g2.dispose();
    }

    public void drawHUD(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.drawString("Score: " + score, 10, 30);
        g2.drawString("Lives: " + player.getHealth(), screenWidth - 100, 30);
    }

    public void drawMenuScreen(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 48));
        String title = "2D SPACE SHOOTER";
        int x = getXForCenteredText(title, g2);
        g2.drawString(title, x, screenHeight / 2 - 50);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        String sub = "Press SPACE to Start";
        x = getXForCenteredText(sub, g2);
        g2.drawString(sub, x, screenHeight / 2 + 50);
    }

    public void drawGameOverScreen(Graphics2D g2) {
        g2.setColor(Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 64));
        String title = "GAME OVER";
        int x = getXForCenteredText(title, g2);
        g2.drawString(title, x, screenHeight / 2 - 50);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 24));
        String scoreText = "Final Score: " + score;
        x = getXForCenteredText(scoreText, g2);
        g2.drawString(scoreText, x, screenHeight / 2 + 20);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        String sub = "Press SPACE to Restart";
        x = getXForCenteredText(sub, g2);
        g2.drawString(sub, x, screenHeight / 2 + 80);
    }

    private int getXForCenteredText(String text, Graphics2D g2) {
        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return screenWidth / 2 - length / 2;
    }
}
