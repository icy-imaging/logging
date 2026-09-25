package fr.icy.shared.logging.bridge.slf4j;

import org.slf4j.ILoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public final class CustomSLF4JLoggerFactory implements ILoggerFactory {
    private final Map<String, SLF4JLoggerAdapter> adapters = new ConcurrentHashMap<>();

    @Override
    public org.slf4j.Logger getLogger(final String name) {
        return adapters.computeIfAbsent(name, n -> new SLF4JLoggerAdapter(Logger.getLogger(n)));
    }
}
