package com.customskilltree.event;

import com.customskilltree.CustomSkillTreeMod;
import com.customskilltree.capability.PlayerSkillDataProvider;
import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.command.SkillTreeCommands;
import com.customskilltree.data.SkillTreeStorage;
import com.customskilltree.effect.SkillEffectHelper;
import com.customskilltree.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CommonEvents {
    private static final ResourceLocation CAP_ID =
            new ResourceLocation(CustomSkillTreeMod.MOD_ID, "skill_data");

    @SubscribeEvent
    public void onServerAboutToStart(ServerAboutToStartEvent event) {
        SkillTreeStorage.loadOrCreate();
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        SkillTreeCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(SkillTreeCapabilities.SKILL_DATA).isPresent()) {
                PlayerSkillDataProvider provider = new PlayerSkillDataProvider();
                event.addCapability(CAP_ID, provider);
                event.addListener(provider::invalidate);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(oldData ->
                    event.getEntity().getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(newData ->
                            newData.copyFrom(oldData)));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> {
            data.markInitialized(SkillTreeStorage.get().startingPoints);
            SkillEffectHelper.applyPerks(player, data);
            ModNetwork.sendTree(player);
            ModNetwork.sendProgress(player, data);
        });
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SkillEffectHelper.applyPerks(player);
        ModNetwork.sendTree(player);
        ModNetwork.sendProgress(player);
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SkillEffectHelper.applyPerks(player);
        ModNetwork.sendProgress(player);
    }

    @SubscribeEvent
    public void onLevelChange(PlayerXpEvent.LevelChange event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int delta = event.getLevels();
        if (delta <= 0) return;

        int newLevel = player.experienceLevel + delta;
        int lpp = Math.max(1, SkillTreeStorage.get().levelsPerPoint);

        player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> {
            if (newLevel > data.getHighestLevel()) {
                int oldAwarded = data.getHighestLevel() / lpp;
                int newAwarded = newLevel / lpp;
                data.setHighestLevel(newLevel);
                int gain = newAwarded - oldAwarded;
                if (gain > 0) {
                    data.addPoints(gain);
                    ModNetwork.sendProgress(player, data);
                }
            }
        });
    }
}
