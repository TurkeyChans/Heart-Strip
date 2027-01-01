package com.compacthearts.client;
// Please note that this file is licensed under the  License.
import com.compacthearts.CompactHeartsMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CompactHeartsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CompactHeartsHud {
    private static final int[] c = {
        0xFFD93838, 0xFFE66D1C, 0xFF22A055, 0xFF0D8A7E,
        0xFF2065D6, 0xFF5040C7, 0xFF8E34B5, 0xFFC728A5,
        0xFFE0316A, 0xFF9E1930, 0xFFA05A2C, 0xFF177346
    };

    private CompactHeartsHud() {
    }

    @SubscribeEvent
    public static void draw(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;

        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.hideGui) return;
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        if (!(mc.gui instanceof ForgeGui fg)) return;

        e.setCanceled(true);

        int bx = e.getWindow().getGuiScaledWidth() / 2 - 91;
        int y = e.getWindow().getGuiScaledHeight() - fg.leftHeight;
        fg.leftHeight += 10;

        float m = Math.max(1.0F, p.getMaxHealth());
        float h = Mth.clamp(p.getHealth(), 0.0F, m);
        float ab = Math.max(0.0F, p.getAbsorptionAmount());
        boolean dead = p.isDeadOrDying() || h <= 0.0F;

        int hm = Math.max(1, Mth.ceil(m - 0.001F));
        int hh = dead ? 0 : Math.max(1, Mth.ceil(h - 0.001F));
        int hab = (dead || ab <= 0.0F) ? 0 : Math.max(1, Mth.ceil(ab - 0.001F));
        int htot = hh + hab;

        boolean wi = !dead && p.hasEffect(MobEffects.WITHER);
        boolean po = !dead && p.hasEffect(MobEffects.POISON);
        boolean fz = !dead && p.isFullyFrozen();
        int ft = dead ? 0 : p.getTicksFrozen();
        float fr = ft > 0 ? Math.min(1.0F, (float) ft / Math.max(1, p.getTicksRequiredToFreeze())) : 0.0F;
        boolean rg = !dead && p.hasEffect(MobEffects.REGENERATION);
        boolean ht = !dead && p.hurtTime > 0 && p.hurtTime % 2 == 1;
        boolean hc = mc.level != null && mc.level.getLevelData().isHardcore();

        float t = (mc.level != null ? mc.level.getGameTime() : 0L) + e.getPartialTick();

        int bc = 0xFF262626;
        int bd = hc ? 0xFF2E0A0A : 0xFF141414;

        if (!dead) {
            if (wi) {
                bc = 0xFF43264F;
                bd = 0xFF1E0D26;
            } else if (po) {
                bc = 0xFF6B9E1C;
                bd = 0xFF1F2E09;
            } else if (fz) {
                bc = 0xFF289BD6;
                bd = 0xFF11374D;
            } else {
                int k = Math.max(0, (Math.max(hh, 1) - 1) / 20);
                bc = c[k % c.length];
            }

            if (!wi && !po && !fz && hab <= 0 && htot > 0 && htot <= 4) {
                if (((int) (t / 4.0F) % 2) == 0) {
                    bd = 0xFF7A1C1C;
                }
            }

            if (ht) {
                bd = 0xFFE6E6E6;
            }
        }

        int bw = 81;
        int bh = 9;
        int ix = bx + 1;
        int iy = y + 1;
        int iw = bw - 2;
        int ih = bh - 2;

        GuiGraphics g = e.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        g.fill(bx, y, bx + bw, y + bh, bd);
        g.fill(ix, iy, ix + iw, iy + ih, 0xFF262626);

        if (!dead) {
            float d = Math.max(hm, htot);
            int w1 = hh > 0 ? Math.max(1, Math.round(((float) hh / d) * iw)) : 0;
            int w2 = hab > 0 ? Math.max(1, Math.round(((float) hab / d) * iw)) : 0;

            if (htot >= hm) {
                if (hab > 0) {
                    w1 = Math.min(w1, iw - 1);
                    w2 = iw - w1;
                } else {
                    w1 = iw;
                    w2 = 0;
                }
            } else if (w1 + w2 > iw) {
                w2 = Math.max(0, iw - w1);
            }

            if (w1 > 0) {
                g.fill(ix, iy, ix + w1, iy + ih, bc);
            }

            if (w2 > 0) {
                g.fill(ix + w1, iy, ix + w1 + w2, iy + ih, 0xFFC98A00);
            }

            int wt = w1 + w2;
            if (wt > 0) {
                g.fill(ix, iy, ix + wt, iy + 1, 0x22FFFFFF);
            }

            if (po && wt > 0) {
                int sh = (int) (t * 0.6F);
                for (int i = 0; i < 6; i++) {
                    int px = ix + ((i * 13 + sh) % Math.max(1, wt));
                    int py = iy + 1 + ((i * 3 + (int) (t * 0.35F)) % Math.max(1, ih - 2));
                    if (px + 1 <= ix + wt) {
                        g.fill(px, py, px + 1, py + 1, (i % 2 == 0) ? 0x99BAEE4E : 0x553A5C0C);
                    }
                }
            } else if (wi && wt > 0) {
                int sh = (int) (t * 0.45F);
                for (int i = 0; i < 5; i++) {
                    int x1 = ix + ((i * 17 + sh) % Math.max(1, wt));
                    int x2 = Math.min(ix + wt, x1 + 2);
                    int py = iy + ((i * 5 + sh) % Math.max(1, ih));
                    g.fill(x1, py, x2, py + 1, 0x6616081C);
                }
            }

            if (fz) {
                g.fill(ix, iy, ix + iw, iy + 1, 0x88D8F5FF);
                g.fill(ix, iy + ih - 1, ix + iw, iy + ih, 0x669CE2FF);
                int sh = (int) (t * 0.5F);
                for (int i = 0; i < 4; i++) {
                    int px = ix + ((i * 21 + sh) % Math.max(1, iw - 1));
                    int py = iy + 1 + ((i * 2) % Math.max(1, ih - 2));
                    g.fill(px, py, px + 1, py + 1, 0x99FFFFFF);
                }
            } else if (fr > 0.0F) {
                int fw = Math.max(1, Math.round(fr * 16.0F));
                g.fill(ix, iy, ix + fw, iy + ih, 0x7779D5FF);
                g.fill(ix + iw - fw, iy, ix + iw, iy + ih, 0x7779D5FF);
                g.fill(ix, iy, ix + fw, iy + 1, 0xAAD8F5FF);
                g.fill(ix + iw - fw, iy, ix + iw, iy + 1, 0xAAD8F5FF);
            }

            if (rg && wt > 0) {
                int gw = Math.min(11, wt);
                int o = (int) ((t * 2.5F) % Math.max(1, wt + gw)) - gw;
                int x1 = Math.max(ix, ix + o);
                int x2 = Math.min(ix + wt, ix + o + gw);
                if (x2 > x1) {
                    g.fill(x1, iy, x2, iy + ih, 0x2EFFFFFF);
                }
            }

            if (ht && wt > 0) {
                g.fill(ix, iy, ix + wt, iy + ih, 0x38FFFFFF);
            }
        }

        String s = f(htot) + "/" + f(hm);
        int tw = mc.font.width(s);
        float sc = Math.min(0.75F, (iw - 4.0F) / Math.max(1.0F, (float) tw));

        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(bx + bw / 2.0F, y + bh / 2.0F, 0.0F);
        ps.scale(sc, sc, 1.0F);
        g.drawString(mc.font, s, -Math.round(Math.max(0, tw - 1) / 2.0F), -4, 0xFFFFFFFF, true);
        ps.popPose();

        RenderSystem.disableBlend();
    }

    private static String f(int v) {
        return v % 2 == 0 ? String.valueOf(v / 2) : (v / 2) + ".5";
    }
}
