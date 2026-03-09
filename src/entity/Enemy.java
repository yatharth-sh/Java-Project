package entity;

import java.awt.Color;
import java.awt.Graphics2D;

public class Enemy extends GameObject {
    public Enemy(double x, double y, int width, int height, double speed) {
        super(x, y, width, height, speed);
    }

    @Override
    public void update() {
        // Enemy moves downwards
        y += speed;

        // Mark inactive if it goes off-screen (say, 600 height + buffer)
        if (y > 600 + height) {
            active = false;
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        g2d.setColor(Color.RED);
        g2d.fillRect((int) x, (int) y, width, height);
    }
}
