package net.elevator.command;

import com.mojang.brigadier.CommandDispatcher;
import net.elevator.ElevatorMod;
import net.elevator.config.ElevatorConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ElevatorCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("elevator")
                .then(Commands.literal("info")
                    .executes(context -> {
                        ElevatorConfig config = ElevatorConfig.get();
                        String blockList = String.join(", ", config.elevatorBlocks);
                        int validBlockCount = 0;
                        for (String blockId : config.elevatorBlocks) {
                            if (resolveBlock(blockId) != Blocks.AIR) {
                                validBlockCount++;
                            }
                        }

                        if (validBlockCount == 0) {
                            context.getSource().sendSuccess(
                                () -> Component.literal(ElevatorMod.logPrefix() + " All configured elevator blocks are invalid: " + blockList),
                                false
                            );
                        } else {
                            context.getSource().sendSuccess(
                                () -> Component.literal(ElevatorMod.logPrefix() + " Elevator blocks: " + blockList + ". Each must sit on a redstone block, and you only travel vertically between matching block types."),
                                false
                            );
                        }
                        return 1;
                    })
                )
                .then(Commands.literal("reload")
                    .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_MODERATOR)))
                    .executes(context -> {
                        ElevatorConfig.load();
                        ElevatorMod.LOGGER.info("{} Config reloaded via command.", ElevatorMod.logPrefix());
                        context.getSource().sendSuccess(
                            () -> Component.literal(ElevatorMod.logPrefix() + " Config reloaded via command."),
                            true
                        );
                        return 1;
                    })
                )
        );
    }

    private static Block resolveBlock(String blockId) {
        try {
            Identifier identifier = Identifier.parse(blockId);
            return BuiltInRegistries.BLOCK.getValue(identifier);
        } catch (Exception ignored) {
            return Blocks.AIR;
        }
    }
}
