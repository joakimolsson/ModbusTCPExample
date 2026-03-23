import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

public class TcpWorker implements Runnable{
    private int destination_port = 502; // The server's listening port number.
    //private String destination_host = "localhost"; // The host address.
    private String destination_host = "192.168.0.100"; // The host address.

    private Queue<String> queue;
    private java.net.Socket socket;
    private OutputStream outputStream;
    private DataOutputStream dataOutputStream;
    private final String STOP_SIGNAL = "STOP!!!";
    private int transactionId;
    private ModbusGUI view;

    public TcpWorker(Queue q, String destination_host, int destination_port, ModbusGUI view) {
        this.destination_port = destination_port;
        this.destination_host = destination_host;
        queue = q;
        this.view = view;
    }

    public void run() {

        System.out.println("thread started: " + Thread.currentThread().getName());
        checkConnection();

        while (true) {
            checkConnection();

            // queue, blocking
            String item = queue.get();

            // pad the string to 32 chars
            item = item.format("%-" + 32 + "s", item);

            //if (item.length()%2 != 0 ) {
            //    item = item + " ";
            //}

            //try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            //String item = "test";



            if (item.equals(STOP_SIGNAL)) {
                System.out.println("Closing connection. Quitting.");
                closeConnection();
                break;
            }

            // convert to bytes
            byte[] payload = item.getBytes(java.nio.charset.StandardCharsets.US_ASCII);

            int quantity = payload.length/2;
            //
            if(quantity == 0){
                continue;
            }


            ModbusTcpPacket packet = new ModbusTcpPacket.Builder()
                    .transactionId((short) transactionId)
                    .unitId((byte) 1)
                    .address(0)
                    .quantity(quantity)
                    .payload(payload)
                    .build();

            byte[] raw = packet.toBytes();
            view.addLog(packet.toString());



            // write out to TCP if there is a connection
            if (dataOutputStream != null) {
                try {
                    dataOutputStream.write(raw);
                    dataOutputStream.flush();
                    transactionId++;
                } catch (IOException e) {
                    System.out.println("Connection lost. Reconnecting...");
                    closeConnection();
                } catch (NullPointerException e) {
                    System.out.println("Connection lost. Reconnecting...");
                }
            }

        }
        System.out.println("main() - thread terminating: " + Thread.currentThread().getName());
    }


    /**
     * Closes the connection
     */
    private void closeConnection() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}

        socket = null;
        dataOutputStream = null;
    }


    /**
     * Checks if connection is live and if not establishing a new connection
     */
    private void checkConnection(){
        // if connection doesn't exist, create it.
        if(dataOutputStream == null){
            try {
                System.out.println("Connecting");
                establishConnection();
            } catch (IOException e) {
                System.out.println("Can't connect, retrying...");
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
        }
    }


    /**
     * Estabishes a new connection
     * @throws IOException thrown if it has problems establishing connecion
     */
    private void establishConnection() throws IOException {
        socket = new Socket(destination_host, destination_port);
        outputStream = socket.getOutputStream();
        dataOutputStream = new DataOutputStream(socket.getOutputStream());

        }


}
