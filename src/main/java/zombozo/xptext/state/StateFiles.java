package zombozo.xptext.state;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import zombozo.xptext.XpTextMod;

/**
 * Small shared helper for the line based config stores.
 *
 * <p>Everything is written to a temporary sibling file first and then moved into
 * place, so a crash (or a power cut) in the middle of a write can never leave a
 * half written config behind. Same approach the reference mod uses in its
 * {@code XpStateStore}.</p>
 */
public final class StateFiles {

    private StateFiles() {
    }

    /** Writes {@code content} to {@code path} atomically, logging any failure. */
    public static void writeAtomically(Path path, String content) {
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            moveIntoPlace(temp, path);
        } catch (IOException e) {
            XpTextMod.LOGGER.error("Could not write {}", path, e);
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Nothing useful we can do about it at this point.
            }
        }
    }

    private static void moveIntoPlace(Path temp, Path target) throws IOException {
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}