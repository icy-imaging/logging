package fr.icy.shared.logging.example;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Log4jExample {
    public static void test() {
        final Logger logger = LogManager.getLogger(Log4jExample.class);

        logger.info("Hello, from Log4J!");
        logger.log(Level.TRACE, "This is a {} message", "trace");
        logger.log(Level.DEBUG, "This is a {} message", "debug");
        logger.log(Level.INFO, "This is a {} message", "info");
        logger.log(Level.WARN, "This is a {} message", "warning");
        logger.log(Level.ERROR, "This is an error message", new RuntimeException("Simulated"));
    }
}
