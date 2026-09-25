package fr.icy.shared.logging.bridge.slf4j;

import fr.icy.shared.logging.CustomLevel;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.slf4j.Marker;
import org.slf4j.event.Level;
import org.slf4j.helpers.AbstractLogger;
import org.slf4j.helpers.MessageFormatter;

import java.util.logging.Logger;

public final class SLF4JLoggerAdapter extends AbstractLogger {
    private final Logger delegate;

    public SLF4JLoggerAdapter(final @NonNull Logger delegate) {
        this.delegate = delegate;
        this.name = delegate.getName();
    }

    @Override
    public boolean isTraceEnabled() {
        return delegate.isLoggable(java.util.logging.Level.FINE);
    }

    @Override
    public boolean isTraceEnabled(final Marker marker) {
        return isTraceEnabled();
    }

    @Override
    public boolean isDebugEnabled() {
        return delegate.isLoggable(java.util.logging.Level.CONFIG);
    }

    @Override
    public boolean isDebugEnabled(final Marker marker) {
        return isDebugEnabled();
    }

    @Override
    public boolean isInfoEnabled() {
        return delegate.isLoggable(java.util.logging.Level.INFO);
    }

    @Override
    public boolean isInfoEnabled(final Marker marker) {
        return isInfoEnabled();
    }

    @Override
    public boolean isWarnEnabled() {
        return delegate.isLoggable(java.util.logging.Level.WARNING);
    }

    @Override
    public boolean isWarnEnabled(final Marker marker) {
        return isWarnEnabled();
    }

    @Override
    public boolean isErrorEnabled() {
        return delegate.isLoggable(java.util.logging.Level.SEVERE);
    }

    @Override
    public boolean isErrorEnabled(final Marker marker) {
        return isErrorEnabled();
    }

    @Contract(pure = true)
    @Override
    protected @NonNull String getFullyQualifiedCallerName() {
        return SLF4JLoggerAdapter.class.getName();
    }

    @Override
    protected void handleNormalizedLoggingCall(final Level slf4jLevel, final Marker marker, final String messagePattern, final Object[] args, final Throwable throwable) {
        final java.util.logging.Level level = toLogLevel(slf4jLevel);
        if (!delegate.isLoggable(level)) return;

        final String message = (args != null && args.length > 0)
                ? MessageFormatter.basicArrayFormat(messagePattern, args)
                : messagePattern;

        delegate.log(level, message, throwable);
    }

    @Contract(pure = true)
    private static java.util.logging.Level toLogLevel(final @NonNull Level level) {
        return switch (level) {
            case TRACE -> CustomLevel.FINE;
            case DEBUG -> CustomLevel.CONFIG;
            case INFO -> CustomLevel.INFO;
            case WARN -> CustomLevel.WARNING;
            case ERROR -> CustomLevel.SEVERE;
        };
    }
}
