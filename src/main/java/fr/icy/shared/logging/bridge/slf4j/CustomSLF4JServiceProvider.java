package fr.icy.shared.logging.bridge.slf4j;

import org.jetbrains.annotations.Contract;
import org.slf4j.ILoggerFactory;
import org.slf4j.IMarkerFactory;
import org.slf4j.helpers.BasicMDCAdapter;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.spi.MDCAdapter;
import org.slf4j.spi.SLF4JServiceProvider;

public final class CustomSLF4JServiceProvider implements SLF4JServiceProvider {
    private static final String API_VERSION = "2.0.17";

    private ILoggerFactory loggerFactory;
    private IMarkerFactory markerFactory;
    private MDCAdapter mdcAdapter;

    @Contract(pure = true)
    @Override
    public ILoggerFactory getLoggerFactory() {
        return loggerFactory;
    }

    @Contract(pure = true)
    @Override
    public IMarkerFactory getMarkerFactory() {
        return markerFactory;
    }

    @Contract(pure = true)
    @Override
    public MDCAdapter getMDCAdapter() {
        return mdcAdapter;
    }

    @Contract(pure = true)
    @Override
    public String getRequestedApiVersion() {
        return API_VERSION;
    }

    @Override
    public void initialize() {
        loggerFactory = new CustomSLF4JLoggerFactory();
        markerFactory = new BasicMarkerFactory();
        mdcAdapter = new BasicMDCAdapter();
    }
}
