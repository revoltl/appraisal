package com.ruivo.appraisal.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.ruivo.appraisal.appraisal.AppraisalLevels;
import com.ruivo.appraisal.item.AppraisalTool;
import com.ruivo.appraisal.registry.ModAttributes;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;

public final class AppraisalCommands {

    private AppraisalCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("appraisal")
                .then(Commands.literal("level")
                        .then(Commands.literal("get")
                                .executes(context -> getLevel(context.getSource(),
                                        context.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> getLevel(context.getSource(),
                                                EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(context -> setLevel(context.getSource(),
                                                context.getSource().getPlayerOrException(),
                                                IntegerArgumentType.getInteger(context, "value"))))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                                .executes(context -> setLevel(context.getSource(),
                                                        EntityArgument.getPlayer(context, "player"),
                                                        IntegerArgumentType.getInteger(context, "value"))))))));
    }

    private static int getLevel(CommandSourceStack source, ServerPlayer player) {
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof AppraisalTool)) {
            tool = player.getOffhandItem();
        }
        double base = player.getAttributeBaseValue(ModAttributes.APPRAISAL_LEVEL.get());
        double current = player.getAttributeValue(ModAttributes.APPRAISAL_LEVEL.get());
        int effective = AppraisalLevels.of(player, tool);
        source.sendSuccess(() -> Component.translatable("command.appraisal.level.get",
                player.getDisplayName(), base, current, effective), false);
        return effective;
    }

    private static int setLevel(CommandSourceStack source, ServerPlayer player, int value) {
        player.getAttributes().getInstance(ModAttributes.APPRAISAL_LEVEL.get()).setBaseValue(value);
        source.sendSuccess(() -> Component.translatable("command.appraisal.level.set",
                player.getDisplayName(), value), true);
        return value;
    }
}
