package fr.icy.shared.logging.handler;

import fr.icy.shared.logging.AppLogRecord;

import java.util.logging.ErrorManager;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

/**
 * Console handler with:
 * - ANSI color support (delegated to ConsoleFormatter)
 * - Same-line overwrite mode for progress indicators
 * <p>
 * Same-line protocol:
 * \r\033[2K  →  move to start of line + erase it  →  write new content (no \n)
 * When a normal record follows a same-line record, the line is cleared first.
 */
@SuppressWarnings("UseOfSystemOutOrSystemErr")
public final class ColorConsoleHandler extends Handler {
    /**
     * Carriage-return + ANSI "erase entire line"
     */
    private static final String ERASE_LINE = "\r\u001B[2K";

    private volatile boolean lastWasSameLine = false;

    @Override
    public synchronized void publish(final LogRecord record) {
        if (record == null || !isLoggable(record)) return;
        try {
            final boolean sameLine = record instanceof AppLogRecord && ((AppLogRecord) record).isSameLine();

            final String content = getFormatter().format(record);

            if (sameLine) {
                System.out.print(ERASE_LINE + content);
                System.out.flush();
                lastWasSameLine = true;
            }
            else {
                if (lastWasSameLine) System.out.print(ERASE_LINE);
                System.out.println(content);
                System.out.flush();
                lastWasSameLine = false;
            }
        }
        catch (final Exception ex) {
            reportError(null, ex, ErrorManager.WRITE_FAILURE);
        }
    }

    /**
     * Call this to cleanly end a same-line sequence without printing anything new.
     */
    public synchronized void endSameLine() {
        if (lastWasSameLine) {
            System.out.print(ERASE_LINE);
            System.out.flush();
            lastWasSameLine = false;
        }
    }

    @Override
    public void flush() {
        System.out.flush();
    }

    @Override
    public synchronized void close() throws SecurityException {
        if (lastWasSameLine) {
            System.out.println();
            System.out.flush();
        }
    }
}
