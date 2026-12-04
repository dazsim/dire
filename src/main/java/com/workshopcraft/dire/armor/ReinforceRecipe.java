package com.workshopcraft.dire.armor;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
//? if >=26.1 {
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import java.util.List;
import java.util.Optional;
//?} else if >=1.20.5 {
/*import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
*///?} else {
/*import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
*///?}

// Smithing table, no template: armour piece + Meteoric Iron ingot gives the same piece, reinforced. Once per piece.
//? if >=26.1 {
public class ReinforceRecipe extends SimpleSmithingRecipe {
    public static final MapCodec<ReinforceRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
            Ingredient.CODEC.fieldOf("base").forGetter(o -> o.base),
            Ingredient.CODEC.fieldOf("addition").forGetter(o -> o.addition)
    ).apply(i, ReinforceRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReinforceRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, o -> o.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.base,
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.addition,
            ReinforceRecipe::new);
    public static final RecipeSerializer<ReinforceRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final Ingredient base;
    private final Ingredient addition;

    public ReinforceRecipe(Recipe.CommonInfo info, Ingredient base, Ingredient addition) {
        super(info);
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return input.template().isEmpty() && base.test(input.base()) && addition.test(input.addition()) && DireArmor.canReinforce(input.base());
    }

    public ItemStack assemble(SmithingRecipeInput input) {
        return reinforce(input.base());
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.empty();
    }

    @Override
    public Ingredient baseIngredient() {
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    public RecipeSerializer<ReinforceRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(base, addition));
    }
//?} else if >=1.20.5 {
/*public class ReinforceRecipe implements SmithingRecipe {
    public static final MapCodec<ReinforceRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(o -> o.base),
            Ingredient.CODEC_NONEMPTY.fieldOf("addition").forGetter(o -> o.addition)
    ).apply(i, ReinforceRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReinforceRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.base,
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.addition,
            ReinforceRecipe::new);
    public static final RecipeSerializer<ReinforceRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public MapCodec<ReinforceRecipe> codec() {
            return MAP_CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ReinforceRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    };
    private final Ingredient base;
    private final Ingredient addition;

    public ReinforceRecipe(Ingredient base, Ingredient addition) {
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return input.template().isEmpty() && base.test(input.base()) && addition.test(input.addition()) && DireArmor.canReinforce(input.base());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        return reinforce(input.base());
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return demo();
    }
*///?} else {
/*public class ReinforceRecipe implements SmithingRecipe {
    public static final RecipeSerializer<ReinforceRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public ReinforceRecipe fromJson(Identifier id, JsonObject json) {
            return new ReinforceRecipe(id, Ingredient.fromJson(GsonHelper.getNonNull(json, "base")), Ingredient.fromJson(GsonHelper.getNonNull(json, "addition")));
        }

        @Override
        public ReinforceRecipe fromNetwork(Identifier id, FriendlyByteBuf buf) {
            return new ReinforceRecipe(id, Ingredient.fromNetwork(buf), Ingredient.fromNetwork(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ReinforceRecipe recipe) {
            recipe.base.toNetwork(buf);
            recipe.addition.toNetwork(buf);
        }
    };
    private final Identifier id;
    private final Ingredient base;
    private final Ingredient addition;

    public ReinforceRecipe(Identifier id, Ingredient base, Ingredient addition) {
        this.id = id;
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(Container input, Level level) {
        return input.getItem(0).isEmpty() && base.test(input.getItem(1)) && addition.test(input.getItem(2)) && DireArmor.canReinforce(input.getItem(1));
    }

    @Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        return reinforce(input.getItem(1));
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return demo();
    }

    @Override
    public Identifier getId() {
        return id;
    }
*///?}
//? if <26.1 {
    /*@Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    private static ItemStack demo() {
        ItemStack s = new ItemStack(Items.IRON_CHESTPLATE);
        DireArmor.setReinforced(s);
        return s;
    }
    *///?}

    private static ItemStack reinforce(ItemStack base) {
        ItemStack out = base.copy();
        out.setCount(1);
        DireArmor.setReinforced(out);
        return out;
    }
}
