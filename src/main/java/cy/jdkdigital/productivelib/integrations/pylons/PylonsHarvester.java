package cy.jdkdigital.productivelib.integrations.pylons;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.permutated.pylons.ModRegistry;
import net.permutated.pylons.recipe.HarvestingRecipe;

import java.util.Optional;

public final class PylonsHarvester
{
    private PylonsHarvester() {}

    public static boolean isHarvestable(BlockState state) {
        return findMatureRecipe(state).isPresent();
    }

    public static boolean harvest(ServerLevel level, BlockPos pos, BlockState state) {
        Optional<HarvestingRecipe> recipe = findMatureRecipe(state);
        if (recipe.isEmpty()) {
            return false;
        }
        HarvestingRecipe harvestingRecipe = recipe.get();
        Block.popResource(level, pos, harvestingRecipe.getOutput().create());
        level.setBlockAndUpdate(pos, state.setValue(harvestingRecipe.getAgeProperty(), harvestingRecipe.getMinAge()));
        return true;
    }

    private static Optional<HarvestingRecipe> findMatureRecipe(BlockState state) {
        return ModRegistry.HARVESTING_REGISTRY.findRecipe(state.getBlock()).filter(recipe -> {
            IntegerProperty ageProperty = recipe.getAgeProperty();
            return ageProperty != null && state.hasProperty(ageProperty) && state.getValue(ageProperty) >= recipe.getMaxAge();
        });
    }
}
