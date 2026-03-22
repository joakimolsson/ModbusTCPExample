import javax.swing.*;

public class ModbusGUI extends JFrame {
    private JLabel label;
    private JTextPane textPane;
    private Queue<String> queue;


    public ModbusGUI(Queue queue) {
        queue = queue;
        // Setting up the window:
        this.setSize(900, 800);
        this.setResizable(false);
        this.setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(null);


        textPane = new JTextPane();
        textPane.setEditable(false);
        JScrollPane panel2 = new JScrollPane(textPane);
        textPane.setBounds(50, 50, 800, 700);

        this.add(textPane);


    }

    public void addLog(String logEntry){
        textPane.setText(textPane.getText() + logEntry);
        textPane.setCaretPosition(textPane.getDocument().getLength());
    }


}

