package cy.jdkdigital.productivelib.registry;

import cy.jdkdigital.productivelib.ProductiveLib;
import cy.jdkdigital.productivelib.common.item.FilterUpgradeItem;
import cy.jdkdigital.productivelib.common.item.UpgradeItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.function.Function;

public class LibItems
{
    public static final DeferredItem<Item> UPGRADE_BASE = createItem("upgrade_base", Item::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_PRODUCTIVITY = createItem("upgrade_productivity", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_PRODUCTIVITY_2 = createItem("upgrade_productivity_2", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_PRODUCTIVITY_3 = createItem("upgrade_productivity_3", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_PRODUCTIVITY_4 = createItem("upgrade_productivity_4", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_TIME = createItem("upgrade_time", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_TIME_2 = createItem("upgrade_time_2", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_RANGE = createItem("upgrade_range", UpgradeItem::new);
    public static final DeferredItem<FilterUpgradeItem> UPGRADE_ENTITY_FILTER = createItem("upgrade_entity_filter", FilterUpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_SIMULATOR = createItem("upgrade_simulator", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_CHILD = createItem("upgrade_child", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_ADULT = createItem("upgrade_adult", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_GENE_SAMPLER = createItem("upgrade_gene_sampler", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_BLOCK = createItem("upgrade_block", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_STABILITY = createItem("upgrade_stability", UpgradeItem::new);
    public static final DeferredItem<UpgradeItem> UPGRADE_POLLEN_SIEVE = createItem("upgrade_pollen_sieve", UpgradeItem::new);

    public static <I extends Item> DeferredItem<I> createItem(String name, Function<Item.Properties, ? extends I> factory) {
        return ProductiveLib.ITEMS.registerItem(name, factory);
    }

    public static void register() {
    }
}
