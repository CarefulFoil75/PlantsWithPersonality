package net.carefulfoil75.core;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

import static net.carefulfoil75.init.ModRegistries.GROWING_CONDITIONS_KEY;

public class GrowingConditionsLookup {

    public static Optional<GrowingConditions> getConditionsForBlock(BlockGetter getter, BlockState block) {

        // 1. LevelReader cleanly guarantees registry access. Most BlockGetters (like Level) implement this!
        if (getter instanceof LevelReader levelReader) {
            RegistryAccess registryAccess = levelReader.registryAccess();

            try {
                // 2. Safely grab your custom datapack registry lookup layer
                HolderLookup.RegistryLookup<GrowingConditions> registry =
                        registryAccess.lookupOrThrow(GROWING_CONDITIONS_KEY);

                // 3. FIX FOR `.map`: Query the BuiltInRegistries directly to find the block's identifier safely
                Identifier blockId = BuiltInRegistries.BLOCK.getKey(block.getBlock());

                if (blockId != null) {
                    // 4. Target the datapack key using your block path
                    ResourceKey<GrowingConditions> dataKey = ResourceKey.create(GROWING_CONDITIONS_KEY, blockId);

                    // 5. Query the holder wrapper
                    Optional<Holder.Reference<GrowingConditions>> holderOpt = registry.get(dataKey);

                    if (holderOpt.isPresent()) {
                        // Extract the raw class value directly out of the Holder
                        return Optional.of(holderOpt.get().value());
                    }
                }
            } catch (IllegalStateException e) {
                return Optional.empty(); // Dynamic registry wasn't built yet
            }
        }

        return Optional.empty();
    }

}
