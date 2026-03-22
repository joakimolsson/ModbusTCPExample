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

        public Builder transactionId(short id) {
            this.transactionId = id;
            return this;
        }

        public Builder unitId(byte unitId) {
            this.unitId = unitId;
            return this;
        }

        public Builder functionCode(byte functionCode) {
            this.functionCode = functionCode;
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

        public ModbusTcpPacket build() {
            if (payload == null) {
                throw new IllegalStateException("Payload required");
            }
            if (quantity <= 0) {
                throw new IllegalStateException("Quantity must be > 0");
            }
            return new ModbusTcpPacket(this);
        }
    }

}
