package werkzeug;

import java.util.EnumSet;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;

import static werkzeug.DebugPrinter.DebugCategory.STANDARD;

public class DebugPrinter {
    // Enum für Debug-Kategorien
    public enum DebugCategory {
        STANDARD, TEXT, ROUTING, ACKNOWLEDGE, FORWARDING, NETWORK, SELECTOR, USER, ERROR
    }

    // Standardmäßig deaktivierte Debug-Kategorien
    private static final EnumSet<DebugCategory> enabledCategories = EnumSet.noneOf(DebugCategory.class);
    private static PrintWriter logWriter;

    static {
        try {
            // Clear the logfile at program start
            Files.deleteIfExists(Paths.get("debug.log"));
            logWriter = new PrintWriter(new BufferedWriter(new FileWriter("debug.log", true)));
        } catch (IOException e) {
            System.err.println("Failed to initialize log writer: " + e.getMessage());
        }
    }


    // Debug für alle Kategorien aktivieren
    public static void enableAll() {
        enabledCategories.addAll(EnumSet.allOf(DebugCategory.class));
    }

    // Debug für alle Kategorien deaktivieren
    public static void disableAll() {
        enabledCategories.clear();
    }

    public static void toggleCategory(DebugCategory category) {
        if (category == STANDARD) {
            if (areAllDebugCategoriesEnabled()) {
                disableAll();
            } else {
                enableAll();
            }
        } else {
            if (isDebugCategoryEnabled(category)) {
                disableCategory(category);
            } else {
                enableCategory(category);
            }
        }
    }

    // Debug für eine spezifische Kategorie aktivieren
    public static void enableCategory(DebugCategory category) {
        enabledCategories.add(category);
    }

    // Debug für eine spezifische Kategorie deaktivieren
    public static void disableCategory(DebugCategory category) {
        enabledCategories.remove(category);
    }

    public static String oppositeStateForCategory(DebugCategory category) {
        String stateString;

        if (category==STANDARD) {
            if (areAllDebugCategoriesEnabled()) {
                stateString = "disable";
            } else {
                stateString = "enable";
            }
        } else {
            if (isDebugCategoryEnabled(category)) {
                stateString = "disable";
            } else {
                stateString = "enable";
            }
        }
        return stateString;
    }

    // Prüfen, ob eine Kategorie aktiviert ist
    public static boolean isDebugCategoryEnabled(DebugCategory category) {
        return enabledCategories.contains(category);
    }

    // Prüfen, ob alle Kategorien aktiviert sind
    public static boolean areAllDebugCategoriesEnabled() {
        return enabledCategories.containsAll(EnumSet.allOf(DebugCategory.class));
    }

    public static void debug(DebugCategory category, String message) {
        if (isDebugCategoryEnabled(category)) {
            writeToLog("[DEBUG-" + category + "] " + message);
        }
    }

    public static void debug(DebugCategory category, String format, Object... args) {
        if (isDebugCategoryEnabled(category)) {
            writeToLog("[DEBUG-" + category + "] " + String.format(format, args));
        }
    }

    public static void debug(String message) {
        debug(DebugCategory.STANDARD, message);
    }

    public static void debug(String format, Object... args) {
        debug(DebugCategory.STANDARD, format, args);
    }

    private static void writeToLog(String message) {
        if (logWriter != null) {
            logWriter.println(message);
            logWriter.flush();
        } else {
            System.err.println("Logging failed: " + message);
        }
    }

    public static void closeLog() {
        if (logWriter != null) {
            logWriter.close();
        }
    }
}
