package werkzeug;

import com.fasterxml.jackson.databind.ser.std.InetAddressSerializer;
import lombok.Setter;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class IpProvider {

    /**
     *  Setzt die IP-Adresse manuell.
     */
    // Globale Variable zur Speicherung der IP-Adresse
    @Setter
    private static long ipAddress;

    /**
     * Initialisiert die IP-Adresse. Diese Methode sollte beim Systemstart aufgerufen werden.
     * @throws UnknownHostException Wenn die IP-Adresse nicht ermittelt werden kann.
     */
    public static void initialize() throws UnknownHostException {
        ipAddress = InetAddressHelper.InetAddressToLong(InetAddress.getLocalHost());
    }

    /**
     * Gibt die gespeicherte IP-Adresse zurück.
     * @return Die gespeicherte IP-Adresse.
     */
    public static long getIpAddress() {
        if (ipAddress == 0) {
            ipAddress = getLoopbackAddress();
            System.out.println("IP-Adresse wurde nicht initialisiert, nutze Loopback");
        }
        return ipAddress;
    }

    public static long getLoopbackAddress() {
        return 2130706433;
    }
}
