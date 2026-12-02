package com.example.playerhighlight;

import com.example.playerhighlight.HighlightConfig.Kind;
import com.example.playerhighlight.gui.HighlightScreen;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class PlayerHighlightClient implements ClientModInitializer {
    public static final String MOD_ID = "playerhighlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        HighlightConfig.load();

        // Key (default: H, changeable in Options > Controls) opens the menu
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.playerhighlight.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HighlightScreen());
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> registerCommands(dispatcher));
        LOGGER.info("Player Highlight loaded");
    }

    /** Chat screen closes right after a command runs, so open our screen on the next tick. */
    private static int openGui(FabricClientCommandSource source) {
        MinecraftClient client = source.getClient();
        client.send(() -> client.setScreen(new HighlightScreen()));
        return 1;
    }

    private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        LiteralArgumentBuilder<FabricClientCommandSource> root = literal("hl")
                .executes(ctx -> openGui(ctx.getSource()))
                .then(literal("gui").executes(ctx -> openGui(ctx.getSource())))
                .then(literal("toggle").executes(ctx -> {
                    HighlightConfig c = HighlightConfig.INSTANCE;
                    c.enabled = !c.enabled;
                    c.save();
                    return status(ctx.getSource());
                }))
                .then(literal("on").executes(ctx -> {
                    HighlightConfig.INSTANCE.enabled = true;
                    HighlightConfig.INSTANCE.save();
                    return status(ctx.getSource());
                }))
                .then(literal("off").executes(ctx -> {
                    HighlightConfig.INSTANCE.enabled = false;
                    HighlightConfig.INSTANCE.save();
                    return status(ctx.getSource());
                }))
                .then(literal("status").executes(ctx -> status(ctx.getSource())))
                .then(listNode("enemy", Kind.ENEMY))
                .then(listNode("friend", Kind.FRIEND));

        dispatcher.register(root);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> listNode(String label, Kind kind) {
        SuggestionProvider<FabricClientCommandSource> onlinePlayers = (ctx, builder) -> {
            List<String> names = new ArrayList<>();
            if (ctx.getSource().getWorld() != null) {
                ctx.getSource().getWorld().getPlayers().forEach(p -> names.add(p.getName().getString()));
            }
            return CommandSource.suggestMatching(names, builder);
        };
        SuggestionProvider<FabricClientCommandSource> listed = (ctx, builder) ->
                CommandSource.suggestMatching(HighlightConfig.INSTANCE.get(kind), builder);

        Formatting color = kind == Kind.ENEMY ? Formatting.RED : Formatting.GRAY;

        return literal(label)
                .then(literal("add").then(argument("name", StringArgumentType.word())
                        .suggests(onlinePlayers)
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name");
                            boolean added = HighlightConfig.INSTANCE.add(kind, name);
                            ctx.getSource().sendFeedback(Text.literal(
                                    added ? name + " added to " + label + " list"
                                          : name + " is already in " + label + " list").formatted(color));
                            return 1;
                        })))
                .then(literal("remove").then(argument("name", StringArgumentType.word())
                        .suggests(listed)
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "name");
                            boolean removed = HighlightConfig.INSTANCE.remove(kind, name);
                            ctx.getSource().sendFeedback(Text.literal(
                                    removed ? name + " removed from " + label + " list"
                                            : name + " is not in " + label + " list").formatted(color));
                            return 1;
                        })))
                .then(literal("list").executes(ctx -> {
                    var set = HighlightConfig.INSTANCE.get(kind);
                    ctx.getSource().sendFeedback(Text.literal(
                            label + " list (" + set.size() + "): " + (set.isEmpty() ? "-" : String.join(", ", set)))
                            .formatted(color));
                    return 1;
                }))
                .then(literal("clear").executes(ctx -> {
                    HighlightConfig.INSTANCE.clear(kind);
                    ctx.getSource().sendFeedback(Text.literal(label + " list cleared").formatted(color));
                    return 1;
                }));
    }

    private static int status(FabricClientCommandSource source) {
        HighlightConfig c = HighlightConfig.INSTANCE;
        source.sendFeedback(Text.literal("Player Highlight: " + (c.enabled ? "ON" : "OFF"))
                .formatted(c.enabled ? Formatting.GREEN : Formatting.DARK_RED));
        source.sendFeedback(Text.literal("Enemies: " + c.enemies.size() + "  |  Friends: " + c.friends.size())
                .formatted(Formatting.YELLOW));
        return 1;
    }
}
