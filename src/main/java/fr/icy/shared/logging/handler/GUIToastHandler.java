package fr.icy.shared.logging.handler;

import fr.icy.shared.logging.LogListener;
import fr.icy.shared.logging.gui.NotificationOverlay;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

public final class GUIToastHandler extends Handler {
    private final NotificationOverlay overlay;
    private final List<LogListener> listeners = new CopyOnWriteArrayList<>();

    public GUIToastHandler(final NotificationOverlay panel) {
        this.overlay = panel;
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
        final String message;
        if (getFormatter() != null)
            message = getFormatter().format(record);
        else
            message = record.getMessage();

        overlay.show(record.getLevel(), message, record.getThrown() != null);
        listeners.forEach(l -> l.onRecord(record));
    }

    @Override
    public void flush() {
        //
    }

    @Override
    public void close() {
        //
    }
}
