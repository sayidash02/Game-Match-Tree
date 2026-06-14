// File: GameWindow.java
// Import library AWT dan Swing buat tampilan UI (warna, layout, tombol, dll).
import java.awt.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.*;

public class GameWindow extends JFrame {
    private static final Color[] CANDY_COLORS = { Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.MAGENTA };
    private static final Color EMPTY_COLOR = Color.LIGHT_GRAY;

    private final GameBoard board;
    private final PowerUpManager powerUpManager;
    private final GameAnimator animator;

    private final JButton[][] buttons = new JButton[GameBoard.SIZE][GameBoard.SIZE];
    private int selectedRow = -1, selectedCol = -1;
    private boolean isAnimating = false;

    // --- FITUR BARU: Tantangan Waktu, Target, dan Highscore ---
    private boolean isGameActive = true;
    private int timeLeft = 120; // Tantangan: Waktu 120 detik (2 menit)
    private final int targetScore = 5000; // Tantangan: Target skor 5000
    private int highScore = 0;
    private JLabel timerLabel;
    private JLabel highScoreLabel;
    private Timer gameTimer;
    // --- AKHIR FITUR BARU ---

    public GameWindow() {
        this.board = new GameBoard();
        loadHighScore(); // Muat highscore dari file saat game dimulai
        
        // Setup UI
        setTitle("Permen Gebetan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(GameBoard.SIZE * 60 + 120, GameBoard.SIZE * 60 + 120); // Ukuran window disesuaikan
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // Panel Atas (Skor, Waktu, Highscore)
        JPanel topPanel = new JPanel(new GridLayout(1, 3)); // Layout diubah untuk menampung 3 label
        JLabel scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 22));
        
