package main;

import javax.swing.SwingUtilities;
import ui.SnakeGameGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGameGUI());
    }
}
