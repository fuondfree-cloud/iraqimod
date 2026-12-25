package com.iraqimod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class IraqiMod implements ModInitializer {
    public static final String ID = "iraqimod";
    private static final List<Item> TAB = new ArrayList<>();

    public static Identifier id(String path) { return Identifier.of(ID, path); }

    private static AbstractBlock.Settings wood() { return AbstractBlock.Settings.create().strength(1.5f).nonOpaque(); }

    private static <T extends Block> T block(String name, T b) {
        Registry.register(Registries.BLOCK, id(name), b);
        item(name, new BlockItem(b, new Item.Settings()));
        return b;
    }

    private static <T extends Item> T item(String name, T i) {
        Registry.register(Registries.ITEM, id(name), i);
        TAB.add(i);
        return i;
    }

    // الأثاث
    public static final StorageBlock FRIDGE = block("fridge", new StorageBlock(wood(), 3));
    public static final StorageBlock COUNTER = block("counter", new StorageBlock(wood(), 3));
    public static final StorageBlock WARDROBE = block("wardrobe", new StorageBlock(wood(), 6));
    public static final StorageBlock BRIDAL_CHEST = block("bridal_chest", new StorageBlock(wood(), 3));
    public static final StorageBlock TABLE = block("table", new StorageBlock(wood(), 1));
    public static final SofaBlock SOFA = block("sofa", new SofaBlock(wood()));
    public static final SeatBlock DOSHAK = block("doshak", new SeatBlock(wood(), 4));
    public static final SeatBlock CUSHION = block("cushion", new SeatBlock(wood(), 6));
    public static final CookerBlock STOVE = block("stove",
            new CookerBlock(wood().luminance(s -> s.get(CookerBlock.LIT) ? 9 : 0), true));
    public static final CookerBlock TANNOUR = block("tannour",
            new CookerBlock(wood().luminance(s -> s.get(CookerBlock.LIT) ? 12 : 0), false));
    public static final CookerBlock HEATER = block("heater",
            new CookerBlock(wood().luminance(s -> s.get(CookerBlock.LIT) ? 14 : 0), false));
    public static final SwitchBlock TV = block("tv",
            new SwitchBlock(wood().luminance(s -> s.get(SwitchBlock.ON) ? 10 : 0), SwitchBlock.Kind.TV));
    public static final SwitchBlock COOLER = block("cooler", new SwitchBlock(wood(), SwitchBlock.Kind.COOLER));
    public static final SamovarBlock SAMOVAR = block("samovar", new SamovarBlock(wood()));
    public static final WaterJarBlock WATER_JAR = block("water_jar", new WaterJarBlock(wood()));
    public static final RoofBedBlock ROOF_BED = block("roof_bed", new RoofBedBlock(wood()));

    // الأكل والشرب
    public static final Item BREAD = item("iraqi_bread", new SnackItem(new Item.Settings(), false, 5, 2f));
    public static final Item CHAI = item("chai", new SnackItem(new Item.Settings().maxCount(16), true, 2, 4f));

    public static final Item CHIPS_OPEN = item("chips_open",
            new SnackItem(new Item.Settings().maxDamage(5), false, 2, 1f));
    public static final Item CHIPS = item("chips",
            new ClosedSnackItem(new Item.Settings(), CHIPS_OPEN, SoundEvents.BLOCK_WOOL_BREAK));
    public static final Item CAN_OPEN = item("juice_can_open",
            new SnackItem(new Item.Settings().maxDamage(4), true, 1, 4f));
    public static final Item CAN = item("juice_can",
            new ClosedSnackItem(new Item.Settings(), CAN_OPEN, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN));
    public static final Item CARTON_OPEN = item("juice_box_open",
            new SnackItem(new Item.Settings().maxDamage(4), true, 1, 4f));
    public static final Item CARTON = item("juice_box",
            new ClosedSnackItem(new Item.Settings(), CARTON_OPEN, SoundEvents.BLOCK_LEVER_CLICK));
    public static final Item CAKE_OPEN = item("cake_open",
            new SnackItem(new Item.Settings().maxDamage(3), false, 4, 2f));
    public static final Item CAKE = item("cake_box",
            new ClosedSnackItem(new Item.Settings(), CAKE_OPEN, SoundEvents.BLOCK_CHEST_OPEN));

    // البناء والصبغ
    public static final Block YELLOW_BRICK = block("yellow_brick",
            new Block(AbstractBlock.Settings.create().strength(2f, 6f).requiresTool()));
    public static final Item ROLLER = item("paint_roller",
            new PaintRollerItem(new Item.Settings().maxCount(1), null));
    public static final Map<DyeColor, Item> ROLLERS = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, PaintBlock> PAINTS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName();
            block("paint_bucket_" + name, new PaintBucketBlock(wood(), color));
            ROLLERS.put(color, item("paint_roller_" + name,
                    new PaintRollerItem(new Item.Settings().maxCount(1), color)));
            PAINTS.put(color, Registry.register(Registries.BLOCK, id("paint_" + name), new PaintBlock(
                    AbstractBlock.Settings.create().noCollision().breakInstantly().replaceable().dropsNothing()
                            .pistonBehavior(PistonBehavior.DESTROY))));
        }
    }

    public static BlockEntityType<StorageBlockEntity> STORAGE_BE;
    public static BlockEntityType<CookerBlockEntity> COOKER_BE;
    public static EntityType<SeatEntity> SEAT;

    @Override
    public void onInitialize() {
        STORAGE_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("storage"),
                BlockEntityType.Builder.create(StorageBlockEntity::new,
                        FRIDGE, COUNTER, WARDROBE, BRIDAL_CHEST, TABLE, SOFA).build(null));
        COOKER_BE = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("cooker"),
                BlockEntityType.Builder.create(CookerBlockEntity::new, STOVE, TANNOUR, HEATER).build(null));
        SEAT = Registry.register(Registries.ENTITY_TYPE, id("seat"),
                EntityType.Builder.<SeatEntity>create(SeatEntity::new, SpawnGroup.MISC)
                        .dimensions(0.01f, 0.01f).build("seat"));
        Registry.register(Registries.ITEM_GROUP, id("main"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(SOFA))
                .displayName(Text.translatable("itemGroup.iraqimod"))
                .entries((context, entries) -> TAB.forEach(entries::add))
                .build());
    }
}
