import gui.MainOrderingFrame;
import javax.swing.SwingUtilities;

/*
 * Main.java is the STARTING POINT of the entire application.
 * Press Run here in VS Code to launch YTF Express.
 */
public class Main {
    public static void main(String[] args) {
        // SwingUtilities.invokeLater is the safe standard way to open a Java Swing GUI
        SwingUtilities.invokeLater(() -> {
            MainOrderingFrame window = new MainOrderingFrame();
            window.setVisible(true); // Show the window on screen
        });
    }
}