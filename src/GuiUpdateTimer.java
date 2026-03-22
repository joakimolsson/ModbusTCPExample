
import javax.swing.Timer;
import java.util.Map;

/**
 * Class for the updates timer that updates the gui with new info
 * Only runs on gui thread
 */
public class GuiUpdateTimer {
    private Timer timer;
    Queue q;
    public GuiUpdateTimer(Queue q) {
        this.q = q;

        // Starts a timer on the GUI thread, running updateGUI()
        timer = new Timer(1000, e -> updateQue());
        timer.start();
    }

    /**
     * Method that the timer runs
     */
    private void updateQue() {



    }


}
