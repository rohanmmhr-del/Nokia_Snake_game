package model;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class Snake implements Movable {
    private final ArrayList<Segment> body;
    private int dx = 1;
    private int dy = 0;
    private boolean growNextMove = false;
    private Color skin = new Color(25, 65, 25);
    private final int cellSize;

    public Snake(int startX, int startY, int cellSize) {
        this.cellSize = cellSize;
        body = new ArrayList<>();
        body.add(new Segment(startX, startY));
        body.add(new Segment(startX - cellSize, startY));
        body.add(new Segment(startX - 2 * cellSize, startY));
    }

    @Override
    public void move() {
        Segment head = body.get(0);
        int nextX = head.getX() + dx * cellSize;
        int nextY = head.getY() + dy * cellSize;

        for (int i = body.size() - 1; i > 0; i--) {
            body.get(i).setPosition(body.get(i - 1).getX(), body.get(i - 1).getY());
        }
        body.get(0).setPosition(nextX, nextY);

        if (growNextMove) {
            Segment tail = body.get(body.size() - 1);
            body.add(new Segment(tail.getX(), tail.getY()));
            growNextMove = false;
        }
    }

    public void setDirection(int newDx, int newDy) {
        if (newDx == -dx && newDy == -dy) return;
        dx = newDx;
        dy = newDy;
    }

    public void grow() { growNextMove = true; }
    public Segment getHead() { return body.get(0); }
    public ArrayList<Segment> getBody() { return body; }
    public int getLength() { return body.size(); }
    public void setSkin(Color skin) { this.skin = skin; }

    public boolean hitsItself() {
        Segment head = getHead();
        for (int i = 1; i < body.size(); i++) {
            if (head.getX() == body.get(i).getX() && head.getY() == body.get(i).getY()) {
                return true;
            }
        }
        return false;
    }

    public void wrap(int left, int top, int width, int height) {
        Segment head = getHead();
        int x = head.getX();
        int y = head.getY();
        if (x < left) x = left + width - cellSize;
        else if (x >= left + width) x = left;
        if (y < top) y = top + height - cellSize;
        else if (y >= top + height) y = top;
        head.setPosition(x, y);
    }

    public void draw(Graphics2D g) {
        for (int i = body.size() - 1; i >= 0; i--) {
            Segment part = body.get(i);
            g.setColor(i == 0 ? skin.darker() : skin);
            g.fillRoundRect(part.getX() + 1, part.getY() + 1,
                    cellSize - 2, cellSize - 2, 5, 5);
            if (i == 0) {
                g.setColor(new Color(220, 230, 175));
                g.fillRect(part.getX() + 5, part.getY() + 5, 3, 3);
                g.fillRect(part.getX() + cellSize - 8, part.getY() + 5, 3, 3);
            }
        }
    }
}
