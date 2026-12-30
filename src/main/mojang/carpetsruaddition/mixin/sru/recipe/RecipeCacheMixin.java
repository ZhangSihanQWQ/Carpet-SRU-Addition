package carpetsruaddition.mixin.sru.recipe;

import carpetsruaddition.recipe.SRURecipeToggleState;
import net.minecraft.world.item.crafting.RecipeCache;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;

@Mixin(RecipeCache.class)
public abstract class RecipeCacheMixin {
    @Shadow private WeakReference<RecipeManager> cachedRecipeManager;
    @Unique private boolean carpetsruaddition$recipesEnabled = true;

    @Inject(method = "validateRecipeManager", at = @At("HEAD"))
    private void carpetsruaddition$invalidateOnToggle(CallbackInfo ci) {
        boolean enabled = SRURecipeToggleState.allEnabled();
        if (carpetsruaddition$recipesEnabled != enabled) {
            // Let vanilla discard both hits and misses before the crafter's next lookup.
            cachedRecipeManager.clear();
            carpetsruaddition$recipesEnabled = enabled;
        }
    }
}
