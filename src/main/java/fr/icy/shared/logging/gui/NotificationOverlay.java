package fr.icy.shared.logging.gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * Transparent glass pane that stacks toast notifications in the bottom-right corner.
 *
 * <pre>{@code
 * NotificationOverlay overlay = new NotificationOverlay();
 * overlay.install(mainFrame);          // call after frame.setVisible(true)
 * overlay.show(Level.SEVERE, "Oops!"); // thread-safe
 * }</pre>
 */
public class NotificationOverlay extends JComponent {
    private static final int MARGIN = 16;
    private static final int GAP = 8;
    private static final int WIDTH = 340;
    private static final int MAX = 5;   // dismiss the oldest if exceeded

    private final List<ToastNotification> active = new ArrayList<>();

    public NotificationOverlay() {
        setLayout(null);
        setOpaque(false);
    }

    /**
     * Installs this overlay as the glass pane of the given frame.
     * Can be called before OR after frame.setVisible().
     */
    public void install(final JFrame frame) {
        SwingUtilities.invokeLater(() -> {
            frame.setGlassPane(this);
            setVisible(true);
        });
    }

    /**
     * Shows a notification. Safe to call from any thread.
     */
    public void show(final Level level, final String message, final boolean hasThrown) {
        SwingUtilities.invokeLater(() -> {
            // Evict the oldest if we're at capacity
            if (active.size() >= MAX) active.get(0).dismiss();

            final ToastNotification toast = new ToastNotification(level, message, this::removeToast, hasThrown);
            active.add(toast);
            add(toast);
            relayout();
            toast.appear();
        });
    }

    /**
     * Re-layout on window resize so notifications stay in the bottom-right corner.
     */
    @Override
    public void doLayout() {
        relayout();
    }

    private void relayout() {
        int bottom = getHeight() - MARGIN;
        for (int i = active.size() - 1; i >= 0; i--) {
            final ToastNotification t = active.get(i);
            final int h = t.getPreferredSize().height;
            bottom -= h;
            t.setBounds(getWidth() - WIDTH - MARGIN, bottom, WIDTH, h);
            t.validate();
            bottom -= GAP;
        }
        repaint();
    }

    /**
     * Return true only when the cursor is over an actual notification card.
     * This allows mouse clicks to reach the underlying window content otherwise.
     */
    @Override
    public boolean contains(final int x, final int y) {
        for (final Component c : getComponents())
            if (c.isVisible() && c.getBounds().contains(x, y)) return true;
        return false;
    }

    @Override
    protected void paintComponent(final Graphics g) {
        // fully transparent
    }

    private void removeToast(final ToastNotification toast) {
        SwingUtilities.invokeLater(() -> {
            active.remove(toast);
            remove(toast);
            relayout();
            revalidate();
            repaint();
        });
    }
}
