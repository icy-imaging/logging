package fr.icy.shared.logging;

import java.util.logging.Level;

public class CustomLevel extends Level {
    public static final CustomLevel FATAL = new CustomLevel("FATAL", Level.SEVERE.intValue() + 2);
    public static final CustomLevel ERROR = new CustomLevel("ERROR", Level.SEVERE.intValue() + 1);
    public static final CustomLevel DEBUG = new CustomLevel("DEBUG", Level.CONFIG.intValue() + 1);
    public static final CustomLevel TRACE = new CustomLevel("TRACE", Level.FINE.intValue() + 1);

    protected CustomLevel(final String name, final int value) {
        super(name, value);
    }
}
