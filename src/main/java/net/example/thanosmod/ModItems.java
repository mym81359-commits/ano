package net.example.thanosmod;

import net.example.thanosmod.item.VenuzdonoaItem;
import net.example.thanosmod.item.InfinityGauntletItem;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public class ModItems {

    // // Venuzdonoa: netherite-class sword
    public static final Item VENUZDONOA = register("venuzdonoa", VenuzdonoaItem::new,
            new Item.Properties()
                    .sword(ToolMaterial.NETHERITE, 5f, -2.2f)
                    .rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    public static final Item INFINITY_GAUNTLET = register("infinity_gauntlet", InfinityGauntletItem::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ThanosMod.id(name));
        Item item = factory.apply(props.setId(key));   // ต้อง setId ก่อนสร้าง Item ใน 26.x
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(VENUZDONOA);
            entries.accept(INFINITY_GAUNTLET);
        });
    }
}
