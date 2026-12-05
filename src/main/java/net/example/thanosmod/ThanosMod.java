package net.example.thanosmod;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class ThanosMod implements ModInitializer {
    public static final String MOD_ID = "thanosmod";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModItems.initialize();
    }
}
