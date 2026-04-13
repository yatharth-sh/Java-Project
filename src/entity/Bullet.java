package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Bullet extends GameObject {
    private BufferedImage sprite;

    public Bullet(double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
        try {
            java.io.InputStream is = getClass().getResourceAsStream("/res/sprites/laser.png");
            if (is != null) {
                sprite = ImageIO.read(is);
            }
        } catch (Exception e) {
            System.err.println("Sprite laser.png not found.");
        }
    }

    @Override
    public void update() {
        // Bullet moves upwards
        y -= speed;

        // Mark inactive if it goes off-screen
        if (y + height < 0) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.YELLOW);
            g2d.fillRect((int) x, (int) y, width, height);
        }
    }
}
