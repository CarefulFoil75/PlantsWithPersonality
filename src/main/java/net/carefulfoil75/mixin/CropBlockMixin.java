package net.carefulfoil75.mixin;

import net.carefulfoil75.core.GrowingConditions;
import net.carefulfoil75.core.GrowingConditionsLookup;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

import static net.minecraft.world.level.block.FarmlandBlock.MOISTURE;

@Mixin(CropBlock.class)
public class CropBlockMixin {
    /**
     * @author
     * CarefulFoil75
     * @reason
     * Rework grow speed for PlantsWithPersonality
     */
    @Overwrite()
    protected static float getGrowthSpeed(BlockState cropBlockState, BlockGetter level, BlockPos pos) {
        Block type = cropBlockState.getBlock();
        float speed = 1.0F;
        BlockPos below = pos.below();

        Minecraft client = Minecraft.getInstance();
        long day = client.level.getGameTime() / 24000L;
        short moonPhase = (short) (day % 8);
        //data

        //add water level
        int[] lightCondition = new int[]{7, 7, 7, 7, 7, 7, 7, 7};
        int[] waterCondition = new int[]{7, 7, 7, 7, 7, 7, 7, 7};
        int[] soilCondition = new int[]{7, 7, 7, 7, 7, 7, 7, 7};

        BlockState belowState = level.getBlockState(below);
        int moisture = (Integer)belowState.getValue(MOISTURE);

        Optional<GrowingConditions> conditionsOpt = GrowingConditionsLookup.getConditionsForBlock(level, belowState);

        if(!conditionsOpt.isEmpty())
        {
            lightCondition = conditionsOpt.get().moisture().stream().mapToInt(Integer::intValue).toArray();;
            waterCondition = conditionsOpt.get().moisture().stream().mapToInt(Integer::intValue).toArray();;
            soilCondition = conditionsOpt.get().moisture().stream().mapToInt(Integer::intValue).toArray();;
        }

        speed *= (((float) (15 - Math.abs(moisture - waterCondition[moonPhase]))) / 15);

        System.out.println("speed: " + speed);
        System.out.println("day: " + day);
        System.out.println("moon: " + moonPhase);

        if(speed < 0.0001F)
        {
            return 0.0001F;
        }
        return speed;
    }
}
