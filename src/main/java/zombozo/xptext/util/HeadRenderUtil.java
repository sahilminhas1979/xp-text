package zombozo.xptext.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import zombozo.xptext.model.HeadSettings;

/**
 * Draws the configured player head onto the HUD.
 *
 * <p>Default placement: horizontally centered - i.e. exactly in the gap between the
 * hearts (left) and the hunger bar (right) - and vertically just above the custom
 * experience text. {@code offsetX}/{@code offsetY} nudge it away from that spot.</p>
 */
public final class HeadRenderUtil {

    /**
     * Translucent black frame so the head stays readable over bright terrain.
     */
    private static final int BACKDROP_COLOR = 0x80000000;
    /**
     * Padding between the backdrop and the head itself.
     */
    private static final int BACKDROP_PADDING = 1;
    /**
     * Gap between the bottom of the head and the top of the experience text.
     */
    private static final int GAP_ABOVE_TEXT = 2;

    private HeadRenderUtil() {
    }

    public static void drawHead(GuiGraphics graphics, HeadSettings settings, HeadTextureCache cache) {
        String url = settings.resolveUrl();
        if (url == null) {
            return;
        }
        HeadTextureCache.HeadTexture texture = cache.getOrRequest(url);
        if (texture == null) {
            // Still downloading (or the download failed): draw nothing this frame.
            return;
        }

        int size = settings.getSize();
        int x = (graphics.guiWidth() - size) / 2 + settings.getOffsetX();
        int y = XpTextUtil.experienceTextTop(graphics.guiHeight()) - size - GAP_ABOVE_TEXT + settings.getOffsetY();

        if (settings.hasBackdrop()) {
            graphics.fill(x - BACKDROP_PADDING, y - BACKDROP_PADDING,
                    x + size + BACKDROP_PADDING, y + size + BACKDROP_PADDING, BACKDROP_COLOR);
        }

        // 12-arg blit: screen rect (x, y, size, size) scales the whole source image.
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture.id(), x, y, 0.0F, 0.0F, size, size,
                texture.width(), texture.height(), texture.width(), texture.height());
    }
}