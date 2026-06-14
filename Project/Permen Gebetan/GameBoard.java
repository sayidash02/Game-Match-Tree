// File: GameBoard.java
import java.util.Random;

public class GameBoard {
    public static final int SIZE = 8;
    public static final int NUM_COLORS = 5;

    private final int[][] board;
    private final Random rand = new Random();

    public GameBoard() {
        this.board = new int[SIZE][SIZE];
        do {
            initializeNewBoard();
        } while (findMatches() != null);
    }

    public int getTile(int r, int c) {
        return board[r][c];
    }

    public int[][] getBoard() {
        return board;
    }

    public void initializeNewBoard() {
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) board[r][c] = rand.nextInt(NUM_COLORS);
    }

    public void swap(int r1, int c1, int r2, int c2) {
        int temp = board[r1][c1];
        board[r1][c1] = board[r2][c2];
        board[r2][c2] = temp;
    }

    public boolean[][] findMatches() {
        boolean[][] toCrush = new boolean[SIZE][SIZE];
        boolean found = false;
        // Cek Horizontal
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE - 2; c++) {
            if (board[r][c] != -1 && board[r][c] == board[r][c + 1] && board[r][c] == board[r][c + 2]) {
                toCrush[r][c] = toCrush[r][c + 1] = toCrush[r][c + 2] = found = true;
            }
        }
        // Cek Vertikal
        for (int c = 0; c < SIZE; c++) for (int r = 0; r < SIZE - 2; r++) {
            if (board[r][c] != -1 && board[r][c] == board[r + 1][c] && board[r][c] == board[r + 2][c]) {
                toCrush[r][c] = toCrush[r + 1][c] = toCrush[r + 2][c] = found = true;
            }
        }
        return found ? toCrush : null;
    }

    public void crushTiles(boolean[][] toCrush) {
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) if (toCrush[r][c]) board[r][c] = -1;
    }

    public void dropTiles() {
        for (int c = 0; c < SIZE; c++) {
            int writeRow = SIZE - 1;
            for (int r = SIZE - 1; r >= 0; r--) {
                if (board[r][c] != -1) {
                    if (writeRow != r) {
                        board[writeRow][c] = board[r][c];
                        board[r][c] = -1;
                    }
                    writeRow--;
                }
            }
        }
    }

    public void refillBoard() {
        for (int r = 0; r < SIZE; r++) for (int c = 0; c < SIZE; c++) if (board[r][c] == -1) board[r][c] = rand.nextInt(NUM_COLORS);
    }
}