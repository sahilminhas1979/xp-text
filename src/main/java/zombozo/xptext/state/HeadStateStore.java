package zombozo.xptext.state;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import zombozo.xptext.XpTextMod;
import zombozo.xptext.model.HeadSettings;

/**
 * Persists the player-head settings to a small {@code key=value} file in the config
 * folder, so the head survives restarts. Same style as {@link XpTextStateStore}:
 * skip empty/comment lines, write atomically.
 */
public final class HeadStateStore {

    private static final String FILE_NAME = "xptext-head.txt";

    private static final String[] HEADER = {
            "Player head settings for XP Text Customizer.",
            "Written whenever you run /xptext head ...",
            "source   : a Minecraft username, or a full skin image URL.",
            "provider : skin site template; %s (or {username}) is replaced by the username.",
            "size     : head edge length in HUD pixels.",
            "offsetX  : horizontal nudge; default spot is centered between hearts and hunger.",
            "offsetY  : vertical nudge; default spot is just above the experience text.",
            "backdrop : true to draw a translucent dark square behind the head.",
            "Delete this file to reset the head to its defaults."
    };

    private final Path path;

    public HeadStateStore(Path path) {
        this.path = path;
    }

    public static HeadStateStore forClient() {
        return new HeadStateStore(FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME));
    }

    /** Applies the stored values onto {@code settings}, keeping defaults for missing keys. */
    public void load(HeadSettings settings) {
        if (!Files.isRegularFile(this.path)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(this.path, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                apply(settings, trimmed.substring(0, separator).trim(), trimmed.substring(separator + 1).trim());
            }
        } catch (IOException e) {
            XpTextMod.LOGGER.error("Could not read {}, keeping head defaults", this.path, e);
        }
    }

    public void save(HeadSettings settings) {
        StringBuilder out = new StringBuilder();
        for (String headerLine : HEADER) {
            out.append('#').append(headerLine).append(System.lineSeparator());
        }
        out.append(System.lineSeparator());
        out.append("enabled=").append(settings.isEnabled()).append(System.lineSeparator());
        out.append("source=").append(settings.getSource()).append(System.lineSeparator());
        out.append("provider=").append(settings.getProvider()).append(System.lineSeparator());
        out.append("size=").append(settings.getSize()).append(System.lineSeparator());
        out.append("offsetX=").append(settings.getOffsetX()).append(System.lineSeparator());
        out.append("offsetY=").append(settings.getOffsetY()).append(System.lineSeparator());
        out.append("backdrop=").append(settings.hasBackdrop()).append(System.lineSeparator());

        StateFiles.writeAtomically(this.path, out.toString());
    }

    private static void apply(HeadSettings settings, String key, String value) {
        switch (key) {
            case "enabled" -> settings.setEnabled(Boolean.parseBoolean(value));
            case "source" -> settings.setSource(value);
            case "provider" -> settings.setProvider(value);
            case "size" -> settings.setSize(parseInt(value, HeadSettings.DEFAULT_SIZE));
            case "offsetX" -> settings.setOffsetX(parseInt(value, 0));
            case "offsetY" -> settings.setOffsetY(parseInt(value, 0));
            case "backdrop" -> settings.setBackdrop(Boolean.parseBoolean(value));
            default -> {
                // Unknown key from a newer/older version: ignore it.
            }
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}