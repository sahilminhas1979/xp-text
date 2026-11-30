package zombozo.xptext.state;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import zombozo.xptext.XpTextMod;

/**
 * Persists the custom XP text to a small file in the config folder so it survives
 * restarts. Mirrors {@code XpStateStore} in the reference mod (read lines, skip
 * empty/comment lines, write atomically with a temp file).
 */
public final class XpTextStateStore {

    private static final String FILE_NAME = "xptext.txt";

    private static final String[] HEADER = {
            "Custom XP level text shown on the HUD.",
            "Written whenever you run /xptext set <text>.",
            "Delete this file to reset to the vanilla level text."
    };

    private final Path path;

    public XpTextStateStore(Path path) {
        this.path = path;
    }

    public static XpTextStateStore forClient() {
        return new XpTextStateStore(FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME));
    }

    /** Returns the stored custom text, or {@code null} if nothing is stored. */
    public String load() {
        if (!Files.isRegularFile(this.path)) {
            return null;
        }
        try {
            StringBuilder text = new StringBuilder();
            for (String line : Files.readAllLines(this.path, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                text.append(trimmed);
            }
            return text.length() == 0 ? null : text.toString();
        } catch (IOException e) {
            XpTextMod.LOGGER.error("Could not read {}, starting with default level text", this.path, e);
            return null;
        }
    }

    /** Saves the custom text; pass {@code null} to clear it. */
    public void save(String text) {
        StringBuilder out = new StringBuilder();
        for (String headerLine : HEADER) {
            out.append('#').append(headerLine).append(System.lineSeparator());
        }
        out.append(System.lineSeparator());
        if (text != null) {
            out.append(text).append(System.lineSeparator());
        }

        StateFiles.writeAtomically(this.path, out.toString());
    }
}