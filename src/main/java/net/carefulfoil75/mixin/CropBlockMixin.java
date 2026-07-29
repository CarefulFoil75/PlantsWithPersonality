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

        for(int xx = -1; xx <= 1; ++xx) {
            for(int zz = -1; zz <= 1; ++zz) {
                float blockSpeed;
                label77: {
                    blockSpeed = 0.0F;
                    BlockState blockState = level.getBlockState(below.offset(xx, 0, zz));
                    TriState soilDecision = blockState.canSustainPlant(level, below.offset(xx, 0, zz), Direction.UP, blockState);
                    if (soilDecision.isDefault()) {
                        if (!blockState.is(BlockTags.GROWS_CROPS)) {
                            break label77;
                        }
                    } else if (!soilDecision.isTrue()) {
                        break label77;
                    }

                    blockSpeed = 1.0F;
                    if (blockState.isFertile(level, pos.offset(xx, 0, zz)) || true) {
                        blockSpeed = 3.0F;
                    }
                }

                if (xx != 0 || zz != 0) {
                    blockSpeed /= 4.0F;
                }

                speed += blockSpeed;
            }
        }

        Minecraft client = Minecraft.getInstance();
        long day = client.level.getGameTime() / 24000L;
        short moonPhase = (short) (day % 8);
        //data
        int[] waterPreference = {7, 7, 7, 7, 7, 7, 7, 7};
        //add water level
        short waterLevel = 2;

        speed *= (((float) (15 - Math.abs(waterLevel - waterPreference[moonPhase]))) / 15);

        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        boolean horizontal = level.getBlockState(west).is(type) || level.getBlockState(east).is(type);
        boolean vertical = level.getBlockState(north).is(type) || level.getBlockState(south).is(type);
        if (horizontal && vertical) {
            speed /= 2.0F;
        } else {
            boolean diagonal = level.getBlockState(west.north()).is(type) || level.getBlockState(east.north()).is(type) || level.getBlockState(east.south()).is(type) || level.getBlockState(west.south()).is(type);
            if (diagonal) {
                speed /= 2.0F;
            }
        }
        System.out.println("speed: " + speed);
        System.out.println("day: " + day);
        System.out.println("moon: " + moonPhase);
        return speed;
    }
}
