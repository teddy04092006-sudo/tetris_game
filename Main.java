import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GameFrame();
        });
    }
}

//CẤU HÌNH
class Config {
    public static final int BOARD_WIDTH = 10;
    public static final int BOARD_HEIGHT = 20;
    public static final int SIDEBAR_WIDTH = 6;
    public static final int BLOCK_SIZE = 30;
    public static final int INITIAL_DELAY = 500;
    public static final int MIN_DELAY = 100;
    public static final int SPEED_DECREASE_PER_LEVEL = 40;

    // Cấu hình Database
    public static final String DB_URL = "jdbc:mysql://localhost:3306/tetris_db";
    public static final String DB_USER = "root";
    public static final String DB_PASS = "";
}

//QUẢN LÝ ÂM THANH
class SoundManager {
    private Clip bgmClip;
    public static boolean isMuted = false;

    public void playSound(String f) {
        if (isMuted) return;
        try {
            URL u = getClass().getResource("/sounds/" + f);
            if (u == null) return;
            AudioInputStream ai = AudioSystem.getAudioInputStream(u);
            Clip c = AudioSystem.getClip();
            c.open(ai);
            c.start();
        } catch (Exception e) {}
    }

    public void playBGM(String f) {
        try {
            URL u = getClass().getResource("/sounds/" + f);
            if (u == null) return;
            AudioInputStream ai = AudioSystem.getAudioInputStream(u);
            if (bgmClip != null && bgmClip.isOpen()) bgmClip.close();
            bgmClip = AudioSystem.getClip();
            bgmClip.open(ai);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            if (isMuted) bgmClip.stop();
        } catch (Exception e) {}
    }

    public void stopBGM() {
        if (bgmClip != null && bgmClip.isRunning()) bgmClip.stop();
    }

    public void toggleMute() {
        isMuted = !isMuted;
        if (bgmClip != null) {
            if (isMuted) bgmClip.stop();
            else bgmClip.start();
        }
    }
}

//FRAME CHÍNH
class GameFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;
    private SoundManager soundManager;

    public GameFrame() {
        setTitle("Tetris Ted");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        soundManager = new SoundManager();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        menuPanel = new MenuPanel(this, soundManager);
        gamePanel = new GamePanel(this, soundManager);

        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        soundManager.playBGM("bgm.wav"); 
    }

    public void showMenu() {
        cardLayout.show(mainPanel, "MENU");
        menuPanel.requestFocusInWindow();
    }

    public void startGame() {
        cardLayout.show(mainPanel, "GAME");
        gamePanel.initGame();
        gamePanel.requestFocusInWindow();
    }
}

