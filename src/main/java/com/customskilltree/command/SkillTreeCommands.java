package com.customskilltree.command;

import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.data.SkillTreeStorage;
import com.customskilltree.effect.SkillEffectHelper;
import com.customskilltree.network.ModNetwork;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SkillTreeCommands {
    private SkillTreeCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("skilltree")
                .then(Commands.literal("path")
                        .executes(ctx -> {
                            String path = SkillTreeStorage.getFilePath().toAbsolutePath().toString();
                            ctx.getSource().sendSuccess(() -> Component.literal("Skill Tree file: " + path), false);
                            return 1;
                        }))
                .then(Commands.literal("reload")
                        .requires(src -> src.hasPermission(2))
                        .executes(ctx -> {
                            SkillTreeStorage.loadOrCreate();
                            for (ServerPlayer p : ctx.getSource().getServer().getPlayerList().getPlayers()) {
                                SkillEffectHelper.applyPerks(p);
                            }
                            ModNetwork.sendTreeToAll(ctx.getSource().getServer());
                            int count = SkillTreeStorage.get().nodes.size();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Reloaded " + count + " skill nodes."), true);
                            return 1;
                        }))
                .then(Commands.literal("addpoints")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(-1000, 1000))
                                        .executes(ctx -> {
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            target.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> {
                                                data.addPoints(amount);
                                                ModNetwork.sendProgress(target, data);
                                            });
                                            ctx.getSource().sendSuccess(() -> Component.literal(
                                                    "Changed " + target.getName().getString() + " skill points by " + amount), true);
                                            return 1;
                                        }))))
                .then(Commands.literal("reset")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                    int refunded = SkillEffectHelper.resetSkills(target);
                                    ModNetwork.sendProgress(target);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Reset " + target.getName().getString() + " (refunded " + refunded + " pts)."), true);
                                    return 1;
                                }))));
    }
}
