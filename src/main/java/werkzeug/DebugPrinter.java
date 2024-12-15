package werkzeug;

public class DebugPrinter {
    private static boolean debugEnabled = false; // Standardmäßig deaktiviert

    public static void enableDebug() {
        debugEnabled = true;
    }

    public static void disableDebug() {
        debugEnabled = false;
    }

    public static void debug(String message) {
        if (debugEnabled) {
            System.out.println("[DEBUG] " + message);
        }
    }

    public static void debug(String format, Object... args) {
        if (debugEnabled) {
            System.out.println("[DEBUG] " + String.format(format, args));
        }
    }
}
