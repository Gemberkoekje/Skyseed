package dev.gemberkoekje.skyseed.recipe;

import dev.gemberkoekje.skyseed.item.SkyseedGuide;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.ModRecipes;
//? if >=26.1.2 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;*/
//?}
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Crafts any single Skyseed (the {@code #skyseed:skyseeds} tag) into the Almanac. A code recipe rather than
 * a JSON one so the output is resolved at craft time by {@link SkyseedGuide#book()} — the rich book from
 * Modonomicon (preferred) or Patchouli if either is installed, otherwise the plain written book — exactly
 * matching the first-join grant.
 */
public class GuideRecipe extends CustomRecipe {
    // 26.1.2 dropped CustomRecipe's category ctor arg (category() defaults to MISC) and replaced
    // SimpleCraftingRecipeSerializer with a RecipeSerializer(MapCodec, StreamCodec) record — this is a
    // stateless recipe, so both codecs are unit — and both MUST hold the same instance: StreamCodec.unit refuses to
    // encode anything not equal to its own value, so a recipe loaded through a second instance kicked every player at
    // login as soon as another mod (e.g. a recipe viewer) asked NeoForge to sync the crafting recipes (issue #69).
    //? if >=26.1.2 {
    /*private static final GuideRecipe INSTANCE = new GuideRecipe();
    public static final MapCodec<GuideRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, GuideRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private GuideRecipe() {
    }
    *///?} else {
    public GuideRecipe(CraftingBookCategory category) {
        super(category);
    }
    //?}

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            final ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (!found.isEmpty()) {
                    return false; // more than one item — not a guide craft
                }
                found = stack;
            }
        }
        return !found.isEmpty() && found.is(ModItems.SKYSEEDS);
    }

    // 26.1.2: assemble lost its HolderLookup.Provider arg, and getResultItem/canCraftInDimensions were removed from
    // the Recipe interface (placement is via placementInfo(), which CustomRecipe defaults to NOT_PLACEABLE).
    //? if >=26.1.2 {
    /*@Override
    public ItemStack assemble(CraftingInput input) {
        return SkyseedGuide.book();
    }
    *///?} else {
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return SkyseedGuide.book();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return SkyseedGuide.book();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }
    //?}

    //? if >=26.1.2 {
    /*@Override
    public RecipeSerializer<GuideRecipe> getSerializer() {
        return ModRecipes.GUIDE.get();
    }
    *///?} else {
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GUIDE.get();
    }
    //?}
}
