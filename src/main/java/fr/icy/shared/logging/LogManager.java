package fr.icy.shared.logging;

import fr.icy.shared.logging.formatter.ConsoleFormatter;
import fr.icy.shared.logging.formatter.FileFormatter;
import fr.icy.shared.logging.gui.NotificationOverlay;
import fr.icy.shared.logging.handler.ColorConsoleHandler;
import fr.icy.shared.logging.handler.GUIConsoleHandler;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.*;

/**
 * Central entry-point. Call {@link #init(LogConfig)} once at startup.
 *
 * <pre>{@code
 * LogManager.init(LogConfig.builder()
 *     .logFile("logs/app%g.log")
 *     .guiPanel(consolePanel)
 *     .consoleColor(true)
 *     .build());
 *
 * AppLogger log = LogManager.getLogger(MyClass.class);
 * }</pre>
 */
public final class LogManager {
    private static volatile LogManager INSTANCE;

    private final ConcurrentHashMap<String, AppLogger> cache = new ConcurrentHashMap<>();
    private ColorConsoleHandler consoleHandler;
    private FileHandler fileHandler;
    private GUIConsoleHandler guiHandler;

    private LogManager() {
        //
    }

    public static synchronized void init(final LogConfig config) throws IOException {
        if (INSTANCE != null)
            return;
            //shutdown(); // allow re-initialisation (useful for tests)
        final LogManager mgr = new LogManager();
        mgr.configure(config);
        INSTANCE = mgr;
    }

    private void configure(final LogConfig config) throws IOException {
        final Logger root = Logger.getLogger("");

        // Remove JUL's default handler (prints to stderr without our formatting)
        for (final Handler h : root.getHandlers()) root.removeHandler(h);
        root.setLevel(config.getGlobalLevel());

        if (config.isConsoleEnabled()) {
            consoleHandler = new ColorConsoleHandler();
            consoleHandler.setLevel(config.getConsoleLevel());
            consoleHandler.setFormatter(new ConsoleFormatter(config.getConsolePattern()));
            root.addHandler(consoleHandler);
        }

        if (config.isFileEnabled()) {
            fileHandler = new FileHandler(
                    config.getLogFilePattern(),
                    config.getMaxFileBytes(),
                    config.getFileCount(),
                    true // append mode
            );
            fileHandler.setLevel(config.getFileLevel());
            fileHandler.setFormatter(new FileFormatter(null));
            root.addHandler(fileHandler);
        }

        /*if (config.getGuiPanel() != null) {
            guiHandler = new GUIConsoleHandler(config.getGuiPanel());
            guiHandler.setLevel(config.getGuiLevel());
            root.addHandler(guiHandler);

            // Wire toast notifications
            final NotificationOverlay overlay = config.getNotificationOverlay();
            final Level threshold = config.getNotifyLevel();

            if (overlay != null) {
                guiHandler.addListener(record -> {
                    if (record.getLevel().intValue() >= threshold.intValue()) {
                        // Strip ANSI codes — the overlay is Swing, not a terminal
                        final String msg = AnsiColor.strip(resolveMessage(record));
                        overlay.show(record.getLevel(), msg);
                    }
                });
            }
        }*/
    }

    public static AppLogger getLogger(final String name) {
        return instance().cache.computeIfAbsent(name, n -> new AppLogger(Logger.getLogger(n)));
    }

    public static AppLogger getLogger(final @NonNull Class<?> clazz) {
        return getLogger(clazz.getName());
    }

    public static void addHandler(final @NonNull Handler handler, final @NonNull Formatter formatter, final @NonNull Level level, final @Nullable Filter filter) {
        handler.setFormatter(formatter);
        handler.setLevel(level);
        handler.setFilter(filter);

        final Logger root = Logger.getLogger("");
        root.addHandler(handler);
    }

    public static void shutdown() {
        final LogManager mgr = INSTANCE;
        INSTANCE = null;
        if (mgr == null) return;
        if (mgr.consoleHandler != null) mgr.consoleHandler.close();
        if (mgr.fileHandler != null) mgr.fileHandler.close();
    }

    public static ColorConsoleHandler getConsoleHandler() {
        return instance().consoleHandler;
    }

    private static @NonNull LogManager instance() {
        final LogManager mgr = INSTANCE;
        if (mgr == null)
            throw new IllegalStateException("LogManager not initialised — call LogManager.init() first.");
        return mgr;
    }

    private static @NonNull String resolveMessage(final @NonNull LogRecord record) {
        final String msg = record.getMessage();
        if (msg == null) return "";
        final Object[] p = record.getParameters();
        if (p != null && p.length > 0) {
            try {
                return java.text.MessageFormat.format(msg, p);
            }
            catch (final Exception ignored) {
            }
        }
        return msg;
    }
}
