package carpetsruaddition.superbonemeal;

import carpetsruaddition.CarpetSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
//? if >=26.3 {
/*import net.minecraft.world.level.block.BonemealSource;
*///? }
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

//? if <26.2 {
import static net.minecraft.world.level.block.state.properties.DripstoneThickness.TIP;
import static net.minecraft.world.level.block.state.properties.DripstoneThickness.TIP_MERGE;
//? } else {
/*import static net.minecraft.world.level.block.state.properties.SpeleothemThickness.TIP;
import static net.minecraft.world.level.block.state.properties.SpeleothemThickness.TIP_MERGE;
*///? }

public final class SuperBoneMeal {
    private SuperBoneMeal() {
    }

    public static boolean apply(ItemStack stack, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        boolean eligible = switch (CarpetSettings.superBoneMeal) {
            case "plants" -> isPlant(block);
            case "all" -> isPlant(block) || block instanceof PointedDripstoneBlock
                    || block instanceof AmethystClusterBlock || block instanceof BuddingAmethystBlock;
            default -> false;
        };
        if (!eligible) {
            return false;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }
        if (!grow(serverLevel, pos, state)) {
            return false;
        }
        stack.shrink(1);
        return true;
    }

    private static boolean isPlant(Block block) {
        return block instanceof SugarCaneBlock || block instanceof CactusBlock
                || block instanceof ChorusFlowerBlock || block instanceof NetherWartBlock
                || block instanceof VegetationBlock || block instanceof GrowingPlantBlock;
    }

    private static boolean grow(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof NetherWartBlock) {
            int age = state.getValue(NetherWartBlock.AGE);
            if (age >= 3) {
                return false;
            }
            int growth = switch (level.getRandom().nextInt(4)) {
                case 0 -> 1;
                case 1, 2 -> 2;
                default -> 3;
            };
            return level.setBlockAndUpdate(pos, state.setValue(NetherWartBlock.AGE, Math.min(3, age + growth)));
        }
        if (block instanceof SugarCaneBlock || block instanceof CactusBlock) {
            BlockPos above = pos.above();
            while (level.getBlockState(above).is(block)) {
                above = above.above();
            }
            BlockState placed = block.defaultBlockState();
            return level.isEmptyBlock(above) && placed.canSurvive(level, above) && level.setBlockAndUpdate(above, placed);
        }
        if (block instanceof ChorusFlowerBlock) {
            state.randomTick(level, pos, level.getRandom());
            return level.getBlockState(pos) != state;
        }
        if (block instanceof PointedDripstoneBlock) {
            return growDripstone(level, pos, state.getValue(PointedDripstoneBlock.TIP_DIRECTION));
        }
        if (block instanceof AmethystClusterBlock) {
            return growAmethystBud(level, pos, state);
        }
        if (block instanceof BonemealableBlock target) {
            //? if <26.3 {
            if (target.isValidBonemealTarget(level, pos, state)
                    && target.isBonemealSuccess(level, level.getRandom(), pos, state)) {
                target.performBonemeal(level, level.getRandom(), pos, state);
            //? } else {
            /*if (target.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION)
                    && target.isBonemealSuccess(level, level.getRandom(), pos, state, BonemealSource.INTERACTION)) {
                target.performBonemeal(level, level.getRandom(), pos, state, BonemealSource.INTERACTION);
            *///? }
                return true;
            }
        }
        return false;
    }

    private static boolean growDripstone(ServerLevel level, BlockPos pos, Direction direction) {
        for (int i = 0; i < 16; i++, pos = pos.relative(direction)) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(Blocks.POINTED_DRIPSTONE) || state.getValue(PointedDripstoneBlock.TIP_DIRECTION) != direction) {
                return false;
            }
            if (state.getValue(PointedDripstoneBlock.THICKNESS) != TIP) {
                continue;
            }

            BlockPos next = pos.relative(direction);
            BlockState before = level.getBlockState(next);
            if (before.is(Blocks.POINTED_DRIPSTONE)
                    && before.getValue(PointedDripstoneBlock.THICKNESS) == TIP
                    && before.getValue(PointedDripstoneBlock.TIP_DIRECTION) == direction.getOpposite()) {
                BlockPos downTip = direction == Direction.DOWN ? pos : next;
                placeDripstone(level, downTip, Direction.DOWN, true);
                placeDripstone(level, downTip.below(), Direction.UP, true);
            } else if (before.isAir() || before.is(Blocks.WATER)) {
                placeDripstone(level, next, direction, false);
            }
            return level.getBlockState(next) != before;
        }
        return false;
    }

    private static void placeDripstone(ServerLevel level, BlockPos pos, Direction direction, boolean merged) {
        BlockState placed = Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(PointedDripstoneBlock.TIP_DIRECTION, direction)
                .setValue(PointedDripstoneBlock.THICKNESS, merged ? TIP_MERGE : TIP)
                .setValue(PointedDripstoneBlock.WATERLOGGED, level.getFluidState(pos).isSourceOfType(Fluids.WATER));
        level.setBlockAndUpdate(pos, placed);
    }

    private static boolean growAmethystBud(ServerLevel level, BlockPos pos, BlockState state) {
        Block next;
        if (state.is(Blocks.SMALL_AMETHYST_BUD)) {
            next = Blocks.MEDIUM_AMETHYST_BUD;
        } else if (state.is(Blocks.MEDIUM_AMETHYST_BUD)) {
            next = Blocks.LARGE_AMETHYST_BUD;
        } else if (state.is(Blocks.LARGE_AMETHYST_BUD)) {
            next = Blocks.AMETHYST_CLUSTER;
        } else {
            return false;
        }
        if (!level.setBlockAndUpdate(pos, next.withPropertiesOf(state))) {
            return false;
        }
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }
}
