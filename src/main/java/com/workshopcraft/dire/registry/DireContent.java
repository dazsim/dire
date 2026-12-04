package com.workshopcraft.dire.registry;

import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.armor.FilterKind;
import com.workshopcraft.dire.armor.FilterRecipe;
import com.workshopcraft.dire.armor.MaskItem;
import com.workshopcraft.dire.armor.MaskTier;
import com.workshopcraft.dire.armor.ReinforceRecipe;
import com.workshopcraft.dire.gas.GasBlock;
import com.workshopcraft.dire.lamp.SafetyLampBlock;
import com.workshopcraft.dire.lamp.UraniumLampBlock;
import com.workshopcraft.dire.tonic.TonicCauldronBlock;
import com.workshopcraft.dire.tonic.TonicItem;
import com.workshopcraft.dire.corpse.CorpseEntity;
import com.workshopcraft.dire.meteor.MeteorEntity;
import com.workshopcraft.dire.meteor.VentBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
//? if >=1.21.2 {
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
//?} else if >=1.20.5 {
/*import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.HashMap;
import java.util.LinkedHashMap;
*///?} else {
/*import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
*///?}
//? if >=1.20.5 {
import com.workshopcraft.dire.armor.FilterState;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
//?}

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public final class DireContent {
    public static final TagKey<Block> IGNITES_GAS = TagKey.create(Registries.BLOCK, Dire.id("ignites_gas"));
    public static final TagKey<EntityType<?>> SMALL_GAS_SOURCES = TagKey.create(Registries.ENTITY_TYPE, Dire.id("releases_small_gas"));
    public static final TagKey<EntityType<?>> LARGE_GAS_SOURCES = TagKey.create(Registries.ENTITY_TYPE, Dire.id("releases_large_gas"));
    public static final TagKey<EntityType<?>> RAMMING_MOBS = TagKey.create(Registries.ENTITY_TYPE, Dire.id("ramming_mobs"));
    public static final TagKey<Item> HELD_IGNITES_GAS = TagKey.create(Registries.ITEM, Dire.id("held_ignites_gas"));
    public static final TagKey<Item> REPAIRS_GAS_MASK = TagKey.create(Registries.ITEM, Dire.id("repairs_gas_mask"));
    public static final TagKey<Item> RADIOACTIVE = TagKey.create(Registries.ITEM, Dire.id("radioactive"));
    public static final TagKey<Item> HIGHLY_RADIOACTIVE = TagKey.create(Registries.ITEM, Dire.id("highly_radioactive"));
    public static final TagKey<Item> TONIC_SALT = TagKey.create(Registries.ITEM, Dire.id("tonic_salt"));
    public static final TagKey<Item> TONIC_MINERAL = TagKey.create(Registries.ITEM, Dire.id("tonic_mineral"));
    public static final TagKey<EntityType<?>> IGNORES_URANIUM_LAMP = TagKey.create(Registries.ENTITY_TYPE, Dire.id("ignores_uranium_lamp"));
    public static final TagKey<EntityType<?>> LEAVES_CORPSE = TagKey.create(Registries.ENTITY_TYPE, Dire.id("leaves_corpse"));
    public static final TagKey<EntityType<?>> CORPSE_FLIPS = TagKey.create(Registries.ENTITY_TYPE, Dire.id("corpse_flips"));
    public static final TagKey<EntityType<?>> CORPSE_BONE_PILE = TagKey.create(Registries.ENTITY_TYPE, Dire.id("corpse_bone_pile"));
    public static final TagKey<EntityType<?>> CORPSE_FALLS_SIDEWAYS = TagKey.create(Registries.ENTITY_TYPE, Dire.id("corpse_falls_sideways"));
    public static final TagKey<Item> CORPSE_CUTTING_TOOLS = TagKey.create(Registries.ITEM, Dire.id("corpse_cutting_tools"));
    public static final TagKey<DamageType> REINFORCEMENT_RESISTS = TagKey.create(Registries.DAMAGE_TYPE, Dire.id("reinforcement_resists"));
    public static final ResourceKey<DamageType> GAS_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Dire.id("gas"));
    public static final ResourceKey<DamageType> METEOR_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Dire.id("meteor"));

    //? if >=1.21.2 {
    public static final ArmorMaterial GAS_MASK_MATERIAL = new ArmorMaterial(15, Map.of(ArmorType.HELMET, 1), 10,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, REPAIRS_GAS_MASK,
            ResourceKey.create(EquipmentAssets.ROOT_ID, Dire.id("gas_mask")));

    private static ArmorMaterial maskMaterial(MaskTier t) {
        var sound = switch (t) {
            case COPPER -> SoundEvents.ARMOR_EQUIP_COPPER;
            case IRON -> SoundEvents.ARMOR_EQUIP_IRON;
            case GOLD -> SoundEvents.ARMOR_EQUIP_GOLD;
            case DIAMOND -> SoundEvents.ARMOR_EQUIP_DIAMOND;
            case NETHERITE -> SoundEvents.ARMOR_EQUIP_NETHERITE;
        };
        return new ArmorMaterial(t.durability, Map.of(ArmorType.HELMET, t.defense), t.enchantability, sound, t.toughness, t.knockbackResistance,
                TagKey.create(Registries.ITEM, Dire.id(t.repairTag())), ResourceKey.create(EquipmentAssets.ROOT_ID, Dire.id(t.id)));
    }
    //?} else if >=1.20.5 {
    /*public static final Map<String, Holder<ArmorMaterial>> MATERIALS = new HashMap<>();

    // registered before items: Fabric directly, NeoForge through DeferredHolders
    public static Map<String, ArmorMaterial> armorMaterials() {
        Map<String, ArmorMaterial> out = new LinkedHashMap<>();
        out.put("gas_mask", new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 1), 10, SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(REPAIRS_GAS_MASK), List.of(new ArmorMaterial.Layer(Dire.id("gas_mask"))), 0.0F, 0.0F));
        for (MaskTier t : MaskTier.values()) {
            Holder<SoundEvent> sound = switch (t) {
                case COPPER, IRON -> SoundEvents.ARMOR_EQUIP_IRON;
                case GOLD -> SoundEvents.ARMOR_EQUIP_GOLD;
                case DIAMOND -> SoundEvents.ARMOR_EQUIP_DIAMOND;
                case NETHERITE -> SoundEvents.ARMOR_EQUIP_NETHERITE;
            };
            TagKey<Item> repair = TagKey.create(Registries.ITEM, Dire.id(t.repairTag()));
            out.put(t.id, new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, t.defense), t.enchantability, sound,
                    () -> Ingredient.of(repair), List.of(new ArmorMaterial.Layer(Dire.id(t.id))), t.toughness, t.knockbackResistance));
        }
        return out;
    }
    *///?} else {
    /*public static final ArmorMaterial GAS_MASK_MATERIAL = material("gas_mask", 15, 1, 10, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, REPAIRS_GAS_MASK);

    private static ArmorMaterial maskMaterial(MaskTier t) {
        SoundEvent sound = switch (t) {
            case COPPER, IRON -> SoundEvents.ARMOR_EQUIP_IRON;
            case GOLD -> SoundEvents.ARMOR_EQUIP_GOLD;
            case DIAMOND -> SoundEvents.ARMOR_EQUIP_DIAMOND;
            case NETHERITE -> SoundEvents.ARMOR_EQUIP_NETHERITE;
        };
        return material(t.id, t.durability, t.defense, t.enchantability, sound, t.toughness, t.knockbackResistance,
                TagKey.create(Registries.ITEM, Dire.id(t.repairTag())));
    }

    // the layer texture is assets/minecraft/textures/models/armor/dire_<name>_layer_1.png
    private static ArmorMaterial material(String name, int durability, int defense, int enchantability, SoundEvent sound,
                                          float toughness, float knockback, TagKey<Item> repair) {
        return new ArmorMaterial() {
            @Override
            public int getDurabilityForType(ArmorItem.Type type) {
                return 11 * durability;
            }

            @Override
            public int getDefenseForType(ArmorItem.Type type) {
                return defense;
            }

            @Override
            public int getEnchantmentValue() {
                return enchantability;
            }

            @Override
            public SoundEvent getEquipSound() {
                return sound;
            }

            @Override
            public Ingredient getRepairIngredient() {
                return Ingredient.of(repair);
            }

            @Override
            public String getName() {
                return "dire_" + name;
            }

            @Override
            public float getToughness() {
                return toughness;
            }

            @Override
            public float getKnockbackResistance() {
                return knockback;
            }
        };
    }
    *///?}

    //? if >=1.20.5 {
    public static final DataComponentType<FilterState> FILTER_COMPONENT = DataComponentType.<FilterState>builder()
            .persistent(FilterState.CODEC).networkSynchronized(FilterState.STREAM_CODEC).build();
    public static final DataComponentType<Unit> REINFORCED_COMPONENT = DataComponentType.<Unit>builder()
            .persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)).build();
    //?}

    public static final ResourceKey<CreativeModeTab> COMBAT_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("combat"));
    public static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("ingredients"));
    public static final ResourceKey<CreativeModeTab> NATURAL_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("natural_blocks"));
    public static final ResourceKey<CreativeModeTab> BUILDING_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("building_blocks"));
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("functional_blocks"));
    public static final ResourceKey<CreativeModeTab> FOOD_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Dire.mc("food_and_drinks"));

    public static GasBlock GAS;
    public static Block METEORIC_IRON_ORE;
    public static Block METEORIC_IRON_BLOCK;
    public static Block METEORIC_URANIUM_ORE;
    public static Block METEOR_VENT;
    public static Block METEOR_CORE;
    public static Block BONE_PILE;
    public static Block SAFETY_LAMP;
    public static Block URANIUM_LAMP;
    public static Block TONIC_CAULDRON;
    public static Item SAFETY_LAMP_ITEM;
    public static Item URANIUM_LAMP_ITEM;
    public static Item BICARB_TONIC;
    public static Item BOTTLE_OF_GAS;
    public static Item GAS_MASK;
    public static Item RAW_METEORIC_IRON;
    public static Item METEORIC_IRON_INGOT;
    public static Item METEORIC_IRON_NUGGET;
    public static Item METEORIC_IRON_ORE_ITEM;
    public static Item METEORIC_IRON_BLOCK_ITEM;
    public static Item METEORIC_URANIUM_ORE_ITEM;
    public static Item METEOR_VENT_ITEM;
    public static final Map<MaskTier, Item> MASKS = new EnumMap<>(MaskTier.class);
    public static final Map<FilterKind, Item> FILTERS = new EnumMap<>(FilterKind.class);
    public static final SimpleParticleType GAS_WISP = new SimpleParticleType(false) {};
    public static final SimpleParticleType VENT_PLUME = new SimpleParticleType(true) {};

    private DireContent() {}

    private static BlockBehaviour.Properties block(String name) {
        //? if >=1.21.2 {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Dire.id(name)));
        //?} else {
        /*return BlockBehaviour.Properties.of();
        *///?}
    }

    public static void registerBlocks(BiConsumer<Identifier, Block> r) {
        BlockBehaviour.Properties props = block("gas")
                .mapColor(MapColor.NONE)
                .replaceable()
                //? if >=1.21.2 {
                .noCollision()
                //?} else {
                /*.noCollission()
                *///?}
                .noOcclusion()
                .noLootTable()
                .strength(0.0F, 0.0F)
                //? if >=26.3 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
        GAS = new GasBlock(props);
        r.accept(Dire.id("gas"), GAS);
        METEORIC_IRON_ORE = new Block(block("meteoric_iron_ore").mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.5F, 6.0F));
        r.accept(Dire.id("meteoric_iron_ore"), METEORIC_IRON_ORE);
        // meteors will not break it (Darren 2026-12-04), so it resists explosions like obsidian
        METEORIC_IRON_BLOCK = new Block(block("meteoric_iron_block").mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops()
                .strength(6.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK));
        r.accept(Dire.id("meteoric_iron_block"), METEORIC_IRON_BLOCK);
        // looks like the plain ore, also drops raw uranium
        METEORIC_URANIUM_ORE = new Block(block("meteoric_uranium_ore").mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.5F, 6.0F));
        r.accept(Dire.id("meteoric_uranium_ore"), METEORIC_URANIUM_ORE);
        METEOR_VENT = new VentBlock(block("meteor_vent").mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops()
                .strength(4.0F, 6.0F).lightLevel(st -> 6));
        r.accept(Dire.id("meteor_vent"), METEOR_VENT);
        // only used to draw the flying meteor
        METEOR_CORE = new Block(block("meteor_core").mapColor(MapColor.COLOR_ORANGE).noLootTable().strength(-1.0F, 3600000.0F).lightLevel(st -> 15));
        r.accept(Dire.id("meteor_core"), METEOR_CORE);
        // only used to draw a collapsed skeleton corpse
        BONE_PILE = new Block(block("bone_pile").mapColor(MapColor.SAND).noLootTable().strength(-1.0F, 3600000.0F).noOcclusion());
        r.accept(Dire.id("bone_pile"), BONE_PILE);
        // lantern-like; neither is in dire:ignites_gas, so they never light gas
        SAFETY_LAMP = new SafetyLampBlock(lamp("safety_lamp").lightLevel(st -> 15));
        r.accept(Dire.id("safety_lamp"), SAFETY_LAMP);
        URANIUM_LAMP = new UraniumLampBlock(lamp("uranium_lamp").lightLevel(st -> 13));
        r.accept(Dire.id("uranium_lamp"), URANIUM_LAMP);
        TONIC_CAULDRON = new TonicCauldronBlock(block("tonic_cauldron").mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0F).noOcclusion());
        r.accept(Dire.id("tonic_cauldron"), TONIC_CAULDRON);
    }

    private static BlockBehaviour.Properties lamp(String name) {
        return block(name).mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.5F).sound(SoundType.LANTERN).noOcclusion()
                //? if >=26.3 {
                /*.pushReaction(PushReaction.POPPED);
                *///?} else {
                .pushReaction(PushReaction.DESTROY);
                //?}
    }

    public static void registerEntityTypes(BiConsumer<Identifier, EntityType<?>> r) {
        var builder = EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                .sized(1.0F, 1.0F).clientTrackingRange(16).updateInterval(1).fireImmune().noSummon().noSave();
        //? if >=1.21.2 {
        MeteorEntity.TYPE = builder.build(ResourceKey.create(Registries.ENTITY_TYPE, Dire.id("meteor")));
        //?} else {
        /*MeteorEntity.TYPE = builder.build(Dire.id("meteor").toString());
        *///?}
        r.accept(Dire.id("meteor"), MeteorEntity.TYPE);
        var corpse = EntityType.Builder.<CorpseEntity>of(CorpseEntity::new, MobCategory.MISC)
                .sized(0.8F, 0.5F).clientTrackingRange(8).updateInterval(20).fireImmune().noSummon();
        //? if >=1.21.2 {
        CorpseEntity.TYPE = corpse.build(ResourceKey.create(Registries.ENTITY_TYPE, Dire.id("corpse")));
        //?} else {
        /*CorpseEntity.TYPE = corpse.build(Dire.id("corpse").toString());
        *///?}
        r.accept(Dire.id("corpse"), CorpseEntity.TYPE);
    }

    private static Item.Properties item(String name) {
        //? if >=1.21.2 {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Dire.id(name)));
        //?} else {
        /*return new Item.Properties();
        *///?}
    }

    private static Item blockItem(String name, Block block) {
        //? if >=1.21.2 {
        return new BlockItem(block, item(name).useBlockDescriptionPrefix());
        //?} else {
        /*return new BlockItem(block, item(name));
        *///?}
    }

    public static void registerItems(BiConsumer<Identifier, Item> r) {
        BOTTLE_OF_GAS = new Item(item("bottle_of_gas").stacksTo(16));
        r.accept(Dire.id("bottle_of_gas"), BOTTLE_OF_GAS);
        //? if >=1.21.2 {
        GAS_MASK = new Item(item("gas_mask").humanoidArmor(GAS_MASK_MATERIAL, ArmorType.HELMET));
        //?} else if >=1.20.5 {
        /*GAS_MASK = new ArmorItem(MATERIALS.get("gas_mask"), ArmorItem.Type.HELMET, item("gas_mask").durability(ArmorItem.Type.HELMET.getDurability(15)));
        *///?} else {
        /*GAS_MASK = new ArmorItem(GAS_MASK_MATERIAL, ArmorItem.Type.HELMET, item("gas_mask"));
        *///?}
        r.accept(Dire.id("gas_mask"), GAS_MASK);
        for (MaskTier t : MaskTier.values()) {
            Item.Properties p = item(t.id);
            if (t == MaskTier.NETHERITE) p = p.fireResistant();
            //? if >=1.21.2 {
            Item mask = new MaskItem(t, p.humanoidArmor(maskMaterial(t), ArmorType.HELMET));
            //?} else if >=1.20.5 {
            /*Item mask = new MaskItem(t, MATERIALS.get(t.id), p.durability(ArmorItem.Type.HELMET.getDurability(t.durability)));
            *///?} else {
            /*Item mask = new MaskItem(t, maskMaterial(t), p);
            *///?}
            MASKS.put(t, mask);
            r.accept(Dire.id(t.id), mask);
        }
        for (FilterKind k : FilterKind.values()) {
            Item filter = new Item(item(k.id).durability(k.life()));
            FILTERS.put(k, filter);
            r.accept(Dire.id(k.id), filter);
        }
        RAW_METEORIC_IRON = new Item(item("raw_meteoric_iron"));
        r.accept(Dire.id("raw_meteoric_iron"), RAW_METEORIC_IRON);
        METEORIC_IRON_INGOT = new Item(item("meteoric_iron_ingot"));
        r.accept(Dire.id("meteoric_iron_ingot"), METEORIC_IRON_INGOT);
        METEORIC_IRON_NUGGET = new Item(item("meteoric_iron_nugget"));
        r.accept(Dire.id("meteoric_iron_nugget"), METEORIC_IRON_NUGGET);
        METEORIC_IRON_ORE_ITEM = blockItem("meteoric_iron_ore", METEORIC_IRON_ORE);
        r.accept(Dire.id("meteoric_iron_ore"), METEORIC_IRON_ORE_ITEM);
        METEORIC_IRON_BLOCK_ITEM = blockItem("meteoric_iron_block", METEORIC_IRON_BLOCK);
        r.accept(Dire.id("meteoric_iron_block"), METEORIC_IRON_BLOCK_ITEM);
        METEORIC_URANIUM_ORE_ITEM = blockItem("meteoric_uranium_ore", METEORIC_URANIUM_ORE);
        r.accept(Dire.id("meteoric_uranium_ore"), METEORIC_URANIUM_ORE_ITEM);
        METEOR_VENT_ITEM = blockItem("meteor_vent", METEOR_VENT);
        r.accept(Dire.id("meteor_vent"), METEOR_VENT_ITEM);
        SAFETY_LAMP_ITEM = blockItem("safety_lamp", SAFETY_LAMP);
        r.accept(Dire.id("safety_lamp"), SAFETY_LAMP_ITEM);
        URANIUM_LAMP_ITEM = blockItem("uranium_lamp", URANIUM_LAMP);
        r.accept(Dire.id("uranium_lamp"), URANIUM_LAMP_ITEM);
        //? if >=1.21.2 {
        BICARB_TONIC = new TonicItem(item("bicarb_tonic").stacksTo(16)
                .component(net.minecraft.core.component.DataComponents.CONSUMABLE, net.minecraft.world.item.component.Consumables.defaultDrink().build())
                .usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE));
        //?} else {
        /*BICARB_TONIC = new TonicItem(item("bicarb_tonic").stacksTo(16));
        *///?}
        r.accept(Dire.id("bicarb_tonic"), BICARB_TONIC);
    }

    public static void registerParticles(BiConsumer<Identifier, ParticleType<?>> r) {
        r.accept(Dire.id("gas_wisp"), GAS_WISP);
        r.accept(Dire.id("vent_plume"), VENT_PLUME);
    }

    //? if >=1.20.5 {
    public static void registerComponents(BiConsumer<Identifier, DataComponentType<?>> r) {
        r.accept(Dire.id("filter"), FILTER_COMPONENT);
        r.accept(Dire.id("reinforced"), REINFORCED_COMPONENT);
    }
    //?}

    public static void registerRecipeSerializers(BiConsumer<Identifier, RecipeSerializer<?>> r) {
        r.accept(Dire.id("mask_filter"), FilterRecipe.SERIALIZER);
        r.accept(Dire.id("reinforce"), ReinforceRecipe.SERIALIZER);
    }

    // creative tab contents, by tab
    public static List<Item> tabItems(ResourceKey<CreativeModeTab> tab) {
        List<Item> out = new ArrayList<>();
        if (tab == COMBAT_TAB) {
            out.add(GAS_MASK);
            out.addAll(MASKS.values());
            out.addAll(FILTERS.values());
        } else if (tab == INGREDIENTS_TAB) {
            out.add(BOTTLE_OF_GAS);
            out.add(RAW_METEORIC_IRON);
            out.add(METEORIC_IRON_INGOT);
            out.add(METEORIC_IRON_NUGGET);
        } else if (tab == NATURAL_TAB) {
            out.add(METEORIC_IRON_ORE_ITEM);
            out.add(METEORIC_URANIUM_ORE_ITEM);
            out.add(METEOR_VENT_ITEM);
        } else if (tab == BUILDING_TAB) {
            out.add(METEORIC_IRON_BLOCK_ITEM);
        } else if (tab == FUNCTIONAL_TAB) {
            out.add(SAFETY_LAMP_ITEM);
            out.add(URANIUM_LAMP_ITEM);
        } else if (tab == FOOD_TAB) {
            out.add(BICARB_TONIC);
        }
        return out;
    }

    public static final List<ResourceKey<CreativeModeTab>> TABS = List.of(COMBAT_TAB, INGREDIENTS_TAB, NATURAL_TAB, BUILDING_TAB, FUNCTIONAL_TAB, FOOD_TAB);

    public static <T> BiConsumer<Identifier, T> direct(Registry<? super T> registry) {
        return (id, value) -> Registry.register(registry, id, value);
    }

    public static void registerAllDirect() {
        //? if <1.21.2 && >=1.20.5 {
        /*armorMaterials().forEach((id, m) -> MATERIALS.put(id, Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, Dire.id(id), m)));
        *///?}
        //? if >=1.20.5
        registerComponents(direct(BuiltInRegistries.DATA_COMPONENT_TYPE));
        registerBlocks(direct(BuiltInRegistries.BLOCK));
        registerItems(direct(BuiltInRegistries.ITEM));
        registerEntityTypes(direct(BuiltInRegistries.ENTITY_TYPE));
        registerParticles(direct(BuiltInRegistries.PARTICLE_TYPE));
        registerRecipeSerializers(direct(BuiltInRegistries.RECIPE_SERIALIZER));
    }
}
