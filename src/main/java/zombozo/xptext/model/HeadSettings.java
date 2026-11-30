package zombozo.xptext.model;

import zombozo.xptext.util.HeadUrlUtil;

/**
 * Plain data holder for the player head drawn on the HUD.
 *
 * <p>Every field is user configurable through {@code /xptext head ...} and is
 * persisted by {@link zombozo.xptext.state.HeadStateStore}.</p>
 */
public final class HeadSettings {

    /**
     * Default skin site: mc-heads.net renders the 8x8 face (with the hat overlay
     * already composited) at any requested resolution.
     */
    public static final String DEFAULT_PROVIDER = "https://mc-heads.net/avatar/%s/64";

    /** Default head edge length, matching the scale of the vanilla HUD icons. */
    public static final int DEFAULT_SIZE = 8;
    public static final int MIN_SIZE = 4;
    public static final int MAX_SIZE = 64;

    private boolean enabled;
    private String source = "";
    private String provider = DEFAULT_PROVIDER;
    private int size = DEFAULT_SIZE;
    private int offsetX;
    private int offsetY;
    private boolean backdrop;

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Either a Minecraft username or a full image URL. */
    public String getSource() {
        return this.source;
    }

    public void setSource(String source) {
        this.source = source == null ? "" : source.trim();
    }

    /** Skin site template; {@code %s} or {@code {username}} is replaced by the username. */
    public String getProvider() {
        return this.provider;
    }

    public void setProvider(String provider) {
        this.provider = (provider == null || provider.isBlank()) ? DEFAULT_PROVIDER : provider.trim();
    }

    public int getSize() {
        return this.size;
    }

    public void setSize(int size) {
        this.size = size <= 0 ? DEFAULT_SIZE : Math.min(MAX_SIZE, Math.max(MIN_SIZE, size));
    }

    /** Horizontal nudge away from the default spot (centered between hearts and hunger). */
    public int getOffsetX() {
        return this.offsetX;
    }

    public void setOffsetX(int offsetX) {
        this.offsetX = offsetX;
    }

    /** Vertical nudge away from the default spot (just above the experience text). */
    public int getOffsetY() {
        return this.offsetY;
    }

    public void setOffsetY(int offsetY) {
        this.offsetY = offsetY;
    }

    /** Whether a translucent dark square is drawn behind the head. */
    public boolean hasBackdrop() {
        return this.backdrop;
    }

    public void setBackdrop(boolean backdrop) {
        this.backdrop = backdrop;
    }

    public boolean hasSource() {
        return !this.source.isEmpty();
    }

    /** The URL the head is downloaded from, or {@code null} when nothing is configured. */
    public String resolveUrl() {
        return HeadUrlUtil.resolve(this.source, this.provider);
    }

    /** Restores every field to its default value. */
    public void reset() {
        this.enabled = false;
        this.source = "";
        this.provider = DEFAULT_PROVIDER;
        this.size = DEFAULT_SIZE;
        this.offsetX = 0;
        this.offsetY = 0;
        this.backdrop = false;
    }
}