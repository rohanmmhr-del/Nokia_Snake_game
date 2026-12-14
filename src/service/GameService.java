package service;

import java.util.ArrayList;
import java.util.Random;
import model.Apple;
import model.BigApple;
import model.Food;
import model.GameObject;
import model.GameSettings;
import model.Segment;
import model.Snake;

public class GameService {
    public static final int CELL = 20;
    public static final int COLS = 20;
    public static final int ROWS = 20;

    private final GameSettings settings;
    private final Random random = new Random();
    private Snake snake;
    private Apple apple;
    private BigApple bigApple;
    private final ArrayList<GameObject> activeFood = new ArrayList<>();
    private int score;
    private int normalAppleCount;
    private long bigAppleExpiresAt;
    private boolean gameOver;
    private boolean paused;

    public GameService(GameSettings settings) {
        this.settings = settings;
        reset();
    }

    public void reset() {
        snake = new Snake(8 * CELL, 10 * CELL, CELL);
        snake.setSkin(settings.getSkinColor());
        score = 0;
        normalAppleCount = 0;
        bigApple = null;
        gameOver = false;
        paused = false;
        activeFood.clear();
        apple = new Apple(0, 0, CELL);
        activeFood.add(apple);
        placeFood(apple);
    }

    private void placeFood(GameObject food) {
        for (int attempt = 0; attempt < 1000; attempt++) {
            int x = random.nextInt(COLS) * CELL;
            int y = random.nextInt(ROWS) * CELL;
            boolean occupied = false;
            for (Segment part : snake.getBody()) {
                if (part.getX() == x && part.getY() == y) {
                    occupied = true;
                    break;
                }
            }
            boolean overlapsNormalApple = food != apple && apple != null
                    && apple.getX() == x && apple.getY() == y;
            boolean overlapsBigApple = food != bigApple && bigApple != null
                    && bigApple.getX() == x && bigApple.getY() == y;
            if (!occupied && !overlapsNormalApple && !overlapsBigApple) {
                food.setPosition(x, y);
                return;
            }
        }
    }

    public void tick() {
        if (gameOver || paused) return;

        snake.move();
        snake.wrap(0, 0, COLS * CELL, ROWS * CELL);

        if (snake.hitsItself()) {
            gameOver = true;
            return;
        }

        Segment head = snake.getHead();
        if (head.getX() == apple.getX() && head.getY() == apple.getY()) {
            score += apple.getPoints();
            snake.grow();
            normalAppleCount++;
            placeFood(apple);

            if (normalAppleCount % 4 == 0 && bigApple == null) {
                bigApple = new BigApple(0, 0, CELL);
                activeFood.add(bigApple);
                placeFood(bigApple);
                bigAppleExpiresAt = System.currentTimeMillis() + 5000;
            }
        }

        if (bigApple != null) {
            if (head.getX() == bigApple.getX() && head.getY() == bigApple.getY()) {
                score += bigApple.getPoints();
                snake.grow();
                activeFood.remove(bigApple);
                bigApple = null;
            } else if (System.currentTimeMillis() >= bigAppleExpiresAt) {
                activeFood.remove(bigApple);
                bigApple = null;
            }
        }
    }

    public int getBigAppleSecondsLeft() {
        if (bigApple == null) return 0;
        long remaining = bigAppleExpiresAt - System.currentTimeMillis();
        return (int) Math.max(0, (remaining + 999) / 1000);
    }

    public void setDirection(int dx, int dy) { snake.setDirection(dx, dy); }
    public void togglePause() { if (!gameOver) paused = !paused; }
    public void setPaused(boolean paused) { this.paused = paused; }

    public Snake getSnake() { return snake; }
    public Apple getApple() { return apple; }
    public BigApple getBigApple() { return bigApple; }
    public ArrayList<GameObject> getActiveFood() { return new ArrayList<>(activeFood); }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
    public boolean isPaused() { return paused; }
    public int getNormalAppleCount() { return normalAppleCount; }
    public int getLength() { return snake.getLength(); }
    public int getMoveDelay() { return settings.getMoveDelay(); }
}
