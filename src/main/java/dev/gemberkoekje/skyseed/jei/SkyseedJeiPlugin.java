package dev.gemberkoekje.skyseed.jei;

import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.where.WhereItGrows;
import dev.gemberkoekje.skyseed.where.WhereReceived;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
//? if >=26.1.2 {
/*import net.minecraft.resources.Identifier;*/
//?} else {
import net.minecraft.resources.ResourceLocation;
//?}

import java.util.Optional;

/**
 * Skyseed's two pages in JEI: on which islands an item grows, and what grows from a seed. Only JEI itself loads this class,
 * so without JEI it does nothing.
 *
 * <p>The server sends what is on the pages. That can be before JEI starts, or after it, or again after {@code /reload}.
 */
@JeiPlugin
public final class SkyseedJeiPlugin implements IModPlugin {
    private Optional<IRecipeManager> pages = Optional.empty();
    private WhereItGrows shown = WhereItGrows.NOTHING;

    @Override
    //? if >=26.1.2 {
    /*public Identifier getPluginUid() {*/
    //?} else {
    public ResourceLocation getPluginUid() {
    //?}
        return Ids.mod("where_it_grows");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ItemCategory(registration.getJeiHelpers().getGuiHelper()),
                new SeedCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        shown = WhereReceived.latest();
        registration.addRecipes(ItemCategory.TYPE, shown.rows());
        registration.addRecipes(SeedCategory.TYPE, shown.pages());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        pages = Optional.of(runtime.getRecipeManager());
        show(WhereReceived.latest());
        WhereReceived.listen(this::show);
    }

    @Override
    public void onRuntimeUnavailable() {
        pages = Optional.empty();
    }

    private void show(WhereItGrows list) {
        if (pages.isEmpty() || list == shown) {
            return;
        }
        pages.get().hideRecipes(ItemCategory.TYPE, shown.rows());
        pages.get().hideRecipes(SeedCategory.TYPE, shown.pages());
        shown = list;
        pages.get().addRecipes(ItemCategory.TYPE, shown.rows());
        pages.get().addRecipes(SeedCategory.TYPE, shown.pages());
    }
}
