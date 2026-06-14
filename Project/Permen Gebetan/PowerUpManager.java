// File: PowerUpManager.java
import javax.swing.*;

public class PowerUpManager {
    private static final int SCORE_THRESHOLD = 1500;

    private int score = 0;
    private int charges = 0;
    private int nextGoal = SCORE_THRESHOLD;

    private final JLabel scoreLabel;
    private final JProgressBar progressBar;
    private final JButton activateButton;

    public PowerUpManager(JLabel scoreLabel, JProgressBar progressBar, JButton activateButton) {
        this.scoreLabel = scoreLabel;
        this.progressBar = progressBar;
        this.activateButton = activateButton;
        updateUI();
    }

    public void addScore(int points) {
        this.score += points;
        while (score >= nextGoal) {
            charges++;
            nextGoal += SCORE_THRESHOLD;
        }
        updateUI();
    }
    
    public void useCharge() {
        if (charges > 0) {
            charges--;
        }
        updateUI();
    }
    
    public int getCharges() {
        return charges;
    }

    public int getScore() {
        return score;
    }

    private void updateUI() {
        if (charges > 0) {
            progressBar.setValue(SCORE_THRESHOLD);
            progressBar.setString("POWER-UP SIAP!");
        } else {
            int progress = score - (nextGoal - SCORE_THRESHOLD);
            progressBar.setValue(progress);
            progressBar.setString(progress + " / " + SCORE_THRESHOLD);
        }
        
        activateButton.setText("BOM! (" + charges + ")");
        activateButton.setEnabled(charges > 0);
        scoreLabel.setText("Score: " + score);
    }
}