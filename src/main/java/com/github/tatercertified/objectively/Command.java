package com.github.tatercertified.objectively;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.world.scores.Objective;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class Command {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, dedicated) -> {
            dispatcher.register(literal("objectively")
                    .requires(CommandSourceStack::isPlayer)
                    .requires(Commands.hasPermission(GameModeCommand.PERMISSION_CHECK))
                    .then(argument("objective", ObjectiveArgument.objective())
                            .then(argument("assign_default", BoolArgumentType.bool()).executes(Command::setDefault))));
        });
    }

    public static int setDefault(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Objective objective = ObjectiveArgument.getObjective(context, "objective");
        boolean setDefault = BoolArgumentType.getBool(context, "assign_default");
        if (setDefault) {
            Objectively.objectivesOnJoin.add(objective);
        } else {
            Objectively.objectivesOnJoin.remove(objective);
        }
        Objectively.saveObjectives();
        return 0;
    }
}
