package com.customskilltree.client;

import com.customskilltree.CustomSkillTreeMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = CustomSkillTreeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CompactHealthHud {
    private static final ResourceLocation ICONS = new ResourceLocation("minecraft", "textures/gui/icons.png");

    private CompactHealthHud() {}

    @SubscribeEvent
    public static void onRenderOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        if (!(mc.gui instanceof ForgeGui gui)) return;

        float maxHealth = player.getMaxHealth();
        // Keep normal hearts at 10 hearts (20 HP) or less; switch to 1 compact bar above 10 hearts
        if (maxHealth <= 20.0F) return;

        event.setCanceled(true);

        int screenW = event.getWindow().getGuiScaledWidth();
        int screenH = event.getWindow().getGuiScaledHeight();
        int x = screenW / 2 - 91;
        int y = screenH - gui.leftHeight;
        gui.leftHeight += 10; // Keep armor bar right above this bar

        float health = Mth.clamp(player.getHealth(), 0.0F, maxHealth);
        float absorption = Math.max(0.0F, player.getAbsorptionAmount());
        float ratio = maxHealth > 0.0F ? health / maxHealth : 0.0F;

        GuiGraphics g = event.getGuiGraphics();

        // Draw 9x9 vanilla heart icon on the left
        g.blit(ICONS, x, y, 16, 0, 9, 9);
        g.blit(ICONS, x, y, 52, 0, 9, 9);

        // Draw compact bar right next to the heart (total width = 81px, matches vanilla row)
        int barX = x + 11;
        int barW = 70;
        int barH = 9;

        int fillColor;
        if (player.hasEffect(MobEffects.WITHER)) {
            fillColor = 0xFF4B3A4E;
        } else if (player.hasEffect(MobEffects.POISON)) {
            fillColor = 0xFF8FB830;
        } else if (player.isFreezing()) {
            fillColor = 0xFF4CC3F0;
        } else {
            fillColor = 0xFFD93838;
        }

        g.fill(barX, y, barX + barW, y + barH, 0xFF111111);
        g.fill(barX + 1, y + 1, barX + barW - 1, y + barH - 1, 0xFF2B2B2B);

        int fillW = Mth.clamp(Math.round(ratio * (barW - 2)), 0, barW - 2);
        if (fillW > 0) {
            g.fill(barX + 1, y + 1, barX + 1 + fillW, y + barH - 1, fillColor);
            g.fill(barX + 1, y + 1, barX + 1 + fillW, y + 2, 0x33FFFFFF);
        }

        // Exact heart count (2 HP = 1 heart)
        Component label = Component.literal(formatHearts(health) + "/" + formatHearts(maxHealth))
                .withStyle(ChatFormatting.WHITE);
        if (absorption > 0.0F) {
            label = label.copy().append(
                    Component.literal(" +" + formatHearts(absorption)).withStyle(ChatFormatting.GOLD)
            );
        }

        int textW = mc.font.width(label);
        int maxTextW = barW - 4;
        if (textW > maxTextW) {
            float scale = (float) maxTextW / (float) textW;
            PoseStack pose = g.pose();
            pose.pushPose();
            float cx = barX + barW / 2.0F;
            float cy = y + barH / 2.0F;
            pose.translate(cx, cy, 0.0F);
            pose.scale(scale, scale, 1.0F);
            g.drawCenteredString(mc.font, label, 0, -4, 0xFFFFFFFF);
            pose.popPose();
        } else {
            g.drawCenteredString(mc.font, label, barX + barW / 2, y + 1, 0xFFFFFFFF);
        }
    }

    private static String formatHearts(float hp) {
        float hearts = hp / 2.0F;
        if (Math.abs(hearts - Math.round(hearts)) < 0.05F) {
            return String.valueOf(Math.round(hearts));
        }
        return String.format(Locale.ROOT, "%.1f", hearts);
    }
}
