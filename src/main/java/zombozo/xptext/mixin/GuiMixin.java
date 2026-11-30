package zombozo.xptext.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zombozo.xptext.manager.HeadManager;
import zombozo.xptext.manager.XpTextManager;

/**
 * Customises the HUD: replaces the experience-level text and draws the optional
 * player head.
 *
 * <p>The vanilla text is rendered by the static method
 * {@code ContextualBarRenderer.renderExperienceLevel(...)} which is a method on an
 * <em>interface</em>, so it cannot be mixed in directly. Instead we wrap the call
 * to it from {@code Gui.renderHotbarAndDecorations}.
 *
 * <p>We deliberately use a {@link WrapOperation} rather than a {@code @Redirect}:
 * MixinExtras (loaded by many other mods) <b>&lt;= 0.5.4</b> crashes with a
 * {@code ClassCastException} while processing any {@code @Redirect} (
 * {@code FactoryRedirectWrapperMixinTransformer}). {@code @WrapOperation} is
 * processed by a different transformer and is not affected, so this mixin keeps
 * working alongside other mods.</p>
 *
 * <p>The player head is drawn from a {@code @Inject} at the tail of
 * {@code renderHotbarAndDecorations}, i.e. after the hearts, the hunger bar and the
 * experience text, so it can sit right above the experience text.</p>
 */
@Mixin(Gui.class)
public class GuiMixin {

    @WrapOperation(
            method = "renderHotbarAndDecorations",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"
            )
    )
    private static void xptext$renderExperienceLevel(
            GuiGraphics graphics,
            Font font,
            int level,
            Operation<Void> original
    ) {
        XpTextManager manager = XpTextManager.getInstance();
        if (manager != null && manager.hasCustomText()) {
            manager.renderCustomExperienceLevel(graphics, font, level);
        } else {
            original.call(graphics, font, level);
        }
    }

    @Inject(
            method = "renderHotbarAndDecorations",
            at = @At("TAIL")
    )
    private void xptext$renderPlayerHead(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
        HeadManager head = HeadManager.getInstance();
        if (head != null) {
            head.renderHead(graphics);
        }
    }
}