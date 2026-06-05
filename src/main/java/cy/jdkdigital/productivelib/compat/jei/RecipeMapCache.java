package cy.jdkdigital.productivelib.compat.jei;

import cy.jdkdigital.productivelib.ProductiveLib;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import java.util.Collection;

/**
 * Caches the client-side {@link RecipeMap} delivered by {@link RecipesReceivedEvent}.
 * <p>
 * In 26.1 the client no longer receives all recipes by default; the server-side
 * {@code OnDatapackSyncEvent#sendRecipes(types...)} call ships only the requested
 * {@link RecipeType}s, and they arrive on the client through this event. JEI/EMI plugins
 * read the cached map to populate their recipe pages.
 * <p>
 * This class auto-subscribes under productivelib's mod id; every dependent mod just calls
 * {@link #byType(RecipeType)} or {@link #getRecipeMap()}.
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = ProductiveLib.MODID)
public final class RecipeMapCache
{
    private static RecipeMap recipeMap = RecipeMap.EMPTY;

    private RecipeMapCache() {}

    public static RecipeMap getRecipeMap() {
        return recipeMap;
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
        return recipeMap.byType(type);
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        recipeMap = event.getRecipeMap();
    }
}
