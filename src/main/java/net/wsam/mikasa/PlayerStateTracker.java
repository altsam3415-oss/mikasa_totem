package net.wsam.mikasa;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;     // VERIFY name (was UseAnim before 1.21.2)
import java.util.*;

/** Detects player state each tick and triggers the matching Mikasa animation on every Mikasa totem the
 *  player holds - main hand AND offhand - so she reacts no matter which hand is busy. */
public final class PlayerStateTracker {
    private record Mem(String state, int lockUntil, boolean wasGround, double maxFall, long dayKey, boolean holding) {}
    private static final Map<UUID, Mem> MEM = new HashMap<>();
    private static final Map<UUID, String> FORCE = new HashMap<>();

    public static void action(ServerPlayer p, String anim, int lockTicks) {
        Mem m = MEM.getOrDefault(p.getUUID(), new Mem("", 0, true, 0, -1, false));
        if (anim.equals("hurt") || p.tickCount >= m.lockUntil || m.lockUntil - p.tickCount < 4) {
            fire(p, anim);
            MEM.put(p.getUUID(), new Mem(anim, p.tickCount + lockTicks, m.wasGround, m.maxFall, m.dayKey, m.holding));
        }
    }
    static void fire(ServerPlayer p, String anim) {
        ServerLevel lvl = p.level();      // VERIFY: getLevel() vs level() on ServerPlayer in 26.3
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack s = p.getItemInHand(h);
            if (s.getItem() instanceof MikasaTotemItem t) t.react(p, s, lvl, anim);
        }
    }
    public static void tick(ServerPlayer p) {
        Mem m = MEM.getOrDefault(p.getUUID(), new Mem("", 0, true, 0, -1, false));
        boolean holding = p.getMainHandItem().getItem() instanceof MikasaTotemItem || p.getOffhandItem().getItem() instanceof MikasaTotemItem;
        if (!holding) { MEM.put(p.getUUID(), new Mem("", 0, p.onGround(), 0, -1, false)); return; }

        boolean ground = p.onGround();
        double vy = p.getDeltaMovement().y;
        double maxFall = ground ? 0 : Math.max(m.maxFall, p.fallDistance);
        long dayKey = isNight(p) ? 1 : (p.level().isRaining() ? 2 : 0);
        String state = m.state; int lock = m.lockUntil;

        // freshly picked up -> equip flourish, then settle
        if (!m.holding) { fire(p, "equip"); state = "equip"; lock = p.tickCount + 28; }
        else if (p.tickCount >= lock) {
            String want;
            ItemUseAnimation ua = p.isUsingItem() ? p.getUseItem().getUseAnimation() : null;
            double horiz = Math.hypot(p.getDeltaMovement().x, p.getDeltaMovement().z);
            if (p.isSwimming() || (p.isInWater() && !ground)) want = "swim";
            else if (ua == ItemUseAnimation.EAT) want = "eat";
            else if (ua == ItemUseAnimation.DRINK) want = "drink";
            else if (!ground && vy < -0.55) want = "fall";
            else if (!ground && vy > 0.1) want = "jump";
            else if (ground && !m.wasGround && m.maxFall > 2.5) { want = "land"; lock = p.tickCount + 20; }
            else if (ground && !m.wasGround) { want = "land"; lock = p.tickCount + 10; }
            else if (p.isShiftKeyDown() && horiz > 0.01) want = "sneak";
            else if (p.isSprinting() && horiz > 0.05) want = "sprint";
            else if (horiz > 0.03) want = "walk";
            else want = dayKey == 1 ? "idle_night" : dayKey == 2 ? "idle_rain" : "idle_day";
            if (!want.equals(state) || dayKey != m.dayKey && want.startsWith("idle")) { fire(p, want); state = want; }
        }
        MEM.put(p.getUUID(), new Mem(state, lock, ground, maxFall, dayKey, true));
    }
    /** Night = vanilla 13000..23000 ticks of day-time. */
    static boolean isNight(ServerPlayer p) { long t = p.level().getDayTime() % 24000L; return t >= 13000L && t < 23000L; }  // VERIFY getDayTime()
}
