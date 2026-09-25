package fr.icy.shared.logging.gui;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * A single rounded toast card.
 * Fades in → stays DISPLAY_MS → fades out → calls onDismiss.
 */
public class ToastNotification extends JPanel {
    private static final int DISPLAY_MS = 5_000;
    private static final int ANIM_MS = 350;
    private static final int STEPS = 20;
    private static final int ARC = 14;

    private float alpha = 0f;
    private Timer animTimer;
    private Timer displayTimer;

    private final Consumer<ToastNotification> onDismiss;

    public ToastNotification(final Level level, final String message, final Consumer<ToastNotification> onDismiss, final boolean hasThrown) {
        this.onDismiss = onDismiss;

        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 10));
        setOpaque(false);
        setBackground(bgFor(level));

        // ── Icon ──────────────────────────────────────────────────────────────
        final JLabel icon = new JLabel(iconFor(level));
        icon.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        icon.setForeground(Color.WHITE);
        icon.setVerticalAlignment(SwingConstants.TOP);

        // ── Text block ────────────────────────────────────────────────────────
        final JPanel text = new JPanel(new BorderLayout(0, 3));
        text.setOpaque(false);

        final JLabel title = new JLabel(titleFor(level));
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        title.setForeground(Color.WHITE);

        String thrownMessage = "";
        if (hasThrown) {
            thrownMessage = "<br/><i>See console for details.</i>";
        }

        final JLabel body = new JLabel("<html><body style='width:210px'>" + htmlEscape(truncate(message, 160)) + thrownMessage + "</body></html>");
        body.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        body.setForeground(new Color(255, 255, 255, 210));

        text.add(title, BorderLayout.NORTH);
        text.add(body, BorderLayout.CENTER);

        // ── Close button ──────────────────────────────────────────────────────
        final JButton close = new JButton("✕");
        close.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        close.setForeground(new Color(255, 255, 255, 150));
        close.setOpaque(false);
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setVerticalAlignment(SwingConstants.TOP);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> dismiss());

        add(icon, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
        add(close, BorderLayout.EAST);
    }

    /**
     * Starts the fade-in animation. Call after adding to the overlay.
     */
    public void appear() {
        final float step = 1f / STEPS;
        animTimer = new Timer(ANIM_MS / STEPS, null);
        animTimer.addActionListener(e -> {
            alpha = Math.min(1f, alpha + step);
            repaint();
            if (alpha >= 1f) {
                animTimer.stop();
                scheduleDismiss();
            }
        });
        animTimer.start();
    }

    /**
     * Immediately removes this notification (no fade).
     */
    public void dismiss() {
        stopTimers();
        onDismiss.accept(this);
    }

    /**
     * Apply the alpha composite to the entire component (background + children)
     * by delegating to super.paint(), which calls paintComponent → paintBorder → paintChildren.
     */
    @Override
    public void paint(Graphics g) {
        if (alpha <= 0f) return;
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        super.paint(g2);
        g2.dispose();
    }

    /**
     * Draws the card background only.
     * Called by super.paint() above — children are painted separately by Swing.
     */
    @Override
    protected void paintComponent(final Graphics g) {
        final Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 45));
        g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, ARC, ARC);

        // Card background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, ARC, ARC);
    }

    private void scheduleDismiss() {
        displayTimer = new Timer(DISPLAY_MS, e -> startFadeOut());
        displayTimer.setRepeats(false);
        //displayTimer.start();
    }

    private void startFadeOut() {
        final float step = 1f / STEPS;
        animTimer = new Timer(ANIM_MS / STEPS, null);
        animTimer.addActionListener(e -> {
            alpha = Math.max(0f, alpha - step);
            repaint();
            if (alpha <= 0f) {
                animTimer.stop();
                onDismiss.accept(this);
            }
        });
        animTimer.start();
    }

    private void stopTimers() {
        if (animTimer != null) {
            animTimer.stop();
        }
        if (displayTimer != null) {
            displayTimer.stop();
        }
    }

    @Contract("_ -> new")
    private static @NonNull Color bgFor(final @NonNull Level l) {
        final int v = l.intValue();
        if (v >= Level.SEVERE.intValue()) return new Color(0xC0392B);
        if (v >= Level.WARNING.intValue()) return new Color(0xD35400);
        return new Color(0x2471A3);
    }

    private static @NonNull String iconFor(final @NonNull Level l) {
        if (l.intValue() >= Level.SEVERE.intValue()) return "✖";
        if (l.intValue() >= Level.WARNING.intValue()) return "⚠";
        return "ℹ";
    }

    private static @NonNull String titleFor(final @NonNull Level l) {
        if (l.intValue() >= Level.SEVERE.intValue()) return "Error";
        if (l.intValue() >= Level.WARNING.intValue()) return "Warning";
        return "Info";
    }

    @Contract("null, _ -> null")
    private static String truncate(final String s, final int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "…" : s;
    }

    private static @NonNull String htmlEscape(final String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
