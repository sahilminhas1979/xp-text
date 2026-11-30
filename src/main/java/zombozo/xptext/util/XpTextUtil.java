package zombozo.xptext.util;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Small stateless helpers for drawing the custom experience-level text, in the
 * spirit of {@code XpLevels} in the reference mod. All numbers replicate what the
 * vanilla {@code ContextualBarRenderer.renderExperienceLevel} does so the
 * replacement text looks identical to the original, just with custom wording.
 */
public final class XpTextUtil {

    /** Pure black, used for the 4-direction drop shadow. */
    public static final int SHADOW_COLOR = -16777216;
    /** The vanilla "level" text colour (light green-grey). */
    public static final int LEVEL_COLOR = -8323296;

    /** Height of the vanilla experience-level text in HUD pixels. */
    public static final int EXPERIENCE_TEXT_HEIGHT = 9;
    /** Vanilla distance from the bottom of the screen to the experience bar. */
    private static final int EXPERIENCE_BAR_CLEARANCE = 24;
    /** Vanilla gap between the experience bar and the level text. */
    private static final int GAP_BELOW_EXPERIENCE_BAR = 2;

    private XpTextUtil() {
    }

    /**
     * Top (Y) of the vanilla experience-level text for a given GUI height. Shared with
     * the player-head renderer so the head always sits just above the level text.
     */
    public static int experienceTextTop(int guiHeight) {
        return guiHeight - EXPERIENCE_BAR_CLEARANCE - EXPERIENCE_TEXT_HEIGHT - GAP_BELOW_EXPERIENCE_BAR;
    }

    /**
     * Draws {@code customText} centered above the experience bar using the exact
     * shadow + foreground passes the vanilla renderer uses.
     */
    public static void drawExperienceLevel(GuiGraphics graphics, Font font, int level, String customText) {
        Component component = Component.literal(customText);
        int x = (graphics.guiWidth() - font.width(component)) / 2;
        int y = experienceTextTop(graphics.guiHeight());

        // 4-pass drop shadow.
        graphics.drawString(font, component, x + 1, y, SHADOW_COLOR, false);
        graphics.drawString(font, component, x - 1, y, SHADOW_COLOR, false);
        graphics.drawString(font, component, x, y + 1, SHADOW_COLOR, false);
        graphics.drawString(font, component, x, y - 1, SHADOW_COLOR, false);
        // Foreground.
        graphics.drawString(font, component, x, y, LEVEL_COLOR, false);
    }
}