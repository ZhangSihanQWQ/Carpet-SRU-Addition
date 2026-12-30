package carpetsruaddition.allay.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.Objects;

public final class AllayItemComparison {
    private AllayItemComparison() {
    }

    public static boolean customAreItemsEqual(ItemStack stack, ItemStack stack2) {

        //药水
        if (isPotion(stack) && isPotion(stack2)) {
            return stack.getItem() == stack2.getItem();
        }

        String id1 = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        String id2 = BuiltInRegistries.ITEM.getKey(stack2.getItem()).getPath();

        //旗帜图案
        if (id1.contains("banner_pattern") && id2.contains("banner_pattern")) {
            return true;
        }

        //唱片
        if (stack.has(DataComponents.JUKEBOX_PLAYABLE) && stack2.has(DataComponents.JUKEBOX_PLAYABLE)) {
            return true;
        }

        //船/运输船
        boolean isBoat1 = stack.is(ItemTags.BOATS);
        boolean isBoat2 = stack2.is(ItemTags.BOATS);
        boolean isChestBoat1 = stack.is(ItemTags.CHEST_BOATS);
        boolean isChestBoat2 = stack2.is(ItemTags.CHEST_BOATS);
        if (isChestBoat1 && isChestBoat2) {
            return true;
        }
        if (isBoat1 && isBoat2 && !isChestBoat1 && !isChestBoat2) {
            return true;
        }
        if (isBoat1 && isBoat2 && (isChestBoat1 != isChestBoat2)) {
            return false;
        }

        //床
        if (stack.is(ItemTags.BEDS) && stack2.is(ItemTags.BEDS)) {
            return true;
        }

        //马铠
        if (isHorseArmor(id1) && isHorseArmor(id2)) {
            return true;
        }

        //挽具
        if (isHarness(id1) && isHarness(id2)) {
            return true;
        }

        //收纳袋
        if (isBundle(id1) && isBundle(id2)) {
            return true;
        }

        //鹦鹉螺铠
        if (isNautilusArmor(id1) && isNautilusArmor(id2)) {
            return true;
        }

        //陶片
        if (stack.is(ItemTags.DECORATED_POT_SHERDS) && stack2.is(ItemTags.DECORATED_POT_SHERDS)) {
            return true;
        }

        //锻造模板
        if (stack.getItem() instanceof SmithingTemplateItem && stack2.getItem() instanceof SmithingTemplateItem) {
            return true;
        }

        return ItemStack.isSameItem(stack, stack2) && !areDifferentPotions(stack, stack2);
    }

    private static boolean isPotion(ItemStack stack) {
        return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
    }

    private static boolean isHorseArmor(String id) {
        return id.endsWith("_horse_armor");
    }

    private static boolean isHarness(String id) {
        return id.endsWith("_harness");
    }

    private static boolean isBundle(String id) {
        return id.equals("bundle") || id.endsWith("_bundle");
    }

    private static boolean isNautilusArmor(String id) {
        return id.endsWith("_nautilus_armor");
    }

    private static boolean areDifferentPotions(ItemStack stack, ItemStack stack2) {
        PotionContents potion1 = stack.get(DataComponents.POTION_CONTENTS);
        PotionContents potion2 = stack2.get(DataComponents.POTION_CONTENTS);
        return !Objects.equals(potion1, potion2);
    }
}
