package fr.icy.shared.logging.formatter;

import fr.icy.shared.logging.AnsiColor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Plain-text formatter for log files (no ANSI codes).
 */
public final class FileFormatter extends Formatter {
    private static final @NonNull String DEFAULT_PATTERN = "%date{yyyy-MM-dd HH:mm:ss.SSS} [%level] {%thread} %class - %msg";

    private final @NonNull String pattern;

    public FileFormatter(final @Nullable String pattern) {
        this.pattern = Objects.requireNonNullElse(pattern, DEFAULT_PATTERN);
    }

    @Override
    public String format(final @NonNull LogRecord record) {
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
                final String datePattern = "yyyy-MM-dd HH:mm:ss.SSS";
                final DateTimeFormatter dtf = DateTimeFormatter.ofPattern(datePattern).withZone(ZoneId.systemDefault());
                log = log.replace("%date", dtf.format(Instant.ofEpochMilli(record.getMillis())));
            }
        }

        if (pattern.contains("%level")) {
            log = log.replace("%level", String.format("%-7s", record.getLevel().getName()));
        }

        if (pattern.contains("%thread")) {
            log = log.replace("%thread", Thread.currentThread().getName());
        }

        if (pattern.contains("%class")) {
            final String name = record.getLoggerName() != null ? record.getLoggerName() : "root";
            log = log.replace("%class", name);
        }

        if (pattern.contains("%msg")) {
            log = log.replace("%msg", AnsiColor.strip(record.getMessage()));
        }

        log += System.lineSeparator();

        // Append stack trace if a Throwable is attached
        if (record.getThrown() != null) {
            final StringWriter sw = new StringWriter();
            record.getThrown().printStackTrace(new PrintWriter(sw));
            log += sw + System.lineSeparator();
        }

        return log;
    }
}
