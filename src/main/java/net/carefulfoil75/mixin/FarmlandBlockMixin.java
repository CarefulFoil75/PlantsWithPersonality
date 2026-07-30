package net.carefulfoil75.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public class FarmlandBlockMixin {
    @Shadow
    @Final
    public static IntegerProperty MOISTURE;
    //
    /**
     * @author
     * CarefulFoil75
     * @reason
     * Rework farmland moisture levels for PlantsWithPersonality
     */
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    protected void randomTickMixin(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        int moistureMax = 0;
        int tempMoistureMax = 0;
        for(BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (state.canBeHydrated(level, pos, level.getFluidState(blockPos), blockPos)) {
                BlockPos waterDist = blockPos.subtract(pos);
                tempMoistureMax = 7 - (Math.abs(waterDist.getX()) + Math.abs(waterDist.getX()) + Math.abs(waterDist.getX()));
                if(tempMoistureMax > moistureMax)
                {
                    moistureMax = tempMoistureMax;
                }
            }
        }

        int moisture = (Integer)state.getValue(MOISTURE);
        if (level.isRainingAt(pos.above()) && (moisture < moistureMax))
        {
            level.setBlock(pos, (BlockState)state.setValue(MOISTURE, moisture + 1), 2);
        }
        else
        {
            level.setBlock(pos, (BlockState)state.setValue(MOISTURE, moisture - 1), 2);
        }

    }
}
