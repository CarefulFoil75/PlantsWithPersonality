package net.carefulfoil75.mixin;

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
        int[] waterPreference = {7, 7, 7, 7, 7, 7, 7, 7};
        //add water level
        short waterLevel = 2;

        speed *= (((float) (15 - Math.abs(waterLevel - waterPreference[moonPhase]))) / 15);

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
