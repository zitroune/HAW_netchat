package fachwert.message;

import com.fasterxml.jackson.annotation.JsonValue;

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
            case 0 -> TEXT;
            case 1 -> ROUTING_INFORMATION;
            case 2 -> ACKNOWLEDGE;
            case 3 -> NOT_ACKNOWLEDGE;
            default -> UNKNOWN;
        };
    }

    @JsonValue
    public byte toByte() {
        return switch (this) {
            case TEXT -> 0;
            case ROUTING_INFORMATION -> 1;
            case ACKNOWLEDGE -> 2;
            case NOT_ACKNOWLEDGE -> 3;
            case UNKNOWN -> 4;
        };
    }
}
