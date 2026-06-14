// File: GameAnimator.java
import javax.swing.Timer;

public class GameAnimator {
    private final GameBoard board;
    private final GameWindow window; // Referensi ke window untuk render

    public GameAnimator(GameBoard board, GameWindow window) {
        this.board = board;
        this.window = window;
    }

    public void runAnimation(boolean[][] toCrush, Runnable onComplete) {
        Timer animationTimer = new Timer(150, null); // Durasi animasi dipercepat sedikit
        final int[] step = {0};
        animationTimer.addActionListener(e -> {
            switch (step[0]) {
                case 0: // Hancurkan
                    board.crushTiles(toCrush);
                    window.renderBoard();
                    break;
                case 1: // Jatuhkan
                    board.dropTiles();
                    window.renderBoard();
                    break;
                case 2: // Isi kembali
                    board.refillBoard();
                    window.renderBoard();
                    animationTimer.stop();
                    onComplete.run(); // Jalankan callback setelah selesai
                    break;
            }
            step[0]++;
        });
        animationTimer.start();
    }
}