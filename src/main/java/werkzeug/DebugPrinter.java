package werkzeug;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static werkzeug.DebugPrinter.DebugCategory.*;

public class DebugPrinter implements Runnable {
    // Enum für Debug-Kategorien
    public enum DebugCategory {
        STANDARD, MESSAGE, ROUTING, ACKNOWLEDGE, FORWARDING, NETWORK, SELECTOR, USER, ERROR, SYSTEM
    }

    // Standardmäßig deaktivierte Debug-Kategorien
    private static final EnumSet<DebugCategory> enabledCategories = EnumSet.noneOf(DebugCategory.class);
    private static PrintWriter logWriter;
    private static final DateTimeFormatter timestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static boolean isRunning = true;
    private static final BlockingQueue<String> logQueue = new LinkedBlockingQueue<>();


    static {
        try {
            // Clear the logfile at program start
            Files.deleteIfExists(Paths.get("debug.log"));
            logWriter = new PrintWriter(new BufferedWriter(new FileWriter("debug.log", true)));
            enableCategory(SYSTEM);
            DebugPrinter.debug(SYSTEM,"Logging enabled: SYSTEM");
            enableCategory(MESSAGE);
            DebugPrinter.debug(SYSTEM,"Logging enabled: MESSAGE");
            enableCategory(ACKNOWLEDGE);
            DebugPrinter.debug(SYSTEM,"Logging enabled: ACKNOWLEDGE");
            enableCategory(FORWARDING);
            DebugPrinter.debug(SYSTEM,"Logging enabled: FORWARDING");
            enableCategory(USER);
            DebugPrinter.debug(SYSTEM,"Logging enabled: USER");
            enableCategory(ERROR);
            DebugPrinter.debug(SYSTEM,"Logging enabled: ERROR");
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
            addToQueue("[DEBUG-" + category + "] " + message);
        }
    }

    public static void debug(DebugCategory category, String format, Object... args) {
        if (isDebugCategoryEnabled(category)) {
            addToQueue("[DEBUG-" + category + "] " + String.format(format, args));
        }
    }

    public static void debug(String message) {
        debug(DebugCategory.STANDARD, message);
    }

    public static void debug(String format, Object... args) {
        debug(DebugCategory.STANDARD, format, args);
    }

    private static void addToQueue(String message) {
        String timestamp = LocalDateTime.now().format(timestampFormatter);
        logQueue.offer("[" + timestamp + "] " + message);
    }


    private static void writeToLog(String message) {
        String timestamp = LocalDateTime.now().format(timestampFormatter);
        if (logWriter != null) {
            logWriter.println("[" + timestamp + "] " + message);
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

    @Override
    public void run() {
        while (isRunning) {
            try {
                String message = logQueue.take(); // Wait for a log message
                writeToLog(message);
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("DebugPrinter thread interrupted: " + e.getMessage());
            }
        }
        // Flush remaining logs before stopping
        logQueue.forEach(DebugPrinter::writeToLog);
    }

    public static void startThread() {
        Thread debugThread = new Thread(new DebugPrinter());
        debugThread.setDaemon(true);
        debugThread.start();
    }
}