        // Label untuk waktu dan highscore
        timerLabel = new JLabel("Waktu: " + timeLeft, SwingConstants.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 22));
        highScoreLabel = new JLabel("High Score: " + highScore, SwingConstants.CENTER);
        highScoreLabel.setFont(new Font("Arial", Font.BOLD, 22));

        topPanel.add(scoreLabel);
        topPanel.add(timerLabel);
        topPanel.add(highScoreLabel);
        add(topPanel, BorderLayout.NORTH);

        // Panel Tengah (Grid)
        JPanel gridPanel = new JPanel(new GridLayout(GameBoard.SIZE, GameBoard.SIZE));
        add(gridPanel, BorderLayout.CENTER);
        
        // Panel Bawah (Power-Up)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JProgressBar powerUpBar = new JProgressBar(0, 1500); // Nilai max diatur di PowerUpManager
        powerUpBar.setStringPainted(true);
        powerUpBar.setPreferredSize(new Dimension(250, 30));
        JButton activatePowerUpButton = new JButton();
        activatePowerUpButton.addActionListener(e -> activatePowerUp());
        bottomPanel.add(powerUpBar);
        bottomPanel.add(activatePowerUpButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Inisialisasi komponen-komponen utama
        this.powerUpManager = new PowerUpManager(scoreLabel, powerUpBar, activatePowerUpButton);
        this.animator = new GameAnimator(board, this);

        // Setup tombol grid
        for (int r = 0; r < GameBoard.SIZE; r++) {
            for (int c = 0; c < GameBoard.SIZE; c++) {
                buttons[r][c] = new JButton();
                buttons[r][c].setOpaque(true);
                buttons[r][c].setBorder(BorderFactory.createLineBorder(Color.GRAY));
                final int row = r, col = c;
                buttons[r][c].addActionListener(e -> handleClick(row, col));
                gridPanel.add(buttons[r][c]);
            }
        }
        renderBoard();
        setupGameTimer(); // Memulai timer permainan
        setVisible(true);
    }

    // --- FUNGSI BARU: Logika Timer, Game Over, dan Highscore ---

    private void setupGameTimer() {
        gameTimer = new Timer(1000, e -> {
            if (!isGameActive) {
                gameTimer.stop();
                return;
            }
            timeLeft--;
            timerLabel.setText("Waktu: " + timeLeft);
            if (timeLeft <= 0) {
                endGame();
            }
        });
        gameTimer.start();
    }

    private void endGame() {
        isGameActive = false;
        gameTimer.stop();
        int finalScore = powerUpManager.getScore();

        String message;
        if (finalScore >= targetScore) {
            message = String.format("Selamat! Anda Menang!\nSkor Anda: %d", finalScore);
        } else {
            // Hukuman (punishment): Kalah karena tidak mencapai target skor
            message = String.format("Waktu Habis! Anda Kalah.\nSkor Anda: %d (Target: %d)", finalScore, targetScore);
        }

        // Cek dan simpan highscore baru
        if (finalScore > highScore) {
            message += "\n\nREKOR BARU! High Score: " + finalScore;
            highScore = finalScore;
            saveHighScore();
            highScoreLabel.setText("High Score: " + highScore);
        }

        JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        
        // Nonaktifkan semua tombol setelah game berakhir
        for (int r = 0; r < GameBoard.SIZE; r++) {
            for (int c = 0; c < GameBoard.SIZE; c++) {
                buttons[r][c].setEnabled(false);
            }
        }
    }

    private void loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader("highscore.txt"))) {
            highScore = Integer.parseInt(reader.readLine());
        } catch (IOException | NumberFormatException e) {
            // Jika file tidak ada atau rusak, highscore dimulai dari 0
            highScore = 0;
        }
    }

    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("highscore.txt"))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            // Menampilkan pesan error jika gagal menyimpan
            JOptionPane.showMessageDialog(this, "Gagal menyimpan high score!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- AKHIR FUNGSI BARU ---

    public void renderBoard() {
        for (int r = 0; r < GameBoard.SIZE; r++) {
            for (int c = 0; c < GameBoard.SIZE; c++) {
                int tileType = board.getTile(r, c);
                buttons[r][c].setBackground(tileType != -1 ? CANDY_COLORS[tileType] : EMPTY_COLOR);
            }
        }
    }

    private void handleClick(int row, int col) {
        if (isAnimating || !isGameActive) return; // Tambahkan pengecekan isGameActive

        if (selectedRow == -1) {
            selectedRow = row;
            selectedCol = col;
            buttons[row][col].setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        } else {
            buttons[selectedRow][selectedCol].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            if (isAdjacent(row, col, selectedRow, selectedCol)) {
                board.swap(row, col, selectedRow, selectedCol);
                boolean[][] match = board.findMatches();
                if (match != null) {
                    processMatches(match);
                } else {
                    board.swap(row, col, selectedRow, selectedCol); // Kembalikan jika tidak ada match
                }
            }
            selectedRow = -1;
            selectedCol = -1;
        }
    }
    
    private void activatePowerUp() {
        if (powerUpManager.getCharges() <= 0 || isAnimating || !isGameActive) return; // Tambahkan pengecekan isGameActive
        
        isAnimating = true;
        powerUpManager.useCharge();
        powerUpManager.addScore(GameBoard.SIZE * GameBoard.SIZE * 10);

        boolean[][] allCrushed = new boolean[GameBoard.SIZE][GameBoard.SIZE];
        for (int r = 0; r < GameBoard.SIZE; r++) for (int c = 0; c < GameBoard.SIZE; c++) allCrushed[r][c] = true;

        animator.runAnimation(allCrushed, this::checkForChainReactions);
    }
    
    private void processMatches(boolean[][] match) {
        isAnimating = true;
        int crushedCount = 0;
        for (boolean[] row : match) for (boolean cell : row) if (cell) crushedCount++;
        powerUpManager.addScore(crushedCount * 10);
        
        animator.runAnimation(match, this::checkForChainReactions);
    }

    private void checkForChainReactions() {
        boolean[][] nextMatch = board.findMatches();
        if (nextMatch != null) {
            processMatches(nextMatch); // Mulai lagi proses match jika ada reaksi berantai
        } else {
            isAnimating = false; // Jika tidak ada, animasi selesai
            // Cek kondisi menang setiap kali selesai mencocokkan
            if (isGameActive && powerUpManager.getScore() >= targetScore) {
                endGame();
            }
        }
    }

    private boolean isAdjacent(int r1, int c1, int r2, int c2) {
        return Math.abs(r1 - r2) + Math.abs(c1 - c2) == 1;
    }
}