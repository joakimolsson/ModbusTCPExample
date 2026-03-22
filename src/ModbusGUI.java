import javax.swing.*;

public class ModbusGUI extends JFrame {
    private JLabel label;
    Queue<String> queue;


    public ModbusGUI(Queue queue) {
        queue = queue;
        // Setting up the window:
        this.setSize(1000, 1000);
        this.setResizable(false);
        this.setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(null);





    }




}

