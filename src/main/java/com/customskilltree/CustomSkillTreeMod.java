package com.customskilltree;

import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.event.CommonEvents;
import com.customskilltree.network.ModNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(CustomSkillTreeMod.MOD_ID)
public class CustomSkillTreeMod {
    public static final String MOD_ID = "customskilltree";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CustomSkillTreeMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(SkillTreeCapabilities::register);
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        LOGGER.info("Custom Skill Tree loaded! Press K in-game to open.");
    }
}
