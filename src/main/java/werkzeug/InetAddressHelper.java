package werkzeug;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressHelper {
    /**
     * Converts a long value representing an IPv4 address to an InetAddress.
     *
     * @param ip the long value representing the IPv4 address.
     * @return the InetAddress corresponding to the given IP.
     * @throws UnknownHostException if the byte array is not a valid IP address.
     */
    public static InetAddress longToInetAddress(long ip) throws UnknownHostException {
        byte[] bytes = new byte[4];
        for (int i = 3; i >= 0; i--) {
            bytes[i] = (byte) (ip & 0xFF);
            ip >>= 8;
        }
        return InetAddress.getByAddress(bytes);
    }
}
