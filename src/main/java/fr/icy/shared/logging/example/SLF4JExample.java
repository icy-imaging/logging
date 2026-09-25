package fr.icy.shared.logging.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SLF4JExample {
    public static void test() {
        final Logger logger = LoggerFactory.getLogger(SLF4JExample.class);
        logger.info("Hello, from SLF4J!");
        logger.trace("This is a {} message", "trace");
        logger.debug("This is a {} message", "debug");
        logger.info("This is a {} message", "info");
        logger.warn("This is a {} message", "warning");
        logger.error("This is an error message", new RuntimeException("Simulated"));
    }
}
