package carpetsruaddition.mixin.sru.recipe;

import carpetsruaddition.recipe.SRURecipeToggleState;
import net.minecraft.server.commands.RecipeCommand;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collection;

@Mixin(RecipeCommand.class)
public abstract class RecipeCommandMixin {
    // Both explicit recipe IDs and "*" reach these methods, even with the 26.4 registry lookup.
    @ModifyVariable(method = {"giveRecipes", "takeRecipes"}, at = @At("HEAD"), argsOnly = true, index = 2, require = 2)
    private static Collection<RecipeHolder<?>> carpetsruaddition$filterRecipes(Collection<RecipeHolder<?>> recipes) {
        return SRURecipeToggleState.filterEnabled(recipes);
    }
}
