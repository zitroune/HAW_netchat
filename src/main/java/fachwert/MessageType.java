package fachwert;

public enum MessageType {
    TEXT, ROUTING_INFORMATION, ACKNOWLEDGE, NOT_ACKNOWLEDGE, UNKNOWN;

    public String toString() {
        return switch (this) {
            case TEXT -> "TEXT";
            case ROUTING_INFORMATION -> "ROUTING_INFORMATION";
            case ACKNOWLEDGE -> "ACKNOWLEDGE";
            case NOT_ACKNOWLEDGE -> "NOT_ACKNOWLEDGE";
            case UNKNOWN -> "UNKNOWN";
        };
    }
    
    public static MessageType fromString(String string) {
        return switch (string) {
            case "TEXT" -> TEXT;
            case "ROUTING_INFORMATION" -> ROUTING_INFORMATION;
            case "ACKNOWLEDGE" -> ACKNOWLEDGE;
            case "NOT_ACKNOWLEDGE" -> NOT_ACKNOWLEDGE;
            default -> UNKNOWN;
        };
    }

    public static MessageType fromByte(byte b) {
        return switch (b) {
            case 1 -> TEXT;
            case 2 -> ROUTING_INFORMATION;
            case 3 -> ACKNOWLEDGE;
            case 4 -> NOT_ACKNOWLEDGE;
            default -> UNKNOWN;
        };
    }
}
