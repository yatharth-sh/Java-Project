package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.InputStream;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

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

    // Database
    DatabaseManager dbManager = new DatabaseManager();
    int topScore = 0;

    // Audio Manager
    public audio.SoundManager sound = new audio.SoundManager();

    // Game Feel
    public int shakeTimer = 0;
    private Star[] stars = new Star[100];
    public CopyOnWriteArrayList<entity.FloatingText> floatingTexts = new CopyOnWriteArrayList<>();
    public CopyOnWriteArrayList<entity.Particle> particles = new CopyOnWriteArrayList<>();

    // Typography
    public Font mainFont, titleFont;
    
    // UI Sprites
    private BufferedImage fullHeartImage;
    private BufferedImage emptyHeartImage;

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        loadFonts();

        try {
            InputStream isFull = getClass().getResourceAsStream("/res/sprites/fullheart.png");
            if (isFull != null) fullHeartImage = ImageIO.read(isFull);
            
            InputStream isEmpty = getClass().getResourceAsStream("/res/sprites/emptyheart.png");
            if (isEmpty != null) emptyHeartImage = ImageIO.read(isEmpty);
        } catch (Exception e) {
            System.err.println("Heart sprites not found.");
        }

        for (int i = 0; i < stars.length; i++) {
            stars[i] = new Star();
        }

        topScore = dbManager.getHighScore();
        setupGame();
    }

    private void loadFonts() {
        try {
            InputStream is1 = getClass().getResourceAsStream("/res/fonts/minecraft.ttf");
            if(is1 != null) {
                mainFont = Font.createFont(Font.TRUETYPE_FONT, is1);
            } else {
                mainFont = new Font("Arial", Font.PLAIN, 20);
                System.err.println("minecraft.ttf not found!");
            }
            
            InputStream is2 = getClass().getResourceAsStream("/res/fonts/Minecrafter.Reg.ttf");
            if(is2 != null) {
                titleFont = Font.createFont(Font.TRUETYPE_FONT, is2);
            } else {
                titleFont = new Font("Arial", Font.BOLD, 48);
                System.err.println("Minecrafter.Reg.ttf not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            mainFont = new Font("Arial", Font.PLAIN, 20);
            titleFont = new Font("Arial", Font.BOLD, 48);
        }
    }

    public void setupGame() {
        player = new Player(this, keyH, screenWidth / 2 - 25, screenHeight - 100, 50, 50, 5.0);
        bullets.clear();
        enemies.clear();
        floatingTexts.clear();
        particles.clear();
        shakeTimer = 0;
        score = 0;
        topScore = dbManager.getHighScore();
        sound.playLoop("bgm.wav");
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
        if (shakeTimer > 0) shakeTimer--;
        for(Star s : stars) s.update();
        for (entity.FloatingText ft : floatingTexts) {
            if (ft.isActive()) ft.update();
            else floatingTexts.remove(ft);
        }
        for (entity.Particle p : particles) {
            if (p.isActive()) p.update();
            else particles.remove(p);
        }

        switch (gameState) {
            case MENU:
                if (keyH.enterPressed) {
                    gameState = GameState.PLAYING;
                    setupGame();
                }
                break;
            case PLAYING:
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
                            triggerShake(20);
                            if (player.getHealth() <= 0) {
                                dbManager.saveScore("Player", score);
                                topScore = dbManager.getHighScore();
                                gameState = GameState.GAMEOVER;
                                sound.stopBGM();
                                sound.playSoundEffect("GameOver.wav");
                            } else {
                                sound.playSoundEffect("lifeloss.wav");
                            }
                        }

                        // Collision: Enemy vs Bullets
                        for (Bullet b : bullets) {
                            if (b.isActive() && b.getBounds().intersects(e.getBounds())) {
                                b.setActive(false);
                                e.setActive(false);
                                score += 100;
                                floatingTexts.add(new entity.FloatingText(e.getBounds().getCenterX() - 15, e.getBounds().getCenterY(), "+100", Color.YELLOW, mainFont.deriveFont(Font.PLAIN, 16f)));
                                
                                int particleCount = random.nextInt(6) + 15;
                                for(int i = 0; i < particleCount; i++) {
                                    particles.add(new entity.Particle(e.getBounds().getCenterX(), e.getBounds().getCenterY(), Color.RED));
                                }

                                sound.playSoundEffect("explosion.wav");
                            }
                        }
                    } else {
                        enemies.remove(e);
                    }
                }
                break;
            case GAMEOVER:
                if (keyH.rPressed) {
                    gameState = GameState.PLAYING;
                    setupGame();
                }
                break;
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        for (Star s : stars) s.draw(g2);

        int dx = 0, dy = 0;
        if (shakeTimer > 0) {
            dx = random.nextInt(10) - 5;
            dy = random.nextInt(10) - 5;
            g2.translate(dx, dy);
        }

        switch (gameState) {
            case MENU:
                drawMenuScreen(g2);
                break;
            case PLAYING:
                player.draw(g2);
                for (Bullet b : bullets)
                    b.draw(g2);
                for (Enemy e : enemies)
                    e.draw(g2);
                for (entity.Particle p : particles)
                    p.draw(g2);
                for (entity.FloatingText ft : floatingTexts)
                    ft.draw(g2);
                drawHUD(g2);
                break;
            case GAMEOVER:
                drawGameOverScreen(g2);
                break;
        }

        if (shakeTimer > 0) {
            g2.translate(-dx, -dy);
        }

        g2.dispose();
    }

    public void drawHUD(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(mainFont.deriveFont(Font.PLAIN, 20f));
        g2.drawString("Score: " + score, 10, 30);
        
        int livesX = screenWidth - 110; 
        for (int i = 0; i < 3; i++) {
            if (i < player.getHealth()) {
                if (fullHeartImage != null) {
                    g2.drawImage(fullHeartImage, livesX + (i * 30), 10, 24, 24, null);
                } else {
                    g2.setColor(Color.RED);
                    g2.fillRect(livesX + (i * 30), 10, 24, 24);
                }
            } else {
                if (emptyHeartImage != null) {
                    g2.drawImage(emptyHeartImage, livesX + (i * 30), 10, 24, 24, null);
                } else {
                    g2.setColor(Color.DARK_GRAY);
                    g2.drawRect(livesX + (i * 30), 10, 24, 24);
                }
            }
        }
        
        g2.setColor(Color.WHITE);
        String topScoreText = "High Score: " + topScore;
        int txtX = getXForCenteredText(topScoreText, g2);
        g2.drawString(topScoreText, txtX, 30);
    }

    public void drawMenuScreen(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(titleFont.deriveFont(Font.PLAIN, 60f));
        String title = "2D SPACE SHOOTER";
        int x = getXForCenteredText(title, g2);
        g2.drawString(title, x, screenHeight / 2 - 50);

        g2.setFont(mainFont.deriveFont(Font.PLAIN, 20f));
        String sub = "Press ENTER to Start";
        x = getXForCenteredText(sub, g2);
        g2.drawString(sub, x, screenHeight / 2 + 50);

        String topScoreText = "High Score: " + topScore;
        x = getXForCenteredText(topScoreText, g2);
        g2.drawString(topScoreText, x, 30);
    }

    public void drawGameOverScreen(Graphics2D g2) {
        g2.setColor(Color.RED);
        g2.setFont(titleFont.deriveFont(Font.PLAIN, 60f));
        String title = "GAME OVER";
        int x = getXForCenteredText(title, g2);
        g2.drawString(title, x, screenHeight / 2 - 50);

        g2.setColor(Color.WHITE);
        g2.setFont(mainFont.deriveFont(Font.PLAIN, 24f));
        String scoreText = "Final Score: " + score;
        x = getXForCenteredText(scoreText, g2);
        g2.drawString(scoreText, x, screenHeight / 2 + 20);

        g2.setFont(mainFont.deriveFont(Font.PLAIN, 20f));
        String sub = "Press R to Restart";
        x = getXForCenteredText(sub, g2);
        g2.drawString(sub, x, screenHeight / 2 + 80);
    }

    private int getXForCenteredText(String text, Graphics2D g2) {
        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return screenWidth / 2 - length / 2;
    }

    public void triggerShake(int frames) {
        shakeTimer = frames;
    }

    private class Star {
        double x, y;
        double speed;
        int size;
        Star() {
            x = random.nextInt(screenWidth);
            y = random.nextInt(screenHeight);
            speed = random.nextDouble() * 3 + 1; // 1 to 4
            size = (int)(speed / 2) + 1; // 1 or 2
        }
        void update() {
            y += speed;
            if (y > screenHeight) {
                y = 0;
                x = random.nextInt(screenWidth);
            }
        }
        void draw(Graphics2D g2) {
            g2.setColor(Color.WHITE);
            g2.fillRect((int)x, (int)y, size, size);
        }
    }
}
