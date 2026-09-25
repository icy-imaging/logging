package fr.icy.shared.logging.formatter;

import fr.icy.shared.logging.AnsiColor;
import fr.icy.shared.logging.AnsiEscapeCode;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Formats log records for the terminal.
 * Output example: [10:25:33] [INFO   ] [c.y.MyClass] Message
 * Does NOT add a trailing newline — that is the handler's responsibility.
 */
public final class ConsoleFormatter extends Formatter {
    private static final @NonNull String DEFAULT_PATTERN = "%date{HH:mm:ss} [%level] %class - %msg";

    private final @NonNull String pattern;

    public ConsoleFormatter() {
        pattern = DEFAULT_PATTERN;
    }

    public ConsoleFormatter(final @Nullable String pattern) {
        this.pattern = Objects.requireNonNullElse(pattern, DEFAULT_PATTERN);
    }

    @Override
    public @NonNull String format(final @NonNull LogRecord record) {
        String log = pattern;
        if (pattern.contains("%date")) {
            final Pattern p = Pattern.compile("%date\\{([\\w: ._,;/-]*)}");
            final Matcher m = p.matcher(pattern);
            if (m.find()) {
                final String datePattern = m.group(1);
                final DateTimeFormatter dtf = DateTimeFormatter.ofPattern(datePattern).withZone(ZoneId.systemDefault());
                log = log.replace("%date{" + datePattern + "}", dtf.format(Instant.ofEpochMilli(record.getMillis())));
            }
            else {
                final String datePattern = "HH:mm:ss";
                final DateTimeFormatter dtf = DateTimeFormatter.ofPattern(datePattern).withZone(ZoneId.systemDefault());
                log = log.replace("%date", dtf.format(Instant.ofEpochMilli(record.getMillis())));
            }
        }

        if (pattern.contains("%level")) {
            final AnsiColor levelColor = levelColor(record.getLevel());
            final StringBuilder sb = new StringBuilder();
            sb.append(levelColor);
            if (record.getLevel().intValue() > Level.SEVERE.intValue())
                sb.append(AnsiEscapeCode.BLINK);
            sb.append(String.format("%-7s", record.getLevel().getName())).append(AnsiEscapeCode.RESET);
            log = log.replace("%level", sb.toString());
        }

        if (pattern.contains("%thread")) {
            log = log.replace("%thread", Thread.currentThread().getName());
        }

        if (pattern.contains("%class")) {
            if (record.getLoggerName() != null)
                log = log.replace("%class", record.getLoggerName());
            else
                log = log.replace("%class", "root");
        }

        if (pattern.contains("%msg")) {
            if (record.getLevel().intValue() >= Level.SEVERE.intValue()) {
                final AnsiColor msgColor = levelColor(record.getLevel());
                log = log.replace("%msg", msgColor + record.getMessage() + AnsiColor.DEFAULT);
            }
            else {
                log = log.replace("%msg", record.getMessage());
            }
        }

        // Append stack trace if a Throwable is attached
        if (record.getThrown() != null) {
            final StringWriter sw = new StringWriter();
            record.getThrown().printStackTrace(new PrintWriter(sw));
            log += "\n" + AnsiColor.RED + sw + AnsiColor.DEFAULT;
        }

        return log;
    }

    private @NonNull AnsiColor levelColor(final @NonNull Level l) {
        final int v = l.intValue();
        if (v >= Level.SEVERE.intValue()) return AnsiColor.RED;
        if (v >= Level.WARNING.intValue()) return AnsiColor.YELLOW;
        if (v >= Level.INFO.intValue()) return AnsiColor.BLUE;
        if (v >= Level.CONFIG.intValue()) return AnsiColor.CYAN;
        return AnsiColor.BRIGHT_BLACK;
    }
}
