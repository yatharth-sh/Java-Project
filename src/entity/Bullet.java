package entity;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bullet extends GameObject {
    public Bullet(double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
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
        g2d.setColor(Color.YELLOW);
        g2d.fillRect((int) x, (int) y, width, height);
    }
}
