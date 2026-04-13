package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Enemy extends GameObject {
    private BufferedImage sprite;

    public Enemy(double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
        try {
            java.io.InputStream is = getClass().getResourceAsStream("/res/sprites/enemy.png");
            if (is != null) {
                sprite = ImageIO.read(is);
            }
        } catch (Exception e) {
            System.err.println("Sprite enemy.png not found.");
        }
    }

    @Override
    public void update() {
                y += speed;

        
        if (y > 600 + height) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2d.setColor(Color.RED);
            g2d.fillRect((int) x, (int) y, width, height);
        }
    }
}
