package net.wsam.mikasa;

import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import net.minecraft.resources.Identifier;

/** Binds models/item/mikasa_totem.geo.json, animations/item/mikasa_totem.animation.json, textures/item/mikasa_totem.png */
public class MikasaItemRenderer extends GeoItemRenderer<MikasaTotemItem> {   // VERIFY generics in GeckoLib 5
    public MikasaItemRenderer() {
        super(new DefaultedItemGeoModel<>(Identifier.fromNamespaceAndPath(MikasaMod.ID, "mikasa_totem")));
    }
}
