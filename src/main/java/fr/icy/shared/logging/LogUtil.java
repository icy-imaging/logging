package fr.icy.shared.logging;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class LogUtil {
    @Contract(pure = true)
    private LogUtil() {
        // Utility class
    }

    /**
     * com.example.SomeClass → c.e.SomeClass
     */
    public static @NonNull String shortenClassName(final @Nullable String className) {
        if (className == null || className.isEmpty()) return "root";
        final String[] p = className.split("\\.");
        if (p.length <= 4) return className;
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < p.length - 1; i++) {
            if (!p[i].isEmpty()) {
                if (p[i].length() > 4)
                    sb.append(p[i].charAt(0)).append('.');
                else
                    sb.append(p[i]).append('.');
            }
        }
        return sb.append(p[p.length - 1]).toString();
    }
}
