import gui.MainOrderingFrame;
import javax.swing.UIManager;

/*
 * Application starting point (Ch. 1).
 * Press Run here in VS Code to launch YTF Express.
 */
public class Main {
    public static void main(String[] args) {
        // Cross-platform Look & Feel keeps pastel card colors identical on Windows &
        // macOS
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Using default Look & Feel: " + e.getMessage());
        }

        MainOrderingFrame window = new MainOrderingFrame();
        window.setVisible(true);
    }
}