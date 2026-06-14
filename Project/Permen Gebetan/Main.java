// File: Main.java
import javax.swing.SwingUtilities;// Import SwingUtilities, alat bantu buat jalanin UI (antarmuka) secara aman di Swing.

//Ini kelas utama, tempat program mulai jalan.
public class Main {
    public static void main(String[] args) { //Fungsi utama yang pertama kali dijalankan saat program dimulai.
        SwingUtilities.invokeLater(() -> new GameWindow());//Perintah buat bikin jendela game (GameWindow) dijalankan di thread khusus UI (biar lancar dan aman).
    }
}