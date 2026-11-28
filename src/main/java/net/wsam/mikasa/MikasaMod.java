package net.wsam.mikasa;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;     // VERIFY: ResourceLocation was renamed Identifier in recent versions
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DeathProtection;   // VERIFY name/package in 26.3

public class MikasaMod implements ModInitializer {
    public static final String ID = "mikasa_totem";
    public static MikasaTotemItem TOTEM;
    /** true = every vanilla Totem of Undying a player carries is converted into the Mikasa totem. */
    public static final boolean REPLACE_VANILLA_TOTEM = true;

    @Override public void onInitialize() {
        Identifier id = Identifier.fromNamespaceAndPath(ID, "mikasa_totem");
        TOTEM = Registry.register(BuiltInRegistries.ITEM, id,
            new MikasaTotemItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)
                .rarity(Rarity.UNCOMMON)
                .component(DataComponents.DEATH_PROTECTION, DeathProtection.TOTEM_OF_UNDYING)));  // VERIFY: same revive effect as vanilla
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(e -> e.accept(TOTEM));

        // All reactions are decided on the SERVER and synced by GeckoLib, so other players see them too.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (REPLACE_VANILLA_TOTEM && p.tickCount % 10 == 0) swapTotems(p);
                PlayerStateTracker.tick(p);
            }
        });
        AttackBlockCallback.EVENT.register((p, lvl, hand, pos, dir) -> {
            if (p instanceof ServerPlayer sp) PlayerStateTracker.action(sp, "mine", 12); return InteractionResult.PASS; });
        AttackEntityCallback.EVENT.register((p, lvl, hand, ent, hit) -> {
            if (p instanceof ServerPlayer sp) PlayerStateTracker.action(sp, "attack", 12); return InteractionResult.PASS; });
        UseBlockCallback.EVENT.register((p, lvl, hand, hit) -> {
            if (p instanceof ServerPlayer sp && p.getItemInHand(hand).getItem() instanceof BlockItem)
                PlayerStateTracker.action(sp, "place", 9);
            return InteractionResult.PASS; });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((ent, src, amt) -> {
            if (ent instanceof ServerPlayer sp) PlayerStateTracker.action(sp, "hurt", 50); return true; });
    }

    /** Replaces vanilla totems in the whole inventory (hotbar, armor, offhand) with Mikasa totems, keeping custom names. */
    static void swapTotems(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.is(Items.TOTEM_OF_UNDYING)) {
                ItemStack m = new ItemStack(TOTEM, st.getCount());
                var name = st.get(DataComponents.CUSTOM_NAME);
                if (name != null) m.set(DataComponents.CUSTOM_NAME, name);
                inv.setItem(i, m);
            }
        }
    }
}
