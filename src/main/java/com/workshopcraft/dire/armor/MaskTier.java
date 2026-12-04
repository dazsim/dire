package com.workshopcraft.dire.armor;

// Gas masks above leather: each is its tier's helmet with more durability. Durability is 11 x the multiplier, as for vanilla helmets.
public enum MaskTier {
    COPPER("copper_gas_mask", 17, 2, 8, 0.0F, 0.0F),
    IRON("iron_gas_mask", 22, 2, 9, 0.0F, 0.0F),
    GOLD("golden_gas_mask", 11, 2, 25, 0.0F, 0.0F),
    DIAMOND("diamond_gas_mask", 45, 3, 10, 2.0F, 0.0F),
    NETHERITE("netherite_gas_mask", 50, 3, 15, 3.0F, 0.1F);

    public final String id;
    public final int durability;
    public final int defense;
    public final int enchantability;
    public final float toughness;
    public final float knockbackResistance;

    MaskTier(String id, int durability, int defense, int enchantability, float toughness, float knockbackResistance) {
        this.id = id;
        this.durability = durability;
        this.defense = defense;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    public String repairTag() {
        return "repairs_" + id;
    }
}
