package me.oscaranaya.legalrecordsmanager.utils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLogger {
    // Standard HIPAA practice: Save logs to a hidden or system folder
    // For now, it will save to the same folder as your app
    private static final String LOG_FILE = "system_audit.log";
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String username, String action, String details) {
        String timestamp = dtf.format(LocalDateTime.now());
        String logEntry = String.format("[%s] [USER: %s] [ACTION: %s] [DETAILS: %s]%n",
                timestamp, username, action, details);

        // 'true' means append to the file rather than overwriting it
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(logEntry);
        } catch (IOException e) {
            System.err.println("Audit Log Error: " + e.getMessage());
        }
    }
}
