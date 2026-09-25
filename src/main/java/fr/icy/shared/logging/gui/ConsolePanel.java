package fr.icy.shared.logging.gui;

import org.jetbrains.annotations.Contract;

import javax.swing.*;
import java.util.logging.LogRecord;

/**
 * Swing panel that renders log records with styled, coloured text.
 */
public abstract class ConsolePanel extends JPanel {
    protected boolean autoScroll = true;
    protected int maxLines = 2_000;
    protected int lineCount = 0;

    /**
     * Appends a JUL LogRecord. Safe to call from any thread.
     */
    public abstract void appendRecord(final LogRecord record);

    public abstract void clear();

    @Contract(mutates = "this")
    public final void setAutoScroll(final boolean v) {
        autoScroll = v;
    }

    @Contract(pure = true)
    public final boolean isAutoScroll() {
        return autoScroll;
    }

    @Contract(mutates = "this")
    public final void setMaxLines(final int max) {
        maxLines = max;
    }

    @Contract(pure = true)
    public final int getMaxLines() {
        return maxLines;
    }

    @Contract(pure = true)
    public final int getLineCount() {
        return lineCount;
    }
}
