package zombozo.xptext.manager;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import zombozo.xptext.state.XpTextStateStore;
import zombozo.xptext.util.XpTextUtil;

/**
 * Holds the custom XP-level text currently configured, and is responsible for
 * rendering it into the HUD. Mirrors {@code XpManager} in the reference mod: it is
 * a small stateful class that the command mutates and the mixin reads.
 */
public final class XpTextManager {

    private static XpTextManager instance;

    private final XpTextStateStore store;
    private String customText;

    public XpTextManager(XpTextStateStore store) {
        this.store = store;
    }

    /** Shared instance used by the HUD mixin. */
    public static XpTextManager getInstance() {
        return instance;
    }

    public static void setInstance(XpTextManager instance) {
        XpTextManager.instance = instance;
    }

    /** Loads any previously persisted custom text from disk. */
    public void load() {
        this.customText = this.store.load();
    }

    public boolean hasCustomText() {
        return this.customText != null && !this.customText.isEmpty();
    }

    public String getCustomText() {
        return this.customText;
    }

    /** Sets the custom text and persists it. */
    public void setCustomText(String text) {
        this.customText = (text == null || text.isEmpty()) ? null : text;
        this.store.save(this.customText);
    }

    /** Clears the custom text and persists the reset. */
    public void reset() {
        this.customText = null;
        this.store.save(null);
    }

    /**
     * Renders the configured custom text. Only called when {@link #hasCustomText()}
     * is {@code true}; otherwise the vanilla renderer is left untouched.
     */
    public void renderCustomExperienceLevel(GuiGraphics graphics, Font font, int level) {
        XpTextUtil.drawExperienceLevel(graphics, font, level, this.customText);
    }
}