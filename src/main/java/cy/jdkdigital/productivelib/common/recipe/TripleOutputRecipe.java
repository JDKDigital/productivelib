package cy.jdkdigital.productivelib.common.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.Optional;

public abstract class TripleOutputRecipe implements Recipe<RecipeInput>
{
    private final Ingredient input;
    private final ItemStackTemplate output;
    private final Optional<ItemStackTemplate> secondary;
    private final Optional<ItemStackTemplate> tertiary;

    public TripleOutputRecipe(Ingredient input, ItemStackTemplate output, Optional<ItemStackTemplate> secondary, Optional<ItemStackTemplate> tertiary) {
        this.input = input;
        this.output = output;
        this.secondary = secondary;
        this.tertiary = tertiary;
    }

    public Ingredient input() {
        return input;
    }

    public ItemStackTemplate outputTemplate() {
        return output;
    }

    public Optional<ItemStackTemplate> secondaryTemplate() {
        return secondary;
    }

    public Optional<ItemStackTemplate> tertiaryTemplate() {
        return tertiary;
    }

    public ItemStack output() {
        return output.create();
    }

    public ItemStack secondary() {
        return secondary.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    public ItemStack tertiary() {
        return tertiary.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean matches(RecipeInput container, Level level) {
        return input.test(container.getItem(0)); // TODO change slot number to var
    }

    @Override
    public ItemStack assemble(RecipeInput container) {
        return ItemStack.EMPTY;
    }

    public ItemStack getResult() {
        return this.output.create();
    }

    public static <T extends TripleOutputRecipe> RecipeSerializer<T> createSerializer(Factory<T> constructor) {
        MapCodec<T> codec = RecordCodecBuilder.mapCodec(
                builder -> builder.group(
                                Ingredient.CODEC.fieldOf("input").forGetter(TripleOutputRecipe::input),
                                ItemStackTemplate.CODEC.fieldOf("output").forGetter(TripleOutputRecipe::outputTemplate),
                                ItemStackTemplate.CODEC.optionalFieldOf("secondary").forGetter(TripleOutputRecipe::secondaryTemplate),
                                ItemStackTemplate.CODEC.optionalFieldOf("tertiary").forGetter(TripleOutputRecipe::tertiaryTemplate)
                        )
                        .apply(builder, constructor::create)
        );
        StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                TripleOutputRecipe::input,
                ItemStackTemplate.STREAM_CODEC,
                TripleOutputRecipe::outputTemplate,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC),
                TripleOutputRecipe::secondaryTemplate,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC),
                TripleOutputRecipe::tertiaryTemplate,
                constructor::create
        );
        return new RecipeSerializer<>(codec, streamCodec);
    }

    @FunctionalInterface
    public interface Factory<T extends TripleOutputRecipe> {
        T create(Ingredient input, ItemStackTemplate output, Optional<ItemStackTemplate> secondary, Optional<ItemStackTemplate> tertiary);
    }
}
