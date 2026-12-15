package com.rinko1231.peyroscythe.event;

import com.rinko1231.peyroscythe.PeyroScythe;
import com.rinko1231.peyroscythe.config.PeyroScytheConfig;
import com.rinko1231.peyroscythe.spellentity.holy.MundusEntity;
import com.rinko1231.peyroscythe.utils.mundus.TeleportHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Locale;


@Mod.EventBusSubscriber(modid = PeyroScythe.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MundusChatHandler {

    /** 玩家必须距离小球足够近才能念咒。 */
    private static final double ORB_RANGE = 9.0D;

    private MundusChatHandler() {
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null || player.level().isClientSide()) {
            return;
        }

        String said = event.getMessage().getString().trim();
        if (said.isEmpty()) {
            return;
        }

        String lower = said.toLowerCase(Locale.ROOT);
        boolean sanctum = lower.equals("ad sanctum");
        boolean village = lower.equals("ad village");
        boolean legacy = !sanctum && !village && isLegacyIncantation(said);

        if (!sanctum && !village && !legacy) {
            return;
        }

        MundusEntity orb = findNearestOrb(player);
        if (orb == null) {
            return;
        }

        // 咒语不进入公共聊天
        event.setCanceled(true);

        int spellLevel = Math.max(1, orb.getSpellLevel());
        int searchRadius = Math.min(32 + 32 * spellLevel, 160);

        if (sanctum) {
            TeleportHelper.tpToNearestMundusSupport(player, searchRadius, orb);
        } else {
            TeleportHelper.tpToNearestVillage(player, searchRadius, orb);
        }
    }

    private static boolean isLegacyIncantation(String said) {
        if (said.equalsIgnoreCase("mundus") || said.equalsIgnoreCase("ad mundum")) {
            return true;
        }
        String configured = PeyroScytheConfig.mundusIncantation.get();
        return configured != null && !configured.isBlank() && said.equalsIgnoreCase(configured.trim());
    }

    private static MundusEntity findNearestOrb(ServerPlayer player) {
        List<MundusEntity> orbs = player.level().getEntitiesOfClass(
                MundusEntity.class,
                player.getBoundingBox().inflate(ORB_RANGE),
                orb -> orb.isAlive() && !orb.isRemoved() && orb.getUses() > 0);
        MundusEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (MundusEntity orb : orbs) {
            double d = orb.distanceToSqr(player);
            if (d < best) {
                best = d;
                nearest = orb;
            }
        }
        return nearest;
    }
}
