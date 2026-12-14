package fr.icy.shared.logging.handler;

import fr.icy.shared.logging.AppLogRecord;
import fr.icy.shared.logging.LogListener;
import fr.icy.shared.logging.gui.ConsolePanel;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.ErrorManager;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

public final class GUIConsoleHandler extends Handler {
    private final ConsolePanel panel;
    private final List<LogListener> listeners = new CopyOnWriteArrayList<>();

    public GUIConsoleHandler(final ConsolePanel panel) {
        this.panel = panel;
    }

    public void addListener(final LogListener l) {
        listeners.add(l);
    }

    public void removeListener(final LogListener l) {
        listeners.remove(l);
    }

    @Override
    public void publish(final LogRecord record) {
        if (record == null || !isLoggable(record)) return;
        if (record instanceof AppLogRecord && ((AppLogRecord) record).isSameLine()) return;
        try {
            panel.appendRecord(record);
            listeners.forEach(l -> l.onRecord(record));   // fire listeners
        }
        catch (final Exception ex) {
            reportError(null, ex, ErrorManager.WRITE_FAILURE);
        }
    }

    @Override
    public void flush() {
        panel.clear();
    }

    @Override
    public void close() throws SecurityException {
    }
}
