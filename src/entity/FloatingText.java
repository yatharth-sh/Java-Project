package entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class FloatingText {
    public double x, y;
    public String text;
    public float alpha = 1.0f;
    private Color color;
    private Font font;

    public FloatingText(double x, double y, String text, Color color, Font font) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.font = font;
    }

    public void update() {
        y -= 0.5; // slow upward drift
        alpha -= 1.0f / 60.0f; // fade over 60 frames
        if (alpha < 0) alpha = 0;
    }

    public void draw(Graphics2D g2) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(color);
        g2.setFont(font);
        g2.drawString(text, (int)x, (int)y);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f)); // reset
    }

    public boolean isActive() {
        return alpha > 0;
    }
}
