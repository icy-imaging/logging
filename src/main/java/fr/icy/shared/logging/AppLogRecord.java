package fr.icy.shared.logging;

import java.util.logging.Level;
import java.util.logging.LogRecord;

/**
 * Extends LogRecord to carry extra metadata:
 * same-line flag and optional custom ANSI color.
 */
public class AppLogRecord extends LogRecord {
    private boolean sameLine;
    private AnsiColor customColor;

    public AppLogRecord(final Level level, final String msg) {
        super(level, msg);
    }

    /**
     * If true, the handler will overwrite the current console line
     */
    public boolean isSameLine() {
        return sameLine;
    }

    public void setSameLine(boolean v) {
        this.sameLine = v;
    }

    public AnsiColor getCustomColor() {
        return customColor;
    }

    public void setCustomColor(AnsiColor c) {
        this.customColor = c;
    }
}
