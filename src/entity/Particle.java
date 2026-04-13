package entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

public class Particle {
    public double x, y;
    public double vx, vy;
    public float alpha = 1.0f;
    private Color color;
    private int size;
    private final float fadeRate;

    public Particle(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
        
        Random random = new Random();
        this.vx = (random.nextDouble() - 0.5) * 10.0; // Random spread between -5.0 and +5.0
        this.vy = (random.nextDouble() - 0.5) * 10.0; 
        
        this.size = random.nextInt(3) + 2; // 2x2 or 3x3 or 4x4
        
        // Lifespan of ~30 frames -> 1.0f / 30.0f
        this.fadeRate = 1.0f / (30.0f + random.nextInt(10));
    }

    public void update() {
        x += vx;
        y += vy;
        alpha -= fadeRate;
        if (alpha < 0) alpha = 0;
    }

    public void draw(Graphics2D g2) {
        if (alpha > 0) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(color);
            g2.fillRect((int)x, (int)y, size, size);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); // reset
        }
    }

    public boolean isActive() {
        return alpha > 0;
    }
}
