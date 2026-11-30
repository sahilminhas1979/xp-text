package zombozo.xptext.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.util.Locale;
import zombozo.xptext.manager.HeadManager;
import zombozo.xptext.manager.XpTextManager;
import zombozo.xptext.model.HeadSettings;
import zombozo.xptext.util.HeadUrlUtil;

/**
 * Registers the {@code /xptext} client command. Mirrors {@code XpCommand} in the
 * reference mod: a thin {@link #register} hook plus a {@link #buildRoot} that
 * assembles the Brigadier tree.
 *
 * <p>The tree covers the custom experience text and the customizable player head
 * ({@code /xptext head ...}).</p>
 */
public final class XpTextCommand {

    private static final String ROOT_NAME = "xptext";
    private static final int POSITION_LIMIT = 500;

    /** Offers the local player's own name first, since that is the common case. */
    private static final SuggestionProvider<FabricClientCommandSource> PLAYER_NAMES = (context, builder) -> {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            String name = minecraft.player.getName().getString();
            if (!name.isBlank() && name.toLowerCase(Locale.ROOT).startsWith(builder.getRemainingLowerCase())) {
                builder.suggest(name);
            }
        }
        return builder.buildFuture();
    };

    private XpTextCommand() {
    }

    public static void register(XpTextManager textManager, HeadManager headManager) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(buildRoot(textManager, headManager)));
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildRoot(XpTextManager manager, HeadManager head) {
        return ClientCommandManager.literal(ROOT_NAME)
                .then(ClientCommandManager.literal("set")
                        .then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
                                .executes(context -> {
                                    String text = StringArgumentType.getString(context, "name");
                                    manager.setCustomText(text);
                                    feedback(context, "XP text set to: " + text);
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("reset")
                        .executes(context -> {
                            manager.reset();
                            feedback(context, "XP text reset to original level.");
                            return 1;
                        }))
                .then(buildHead(head))
                .executes(context -> {
                    feedback(context, "Usage: /xptext set <text> | /xptext reset | /xptext head ...");
                    return 1;
                });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> buildHead(HeadManager head) {
        return ClientCommandManager.literal("head")
                .then(ClientCommandManager.literal("set")
                        .then(ClientCommandManager.argument("player", StringArgumentType.word())
                                .suggests(PLAYER_NAMES)
                                .executes(context -> {
                                    String source = StringArgumentType.getString(context, "player");
                                    head.setSource(source);
                                    feedback(context, "Player head set to \"" + source + "\" - downloading "
                                            + head.getSettings().resolveUrl());
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("site")
                        .then(ClientCommandManager.argument("template", StringArgumentType.greedyString())
                                .executes(context -> {
                                    String template = StringArgumentType.getString(context, "template");
                                    head.setProvider(template);
                                    feedback(context, "Skin site template set to: " + template);
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("size")
                        .then(ClientCommandManager.argument("pixels",
                                        IntegerArgumentType.integer(HeadSettings.MIN_SIZE, HeadSettings.MAX_SIZE))
                                .executes(context -> {
                                    head.setSize(IntegerArgumentType.getInteger(context, "pixels"));
                                    feedback(context, "Player head size: " + head.getSettings().getSize() + " px");
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("move")
                        .then(ClientCommandManager.argument("dx", IntegerArgumentType.integer(-POSITION_LIMIT, POSITION_LIMIT))
                                .then(ClientCommandManager.argument("dy",
                                                IntegerArgumentType.integer(-POSITION_LIMIT, POSITION_LIMIT))
                                        .executes(context -> {
                                            head.move(IntegerArgumentType.getInteger(context, "dx"),
                                                    IntegerArgumentType.getInteger(context, "dy"));
                                            feedback(context, "Player head offset: " + describeOffset(head));
                                            return 1;
                                        }))))
                .then(ClientCommandManager.literal("pos")
                        .then(ClientCommandManager.argument("x", IntegerArgumentType.integer(-POSITION_LIMIT, POSITION_LIMIT))
                                .then(ClientCommandManager.argument("y",
                                                IntegerArgumentType.integer(-POSITION_LIMIT, POSITION_LIMIT))
                                        .executes(context -> {
                                            head.setPosition(IntegerArgumentType.getInteger(context, "x"),
                                                    IntegerArgumentType.getInteger(context, "y"));
                                            feedback(context, "Player head offset: " + describeOffset(head));
                                            return 1;
                                        }))))
                .then(ClientCommandManager.literal("backdrop")
                        .then(ClientCommandManager.literal("on")
                                .executes(context -> {
                                    head.setBackdrop(true);
                                    feedback(context, "Player head backdrop: on");
                                    return 1;
                                }))
                        .then(ClientCommandManager.literal("off")
                                .executes(context -> {
                                    head.setBackdrop(false);
                                    feedback(context, "Player head backdrop: off");
                                    return 1;
                                })))
                .then(ClientCommandManager.literal("on")
                        .executes(context -> {
                            head.setEnabled(true);
                            feedback(context, "Player head enabled.");
                            return 1;
                        }))
                .then(ClientCommandManager.literal("off")
                        .executes(context -> {
                            head.setEnabled(false);
                            feedback(context, "Player head disabled.");
                            return 1;
                        }))
                .then(ClientCommandManager.literal("toggle")
                        .executes(context -> {
                            boolean enabled = !head.getSettings().isEnabled();
                            head.setEnabled(enabled);
                            feedback(context, "Player head " + (enabled ? "enabled." : "disabled."));
                            return 1;
                        }))
                .then(ClientCommandManager.literal("info")
                        .executes(context -> {
                            HeadSettings settings = head.getSettings();
                            feedback(context, "Player head: " + (settings.isEnabled() ? "on" : "off")
                                    + " | source=" + HeadUrlUtil.describe(settings.getSource())
                                    + " | size=" + settings.getSize()
                                    + " | offset=" + describeOffset(head)
                                    + " | backdrop=" + settings.hasBackdrop());
                            String url = settings.resolveUrl();
                            feedback(context, "Image URL: " + (url == null ? "(none)" : url));
                            feedback(context, "Skin site template: " + settings.getProvider());
                            return 1;
                        }))
                .then(ClientCommandManager.literal("reset")
                        .executes(context -> {
                            head.reset();
                            feedback(context, "Player head reset to defaults and hidden.");
                            return 1;
                        }))
                .executes(context -> {
                    feedback(context, "Usage: /xptext head set <username|url> | on | off | toggle | size <px>"
                            + " | move <dx> <dy> | pos <x> <y> | site <template> | backdrop on|off | info | reset");
                    return 1;
                });
    }

    private static String describeOffset(HeadManager head) {
        return "(" + head.getSettings().getOffsetX() + ", " + head.getSettings().getOffsetY() + ")";
    }

    private static void feedback(CommandContext<FabricClientCommandSource> context, String message) {
        context.getSource().sendFeedback(Component.literal(message));
    }
}