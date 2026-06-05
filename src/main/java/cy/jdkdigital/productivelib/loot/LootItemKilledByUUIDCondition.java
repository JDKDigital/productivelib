package cy.jdkdigital.productivelib.loot;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import cy.jdkdigital.productivelib.ProductiveLib;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Set;
import java.util.UUID;

public record LootItemKilledByUUIDCondition(UUID uuid) implements LootItemCondition
{
   public static MapCodec<LootItemKilledByUUIDCondition> CODEC = RecordCodecBuilder.mapCodec(
           builder -> builder
                   .group(UUIDUtil.CODEC.fieldOf("uuid").forGetter(LootItemKilledByUUIDCondition::uuid))
                   .apply(builder, LootItemKilledByUUIDCondition::new));

   @Override
   public MapCodec<? extends LootItemCondition> codec() {
      return ProductiveLib.KILLED_BY_UUID.get();
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return ImmutableSet.of(LootContextParams.LAST_DAMAGE_PLAYER);
   }

   @Override
   public boolean test(LootContext context) {
      if (context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER)) {
         return context.getParameter(LootContextParams.LAST_DAMAGE_PLAYER).getUUID().equals(uuid);
      }
      return false;
   }

   public static Builder builder(final UUID uuid) {
      return new Builder(uuid);
   }

   public static class Builder implements LootItemCondition.Builder {
      private final UUID uuid;

      public Builder(UUID uuid) {
         this.uuid = uuid;
      }

      @Override
      public LootItemCondition build() {
         return new LootItemKilledByUUIDCondition(this.uuid);
      }
   }
}