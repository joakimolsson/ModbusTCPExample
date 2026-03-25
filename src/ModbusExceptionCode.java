public enum ModbusExceptionCode {

    ILLEGAL_FUNCTION(1, "Function code received in the query is not recognized or allowed by server"),
    ILLEGAL_DATA_ADDRESS(2, "Data address of some or all the required entities are not allowed or do not exist in server"),
    ILLEGAL_DATA_VALUE(3, "Value is not accepted by server"),
    SERVER_DEVICE_FAILURE(4, "Unrecoverable error occurred while server was attempting to perform requested action"),
    ACKNOWLEDGE(5, "Server has accepted request and is processing it, but a long duration of time is required"),
    SERVER_DEVICE_BUSY(6, "Server is engaged in processing a long-duration command; client should retry later"),
    NEGATIVE_ACKNOWLEDGE(7, "Server cannot perform the programming functions; client should request diagnostic information"),
    MEMORY_PARITY_ERROR(8, "Server detected a parity error in memory; client can retry the request"),
    GATEWAY_PATH_UNAVAILABLE(10, "Gateway misconfigured or unavailable"),
    GATEWAY_TARGET_DEVICE_FAILED_TO_RESPOND(11, "Target device failed to respond");

    private final int code;
    private final String description;

    ModbusExceptionCode(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static ModbusExceptionCode fromCode(int code) {
        for (ModbusExceptionCode e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("Unknown Modbus exception code: " + code);
    }

    @Override
    public String toString() {
        return code + " - " + name() + ": " + description;
    }
}