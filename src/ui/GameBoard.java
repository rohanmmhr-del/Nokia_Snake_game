package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import model.GameObject;
import service.GameService;

public class GameBoard extends JPanel {
    private final GameService game;
    private static final Color LCD = new Color(177, 196, 135);
    private static final Color INK = new Color(35, 48, 25);

    public GameBoard(GameService game) {
        this.game = game;
        setOpaque(false);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int screenX = 18, screenY = 18;
        int screenW = 404, screenH = 444;
        g.setColor(new Color(65, 75, 48));
        g.fillRoundRect(7, 7, 426, 466, 22, 22);
        g.setColor(new Color(190, 194, 166));
        g.fillRoundRect(12, 12, 416, 456, 20, 20);
        g.setColor(LCD);
        g.fillRect(screenX, screenY, screenW, screenH);

        g.setColor(INK);
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.drawString("SCORE " + game.getScore(), screenX + 12, screenY + 22);
        g.drawString("LENGTH " + game.getLength(), screenX + 270, screenY + 22);
        g.drawLine(screenX + 8, screenY + 30, screenX + screenW - 8, screenY + 30);

        int fieldY = screenY + 38;
        g.setColor(new Color(143, 164, 105));
        g.fillRect(screenX + 2, fieldY, 400, 400);
        g.setColor(new Color(125, 145, 90));
        for (int x = 0; x <= 400; x += 20) g.drawLine(screenX + 2 + x, fieldY, screenX + 2 + x, fieldY + 400);
        for (int y = 0; y <= 400; y += 20) g.drawLine(screenX + 2, fieldY + y, screenX + 402, fieldY + y);

        g.translate(screenX + 2, fieldY);
        for (GameObject food : game.getActiveFood()) {
            food.draw(g);
        }
        game.getSnake().draw(g);
        g.translate(-(screenX + 2), -fieldY);

        if (game.getBigApple() != null) {
            g.setFont(new Font("Monospaced", Font.BOLD, 14));
            g.setColor(INK);
            g.drawString("BIG APPLE: " + game.getBigAppleSecondsLeft() + "s", screenX + 135, screenY + 435);
        }

        if (game.isPaused() || game.isGameOver()) {
            g.setColor(new Color(20, 28, 15, 190));
            g.fillRect(screenX + 2, fieldY, 400, 400);
            g.setColor(new Color(220, 230, 180));
            g.setFont(new Font("Monospaced", Font.BOLD, 27));
            String message = game.isGameOver() ? "GAME OVER" : "PAUSED";
            int width = g.getFontMetrics().stringWidth(message);
            g.drawString(message, screenX + (404 - width) / 2, fieldY + 185);
            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            String sub = game.isGameOver() ? "PRESS R TO PLAY AGAIN" : "PRESS P TO RESUME";
            int sw = g.getFontMetrics().stringWidth(sub);
            g.drawString(sub, screenX + (404 - sw) / 2, fieldY + 215);
        }

        g.setColor(INK);
        g.setFont(new Font("Monospaced", Font.BOLD, 12));
        g.drawString("N O K I A  •  S N A K E", 142, 491);
        g.drawString("SELECT          MENU", 155, 516);
        g.dispose();
    }
}
