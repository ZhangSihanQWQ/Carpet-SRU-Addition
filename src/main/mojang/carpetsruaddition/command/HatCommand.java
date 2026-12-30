package carpetsruaddition.command;

import carpet.utils.CommandHelper;
import carpetsruaddition.CarpetSettings;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jspecify.annotations.Nullable;

public final class HatCommand {
    private HatCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hat")
                .requires(source -> CommandHelper.canUseCommand(source, CarpetSettings.commandHat))
                .executes(context -> hatPlayer(context.getSource().getPlayer())));
    }

    public static int hatPlayer(@Nullable ServerPlayer player) {
        if (player == null || player.isSpectator()) {
            return 0;
        }

        ItemStack hat = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack stack = player.getMainHandItem();
        Item item = stack.getItem();

        if (hasBindingCurse(hat)) {
            sendMessage(player, "Already equipped with an Item with BINDING_CURSE");
            return 0;
        }
        if (item.equals(Items.TOTEM_OF_UNDYING)) {
            sendMessage(player, "Items that cannot be equipped: TOTEM_OF_UNDYING");
            return 0;
        }
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            ItemContainerContents container = stack.get(DataComponents.CONTAINER);
            if (container != null && container.nonEmptyItems().iterator().hasNext()) {
                sendMessage(player, "Items that cannot be equipped: SHULKER_BOX(notEmpty)");
                return 0;
            }
        }

        ItemStack stackCopy = stack.copyWithCount(1);
        player.setItemSlot(EquipmentSlot.HEAD, stackCopy);
        if (!player.isCreative()) {
            stack.shrink(1);
            if (player.getInventory().getFreeSlot() < 0) {
                ServerLevel world = player.level();
                ItemEntity itemEntity = new ItemEntity(world, player.getX(), player.getY() + 1.0, player.getZ(), hat.copy());
                itemEntity.setDefaultPickUpDelay();
                world.addFreshEntity(itemEntity);
            } else {
                player.getInventory().add(hat.copy());
            }
        }
        player.inventoryMenu.broadcastChanges();
        return 1;
    }

    private static boolean hasBindingCurse(ItemStack stack) {
        return stack.getEnchantments().entrySet().stream()
                .anyMatch(entry -> entry.getKey().is(Enchantments.BINDING_CURSE) && entry.getIntValue() > 0);
    }

    private static void sendMessage(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message), false);
    }
}
