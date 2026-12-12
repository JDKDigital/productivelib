package cy.jdkdigital.productivelib.util.harvest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import cy.jdkdigital.productivelib.integrations.pylons.PylonsHarvester;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

public class MinecraftHarvester
{
    public static boolean isCropValid(Level level, BlockPos pos) {
        if (pos == null) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (block instanceof CocoaBlock && state.getValue(CocoaBlock.AGE) == 2) {
            return true;
        }
        if (state.hasProperty(SweetBerryBushBlock.AGE) && state.getValue(SweetBerryBushBlock.AGE) == 3) {
            return true;
        }

        if (block instanceof AttachedStemBlock) {
            return true;
        }

        // Cactus and sugarcane blocks taller than 1 are harvestable
        if (block instanceof CactusBlock || block instanceof SugarCaneBlock) {
            return level.getBlockState(pos.below()).getBlock().equals(state.getBlock());
        }

        if (block instanceof CropBlock cropBlock && !cropBlock.isValidBonemealTarget(level, pos, state)) {
            return true;
        }
        return isPylonsHarvestable(state);
    }

    public static void harvestBlock(Level level, BlockPos pos) {
        BlockState cropBlockState = level.getBlockState(pos);
        Block cropBlock = cropBlockState.getBlock();
        if (cropBlock instanceof AttachedStemBlock stemBlock) {
            BlockState fruitBlock = level.getBlockState(pos.relative(cropBlockState.getValue(HorizontalDirectionalBlock.FACING)));
            if (fruitBlock.is(stemBlock.fruit)) {
                level.destroyBlock(pos.relative(cropBlockState.getValue(HorizontalDirectionalBlock.FACING)), true);
            }
        } else if (cropBlock instanceof SugarCaneBlock || cropBlock instanceof CactusBlock) {
            int i = 0;
            while (i++ < 5 && level.getBlockState(pos.below()).getBlock().equals(cropBlock)) {
                pos = pos.below();
            }
            level.destroyBlock(pos.above(), true);
        } else if (cropBlock instanceof SweetBerryBushBlock) {
            int i = cropBlockState.getValue(SweetBerryBushBlock.AGE);
            if (i > 1) {
                int j = 1 + level.getRandom().nextInt(2);
                var dropStack = cropBlockState.getCloneItemStack(level, pos, false);
                dropStack.setCount(j + (i == 3 ? 1 : 0));
                Block.popResource(level, pos, dropStack);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.2F, 0.8F + level.getRandom().nextFloat() * 0.4F);
                level.setBlock(pos, cropBlockState.setValue(SweetBerryBushBlock.AGE, 1), 2);
            }
        } else {
            // right click crop harvest
            FakePlayer fakePlayer = FakePlayerFactory.get((ServerLevel) level, new GameProfile(HarvestCompatHandler.FARMER_UUID, "productive_farmer"));
            BlockHitResult hit = new BlockHitResult(Vec3.ZERO, Direction.DOWN, pos, true);

            // Fire the right-click-block event so harvest mods (e.g. FTB Ultimine) that listen on it can harvest and replant.
            CommonHooks.onRightClickBlock(fakePlayer, InteractionHand.MAIN_HAND, pos, hit);

            // Otherwise let the crop handle its own right-click harvest.
            if (isCropValid(level, pos)) {
                fakePlayer.gameMode.useItemOn(fakePlayer, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
            }

            // If it's still not harvested, drop its loot and reset it, or destroy it as a last resort.
            if (isCropValid(level, pos) && !harvestAndReplant(level, pos) && !harvestWithPylons(level, pos)) {
                level.destroyBlock(pos, true);
            }
        }
    }

    private static boolean isPylonsHarvestable(BlockState state) {
        return ModList.get().isLoaded("pylons") && PylonsHarvester.isHarvestable(state);
    }

    private static boolean harvestWithPylons(Level level, BlockPos pos) {
        if (!ModList.get().isLoaded("pylons") || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        return PylonsHarvester.harvest(serverLevel, pos, serverLevel.getBlockState(pos));
    }

    private static boolean harvestAndReplant(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockState state = serverLevel.getBlockState(pos);
        if (!(state.getBlock() instanceof CropBlock crop) || crop.getAge(state) < crop.getMaxAge()) {
            return false;
        }
        ItemStack seed = state.getCloneItemStack(serverLevel, pos, false);
        boolean seedWithheld = seed.isEmpty();
        for (ItemStack drop : Block.getDrops(state, serverLevel, pos, serverLevel.getBlockEntity(pos))) {
            if (!seedWithheld && ItemStack.isSameItemSameComponents(drop, seed)) {
                drop.shrink(1);
                seedWithheld = true;
            }
            if (!drop.isEmpty()) {
                Block.popResource(serverLevel, pos, drop);
            }
        }
        serverLevel.setBlockAndUpdate(pos, crop.getStateForAge(0));
        return true;
    }
}
