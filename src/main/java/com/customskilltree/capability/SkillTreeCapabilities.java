package com.customskilltree.capability;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class SkillTreeCapabilities {
    public static final Capability<PlayerSkillData> SKILL_DATA =
            CapabilityManager.get(new CapabilityToken<>() {});

    private SkillTreeCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerSkillData.class);
    }
}
