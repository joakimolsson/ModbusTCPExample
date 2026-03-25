public enum FunctionCode {
    READ_COILS((byte) 1),
    READ_INPUT((byte) 2),
    READ_HOLDING_REGISTERS((byte) 3),
    READ_INPUT_REGISTERS((byte) 4),
    WRITE_COIL((byte) 5),
    WRITE_HOLDING_REGISTER((byte) 6),
    WRITE_COILS((byte) 15),
    WRITE_HOLDING_REGISTERS((byte) 16);

    private byte functionCode;
    public byte getFunctionCode(){
        return functionCode;
    }

    FunctionCode(byte functionCode){
        this.functionCode = functionCode;
    }
}
