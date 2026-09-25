package fr.icy.shared.logging;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public enum AnsiEscapeCode {
    RESET("0m"),
    RESET_BOLD("22m"),
    RESET_DIM("22m"),
    RESET_ITALIC("23m"),
    RESET_UNDERLINE("24m"),
    RESET_BLINK("25m"),
    RESET_INVERSE("27m"),
    RESET_STRIKE("29m"),

    BOLD("1m", RESET_BOLD),
    DIM("2m", RESET_DIM),
    ITALIC("3m", RESET_ITALIC),
    UNDERLINE("4m", RESET_UNDERLINE),
    BLINK("5m", RESET_BLINK),
    INVERSE("7m", RESET_INVERSE),
    STRIKE("9m", RESET_STRIKE),;

    private final String code;
    private final AnsiEscapeCode reset;

    @Contract(pure = true)
    AnsiEscapeCode(final @NonNull String code, final @Nullable AnsiEscapeCode reset) {
        this.code = code;
        this.reset = reset;
    }

    @Contract(pure = true)
    AnsiEscapeCode(final @NonNull String code) {
        this(code, null);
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
     * Wraps text with this color and appends RESET
     */
    @Contract(pure = true)
    public @NonNull String apply(final String text) {
        if (reset == null)
            return text;
        else
            return getCode() + text + reset.code;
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
