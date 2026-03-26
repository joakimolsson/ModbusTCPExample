import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

public class TcpWorker implements Runnable{
    private int destination_port; // The server's listening port number.
    private String destination_host; // The host address.

    private Queue<String> queue;
    private java.net.Socket socket;
    private OutputStream outputStream;
    private DataOutputStream dataOutputStream;
    private DataInputStream dataInputStream;
    private final String STOP_SIGNAL = "STOP!!!";
    private int transactionId;
    private byte[] buffer = new byte[1024];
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
                    .functionCode(FunctionCode.WRITE_HOLDING_REGISTERS)
                    .payload(payload)
                    .byteSwap(true)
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

            // Sleep for 100ms
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}

            // Get reply
/*
            try {
                int bytesRead;
                byte[] data;
                String hex = "";

                while ((bytesRead = dataInputStream.read(buffer)) != -1) {
                    data = new byte[bytesRead];
                    System.arraycopy(buffer, 0, data, 0, bytesRead);
                    hex = bytesToHex(data);
                }

                view.addLog("RX ← " + hex + "\n");


            } catch (Exception e) {
                view.addLog("ERROR NO REPLY: " + e.getMessage() + "\n");
            }
*/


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
     * Establishes a new connection
     * @throws IOException thrown if it has problems establishing connecion
     */
    private void establishConnection() throws IOException {
        socket = new Socket(destination_host, destination_port);
        outputStream = socket.getOutputStream();
        dataOutputStream = new DataOutputStream(socket.getOutputStream());
        dataInputStream = new DataInputStream(socket.getInputStream());
        }


    private String bytesToHex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }

}
