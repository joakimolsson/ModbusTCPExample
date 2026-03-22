public class Main {
    public static void main(String[] args) {
        String host="localhost";
        int port=502;
        Queue<String> queue = new Queue<>();


        // setting up gui
        ModbusGUI view = new ModbusGUI( queue);


        // tcp worker thread setup
        TcpWorker tcpWorker = new TcpWorker(queue, host, port);
        Thread tcpWorkerThread = new Thread(tcpWorker);
        tcpWorkerThread.setName("TCP_Worker");
        tcpWorkerThread.start();


    }
}