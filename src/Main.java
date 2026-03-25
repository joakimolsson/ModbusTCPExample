import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        String host="192.168.0.100";
        int port=502;
        Queue<String> queue = new Queue<>();


        // setting up gui
        ModbusGUI view = new ModbusGUI();


        JTextField textField = new JTextField();
        textField.setBounds(50, 20, 150, 20);
        textField.setText("test");
        view.add(textField);
        view.repaint();


        // Swing Timer for updating the queue (runs on EDT)
        Timer timer = new Timer(1000, e -> {
            String value = textField.getText();
            queue.put(value);
        });

        timer.start();


        // tcp worker thread setup
        TcpWorker tcpWorker = new TcpWorker(queue, host, port, view);
        Thread tcpWorkerThread = new Thread(tcpWorker);
        tcpWorkerThread.setName("TCP_Worker");
        tcpWorkerThread.start();

    }
}