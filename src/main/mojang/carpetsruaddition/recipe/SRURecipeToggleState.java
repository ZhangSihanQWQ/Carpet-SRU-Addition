package carpetsruaddition.recipe;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Collection;

public final class SRURecipeToggleState {
    private static final String NAMESPACE = "carpetsruaddition";
    private static boolean allSruRecipesEnabled = true;

    private SRURecipeToggleState() {
    }

    public static boolean allEnabled() {
        return allSruRecipesEnabled;
    }

    public static boolean isRecipeDisabled(ResourceKey<Recipe<?>> id) {
        return !allSruRecipesEnabled && NAMESPACE.equals(id.identifier().getNamespace());
    }

    public static Collection<RecipeHolder<?>> filterEnabled(Collection<RecipeHolder<?>> recipes) {
        return allSruRecipesEnabled ? recipes : recipes.stream().filter(r -> !isRecipeDisabled(r.id())).toList();
    }

    public static void setAllEnabled(boolean enabled) {
        allSruRecipesEnabled = enabled;
    }
}
