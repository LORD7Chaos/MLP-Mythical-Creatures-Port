package com.lord.mythical_creatures_port.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;

final class CreatureBossBar {
    private final BossInfoServer info;
    private final Set<EntityPlayerMP> tracked = new HashSet<>();
    private static final double RANGE_SQ = 128D * 128D;

    CreatureBossBar(LegacyCreature mob) {
        info = new BossInfoServer(mob.getDisplayName(), color(mob), BossInfo.Overlay.PROGRESS);
        info.setPercent(1F);
    }

    static boolean supports(LegacyCreature.Kind kind) {
        switch (kind) {
            case HYDRA: case CRABZILLA: case WINDIGO: case SPIKEZILLA:
            case URSA_MAJOR: case KING_BOWSER: case TWILIGHT_SPARKLE:
            case RAINBOW_DASH: case APPLEJACK: case RAINBOW_CENTIPEDE:
            case LEVIATHAN: case IRON_WILL: return true;
            default: return false;
        }
    }

    private static BossInfo.Color color(LegacyCreature mob) {
        switch (mob.kind()) {
            case WINDIGO: return mob.getHealth() <= 750F ? BossInfo.Color.RED : mob.getHealth() <= 2500F ? BossInfo.Color.YELLOW : BossInfo.Color.BLUE;
            case CRABZILLA: return mob.getHealth() < 250F ? BossInfo.Color.RED : mob.getHealth() < 750F ? BossInfo.Color.YELLOW : BossInfo.Color.BLUE;
            case RAINBOW_DASH: return mob.getHealth() < 150F ? BossInfo.Color.RED : mob.getHealth() < 300F ? BossInfo.Color.YELLOW : BossInfo.Color.BLUE;
            case URSA_MAJOR: case TWILIGHT_SPARKLE: return BossInfo.Color.PURPLE;
            case APPLEJACK: return BossInfo.Color.GREEN;
            default: return BossInfo.Color.RED;
        }
    }

    private boolean show(LegacyCreature mob, EntityPlayerMP player) {
        return mob.isEntityAlive() && !mob.isPet() && !mob.isReinforcement()
            && player.isEntityAlive() && player.world == mob.world && mob.getDistanceSq(player) <= RANGE_SQ;
    }

    void track(LegacyCreature mob, EntityPlayerMP player) {
        tracked.add(player);
        if (show(mob, player)) info.addPlayer(player);
    }

    void untrack(EntityPlayerMP player) {
        tracked.remove(player);
        info.removePlayer(player);
    }

    void tick(LegacyCreature mob) {
        info.setName(mob.getDisplayName());
        info.setPercent(MathHelper.clamp(mob.getHealth() / Math.max(1F, mob.getMaxHealth()), 0F, 1F));
        info.setColor(color(mob));
        Iterator<EntityPlayerMP> it = tracked.iterator();
        while (it.hasNext()) {
            EntityPlayerMP player = it.next();
            if (player.world != mob.world || player.isDead) {
                info.removePlayer(player);
                it.remove();
            } else if (show(mob, player)) info.addPlayer(player);
            else info.removePlayer(player);
        }
    }

    void clear() {
        for (EntityPlayerMP player : new ArrayList<>(info.getPlayers())) {
            info.removePlayer(player);
        }
        tracked.clear();
    }
}
