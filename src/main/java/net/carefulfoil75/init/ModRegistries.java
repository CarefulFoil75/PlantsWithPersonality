package net.carefulfoil75.init;

import net.carefulfoil75.core.GrowingConditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import static net.carefulfoil75.PlantsWithPersonality.MOD_ID;

public class ModRegistries {
    // Defines your dynamic datapack registry name: examplemod:crop_growth_settings
    public static final ResourceKey<Registry<GrowingConditions>> GROWING_CONDITIONS_KEY =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(MOD_ID, "growing_conditions"));
}