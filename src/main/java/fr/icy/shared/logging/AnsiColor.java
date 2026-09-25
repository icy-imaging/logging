package fr.icy.shared.logging;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public enum AnsiColor {
    DEFAULT("39m"),

    BLACK("30m"),
    RED("31m"),
    GREEN("32m"),
    YELLOW("33m"),
    BLUE("34m"),
    MAGENTA("35m"),
    CYAN("36m"),
    WHITE("37m"),

    BRIGHT_BLACK("90m"),
    BRIGHT_RED("91m"),
    BRIGHT_GREEN("92m"),
    BRIGHT_YELLOW("93m"),
    BRIGHT_BLUE("94m"),
    BRIGHT_MAGENTA("95m"),
    BRIGHT_CYAN("96m"),
    BRIGHT_WHITE("97m");

    private final String code;

    @Contract(pure = true)
    AnsiColor(final String code) {
        this.code = code;
    }

    @Contract(pure = true)
    public @NonNull String getCode(final @NonNull String esc) {
        if (esc.endsWith("["))
            return esc + code;
        else
            return esc + "[" + code;
    }

    @Contract(pure = true)
    public @NonNull String getCode() {
        return getCode("\u001B");
    }

    @Contract(pure = true)
    @Override
    public @NonNull String toString() {
        return getCode();
    }

    /**
     * Wraps text with this color and appends DEFAULT
     */
    @Contract(pure = true)
    public @NonNull String apply(final String text) {
        return getCode() + text + DEFAULT.getCode();
    }

    /**
     * Strips all ANSI escape sequences from a string and a specified escape character
     */
    public static @Nullable String strip(final String text, final @NonNull String esc) {
        if (esc.endsWith("["))
            return text == null ? null : text.replaceAll(esc.substring(0, esc.length() - 1) + "\\[[;\\d]*m", "");
        else
            return text == null ? null : text.replaceAll(esc + "\\[[;\\d]*m", "");
    }

    /**
     * Strips all ANSI escape sequences from a string
     */
    @Contract(value = "null -> null; !null -> !null", pure = true)
    public static String strip(final String text) {
        return strip(text, "\u001B");
    }
}
