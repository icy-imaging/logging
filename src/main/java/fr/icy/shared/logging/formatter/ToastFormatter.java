package fr.icy.shared.logging.formatter;

import org.jspecify.annotations.NonNull;

import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public final class ToastFormatter extends Formatter {
    @Override
    public @NonNull String format(final @NonNull LogRecord record) {
        final StringBuilder sb = new StringBuilder();
        sb.append(record.getMessage());

        /*if (record.getThrown() != null) {
            sb.append("<br/>").append("See console for details.");
        }*/

        return sb.toString();
    }
}
