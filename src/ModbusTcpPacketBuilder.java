public class ModbusTcpPacketBuilder {
    // Header
    private int transactionID;
    private int protocolID;
    private int length;
    private int unitID;

    // PDU
    private int functionCode;
    private int rwAddress;
    private int rwLength;
    private int[] payload;

    public ModbusTcpPacketBuilder() {



    }




}
