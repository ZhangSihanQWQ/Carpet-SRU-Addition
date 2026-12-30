package carpetsruaddition.mixin.sru.recipe;

import carpetsruaddition.recipe.SRURecipeToggleState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    // Keep byKey intact: the server uses it to validate saved recipe unlocks on login.
    // Filter before findFirst so another pack's matching recipe can still win.
    @ModifyExpressionValue(
        method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;getRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/stream/Stream;")
    )
    private Stream<RecipeHolder<?>> carpetsruaddition$filterMatches(Stream<RecipeHolder<?>> matches) {
        return SRURecipeToggleState.allEnabled() ? matches : matches.filter(r -> !SRURecipeToggleState.isRecipeDisabled(r.id()));
    }

    // The overload accepting a ResourceKey delegates to this one.
    @ModifyVariable(
        method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;",
        at = @At("HEAD"), argsOnly = true, ordinal = 0
    )
    private RecipeHolder<?> carpetsruaddition$filterRecipeHint(RecipeHolder<?> hint) {
        return hint != null && SRURecipeToggleState.isRecipeDisabled(hint.id()) ? null : hint;
    }

    @ModifyReturnValue(method = "getRecipes", at = @At("RETURN"))
    private Collection<RecipeHolder<?>> carpetsruaddition$filterValues(Collection<RecipeHolder<?>> recipes) {
        return SRURecipeToggleState.filterEnabled(recipes);
    }

    @ModifyReturnValue(method = "getRecipeFromDisplay", at = @At("RETURN"))
    private RecipeManager.ServerDisplayInfo carpetsruaddition$filterDisplay(RecipeManager.ServerDisplayInfo display) {
        return display != null && SRURecipeToggleState.isRecipeDisabled(display.parent().id()) ? null : display;
    }

    @Inject(method = "listDisplaysForRecipe", at = @At("HEAD"), cancellable = true)
    private void carpetsruaddition$filterRecipeBook(ResourceKey<Recipe<?>> id, Consumer<RecipeDisplayEntry> output, CallbackInfo ci) {
        if (SRURecipeToggleState.isRecipeDisabled(id)) {
            ci.cancel();
        }
    }
}
