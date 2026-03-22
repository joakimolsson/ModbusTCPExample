import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        String host="localhost";
        int port=502;
        Queue<String> queue = new Queue<>();


        // setting up gui
        ModbusGUI view = new ModbusGUI( queue);


        JTextField textField = new JTextField();
        textField.setBounds(250, 20, 150, 20);
        textField.setText("12345");
        view.add(textField);
        view.repaint();

        // Swing Timer (runs on EDT)
        Timer timer = new Timer(1000, e -> {
            String value = textField.getText();
            queue.put(value);
        });

        timer.start();


        // tcp worker thread setup
        TcpWorker tcpWorker = new TcpWorker(queue, host, port);
        Thread tcpWorkerThread = new Thread(tcpWorker);
        tcpWorkerThread.setName("TCP_Worker");
        tcpWorkerThread.start();







    }
}