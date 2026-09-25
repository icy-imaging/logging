package fr.icy.shared.logging;

import fr.icy.shared.logging.handler.ColorConsoleHandler;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Animated spinner rendered via same-line progress logging.
 *
 * <pre>{@code
 * try (LoadingSpinner s = LoadingSpinner.start(log, "Connecting…")) {
 *     doWork();
 *     s.succeed("Connected!");
 * }
 * }</pre>
 */
public class LoadingSpinner implements AutoCloseable {
    private static final String[] SPINNER = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
    // ASCII fallback for terminals without Unicode support:
    // private static final String[] SPINNER = {"|","/","-","\\"};

    private final AppLogger logger;
    private final AtomicReference<String> message;
    private final AtomicInteger frame = new AtomicInteger();
    private final AtomicBoolean finished = new AtomicBoolean(false);

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> task;

    public LoadingSpinner(final AppLogger logger, final String message) {
        this.logger = logger;
        this.message = new AtomicReference<>(message);
    }

    public LoadingSpinner start() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            final Thread t = new Thread(r, "spinner");
            t.setDaemon(true);
            return t;
        });
        task = scheduler.scheduleAtFixedRate(
                () -> logger.progress("%s %s",
                        SPINNER[frame.getAndIncrement() % SPINNER.length],
                        message.get()),
                0, 80, TimeUnit.MILLISECONDS
        );
        return this;
    }

    /**
     * Creates and immediately starts a spinner.
     */
    @SuppressWarnings("resource")
    public static LoadingSpinner start(final AppLogger logger, final String message) {
        return new LoadingSpinner(logger, message).start();
    }

    public void succeed(final String msg) {
        stopInternal();
        logger.info(AnsiColor.BRIGHT_GREEN.apply("✔ " + msg));
    }

    public void fail(final String msg) {
        stopInternal();
        logger.severe(AnsiColor.BRIGHT_RED.apply("✖ " + msg));
    }

    /**
     * Updates the spinner label without stopping it.
     */
    public void update(final String newMessage) {
        message.set(newMessage);
    }

    /**
     * Stops the spinner and clears the line, without printing anything.
     */
    public void stop() {
        stopInternal();
        final ColorConsoleHandler h = LogManager.getConsoleHandler();
        if (h != null) h.endSameLine();
    }

    @Override
    public void close() {
        stop();
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private void stopInternal() {
        if (!finished.compareAndSet(false, true)) return;
        if (task != null) task.cancel(false);
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                scheduler.awaitTermination(300, TimeUnit.MILLISECONDS);
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
