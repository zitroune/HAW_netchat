package werkzeug;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressHelper {
    /**
     * Converts a long value representing an IPv4 address to an InetAddress.
     *
     * @param ip the long value representing the IPv4 address.
     * @return the InetAddress corresponding to the given IP.
     */
    public static InetAddress longToInetAddress(long ip) {
        byte[] bytes = new byte[4];
        for (int i = 3; i >= 0; i--) {
            bytes[i] = (byte) (ip & 0xFF);
            ip >>= 8;
        }
        try {
            return InetAddress.getByAddress(bytes);
        } catch (UnknownHostException e) {
            System.err.println("Unable to convert " + ip + " to InetAddress");
            return null;
        }
    }

    public static long  InetAddressToLong(InetAddress ip) {
        byte[] addressBytes = ip.getAddress();

        // IPv4 hat 4 Bytes
        if (addressBytes.length == 4) {
            long result = 0;
            for (byte b : addressBytes) {
                result = (result << 8) | (b & 0xFF); // Bytes zu Long zusammenfügen
            }
            return result;
        } else {
            throw new IllegalArgumentException("Nur IPv4-Adressen werden unterstützt.");
        }
    }
}
