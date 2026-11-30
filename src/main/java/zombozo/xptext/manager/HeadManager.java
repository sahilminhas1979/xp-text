package zombozo.xptext.manager;

import net.minecraft.client.gui.GuiGraphics;
import zombozo.xptext.model.HeadSettings;
import zombozo.xptext.state.HeadStateStore;
import zombozo.xptext.util.HeadRenderUtil;
import zombozo.xptext.util.HeadTextureCache;

/**
 * Owns the player-head settings, persists them and draws the head into the HUD.
 *
 * <p>Mirrors {@link XpTextManager}: the command mutates this manager, the HUD mixin
 * reads it. The actual image download lives in {@link HeadTextureCache}.</p>
 */
public final class HeadManager {

    private static HeadManager instance;

    private final HeadStateStore store;
    private final HeadTextureCache textures = new HeadTextureCache();
    private final HeadSettings settings = new HeadSettings();

    public HeadManager(HeadStateStore store) {
        this.store = store;
    }

    /** Shared instance used by the HUD mixin. */
    public static HeadManager getInstance() {
        return instance;
    }

    public static void setInstance(HeadManager instance) {
        HeadManager.instance = instance;
    }

    public HeadSettings getSettings() {
        return this.settings;
    }

    /** Loads any previously persisted head settings from disk. */
    public void load() {
        this.store.load(this.settings);
    }

    /** {@code true} when a head is configured and switched on. */
    public boolean isShowing() {
        return this.settings.isEnabled() && this.settings.hasSource();
    }

    public void setEnabled(boolean enabled) {
        this.settings.setEnabled(enabled);
        this.persist();
        this.warmUp();
    }

    /** Sets the username or skin URL and switches the head on. */
    public void setSource(String source) {
        this.settings.setSource(source);
        this.settings.setEnabled(true);
        this.persist();
        this.warmUp();
    }

    /** Changes the skin site template (e.g. {@code https://minotar.net/helm/%s/64.png}). */
    public void setProvider(String provider) {
        this.settings.setProvider(provider);
        this.persist();
        this.warmUp();
    }

    public void setSize(int size) {
        this.settings.setSize(size);
        this.persist();
    }

    public void setBackdrop(boolean backdrop) {
        this.settings.setBackdrop(backdrop);
        this.persist();
    }

    /** Nudges the head relative to its default spot. */
    public void move(int deltaX, int deltaY) {
        this.settings.setOffsetX(this.settings.getOffsetX() + deltaX);
        this.settings.setOffsetY(this.settings.getOffsetY() + deltaY);
        this.persist();
    }

    /** Moves the head to an absolute offset from its default spot. */
    public void setPosition(int offsetX, int offsetY) {
        this.settings.setOffsetX(offsetX);
        this.settings.setOffsetY(offsetY);
        this.persist();
    }

    public void reset() {
        this.textures.releaseAll();
        this.settings.reset();
        this.persist();
    }

    /**
     * Renders the head. Called from the HUD mixin on every frame; does nothing when
     * no head is configured or while the image is still downloading.
     */
    public void renderHead(GuiGraphics graphics) {
        if (!this.isShowing()) {
            return;
        }
        HeadRenderUtil.drawHead(graphics, this.settings, this.textures);
    }

    /** Kicks off the download as soon as the setting changes, so the HUD is quick. */
    private void warmUp() {
        if (!this.settings.isEnabled()) {
            return;
        }
        String url = this.settings.resolveUrl();
        if (url != null) {
            this.textures.getOrRequest(url);
        }
    }

    private void persist() {
        this.store.save(this.settings);
    }
}