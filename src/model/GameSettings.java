package model;

import java.awt.Color;

public class GameSettings {
    private String difficulty = "Medium";
    private int speed = 3;
    private int skinIndex = 0;
    private int musicIndex = 0;

    private static final Color[] SKINS = {
        new Color(35, 75, 25),
        new Color(20, 75, 95),
        new Color(115, 45, 35),
        new Color(95, 65, 120),
        new Color(175, 105, 20)
    };

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = Math.max(1, Math.min(5, speed)); }
    public int getSkinIndex() { return skinIndex; }
    public void setSkinIndex(int skinIndex) { this.skinIndex = Math.max(0, Math.min(4, skinIndex)); }
    public int getMusicIndex() { return musicIndex; }
    public void setMusicIndex(int musicIndex) { this.musicIndex = Math.max(0, Math.min(4, musicIndex)); }
    public Color getSkinColor() { return SKINS[skinIndex]; }

    public int getMoveDelay() {
        int base;
        switch (difficulty) {
            case "Easy": base = 190; break;
            case "Hard": base = 85; break;
            default: base = 135;
        }
        return Math.max(45, base - (speed - 1) * 17);
    }
}
