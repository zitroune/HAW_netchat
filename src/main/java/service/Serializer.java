package service;

import java.nio.ByteBuffer;

public class Serializer {
    public static byte[] byteToBytes(byte value) {
        return new byte[]{value};
    }

    public static byte bytesToByte(byte[] bytes) {
        return bytes[0];
    }

    public static byte[] shortToBytes(short value) {
        return ByteBuffer.allocate(2).putShort(value).array();
    }

    public static short bytesToShort(byte[] bytes) {
        return ByteBuffer.wrap(bytes).getShort();
    }

    public static byte[] intToBytes(int value) {
        return ByteBuffer.allocate(4).putInt(value).array();
    }

    public static int bytesToInt(byte[] bytes) {
        return ByteBuffer.wrap(bytes).getInt();
    }

    public static byte[] longToBytes(long value) {
        return ByteBuffer.allocate(8).putLong(value).array();
    }

    public static long bytesToLong(byte[] bytes) {
        return ByteBuffer.wrap(bytes).getLong();
    }

    public static byte[] longToIntBytes(long value) {
        return ByteBuffer.allocate(4).putInt((int) value).array();
    }

    public static long intBytesToLong(byte[] bytes) {
        return ByteBuffer.wrap(bytes).getInt() & 0xFFFFFFFFL;
    }


}
