package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import main.GamePanel;
import main.KeyHandler;

import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Player extends GameObject {

    GamePanel gp;
    KeyHandler keyH;
    int health;
    int shootCooldown = 0;
    private BufferedImage sprite;

    public Player(GamePanel gp, KeyHandler keyH, double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
        this.gp = gp;
        this.keyH = keyH;
        this.health = 3; // 3 lives
        
        try {
            java.io.InputStream is = getClass().getResourceAsStream("/res/sprites/player.png");
            if (is != null) {
                sprite = ImageIO.read(is);
            }
        } catch (Exception e) {
            System.err.println("Sprite player.png not found.");
        }
    }

    @Override
    public void update() {
        if (keyH.upPressed) {
            y -= speed;
        }
        if (keyH.downPressed) {
            y += speed;
        }
        if (keyH.leftPressed) {
            x -= speed;
        }
        if (keyH.rightPressed) {
            x += speed;
        }

        // Screen bounds clamping
        if (x < 0)
            x = 0;
        if (x > gp.screenWidth - width)
            x = gp.screenWidth - width;
        if (y < 0)
            y = 0;
        if (y > gp.screenHeight - height)
            y = gp.screenHeight - height;

        // Shooting logic
        if (shootCooldown > 0)
            shootCooldown--;
        if (keyH.spacePressed && shootCooldown <= 0) {
            shoot();
            shootCooldown = 15; // Fire rate delay (1/4 second at 60fps)
        }
    }

    private void shoot() {
        // Create bullet centered at the top of the player
        double bx = x + (width / 2) - 5; // Bullet width is roughly 10
        double by = y;
        gp.bullets.add(new Bullet(bx, by, 10, 20, 10.0));

        // Sound logic
        gp.sound.playSoundEffect("shoot.wav");
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.BLUE);
            g2d.fillRect((int) x, (int) y, width, height);
        }
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }
}
