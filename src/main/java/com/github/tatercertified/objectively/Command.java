package com.github.tatercertified.objectively;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.world.scores.Objective;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class Command {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(literal("objectively")
                    .requires(Commands.hasPermission(GameModeCommand.PERMISSION_CHECK))
                    .then(argument("objective", ObjectiveArgument.objective())
                            .then(argument("assign_default", BooleanArgument.bool()).executes(Command::setDefault))));
        });
    }

    public static int setDefault(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        if (!context.getSource().isPlayer()) {
            context.getSource().sendFailure(Component.literal("This command can only be run by a player."));
            return 0;
        }
        Objective objective = ObjectiveArgument.getObjective(context, "objective");
        boolean setDefault = BooleanArgument.getBool(context, "assign_default");
        if (setDefault) {
            Objectively.objectivesOnJoin.add(objective);
        } else {
            Objectively.objectivesOnJoin.remove(objective);
        }
        Objectively.saveObjectives();
        return 0;
    }
}
