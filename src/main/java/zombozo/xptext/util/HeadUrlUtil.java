package zombozo.xptext.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import zombozo.xptext.model.HeadSettings;

/**
 * Turns the configured "source" into a real image URL.
 *
 * <p>Two kinds of source are accepted:</p>
 * <ul>
 *   <li>a Minecraft <b>username</b> (e.g. {@code Notch}) - it is inserted into the
 *       configured skin site template, which by default is mc-heads.net;</li>
 *   <li>a <b>full URL</b> from any skin website (mc-heads.net, minotar.net,
 *       crafatar.com, ...), which is used exactly as entered.</li>
 * </ul>
 */
public final class HeadUrlUtil {

    private static final String USERNAME_PLACEHOLDER = "{username}";
    private static final String PRINTF_PLACEHOLDER = "%s";

    private HeadUrlUtil() {
    }

    public static boolean isUrl(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    /**
     * Resolves the download URL for the given source/provider pair, or {@code null}
     * when there is nothing to download.
     */
    public static String resolve(String source, String provider) {
        if (source == null || source.isBlank()) {
            return null;
        }
        String trimmed = source.trim();
        if (isUrl(trimmed)) {
            return trimmed;
        }

        String template = (provider == null || provider.isBlank()) ? HeadSettings.DEFAULT_PROVIDER : provider.trim();
        String username = URLEncoder.encode(trimmed, StandardCharsets.UTF_8);
        if (template.contains(USERNAME_PLACEHOLDER)) {
            return template.replace(USERNAME_PLACEHOLDER, username);
        }
        if (template.contains(PRINTF_PLACEHOLDER)) {
            return template.replace(PRINTF_PLACEHOLDER, username);
        }
        // No placeholder at all: append the username so a plain base URL still works.
        return template + username;
    }

    /** Short label for command feedback and log lines. */
    public static String describe(String source) {
        return (source == null || source.isBlank()) ? "(none)" : source.trim();
    }
}