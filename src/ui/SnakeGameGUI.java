package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import model.GameSettings;
import service.GameService;
import service.RetroMusicPlayer;

public class SnakeGameGUI extends JFrame {
    private final GameSettings settings = new GameSettings();
    private final RetroMusicPlayer music = new RetroMusicPlayer();
    private GameService game;
    private GameBoard board;
    private Timer timer;
    private JPanel root;
    private boolean inGame;

    private final String[] skins = {"Classic Green", "Ocean Blue", "Brick Red", "Royal Purple", "Golden"};
    private final String[] tracks = {
        "Aura 1 - Retro Dawn", "Aura 2 - Night Drive", "Aura 3 - Neon Focus",
        "Aura 4 - Calm Orbit", "Aura 5 - Final Form"
    };

    public SnakeGameGUI() {
        setTitle("NOKIA SNAKE - 90s RETRO EDITION");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 590);
        setResizable(false);
        setLocationRelativeTo(null);
        showMenu();
        setVisible(true);
    }

    private void showMenu() {
        inGame = false;
        if (timer != null) timer.stop();
        root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(38, 45, 32));
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("<html><center><font color='#DDE8B9' size='6'>NOKIA SNAKE</font><br><font color='#A9BC7D' size='3'>THE 90'S CLASSIC</font></center></html>", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 25));
        root.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(4, 1, 10, 12));
        buttons.setOpaque(false);
        JButton start = menuButton("START GAME");
        JButton settingsButton = menuButton("SETTINGS");
        JButton instructions = menuButton("HOW TO PLAY");
        JButton exit = menuButton("EXIT");
        buttons.add(start);
        buttons.add(settingsButton);
        buttons.add(instructions);
        buttons.add(exit);
        root.add(buttons, BorderLayout.CENTER);

        JLabel footer = new JLabel("A LITTLE PHONE. A BIG LEGEND.", SwingConstants.CENTER);
        footer.setForeground(new Color(190, 205, 150));
        footer.setFont(new Font("Monospaced", Font.BOLD, 12));
        root.add(footer, BorderLayout.SOUTH);

        start.addActionListener(e -> startGame());
        settingsButton.addActionListener(e -> showSettings());
        instructions.addActionListener(e -> showInstructions());
        exit.addActionListener(e -> System.exit(0));

        setContentPane(root);
        revalidate();
        repaint();
    }

    private JButton menuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Monospaced", Font.BOLD, 17));
        button.setBackground(new Color(177, 196, 135));
        button.setForeground(new Color(35, 48, 25));
        button.setFocusPainted(false);
        return button;
    }

    private void showSettings() {
        JComboBox<String> difficulty = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        difficulty.setSelectedItem(settings.getDifficulty());
        JComboBox<Integer> speed = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        speed.setSelectedItem(settings.getSpeed());
        JComboBox<String> skin = new JComboBox<>(skins);
        skin.setSelectedIndex(settings.getSkinIndex());
        JComboBox<String> musicChoice = new JComboBox<>(tracks);
        musicChoice.setSelectedIndex(settings.getMusicIndex());

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 12));
        panel.add(new JLabel("Difficulty:")); panel.add(difficulty);
        panel.add(new JLabel("Snake speed:")); panel.add(speed);
        panel.add(new JLabel("Snake skin:")); panel.add(skin);
        panel.add(new JLabel("Aura BGM:")); panel.add(musicChoice);

        int result = JOptionPane.showConfirmDialog(this, panel, "GAME SETTINGS",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            settings.setDifficulty((String) difficulty.getSelectedItem());
            settings.setSpeed((Integer) speed.getSelectedItem());
            settings.setSkinIndex(skin.getSelectedIndex());
            settings.setMusicIndex(musicChoice.getSelectedIndex());
            if (inGame) {
                game.getSnake().setSkin(settings.getSkinColor());
                timer.setDelay(game.getMoveDelay());
            }
            music.play(settings.getMusicIndex());
        }
    }

    private void showInstructions() {
        JOptionPane.showMessageDialog(this,
            "MOVE: Arrow keys or W / A / S / D\n" +
            "PAUSE: P\nRESTART: R\nMAIN MENU: ESC\n\n" +
            "Eat normal apples (+1). Every fourth apple creates\n" +
            "a bonus apple worth 10 points. Catch it within 5 seconds!\n" +
            "The snake wraps through all four screen edges.\n" +
            "Do not bite your own body.",
            "HOW TO PLAY", JOptionPane.INFORMATION_MESSAGE);
    }

    private void startGame() {
        music.play(settings.getMusicIndex());
        game = new GameService(settings);
        board = new GameBoard(game);
        board.setPreferredSize(new Dimension(440, 530));
        setContentPane(board);
        inGame = true;

        timer = new Timer(game.getMoveDelay(), e -> {
            game.tick();
            board.repaint();
            if (game.isGameOver()) {
                timer.stop();
                music.stop();
            }
        });
        timer.start();

        board.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP: case KeyEvent.VK_W: game.setDirection(0, -1); break;
                    case KeyEvent.VK_DOWN: case KeyEvent.VK_S: game.setDirection(0, 1); break;
                    case KeyEvent.VK_LEFT: case KeyEvent.VK_A: game.setDirection(-1, 0); break;
                    case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: game.setDirection(1, 0); break;
                    case KeyEvent.VK_P:
                        game.togglePause();
                        if (game.isPaused()) music.stop();
                        else music.play(settings.getMusicIndex());
                        break;
                    case KeyEvent.VK_R:
                        game.reset();
                        timer.setDelay(game.getMoveDelay());
                        timer.start();
                        music.play(settings.getMusicIndex());
                        break;
                    case KeyEvent.VK_ESCAPE:
                        music.stop();
                        showMenu();
                        return;
                }
                board.repaint();
            }
        });
        board.requestFocusInWindow();
        revalidate();
        repaint();
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        music.stop();
        super.dispose();
    }
}
