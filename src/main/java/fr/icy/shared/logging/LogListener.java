package fr.icy.shared.logging;

import java.util.logging.LogRecord;

@FunctionalInterface
public interface LogListener {
    void onRecord(LogRecord record);
}
