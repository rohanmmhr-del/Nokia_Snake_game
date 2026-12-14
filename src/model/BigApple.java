package model;

import java.awt.Color;
import java.awt.Graphics2D;

public class BigApple extends Food {
    public BigApple(int x, int y, int size) {
        super(x, y, size);
    }

    @Override
    public void draw(Graphics2D g) {
        int s = getSize();
        g.setColor(new Color(20, 80, 20));
        g.fillRect(getX() + s / 2 - 2, getY(), 4, 6);
        g.setColor(new Color(20, 20, 10));
        g.fillOval(getX() + 1, getY() + 4, s - 2, s - 3);
        g.setColor(new Color(245, 245, 190));
        g.drawOval(getX() + 4, getY() + 7, s - 8, s - 9);
    }

    @Override
    public int getPoints() { return 10; }
}
