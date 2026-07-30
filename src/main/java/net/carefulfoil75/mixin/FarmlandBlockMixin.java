package net.carefulfoil75.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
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

import static net.minecraft.world.level.block.FarmlandBlock.turnToDirt;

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
    @Overwrite()
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int moistureMax = 0;
        int tempMoistureMax = 0;
        for(BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (state.canBeHydrated(level, pos, level.getFluidState(blockPos), blockPos)) {
                BlockPos waterDist = blockPos.subtract(pos);
                tempMoistureMax = 8 - (Math.abs(waterDist.getX()) + Math.abs(waterDist.getY()) + Math.abs(waterDist.getZ()));
                if(tempMoistureMax > moistureMax)
                {
                    moistureMax = tempMoistureMax;
                    System.out.println("Current moistureMax: " + moistureMax);
                    System.out.println("Current X: " + Math.abs(waterDist.getX()));
                    System.out.println("Current Y: " + Math.abs(waterDist.getY()));
                    System.out.println("Current Z: " + Math.abs(waterDist.getZ()));
                }
            }
        }

        int moisture = (Integer)state.getValue(MOISTURE);
        if ((level.isRainingAt(pos.above()) && moisture < 7) || (moisture < moistureMax))
        {
            level.setBlock(pos, (BlockState)state.setValue(MOISTURE, moisture + 1), 2);
        }
        else if((level.isRainingAt(pos.above()) && moisture == 7))
        {

        }
        else if(moisture > 0 && moisture != moistureMax)
        {
            level.setBlock(pos, (BlockState)state.setValue(MOISTURE, moisture - 1), 2);
        }
        else if(moisture == 0 && !shouldMaintainFarmland(level, pos))
        {
            turnToDirt((Entity)null, state, level, pos);
        }
        System.out.println("Current moisture: " + moisture);

    }

    @Shadow
    private static boolean shouldMaintainFarmland(BlockGetter level, BlockPos pos) {
        throw new AssertionError();
    }
}
