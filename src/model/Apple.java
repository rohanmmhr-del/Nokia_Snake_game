package model;

import java.awt.Color;
import java.awt.Graphics2D;

public class Apple extends Food {
    public Apple(int x, int y, int size) {
        super(x, y, size);
    }

    @Override
    public void draw(Graphics2D g) {
        int s = getSize();
        g.setColor(new Color(30, 90, 25));
        g.fillRect(getX() + s / 2 - 2, getY(), 4, 5);
        g.setColor(new Color(30, 30, 20));
        g.fillOval(getX() + 2, getY() + 4, s - 4, s - 5);
    }

    @Override
    public int getPoints() { return 1; }
}
