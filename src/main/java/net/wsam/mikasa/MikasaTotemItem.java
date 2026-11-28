package net.wsam.mikasa;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.manager.AnimatableManager;           // VERIFY package in GeckoLib 5
import software.bernie.geckolib.animation.*;                                    // VERIFY
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;

public class MikasaTotemItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final String[] LOOPS = {"idle_day","idle_night","idle_rain","walk","sprint","sneak","swim","eat","drink","mine"};
    private static final String[] ONCE  = {"jump","land","place","attack","hurt","equip","cheer"};

    public MikasaTotemItem(Properties p) {
        super(p);
        GeoItem.registerSyncedAnimatable(this);   // server-side triggering + network sync (documented GeckoLib item API)
    }
    private static RawAnimation anim(String n) { return RawAnimation.begin().thenPlay("animation.mikasa." + n); }
    private static RawAnimation loop(String n) { return RawAnimation.begin().thenLoop("animation.mikasa." + n); }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // transition = 6 ticks: every state change cross-fades from the current pose, so nothing snaps.
        AnimationController<MikasaTotemItem> c = new AnimationController<>("main", 6, state -> PlayState.STOP);
        for (String n : LOOPS) c.triggerableAnim(n, loop(n));
        // one-shots return to the correct idle for the time of day via the next tracker tick
        for (String n : ONCE) c.triggerableAnim(n, anim(n).thenLoop("animation.mikasa.idle_day"));
        controllers.add(c);
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override public boolean isPerspectiveAware() { return true; }

    /** Called by the tracker for each Mikasa stack the player holds (either hand). */
    public void react(ServerPlayer p, ItemStack stack, ServerLevel lvl, String animName) {
        triggerAnim(p, GeoItem.getOrAssignId(stack, lvl), "main", animName);   // exact call shape from GeckoLib wiki
    }
    // VERIFY GeckoLib 5.5.7: renderer provider for items (see wiki.geckolib.com 'Items')
    @Override public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private MikasaItemRenderer renderer;
            @Override public software.bernie.geckolib.renderer.GeoItemRenderer<?> getGeoItemRenderer() {
                if (renderer == null) renderer = new MikasaItemRenderer(); return renderer; }
        });
    }
}
