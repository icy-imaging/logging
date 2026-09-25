package fr.icy.shared.logging.example;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.jetbrains_mono.FlatJetBrainsMonoFont;
import fr.icy.shared.logging.*;
import fr.icy.shared.logging.formatter.ConsoleFormatter;
import fr.icy.shared.logging.formatter.ToastFormatter;
import fr.icy.shared.logging.gui.ConsolePanel;
import fr.icy.shared.logging.gui.ConsolePanelImpl;
import fr.icy.shared.logging.gui.NotificationOverlay;
import fr.icy.shared.logging.handler.GUIConsoleHandler;
import fr.icy.shared.logging.handler.GUIToastHandler;

import javax.swing.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    public static void main(final String[] args) throws Exception {
        FlatJetBrainsMonoFont.installLazy();
        FlatLightLaf.setup();
        FlatLaf.setPreferredMonospacedFontFamily(FlatJetBrainsMonoFont.FAMILY);

        // Initialize the logging system
        LogManager.init(
                LogConfig.builder()
                        //.globalLevel(Level.INFO)
                        .consoleEnabled(true)
                        .consoleLevel(CustomLevel.TRACE)
                        .logFile("app%g.log")   // → app0.log, app1.log …
                        .fileLevel(Level.WARNING)
                        .maxFileBytes(10 * 1024 * 1024) // 10 MB
                        .fileCount(5)
                        //.guiPanel(consolePanel)
                        //.guiLevel(Level.CONFIG)
                        //.notificationOverlay(overlay)
                        //.notifyLevel(Level.SEVERE)
                        .build()
        );

        // Build the GUI panel (can be done before init)
        final ConsolePanel consolePanel = new ConsolePanelImpl();
        LogManager.addHandler(new GUIConsoleHandler(consolePanel), new ConsoleFormatter(), Level.INFO, null);
        final NotificationOverlay overlay = new NotificationOverlay();
        LogManager.addHandler(new GUIToastHandler(overlay), new ToastFormatter(), Level.WARNING, null);

        SwingUtilities.invokeLater(() -> {
            final JFrame frame = new JFrame("Application Console");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(960, 540);
            frame.add(consolePanel);
            frame.setVisible(true);

            overlay.install(frame);
        });

        final Logger log = Logger.getLogger(Main.class.getName());

        // Standard logging
        log.info("Application starting…");
        log.config(String.format("Java %s on %s", System.getProperty("java.version"), System.getProperty("os.name")));
        log.fine("Verbose debug info");
        log.warning("Low memory warning");
        log.severe("Severe error");
        log.log(CustomLevel.FATAL, "Critical error", new RuntimeException("Simulated"));

        // Custom color
        log.info("Server status: " + AnsiColor.BRIGHT_GREEN.apply("ONLINE"));

        // Spinner (try-with-resources)
        final AppLogger appLogger = LogManager.getLogger(Main.class);
        try (final LoadingSpinner s = LoadingSpinner.start(appLogger, "Loading plugins…")) {
            Thread.sleep(2_500);
            s.succeed("12 plugins loaded");
        }

        // Manual progress bar
        for (int i = 0; i <= 100; i += 2) {
            appLogger.progress("[%-25s] %3d%%", "█".repeat(i / 4), i);
            Thread.sleep(30);
        }
        log.info("Download complete!");   // ends the same-line automatically

        // Plugin interop - plain JUL, zero dependency on AppLogger
        final Logger pluginLog = Logger.getLogger("com.example.plugin.MyPlugin");
        pluginLog.info("Hello from a plugin using plain JUL!");
        pluginLog.warning("Plugin warning — still goes to our handlers");
        pluginLog.log(Level.SEVERE, "Plugin error", new RuntimeException("Simulated"));

        // Log4j & SLF4J are also redirected to JUL
        SLF4JExample.test();
        Log4jExample.test();

        //Shutdown (closes file handles, etc.)
        Runtime.getRuntime().addShutdownHook(new Thread(LogManager::shutdown));
    }
}
