package fr.icy.shared.logging.gui;

import com.formdev.flatlaf.fonts.jetbrains_mono.FlatJetBrainsMonoFont;
import fr.icy.shared.logging.AnsiColor;
import fr.icy.shared.logging.LogUtil;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.text.MessageFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;

public final class ConsolePanelImpl extends ConsolePanel {
    private static final Color COLOR_RED = new Color(0xDD3333);
    private static final Color COLOR_GREEN = new Color(0x33CC33);
    private static final Color COLOR_BLUE = new Color(0x3333CC);
    private static final Color COLOR_ORANGE = new Color(0xFF9933);
    private static final Color COLOR_MAGENTA = new Color(0xCC33CC);
    private static final Color COLOR_CYAN = new Color(0x00AAAA);
    private static final Color COLOR_GRAY = new Color(0x777777);

    private static final String STYLE_SEVERE = "severe";
    private static final String STYLE_WARNING = "warning";
    private static final String STYLE_INFO = "info";
    private static final String STYLE_CONFIG = "config";
    private static final String STYLE_FINE = "fine";

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final JTextPane textPane;
    private final StyledDocument doc;

    public ConsolePanelImpl() {
        setLayout(new BorderLayout());

        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(resolveMonoFont(13));
        textPane.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        doc = textPane.getStyledDocument();
        initStyles();

        final JScrollPane scroll = new JScrollPane(textPane, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setPreferredSize(new Dimension(0, 300));
        scroll.setMinimumSize(new Dimension(0, 200));
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(buildToolbar(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void appendRecord(final LogRecord record) {
        SwingUtilities.invokeLater(() -> {
            if (lineCount >= maxLines) pruneLines(200);
            try {
                final String msgStyle = styleForLevel(record.getLevel());

                insert(TIME_FMT.format(Instant.ofEpochMilli(record.getMillis())), null);

                insert("[", null);
                insert(String.format("%-7s", record.getLevel().getName()), msgStyle);
                insert("] ", null);

                insert(record.getLoggerName() != null ? record.getLoggerName() : "root", null);
                insert(" - ", null);
                insert(AnsiColor.strip(resolveMessage(record)), record.getLevel().intValue() >= Level.SEVERE.intValue() ? STYLE_SEVERE : null);
                if (record.getThrown() != null)
                    insert("\n" + AnsiColor.strip(stackTraceOf(record.getThrown())), STYLE_SEVERE);
                insert("\n", null);
                lineCount++;
                if (autoScroll) textPane.setCaretPosition(doc.getLength());
            }
            catch (final BadLocationException ignored) {
                // Shouldn't happen, but just in case'
            }
        });
    }

    @Override
    public void clear() {
        SwingUtilities.invokeLater(() -> {
            try {
                doc.remove(0, doc.getLength());
                lineCount = 0;
            }
            catch (final BadLocationException ignored) {
            }
        });
    }

    @Contract(pure = true)
    public JTextPane getTextPane() {
        return textPane;
    }

    private void initStyles() {
        final Style base = StyleContext.getDefaultStyleContext().getStyle(StyleContext.DEFAULT_STYLE);
        addStyle(STYLE_SEVERE, COLOR_RED, true, base);
        addStyle(STYLE_WARNING, COLOR_ORANGE, false, base);
        addStyle(STYLE_INFO, COLOR_GREEN, false, base);
        addStyle(STYLE_CONFIG, COLOR_CYAN, false, base);
        addStyle(STYLE_FINE, COLOR_GRAY, false, base);
    }

    private void addStyle(final String name, final Color fg, final boolean bold, final Style parent) {
        final Style s = doc.addStyle(name, parent);
        StyleConstants.setForeground(s, fg);
        StyleConstants.setBold(s, bold);
    }

    private @NonNull String styleForLevel(final @NonNull Level l) {
        final int v = l.intValue();
        if (v >= Level.SEVERE.intValue()) return STYLE_SEVERE;
        if (v >= Level.WARNING.intValue()) return STYLE_WARNING;
        if (v >= Level.INFO.intValue()) return STYLE_INFO;
        if (v >= Level.CONFIG.intValue()) return STYLE_CONFIG;
        return STYLE_FINE;
    }

    private void insert(final String text, final @Nullable String styleName) throws BadLocationException {
        if (styleName != null) {
            final Style s = doc.getStyle(styleName);
            doc.insertString(doc.getLength(), text, s);
        }
        else
            doc.insertString(doc.getLength(), text, null);
    }

    private void pruneLines(final int count) {
        try {
            final Element root = doc.getDefaultRootElement();
            final int actual = Math.min(count, root.getElementCount() - 1);
            if (actual <= 0) return;
            final int end = root.getElement(actual - 1).getEndOffset();
            doc.remove(0, end);
            lineCount = Math.max(0, lineCount - actual);
        }
        catch (final BadLocationException ignored) {
        }
    }

    private @NonNull JPanel buildToolbar() {
        final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

        final JButton clearBtn = new JButton("Clear");
        clearBtn.setFocusPainted(false);
        clearBtn.setOpaque(true);
        clearBtn.addActionListener(e -> clear());
        bar.add(clearBtn);

        final JCheckBox scrollBox = new JCheckBox("Auto-scroll", true);
        scrollBox.addActionListener(e -> autoScroll = scrollBox.isSelected());
        bar.add(scrollBox);

        return bar;
    }

    private static @NonNull Font resolveMonoFont(final int size) {
        for (final String name : new String[]{FlatJetBrainsMonoFont.FAMILY}) {
            final Font f = new Font(name, Font.PLAIN, size);
            if (f.getFamily().equalsIgnoreCase(name)) return f;
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }

    private static @NonNull String resolveMessage(final @NonNull LogRecord r) {
        final String msg = r.getMessage();
        if (msg == null) return "";
        final Object[] params = r.getParameters();
        if (params != null && params.length > 0) {
            try {
                return MessageFormat.format(msg, params);
            }
            catch (final Exception ignored) {
            }
        }
        return msg;
    }

    private static @NonNull String stackTraceOf(final @NonNull Throwable t) {
        final StringBuilder sb = new StringBuilder(t.toString());
        for (final StackTraceElement e : t.getStackTrace()) sb.append("\n    at ").append(e);
        if (t.getCause() != null) sb.append("\nCaused by: ").append(stackTraceOf(t.getCause()));
        return sb.toString();
    }
}
