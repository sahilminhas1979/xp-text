package zombozo.xptext;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zombozo.xptext.command.XpTextCommand;
import zombozo.xptext.manager.HeadManager;
import zombozo.xptext.manager.XpTextManager;
import zombozo.xptext.state.HeadStateStore;
import zombozo.xptext.state.XpTextStateStore;

/**
 * Main entry point of XP Text Customizer.
 *
 * <p>Mirrors the clean, minimal layout of the reference "XP Randomizer" mod:
 * the mod class only wires up the manager and the command, while the actual
 * logic lives in small dedicated {@code command/}, {@code manager/},
 * {@code state/} and {@code util/} classes.</p>
 */
public class XpTextMod implements ClientModInitializer {

    public static final String MOD_ID = "xptext";
    public static final String MOD_NAME = "XP Text Customizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final XpTextManager manager;
    private final HeadManager headManager;

    public XpTextMod() {
        XpTextManager manager = new XpTextManager(XpTextStateStore.forClient());
        this.manager = manager;
        // The HUD mixin needs access to the manager while rendering, so expose a
        // single shared instance (set during initialisation, before any GUI ticks).
        XpTextManager.setInstance(manager);

        HeadManager headManager = new HeadManager(HeadStateStore.forClient());
        this.headManager = headManager;
        HeadManager.setInstance(headManager);
    }

    @Override
    public void onInitializeClient() {
        this.manager.load();
        this.headManager.load();
        XpTextCommand.register(this.manager, this.headManager);
        LOGGER.info("{} initialised.", MOD_NAME);
    }
}