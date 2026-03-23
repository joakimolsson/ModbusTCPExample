import javax.swing.*;
import javax.swing.text.Document;
import java.awt.*;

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
        JScrollPane scrollPane = new JScrollPane(this.textPane);
        scrollPane.setVerticalScrollBarPolicy(22);
        scrollPane.setHorizontalScrollBarPolicy(30);
        scrollPane.setBounds(50, 50, 800, 700);
        this.add(scrollPane);



    }



    public void addLog(String logEntry) {
        try {
            Document doc = textPane.getDocument();
            doc.insertString(doc.getLength(), logEntry, null);
            textPane.setCaretPosition(doc.getLength());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}