//MÀN HÌNH MENU CHÍNH
class MenuPanel extends JPanel {
    public MenuPanel(GameFrame frame, SoundManager soundManager) {
        setPreferredSize(new Dimension((Config.BOARD_WIDTH + Config.SIDEBAR_WIDTH) * Config.BLOCK_SIZE, 
                                       Config.BOARD_HEIGHT * Config.BLOCK_SIZE));
        setBackground(new Color(20, 20, 25));
        setLayout(new GridBagLayout());

        JLabel title1 = new JLabel("JAVA TETRIS");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 45));
        title1.setForeground(Color.WHITE);
        
        JLabel title2 = new JLabel("");
        title2.setFont(new Font("Segoe UI", Font.BOLD, 50));
        title2.setForeground(Color.CYAN);

        JButton btnStart = createButton("BẮT ĐẦU");
        JButton btnOptions = createButton("TÙY CHỌN");
        JButton btnLeaderboard = createButton("BẢNG XẾP HẠNG");
        JButton btnExit = createButton("THOÁT");

        btnStart.addActionListener(e -> frame.startGame());
        btnExit.addActionListener(e -> System.exit(0));
        
        btnLeaderboard.addActionListener(e -> showLeaderboard());

        btnOptions.addActionListener(e -> {
            String[] options = {"Bật/Tắt Nhạc", "Hướng dẫn", "Đóng"};
            int choice = JOptionPane.showOptionDialog(this, 
                "TÙY CHỌN HỆ THỐNG\nTrạng thái nhạc: " + (SoundManager.isMuted ? "ĐANG TẮT" : "ĐANG BẬT"), 
                "Tùy chọn", 
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            
            if (choice == 0) {
                soundManager.toggleMute();
                JOptionPane.showMessageDialog(this, "Đã cập nhật âm thanh!");
            } else if (choice == 1) {
                JOptionPane.showMessageDialog(this, 
                    "CÁCH CHƠI:\n- Phím TRÁI / PHẢI: Di chuyển\n- Phím LÊN: Xoay khối gạch\n- Phím XUỐNG: Rơi nhanh\n- Phím SPACE: Rơi lập tức (Hard Drop)\n- Phím P: Tạm dừng", 
                    "Hướng dẫn phím", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.insets = new Insets(10, 0, 10, 0);
        
        add(title1, gbc);
        gbc.insets = new Insets(0, 0, 30, 0);
        add(title2, gbc);
        
        gbc.insets = new Insets(10, 0, 10, 0);
        add(btnStart, gbc);
        add(btnOptions, gbc);
        add(btnLeaderboard, gbc);
        add(btnExit, gbc);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(220, 45));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(new Color(40, 40, 50));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showLeaderboard() {
        String[] columnNames = {"TOP", "Người Chơi", "Điểm Số", "Level", "Ngày Chơi"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        List<String[]> entries = new ArrayList<>();
        File file = new File("leaderboard.txt");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(";");
                    if (parts.length >= 4) {
                        entries.add(parts);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        entries.sort((a, b) -> {
            try { return Integer.compare(Integer.parseInt(b[1]), Integer.parseInt(a[1])); } 
            catch (Exception e) { return 0; }
        });

        int rank = 1;
        for (int i = 0; i < Math.min(10, entries.size()); i++) {
            String[] p = entries.get(i);
            model.addRow(new Object[]{rank++, p[0], p[1], p[2], p[3]});
        }

        if (entries.isEmpty()) {
            model.addRow(new Object[]{"-", "Chưa có dữ liệu", "-", "-", "-"});
        }

        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 250));

        JOptionPane.showMessageDialog(this, scrollPane, "TOP 10 TETRIS", JOptionPane.PLAIN_MESSAGE);
    }
}

//BẢN ĐỒ GAME
class GamePanel extends JPanel implements ActionListener {
    private enum GameState { PLAYING, ANIMATING, PAUSED, GAME_OVER }

    private GameFrame frame;
    private GameState state;
    private Color[][] board;
    private Tetromino currentPiece;
    private Tetromino nextPiece;
    private Timer timer;

    private List<Integer> fullLines;
    private int animFrame;

    private ScoreManager scoreManager;
    private SoundManager soundManager;

    private Rectangle btnRestartBounds;
    private Rectangle btnMenuBounds;

    public GamePanel(GameFrame frame, SoundManager soundManager) {
        this.frame = frame;
        this.soundManager = soundManager;
        setPreferredSize(new Dimension((Config.BOARD_WIDTH + Config.SIDEBAR_WIDTH) * Config.BLOCK_SIZE, 
                                       Config.BOARD_HEIGHT * Config.BLOCK_SIZE));
        setBackground(new Color(15, 15, 15));
        setFocusable(true);
        
        fullLines = new ArrayList<>();
        scoreManager = new ScoreManager();
        
        int cx = (Config.BOARD_WIDTH * Config.BLOCK_SIZE) / 2 - 100;
        int cy1 = (Config.BOARD_HEIGHT * Config.BLOCK_SIZE) / 2 + 20;
        btnRestartBounds = new Rectangle(cx, cy1, 200, 40);
        btnMenuBounds = new Rectangle(cx, cy1 + 60, 200, 40);

        addKeyListener(new KeyHandler());
        addMouseListener(new MouseHandler());
    }

    public void initGame() {
        board = new Color[Config.BOARD_HEIGHT][Config.BOARD_WIDTH];
        scoreManager.reset();
        state = GameState.PLAYING;
        
        nextPiece = Tetromino.spawnRandom();
        spawnPiece();
        
        if (timer != null) timer.stop();
        timer = new Timer(Config.INITIAL_DELAY, this);
        timer.start();
        repaint();
    }

    private void spawnPiece() {
        currentPiece = nextPiece;
        nextPiece = Tetromino.spawnRandom();
        
        if (!isValidMove(currentPiece.getX(), currentPiece.getY(), currentPiece.getShape())) {
            triggerGameOver();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.PLAYING) {
            moveDown();
        } else if (state == GameState.ANIMATING) {
            processAnimation();
        }
    }

    private void moveDown() {
        if (isValidMove(currentPiece.getX(), currentPiece.getY() + 1, currentPiece.getShape())) {
            currentPiece.setY(currentPiece.getY() + 1);
        } else {
            lockPiece();
        }
        repaint();
    }

    private void lockPiece() {
        int[][] shape = currentPiece.getShape();
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[0].length; c++) {
                if (shape[r][c] != 0) {
                    int boardX = currentPiece.getX() + c;
                    int boardY = currentPiece.getY() + r;
                    if (boardY < 0) {
                        triggerGameOver();
                        return;
                    }
                    board[boardY][boardX] = currentPiece.getColor();
                }
            }
        }
        soundManager.playSound("lock.wav");
        checkLines();
    }

    private void checkLines() {
        fullLines.clear();
        for (int r = 0; r < Config.BOARD_HEIGHT; r++) {
            boolean isFull = true;
            for (int c = 0; c < Config.BOARD_WIDTH; c++) {
                if (board[r][c] == null) {
                    isFull = false;
                    break;
                }
            }
            if (isFull) fullLines.add(r);
        }

        if (!fullLines.isEmpty()) {
            state = GameState.ANIMATING;
            animFrame = 0;
            timer.setDelay(50); 
            soundManager.playSound("clear.wav");
        } else {
            scoreManager.resetCombo();
            spawnPiece();
        }
    }

    private void processAnimation() {
        animFrame++;
        if (animFrame > 6) { 
            removeFullLines();
            spawnPiece();
            state = GameState.PLAYING;
            int currentDelay = Math.max(Config.MIN_DELAY, Config.INITIAL_DELAY - ((scoreManager.getLevel() - 1) * Config.SPEED_DECREASE_PER_LEVEL));
            timer.setDelay(currentDelay);
        }
        repaint();
    }

    private void removeFullLines() {
        int linesThisTurn = fullLines.size();
        for (int r : fullLines) {
            for (int moveR = r; moveR > 0; moveR--) {
                for (int c = 0; c < Config.BOARD_WIDTH; c++) {
                    board[moveR][c] = board[moveR - 1][c];
                }
            }
            for (int c = 0; c < Config.BOARD_WIDTH; c++) {
                board[0][c] = null;
            }
        }
        scoreManager.addScore(linesThisTurn);
    }

    private boolean isValidMove(int newX, int newY, int[][] shape) {
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[0].length; c++) {
                if (shape[r][c] != 0) {
                    int boardX = newX + c;
                    int boardY = newY + r;
                    if (boardX < 0 || boardX >= Config.BOARD_WIDTH || boardY >= Config.BOARD_HEIGHT) return false;
                    if (boardY >= 0 && board[boardY][boardX] != null) return false;
                }
            }
        }
        return true;
    }

    private int getGhostY() {
        if (currentPiece == null) return 0;
        int ghostY = currentPiece.getY();
        while (isValidMove(currentPiece.getX(), ghostY + 1, currentPiece.getShape())) {
            ghostY++;
        }
        return ghostY;
    }

    private void triggerGameOver() {
        state = GameState.GAME_OVER;
        timer.stop();
        soundManager.playSound("gameover.wav");
        repaint(); 
        
        SwingUtilities.invokeLater(() -> {
            String nameInput = JOptionPane.showInputDialog(
                frame, 
                "Game Over! Nhập tên của bạn để lưu thành tích:", 
                "Lưu Kết Quả", 
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (nameInput == null || nameInput.trim().isEmpty()) {
                nameInput = "Người chơi ẩn danh";
            }
            nameInput = nameInput.replace(";", "");
            
            scoreManager.saveToLeaderboard(nameInput);
            scoreManager.exportPlayerReport(nameInput);
            
            scoreManager.saveToDatabase(nameInput);
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < Config.BOARD_HEIGHT; r++) {
            for (int c = 0; c < Config.BOARD_WIDTH; c++) {
                if (state == GameState.ANIMATING && fullLines.contains(r)) {
                    if (animFrame % 2 == 0) drawBlock(g2d, c, r, Color.WHITE);
                } else if (board[r][c] != null) {
                    drawBlock(g2d, c, r, board[r][c]);
                } else {
                    g2d.setColor(new Color(30, 30, 30));
                    g2d.drawRect(c * Config.BLOCK_SIZE, r * Config.BLOCK_SIZE, Config.BLOCK_SIZE, Config.BLOCK_SIZE);
                }
            }
        }

        if (currentPiece != null && (state == GameState.PLAYING || state == GameState.PAUSED)) {
            int ghostY = getGhostY();
            int[][] shape = currentPiece.getShape();
            for (int r = 0; r < shape.length; r++) {
                for (int c = 0; c < shape[0].length; c++) {
                    if (shape[r][c] != 0) {
                        drawGhostBlock(g2d, currentPiece.getX() + c, ghostY + r, currentPiece.getColor());
                        drawBlock(g2d, currentPiece.getX() + c, currentPiece.getY() + r, currentPiece.getColor());
                    }
                }
            }
        }

        int sidebarX = Config.BOARD_WIDTH * Config.BLOCK_SIZE;
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawLine(sidebarX, 0, sidebarX, getHeight());

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.drawString("TIẾP THEO", sidebarX + 20, 35);
        
        if (nextPiece != null) {
            int[][] nextShape = nextPiece.getShape();
            for (int r = 0; r < nextShape.length; r++) {
                for (int c = 0; c < nextShape[0].length; c++) {
                    if (nextShape[r][c] != 0) {
                        int px = sidebarX + 40 + c * Config.BLOCK_SIZE;
                        int py = 60 + r * Config.BLOCK_SIZE;
                        drawBlock(g2d, px / Config.BLOCK_SIZE, py / Config.BLOCK_SIZE, nextPiece.getColor());
                    }
                }
            }
        }

        g2d.setColor(new Color(200, 200, 200));
        g2d.drawString("KỶ LỤC", sidebarX + 20, 200);
        g2d.setFont(new Font("Consolas", Font.BOLD, 22));
        g2d.drawString(String.valueOf(scoreManager.getHighScore()), sidebarX + 20, 230);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2d.drawString("CẤP ĐỘ: " + scoreManager.getLevel(), sidebarX + 20, 280);
        g2d.drawString("ĐIỂM: " + scoreManager.getScore(), sidebarX + 20, 320);
        g2d.drawString("HÀNG: " + scoreManager.getTotalLinesCleared(), sidebarX + 20, 360);
        
        if (scoreManager.getCombo() >= 2) {
            g2d.setColor(new Color(255, 100, 100)); 
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2d.drawString("COMBO X" + scoreManager.getCombo(), sidebarX + 20, 420);
        }

        if (state == GameState.PAUSED) {
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 30));
            g2d.drawString("TẠM DỪNG", (Config.BOARD_WIDTH * Config.BLOCK_SIZE)/2 - 80, getHeight() / 2);
        }

        if (state == GameState.GAME_OVER) {
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 40));
            g2d.drawString("KẾT THÚC", (Config.BOARD_WIDTH * Config.BLOCK_SIZE)/2 - 90, getHeight() / 2 - 30);
            
            g2d.setColor(new Color(50, 50, 70));
            g2d.fill(btnRestartBounds);
            g2d.setColor(Color.CYAN);
            g2d.draw(btnRestartBounds);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2d.drawString("CHƠI LẠI", btnRestartBounds.x + 65, btnRestartBounds.y + 26);

            g2d.setColor(new Color(50, 50, 70));
            g2d.fill(btnMenuBounds);
            g2d.setColor(Color.CYAN);
            g2d.draw(btnMenuBounds);
            g2d.setColor(Color.WHITE);
            g2d.drawString("MENU CHÍNH", btnMenuBounds.x + 50, btnMenuBounds.y + 26);
        }
    }

    private void drawBlock(Graphics2D g2d, int x, int y, Color color) {
        int px = x * Config.BLOCK_SIZE;
        int py = y * Config.BLOCK_SIZE;
        g2d.setColor(color);
        g2d.fillRect(px + 1, py + 1, Config.BLOCK_SIZE - 2, Config.BLOCK_SIZE - 2);
        g2d.setColor(color.brighter());
        g2d.fillRect(px + 1, py + 1, Config.BLOCK_SIZE - 2, 3);
        g2d.fillRect(px + 1, py + 1, 3, Config.BLOCK_SIZE - 2);
        g2d.setColor(color.darker().darker());
        g2d.fillRect(px + 1, py + Config.BLOCK_SIZE - 4, Config.BLOCK_SIZE - 2, 3);
        g2d.fillRect(px + Config.BLOCK_SIZE - 4, py + 1, 3, Config.BLOCK_SIZE - 2);
    }

    private void drawGhostBlock(Graphics2D g2d, int x, int y, Color color) {
        int px = x * Config.BLOCK_SIZE;
        int py = y * Config.BLOCK_SIZE;
        Color ghostColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 50);
        g2d.setColor(ghostColor);
        g2d.fillRect(px + 1, py + 1, Config.BLOCK_SIZE - 2, Config.BLOCK_SIZE - 2);
        g2d.setColor(color.darker());
        g2d.drawRect(px + 1, py + 1, Config.BLOCK_SIZE - 2, Config.BLOCK_SIZE - 2);
    }

    private class MouseHandler extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (state == GameState.GAME_OVER) {
                if (btnRestartBounds.contains(e.getPoint())) {
                    initGame();
                } else if (btnMenuBounds.contains(e.getPoint())) {
                    frame.showMenu();
                }
            }
        }
    }

    private class KeyHandler extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            if (state == GameState.GAME_OVER) return; 
            
            if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) {
                if (state == GameState.PLAYING) { state = GameState.PAUSED; timer.stop(); }
                else if (state == GameState.PAUSED) { state = GameState.PLAYING; timer.start(); }
                repaint();
                return;
            }
            if (state != GameState.PLAYING) return;
            switch (key) {
                case KeyEvent.VK_LEFT -> { 
                    if (isValidMove(currentPiece.getX() - 1, currentPiece.getY(), currentPiece.getShape())) 
                        currentPiece.setX(currentPiece.getX() - 1); 
                }
                case KeyEvent.VK_RIGHT -> { 
                    if (isValidMove(currentPiece.getX() + 1, currentPiece.getY(), currentPiece.getShape())) 
                        currentPiece.setX(currentPiece.getX() + 1); 
                }
                case KeyEvent.VK_DOWN -> moveDown();
                case KeyEvent.VK_UP -> { 
                    currentPiece.rotate(); 
                    if (!isValidMove(currentPiece.getX(), currentPiece.getY(), currentPiece.getShape())) currentPiece.rotateBack();
                    else soundManager.playSound("rotate.wav");
                }
                case KeyEvent.VK_SPACE -> {
                    while (isValidMove(currentPiece.getX(), currentPiece.getY() + 1, currentPiece.getShape())) currentPiece.setY(currentPiece.getY() + 1);
                    lockPiece();
                }
            }
            repaint();
        }
    }
}

