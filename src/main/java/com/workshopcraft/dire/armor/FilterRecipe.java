package com.workshopcraft.dire.armor;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
//? if >=26.1 {
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingInput;
//?} else if >=1.20.5 {
/*import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
*///?} else {
/*import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
*///?}

import java.util.function.IntFunction;

// Crafting grid: mask + filter puts the filter in (the old one comes back), a mask on its own gives its filter back.
public class FilterRecipe extends CustomRecipe {
    //? if >=26.1 {
    public static final FilterRecipe INSTANCE = new FilterRecipe();
    public static final RecipeSerializer<FilterRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    public boolean matches(CraftingInput input, Level level) {
        return find(input.size(), input::getItem) != null;
    }

    public ItemStack assemble(CraftingInput input) {
        return result(input.size(), input::getItem);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return remaining(input.size(), input::getItem);
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.EQUIPMENT;
    }
    //?} else if >=1.20.5 {
    /*public static final RecipeSerializer<FilterRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(FilterRecipe::new);

    public FilterRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return find(input.size(), input::getItem) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result(input.size(), input::getItem);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return remaining(input.size(), input::getItem);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }
    *///?} else {
    /*public static final RecipeSerializer<FilterRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(FilterRecipe::new);

    public FilterRecipe(Identifier id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return find(input.getContainerSize(), input::getItem) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        return result(input.getContainerSize(), input::getItem);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        return remaining(input.getContainerSize(), input::getItem);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }
    *///?}

    @Override
    public RecipeSerializer<FilterRecipe> getSerializer() {
        return SERIALIZER;
    }

    // {mask, filter or empty}, or null when the grid is not a filter swap
    private static ItemStack[] find(int size, IntFunction<ItemStack> items) {
        ItemStack mask = null;
        ItemStack filter = null;
        for (int i = 0; i < size; i++) {
            ItemStack s = items.apply(i);
            if (s.isEmpty()) continue;
            if (DireArmor.takesFilter(s) && mask == null && s.getCount() == 1) mask = s;
            else if (DireArmor.filterKind(s) != null && filter == null) filter = s;
            else return null;
        }
        if (mask == null) return null;
        if (filter == null && DireArmor.filter(mask) == null) return null;
        return new ItemStack[]{mask, filter == null ? ItemStack.EMPTY : filter};
    }

    private static ItemStack result(int size, IntFunction<ItemStack> items) {
        ItemStack[] found = find(size, items);
        if (found == null) return ItemStack.EMPTY;
        ItemStack mask = found[0].copy();
        if (found[1].isEmpty()) DireArmor.takeFilter(mask);
        else DireArmor.insertFilter(mask, found[1]);
        return mask;
    }

    private static NonNullList<ItemStack> remaining(int size, IntFunction<ItemStack> items) {
        NonNullList<ItemStack> out = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < size; i++) {
            ItemStack s = items.apply(i);
            if (DireArmor.takesFilter(s)) out.set(i, DireArmor.takeFilter(s.copy()));
        }
        return out;
    }
}
