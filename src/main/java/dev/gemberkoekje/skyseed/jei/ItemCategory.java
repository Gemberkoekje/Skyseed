package dev.gemberkoekje.skyseed.jei;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.client.ScreenCanvas;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Row;
import dev.gemberkoekje.skyseed.where.WhereText;
import dev.gemberkoekje.skyseed.where.WhereView;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
//? if >=26.1.2 {
/*import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;*/
//?} else {
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * "Grows on an island": one row for each way to get an item, the one that gives the most first. The seed isn't an ingredient
 * to JEI: this page answers "where do I find this", and {@link SeedCategory} answers what a seed is for.
 */
final class ItemCategory extends AbstractRecipeCategory<Row> {
    private static final String SEED = "seed";

    //? if >=26.1.2 {
    /*static final IRecipeType<Row> TYPE = IRecipeType.create(Skyseed.MODID, "grows_on_an_island", Row.class);*/
    //?} else {
    static final RecipeType<Row> TYPE = RecipeType.create(Skyseed.MODID, "grows_on_an_island", Row.class);
    //?}

    ItemCategory(IGuiHelper gui) {
        super(TYPE, WhereText.text("title"), gui.createDrawableItemLike(ModItems.SEEDS.get("forest")), WhereView.WIDTH, WhereView.HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Row row, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, WhereView.SLOT_X, WhereView.SEED_Y).setStandardSlotBackground()
                .setSlotName(SEED).addItemStacks(row.seeds().stream().map(ItemStack::new).toList());
        builder.addSlot(RecipeIngredientRole.OUTPUT, WhereView.SLOT_X, WhereView.ITEM_Y).setStandardSlotBackground()
                .addItemStacks(List.of(new ItemStack(row.item())));
    }

    @Override
    //? if >=26.1.2 {
    /*public void draw(Row row, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {*/
    //?} else {
    public void draw(Row row, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
    //?}
        // The slot goes through the sizes of the seed; the name goes along.
        final String name = slots.findSlotByName(SEED).flatMap(IRecipeSlotView::getDisplayedItemStack)
                .map(seed -> seed.getHoverName().getString()).orElseGet(() -> WhereText.name(row.seeds().get(0)).getString());
        WhereView.draw(new ScreenCanvas(graphics, Minecraft.getInstance().font), name, WhereText.height(row.when()).getString(),
                WhereText.biome(row.when()).getString(), WhereText.chance(row.amount()).getString(), row.amount().chance(),
                WhereText.amount(row.amount()).getString());
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Row row, IRecipeSlotsView slots, double mouseX, double mouseY) {
        tooltip.addAll(WhereText.details(row));
    }
}
