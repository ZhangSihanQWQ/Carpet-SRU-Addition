package carpetsruaddition.mixin.sru.recipe;

import carpetsruaddition.recipe.SRURecipeToggleState;
import net.minecraft.recipe.RecipeEntry;
//? if >=1.21.2 {
import net.minecraft.recipe.ServerRecipeManager;
//? } else {
/*import net.minecraft.recipe.RecipeManager;
*///? }
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

//? if >=1.21.2 {
@Mixin(ServerRecipeManager.class)
//? } else {
/*@Mixin(RecipeManager.class)
*///? }
public class RecipeManagerMixin {
    // Since 1.21.2 recipes are keyed by RegistryKey instead of Identifier.
    @Inject(method = {
        //? if >=1.21.2 {
        "get(Lnet/minecraft/registry/RegistryKey;)Ljava/util/Optional;",
        "getFirstMatch(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/recipe/input/RecipeInput;Lnet/minecraft/world/World;Lnet/minecraft/registry/RegistryKey;)Ljava/util/Optional;",
        //? } else {
        /*"get(Lnet/minecraft/util/Identifier;)Ljava/util/Optional;",
        "getFirstMatch(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/recipe/input/RecipeInput;Lnet/minecraft/world/World;Lnet/minecraft/util/Identifier;)Ljava/util/Optional;",
        *///? }
        "getFirstMatch(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/recipe/input/RecipeInput;Lnet/minecraft/world/World;)Ljava/util/Optional;",
        "getFirstMatch(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/recipe/input/RecipeInput;Lnet/minecraft/world/World;Lnet/minecraft/recipe/RecipeEntry;)Ljava/util/Optional;"
    }, at = @At("RETURN"), cancellable = true)
    private void carpetsruaddition$filterMatch(CallbackInfoReturnable<Optional<RecipeEntry<?>>> cir) {
        Optional<RecipeEntry<?>> recipe = cir.getReturnValue();
        if (recipe.isPresent() && SRURecipeToggleState.isRecipeDisabled(recipe.get().id())) {
            cir.setReturnValue(Optional.empty());
        }
    }

    //? if >=1.21.2 {
    @Inject(method = "get(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/registry/RegistryKey;)Lnet/minecraft/recipe/RecipeEntry;", at = @At("RETURN"), cancellable = true)
    //? } else {
    /*@Inject(method = "get(Lnet/minecraft/recipe/RecipeType;Lnet/minecraft/util/Identifier;)Lnet/minecraft/recipe/RecipeEntry;", at = @At("RETURN"), cancellable = true)
    *///? }
    private void carpetsruaddition$filterTypedGet(CallbackInfoReturnable<RecipeEntry<?>> cir) {
        RecipeEntry<?> recipe = cir.getReturnValue();
        if (recipe != null && SRURecipeToggleState.isRecipeDisabled(recipe.id())) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "values", at = @At("RETURN"), cancellable = true)
    private void carpetsruaddition$filterValues(CallbackInfoReturnable<Collection<RecipeEntry<?>>> cir) {
        cir.setReturnValue(cir.getReturnValue().stream()
            .filter(recipe -> !SRURecipeToggleState.isRecipeDisabled(recipe.id()))
            .collect(Collectors.toList()));
    }
}
