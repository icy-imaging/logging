package fr.icy.shared.logging;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.logging.Level;

/**
 * Immutable configuration object. Build with {@link LogConfig#builder()}.
 */
public final class LogConfig {
    private final Level globalLevel;
    private final boolean consoleEnabled;
    private final @Nullable String consolePattern;
    private final Level consoleLevel;
    private final boolean fileEnabled;
    private final String logFilePattern;
    private final Level fileLevel;
    private final long maxFileBytes;
    private final int fileCount;
    //private final ConsolePanel guiPanel;
    //private final Level guiLevel;

    //private final NotificationOverlay notificationOverlay; // null = disabled
    //private final Level notifyLevel; // default: SEVERE

    @Contract(pure = true)
    private LogConfig(final @NonNull Builder b) {
        this.globalLevel = b.globalLevel;
        this.consoleEnabled = b.consoleEnabled;
        this.consolePattern = b.consolePattern;
        this.consoleLevel = b.consoleLevel;
        this.fileEnabled = b.fileEnabled;
        this.logFilePattern = b.logFilePattern;
        this.fileLevel = b.fileLevel;
        this.maxFileBytes = b.maxFileBytes;
        this.fileCount = b.fileCount;
        //this.guiPanel = b.guiPanel;
        //this.guiLevel = b.guiLevel;
        //this.notificationOverlay = b.notificationOverlay;
        //this.notifyLevel = b.notifyLevel;
    }

    @Contract(pure = true)
    public Level getGlobalLevel() {
        return globalLevel;
    }

    @Contract(pure = true)
    public boolean isConsoleEnabled() {
        return consoleEnabled;
    }

    @Contract(pure = true)
    public @Nullable String getConsolePattern() {
        return consolePattern;
    }

    @Contract(pure = true)
    public Level getConsoleLevel() {
        return consoleLevel;
    }

    @Contract(pure = true)
    public boolean isFileEnabled() {
        return fileEnabled;
    }

    @Contract(pure = true)
    public String getLogFilePattern() {
        return logFilePattern;
    }

    @Contract(pure = true)
    public Level getFileLevel() {
        return fileLevel;
    }

    @Contract(pure = true)
    public long getMaxFileBytes() {
        return maxFileBytes;
    }

    @Contract(pure = true)
    public int getFileCount() {
        return fileCount;
    }

    /*@Contract(pure = true)
    public ConsolePanel getGuiPanel() {
        return guiPanel;
    }*/

    /*@Contract(pure = true)
    public Level getGuiLevel() {
        return guiLevel;
    }*/

    /*@Contract(pure = true)
    public NotificationOverlay getNotificationOverlay() {
        return notificationOverlay;
    }*/

    /*@Contract(pure = true)
    public Level getNotifyLevel() {
        return notifyLevel;
    }*/

    @Contract(" -> new")
    public static @NonNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Level globalLevel = Level.ALL;
        private boolean consoleEnabled = true;
        private String consolePattern = null;
        private Level consoleLevel = Level.ALL;
        private boolean fileEnabled = false;
        private String logFilePattern = null;
        private Level fileLevel = Level.ALL;
        private long maxFileBytes = 10 * 1024 * 1024; // 10 MB
        private int fileCount = 5;
        //private ConsolePanel guiPanel = null;
        //private Level guiLevel = Level.INFO;

        //private NotificationOverlay notificationOverlay = null;
        //private Level notifyLevel = Level.SEVERE;

        @Contract(value = "_ -> this", mutates = "this")
        public Builder globalLevel(final @NonNull Level l) {
            globalLevel = l;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder consoleEnabled(final boolean v) {
            consoleEnabled = v;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder consolePattern(final @Nullable String v) {
            consolePattern = v;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder consoleLevel(final @NonNull Level l) {
            consoleLevel = l;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder fileLevel(final @NonNull Level l) {
            fileLevel = l;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder maxFileBytes(final long bytes) {
            maxFileBytes = bytes;
            return this;
        }

        @Contract(value = "_ -> this", mutates = "this")
        public Builder fileCount(final int count) {
            fileCount = count;
            return this;
        }

        /*@Contract(value = "_ -> this", mutates = "this")
        public Builder guiPanel(final @Nullable ConsolePanel p) {
            guiPanel = p;
            return this;
        }*/

        /*@Contract(value = "_ -> this", mutates = "this")
        public Builder guiLevel(final @NonNull Level l) {
            guiLevel = l;
            return this;
        }*/

        /**
         * Enables file logging. The pattern supports:
         * %g → generation number (e.g. "logs/app%g.log" → app0.log, app1.log …)
         * %u → unique conflict-resolution number
         */
        @Contract(value = "_ -> this", mutates = "this")
        public Builder logFile(final String pattern) {
            fileEnabled = true;
            logFilePattern = pattern;
            return this;
        }

        /*@Contract(value = "_ -> this", mutates = "this")
        public Builder notificationOverlay(final NotificationOverlay o) {
            notificationOverlay = o;
            return this;
        }*/

        /*@Contract(value = "_ -> this", mutates = "this")
        public Builder notifyLevel(final Level l) {
            notifyLevel = l;
            return this;
        }*/

        @Contract(" -> new")
        public @NonNull LogConfig build() {
            if (fileEnabled && (logFilePattern == null || logFilePattern.isBlank()))
                throw new IllegalStateException("logFile pattern must be set when file logging is enabled");
            return new LogConfig(this);
        }
    }
}
