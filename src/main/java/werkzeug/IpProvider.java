package werkzeug;
import java.net.*;
import java.util.Enumeration;
import com.fasterxml.jackson.databind.ser.std.InetAddressSerializer;
import lombok.Setter;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static werkzeug.DebugPrinter.DebugCategory.ERROR;
import static werkzeug.DebugPrinter.DebugCategory.NETWORK;

public class IpProvider {

    /**
     *  Setzt die IP-Adresse manuell.
     */
    // Globale Variable zur Speicherung der IP-Adresse
    @Setter
    private static long ipAddress;

    private static void getNonLoopbackIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isLoopback() && ni.isUp()) {
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress addr = addresses.nextElement();
                        if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                            String ip = addr.getHostAddress();
                            // Prüfe, ob die IP mit "10." beginnt
                            if (ip.startsWith("10.")) {
                                DebugPrinter.debug(NETWORK, "Found 10er IP-Adresse: " + ip);
                                ipAddress = InetAddressHelper.InetAddressToLong(addr);
                                return; // 10er IP gefunden, beenden
                            }
                        }
                    }
                }
            }
            DebugPrinter.debug(NETWORK, "No 10er IP-Adresse found.");
        } catch (SocketException e) {
            e.printStackTrace();
            DebugPrinter.debug(ERROR, "Error while trying to find Non Loopback IP in NetworkInterface");
        }
    }

    /**
     * Initialisiert die IP-Adresse. Diese Methode sollte beim Systemstart aufgerufen werden.
     * @throws UnknownHostException Wenn die IP-Adresse nicht ermittelt werden kann.
     */
    public static void initialize() throws UnknownHostException {
        getNonLoopbackIP();
        //ipAddress = InetAddressHelper.InetAddressToLong(InetAddress.getLocalHost());
    }

    /**
     * Gibt die gespeicherte IP-Adresse zurück.
     * @return Die gespeicherte IP-Adresse.
     */
    public static long getIpAddress() {
        if (ipAddress == 0) {
            ipAddress = getLoopbackAddress();
            DebugPrinter.debug(NETWORK, "IP-Adresse wurde nicht initialisiert, nutze Loopback");
        }
        return ipAddress;
    }

    public static long getLoopbackAddress() {
        return 2130706433;
    }
}
