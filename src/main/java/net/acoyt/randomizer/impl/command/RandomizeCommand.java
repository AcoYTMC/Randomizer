package net.acoyt.randomizer.impl.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.ItemSlotArgumentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * @author AcoYT
 */
public class RandomizeCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment ignoredDedicated) {
        dispatcher.register(literal("durability")
                .then(literal("randomize")
                        .then(argument("target", EntityArgumentType.player())
                                .then(argument("slot", ItemSlotArgumentType.itemSlot())
                                        .then(argument("min", IntegerArgumentType.integer(1))
                                                .executes(context -> {
                                                    ServerPlayerEntity player = EntityArgumentType.getPlayer(context, "target");
                                                    int slot = ItemSlotArgumentType.getItemSlot(context, "slot");
                                                    int min = IntegerArgumentType.getInteger(context, "min");

                                                    StackReference stackReference = player.getStackReference(slot);
                                                    if (stackReference != null) {
                                                        executeRandomize(context, stackReference.get(), min);
                                                    }

                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        ).executes(context -> {
                                            ServerPlayerEntity player = EntityArgumentType.getPlayer(context, "target");
                                            int slot = ItemSlotArgumentType.getItemSlot(context, "slot");

                                            StackReference stackReference = player.getStackReference(slot);
                                            if (stackReference != null) {
                                                executeRandomize(context, stackReference.get(), 1);
                                            }

                                            return Command.SINGLE_SUCCESS;
                                        })
                                )
                        )
                ).then(literal("set")
                        .then(argument("target", EntityArgumentType.player())
                                .then(argument("slot", ItemSlotArgumentType.itemSlot())
                                        .then(argument("durability", IntegerArgumentType.integer())
                                                .executes(context -> {
                                                    ServerPlayerEntity player = EntityArgumentType.getPlayer(context, "target");
                                                    int slot = ItemSlotArgumentType.getItemSlot(context, "slot");
                                                    int durability = IntegerArgumentType.getInteger(context, "durability");

                                                    StackReference stackReference = player.getStackReference(slot);
                                                    if (stackReference != null) {
                                                        ItemStack stack = stackReference.get();
                                                        executeSet(context, stack, durability);
                                                    }

                                                    return Command.SINGLE_SUCCESS;
                                                })
                                        )
                                )
                        )
                )
        );
    }

    private static void executeSet(CommandContext<ServerCommandSource> context, ItemStack stack, int value) throws CommandSyntaxException {
        int maxDurability = stack.getMaxDamage();
        if (maxDurability > 0) {
            stack.set(DataComponentTypes.DAMAGE, value);
            context.getSource().sendFeedback(() -> Text.literal("Set item durability to " + value + " for item ").append(stack.getName()), true);
        } else {
            context.getSource().sendFeedback(() -> Text.literal("Failed to set durability for item ").append(stack.getName()).append(": Item doesn't have max durability."), false);
        }
    }

    private static void executeRandomize(CommandContext<ServerCommandSource> context, ItemStack stack, int min) throws CommandSyntaxException {
        executeSet(context, stack, Random.create().nextBetween(min, stack.getMaxDamage() > 0 ? stack.getMaxDamage() : 1000));
    }
}