// QUẢN LÝ ĐIỂM (SCORE MANAGER) 
class ScoreManager {
    private int score, highScore, combo, maxCombo, level, totalLinesCleared;
    
    private final String LEADERBOARD_FILE = "leaderboard.txt"; 
    private final String REPORT_PATH = "KetQuaNguoiChoi.txt";

    public ScoreManager() { loadHighScore(); reset(); }
    
    public void reset() { 
        score = 0; 
        combo = 0; 
        maxCombo = 0; 
        level = 1; 
        totalLinesCleared = 0; 
    }

    private void loadHighScore() {
        highScore = 0;
        File f = new File(LEADERBOARD_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 2) {
                    int s = Integer.parseInt(parts[1]);
                    if (s > highScore) highScore = s;
                }
            }
        } catch (Exception e) { highScore = 0; }
    }

    public void saveToLeaderboard(String playerName) {
        if (score > highScore) {
            highScore = score;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LEADERBOARD_FILE, true))) {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            bw.write(playerName + ";" + score + ";" + level + ";" + now.format(dtf));
            bw.newLine();
        } catch (IOException e) {}
    }

    public void addScore(int lines) {
        if (lines == 0) {
            combo = 0;
            return;
        }
        
        combo = lines; 
        if (combo > maxCombo) {
            maxCombo = combo;
        }
        
        totalLinesCleared += lines;
        level = (totalLinesCleared / 10) + 1;
        
        int basePoints = switch (lines) { 
            case 1 -> 100; 
            case 2 -> 300; 
            case 3 -> 500; 
            case 4 -> 800; 
            default -> 0; 
        };
        
        int comboBonus = (combo >= 2) ? (combo * 150) : 0; 
        score += (basePoints + comboBonus) * level;
    }

    public void resetCombo() { combo = 0; }

    public void exportPlayerReport(String playerName) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(REPORT_PATH, true))) {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            
            bw.write("BÁO CÁO THÀNH TÍCH"); bw.newLine();
            bw.write("Thời gian    : " + now.format(dtf)); bw.newLine();
            bw.write("Người chơi   : " + playerName); bw.newLine();
            bw.write("Điểm số      : " + score); bw.newLine();
            bw.write("Cấp độ       : " + level); bw.newLine();
            bw.write("Số hàng xóa  : " + totalLinesCleared); bw.newLine();
            bw.write("Combo        : " + maxCombo); bw.newLine();
            bw.write(" "); bw.newLine();
            
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void saveToDatabase(String playerName) {
        String query = "INSERT INTO NguoiChoi (Ten, Diem, Level, NgayChoi) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(Config.DB_URL, Config.DB_USER, Config.DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, playerName);
            pstmt.setInt(2, score);
            pstmt.setInt(3, level);
            pstmt.setTimestamp(4, new java.sql.Timestamp(System.currentTimeMillis()));
            
            pstmt.executeUpdate();
            System.out.println("Da dong bo len CSDL XAMPP!");
        } catch (SQLException e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    public int getScore() { return score; }
    public int getHighScore() { return highScore; }
    public int getLevel() { return level; }
    public int getTotalLinesCleared() { return totalLinesCleared; }
    public int getCombo() { return combo; }
}

// KHỐI GẠCH TETROMINO
class Tetromino {
    private int[][] shape;
    private Color color;
    private int x, y;
    public Tetromino(int[][] s, Color c) { shape = s; color = c; x = Config.BOARD_WIDTH / 2 - s.length / 2; y = 0; }
    public int[][] getShape() { return shape; }
    public Color getColor() { return color; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void rotate() {
        int n = shape.length; int[][] res = new int[n][n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) res[c][n - 1 - r] = shape[r][c];
        shape = res;
    }
    public void rotateBack() { for (int i = 0; i < 3; i++) rotate(); }
    public static Tetromino spawnRandom() {
        Random r = new Random(); int type = r.nextInt(7);
        int[][] s; Color c;
        switch (type) {
            case 0 -> { s = new int[][]{{0,0,0,0}, {1,1,1,1}, {0,0,0,0}, {0,0,0,0}}; c = Color.CYAN; } //l
            case 1 -> { s = new int[][]{{1,1}, {1,1}}; c = Color.YELLOW; } //o
            case 2 -> { s = new int[][]{{0,1,0}, {1,1,1}, {0,0,0}}; c = new Color(128, 0, 128); } //T
            case 3 -> { s = new int[][]{{0,0,1}, {1,1,1}, {0,0,0}}; c = Color.ORANGE; } //J
            case 4 -> { s = new int[][]{{1,0,0}, {1,1,1}, {0,0,0}}; c = Color.BLUE; } //L
            case 5 -> { s = new int[][]{{0,1,1}, {1,1,0}, {0,0,0}}; c = Color.GREEN; } //Z
            default -> { s = new int[][]{{1,1,0}, {0,1,1}, {0,0,0}}; c = Color.RED; } //s
        }
        return new Tetromino(s, c);
    }
}