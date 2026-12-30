package dev.gemberkoekje.skyseed.jei;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.client.ScreenCanvas;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Grown;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Page;
import dev.gemberkoekje.skyseed.where.WhereText;
import dev.gemberkoekje.skyseed.where.WhereView;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * "What grows from this seed": the seed, where to throw it, and an icon for everything that can be on that island. The icons
 * aren't ingredients to JEI, or every one of them would have a page here for every seed.
 */
final class SeedCategory extends AbstractRecipeCategory<Page> {
    //? if >=26.1.2 {
    /*static final IRecipeType<Page> TYPE = IRecipeType.create(Skyseed.MODID, "grows_from_a_seed", Page.class);*/
    //?} else {
    static final RecipeType<Page> TYPE = RecipeType.create(Skyseed.MODID, "grows_from_a_seed", Page.class);
    //?}

    SeedCategory(IGuiHelper gui) {
        super(TYPE, WhereText.text("seed_title"), gui.createDrawableItemLike(ModItems.SEEDS.get("forest")),
                WhereView.WIDTH, WhereView.PAGE_HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Page page, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, WhereView.SLOT_X, WhereView.SEED_Y).setStandardSlotBackground()
                .addItemStacks(List.of(new ItemStack(page.seed())));
        for (final Grown grown : page.grown()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY).addItemStacks(List.of(new ItemStack(grown.item())))
                    .addRichTooltipCallback((slot, tooltip) -> tooltip.addAll(WhereText.details(grown)));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Page page, IFocusGroup focuses) {
        builder.addScrollGridWidget(builder.getRecipeSlots().getSlots(RecipeIngredientRole.RENDER_ONLY),
                WhereView.GRID_COLUMNS, WhereView.GRID_ROWS).setPosition(0, WhereView.GRID_Y);
    }

    @Override
    //? if >=26.1.2 {
    /*public void draw(Page page, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {*/
    //?} else {
    public void draw(Page page, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
    //?}
        WhereView.head(new ScreenCanvas(graphics, Minecraft.getInstance().font), WhereText.name(page.seed()).getString(),
                WhereText.height(page.when()).getString(), WhereText.biome(page.when()).getString());
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Page page, IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (mouseY < WhereView.GRID_Y) {
            final List<Component> lines = new ArrayList<>();
            WhereText.biomes(lines, page.when());
            tooltip.addAll(lines);
        }
    }
}
