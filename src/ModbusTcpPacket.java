import java.nio.ByteBuffer;

public class ModbusTcpPacket {
    // Header / MBAP
    private short transactionId;
    private short protocolId = 0;
    private byte unitId = 1;

    // PDU
    private byte functionCode;
    private int address;
    private int quantity;
    private byte[] payload;



    private ModbusTcpPacket(Builder builder) {
        this.transactionId = builder.transactionId;
        this.unitId = builder.unitId;
        this.functionCode = builder.functionCode;
        this.address = builder.address;
        this.quantity = builder.quantity;
        this.payload = builder.payload;
    }

    public String toString() {

        StringBuilder sb = new StringBuilder();

        sb.append("TX → ");
        sb.append("[TID=").append(transactionId).append("] ");
        sb.append("[Unit=").append(unitId).append("] ");
        sb.append("FC=").append(functionCode).append(" ");

        sb.append("Addr=").append(address)
                .append(" Qty=").append(quantity)
                .append(" Bytes=").append(payload != null ? payload.length : 0)
                .append("\n");

        sb.append("Data: ");
        sb.append(bytesToHex(payload));
        sb.append("\n");
        return sb.toString();
    }

    private String bytesToHex(byte[] data) {
        if (data == null || data.length == 0) return "";

        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString().trim();
    }



    public byte[] toBytes() {
        int payloadLength = payload != null ? payload.length : 0;

        // PDU length = function + address(2) + quantity(2) + byteCount(1) + payload
        int pduLength = 1 + 2 + 2 + 1 + payloadLength;

        // MBAP length = unitId + PDU
        short lengthField = (short) (1 + pduLength);

        ByteBuffer buffer = ByteBuffer.allocate(7 + pduLength);

        // MBAP
        buffer.putShort(transactionId);
        buffer.putShort(protocolId);
        buffer.putShort(lengthField);
        buffer.put(unitId);

        // PDU
        buffer.put(functionCode);
        buffer.putShort((short) address);
        buffer.putShort((short) quantity);
        buffer.put((byte) payloadLength);

        if (payload != null) {
            buffer.put(payload);
        }

        return buffer.array();
    }


    // Builder
    public static class Builder {
        private short transactionId;
        private byte unitId = 1;
        private byte functionCode = 16; // default: Write Multiple Registers
        private int address;
        private int quantity;
        private byte[] payload;
        private boolean byteSwap = false;
        private boolean wordSwap = false;

        public Builder transactionId(short id) {
            this.transactionId = id;
            return this;
        }

        public Builder unitId(byte unitId) {
            this.unitId = unitId;
            return this;
        }

        public Builder functionCode(FunctionCode  functionCode) {
            this.functionCode = functionCode.getFunctionCode();
            return this;
        }

        public Builder address(int address) {
            this.address = address;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder payload(byte[] payload) {
            this.payload = payload;
            return this;
        }


        public Builder byteSwap(Boolean byteSwap) {
            this.byteSwap = byteSwap;
            return this;
        }

        public Builder wordSwap(Boolean wordSwap) {
            this.wordSwap = wordSwap;
            return this;
        }

        public ModbusTcpPacket build() {
            if (payload == null && (functionCode == (byte) 5 || functionCode == (byte) 6 || functionCode == (byte) 15 || functionCode == (byte) 16)) {
                throw new IllegalStateException("Payload required");
            }
            if (quantity <= 0) {
                throw new IllegalStateException("Quantity must be > 0");
            }
            if(byteSwap && payload != null) {swapBytes(payload);}
            if(wordSwap && payload != null) {swapWords(payload);}
            return new ModbusTcpPacket(this);
        }
    }

    // Byte swap
    public static void swapBytes(byte[] data) {
        for (int i = 0; i < data.length; i += 2) {
            byte tmp = data[i];
            data[i] = data[i + 1];
            data[i + 1] = tmp;
        }
    }

    // WordSwap
    public static void swapWords(byte[] data) {
        for (int i = 0; i < data.length; i += 4) {
            byte tmp1 = data[i];
            byte tmp2 = data[i + 1];
            byte tmp3 = data[i + 2];
            byte tmp4 = data[i + 3];

            data[i] = tmp3;
            data[i + 1] = tmp4;
            data[i + 2] = tmp1;
            data[i + 3] = tmp2;
        }
    }

}
