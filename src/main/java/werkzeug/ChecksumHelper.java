package werkzeug;

import java.util.zip.CRC32;
import java.util.zip.Checksum;

public class ChecksumHelper {

    /**
     * Berechnet die CRC32-Checksumme für einen gegebenen String.
     *
     * @param input Der Eingabestring.
     * @return Die berechnete CRC32-Checksumme als long.
     */
    public static long computeChecksum(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input darf nicht null sein.");
        }

        // Konvertiere den String in Bytes
        byte[] bytes = input.getBytes();

        // Berechne die Checksumme
        return computeChecksum(bytes);
    }

    /**
     * Berechnet die CRC32-Checksumme für ein gegebenes Byte-Array.
     *
     * @param data Die Eingabedaten als Byte-Array.
     * @return Die berechnete CRC32-Checksumme als long.
     */
    public static long computeChecksum(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Daten dürfen nicht null sein.");
        }

        Checksum checksum = new CRC32();
        checksum.update(data, 0, data.length);
        return checksum.getValue();
    }

    /**
     * Überprüft, ob die CRC32-Checksumme eines Byte-Arrays mit einer erwarteten Checksumme übereinstimmt.
     *
     * @param data            Die Eingabedaten als Byte-Array.
     * @param expectedChecksum Die erwartete CRC32-Checksumme.
     * @return true, wenn die berechnete Checksumme mit der erwarteten übereinstimmt, false sonst.
     */
    public static boolean verifyChecksum(byte[] data, long expectedChecksum) {
        long computedChecksum = computeChecksum(data);
        return computedChecksum == expectedChecksum;
    }
}
