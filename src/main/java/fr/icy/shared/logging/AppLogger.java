package fr.icy.shared.logging;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Thin, type-safe wrapper around java.util.logging.Logger.
 * <p>
 * Plugins that do not depend on this class can still use
 * Logger.getLogger("...") directly and will go through the same handlers.
 */
public class AppLogger {
    private final Logger logger;

    @Contract(pure = true)
    AppLogger(final Logger logger) {
        this.logger = logger;
    }

    public void info(final String msg) {
        log(Level.INFO, msg);
    }

    public void warning(final String msg) {
        log(Level.WARNING, msg);
    }

    public void severe(final String msg) {
        log(Level.SEVERE, msg);
    }

    public void config(final String msg) {
        log(Level.CONFIG, msg);
    }

    public void fine(final String msg) {
        log(Level.FINE, msg);
    }

    public void finer(final String msg) {
        log(Level.FINER, msg);
    }

    public void finest(final String msg) {
        log(Level.FINEST, msg);
    }

    public void info(final String fmt, final Object... a) {
        info(String.format(fmt, a));
    }

    public void warning(final String fmt, final Object... a) {
        warning(String.format(fmt, a));
    }

    public void severe(final String fmt, final Object... a) {
        severe(String.format(fmt, a));
    }

    public void severe(final String msg, final Throwable t) {
        logThrown(Level.SEVERE, msg, t);
    }

    public void warning(final String msg, final Throwable t) {
        logThrown(Level.WARNING, msg, t);
    }

    public void info(final String msg, final Throwable t) {
        logThrown(Level.INFO, msg, t);
    }

    public void info(final String msg, final AnsiColor color) {
        if (!logger.isLoggable(Level.INFO)) return;
        final AppLogRecord r = buildRecord(Level.INFO, msg);
        r.setCustomColor(color);
        logger.log(r);
    }

    /**
     * Overwrites the current terminal line. Ignored silently by the GUI panel.
     */
    public void progress(final String msg) {
        sameLine(Level.INFO, msg);
    }

    public void progress(final String fmt, final Object... a) {
        sameLine(Level.INFO, String.format(fmt, a));
    }

    public boolean isLoggable(final Level l) {
        return logger.isLoggable(l);
    }

    public void setLevel(final Level l) {
        logger.setLevel(l);
    }

    public Level getLevel() {
        return logger.getLevel();
    }

    public String getName() {
        return logger.getName();
    }

    /**
     * Exposes the underlying JUL Logger for plugins that need it directly.
     */
    public Logger getJULLogger() {
        return logger;
    }

    private void log(final Level level, final String msg) {
        if (!logger.isLoggable(level)) return;
        logger.log(buildRecord(level, msg));
    }

    private void logThrown(final Level level, final String msg, final Throwable t) {
        if (!logger.isLoggable(level)) return;
        final AppLogRecord r = buildRecord(level, msg);
        r.setThrown(t);
        logger.log(r);
    }

    private void sameLine(final Level level, final String msg) {
        if (!logger.isLoggable(level)) return;
        final AppLogRecord r = buildRecord(level, msg);
        r.setSameLine(true);
        logger.log(r);
    }

    private @NonNull AppLogRecord buildRecord(final Level level, final String msg) {
        final AppLogRecord r = new AppLogRecord(level, msg);
        r.setLoggerName(logger.getName());
        final StackTraceElement caller = findCaller();
        if (caller != null) {
            r.setSourceClassName(caller.getClassName());
            r.setSourceMethodName(caller.getMethodName());
        }
        return r;
    }

    /**
     * Walks the stack to find the first frame outside AppLogger,
     * so the log record carries the real call-site.
     */
    private static @Nullable StackTraceElement findCaller() {
        final StackTraceElement[] stack = new Throwable().getStackTrace();
        boolean inLogger = false;
        for (final StackTraceElement e : stack) {
            if (!inLogger) {
                if (e.getClassName().equals(AppLogger.class.getName())) inLogger = true;
            }
            else {
                if (!e.getClassName().equals(AppLogger.class.getName())) return e;
            }
        }
        return null;
    }
}
