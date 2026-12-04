package com.workshopcraft.dire.corpse;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

// /dire corpses lists stored player corpses; /dire corpses give <id> <player> hands one over if its body is lost
public final class CorpseCommand {
    private CorpseCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("corpses")
                .executes(CorpseCommand::list)
                .then(Commands.literal("give")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .then(Commands.argument("player", EntityArgument.player()).executes(CorpseCommand::give))));
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        List<CorpseStore.Entry> all = CorpseStore.get(c.getSource().getServer()).all();
        if (all.isEmpty()) {
            c.getSource().sendSuccess(() -> Component.literal("No player corpses stored"), false);
            return 0;
        }
        int n = 0;
        for (CorpseStore.Entry e : all) {
            if (n++ >= 30) break;
            String line = e.id().toString().substring(0, 8) + "  " + e.ownerName() + "  " + e.dim() + " " + BlockPos.of(e.pos()).toShortString()
                    + "  " + e.items().size() + " stacks";
            c.getSource().sendSuccess(() -> Component.literal(line), false);
        }
        return all.size();
    }

    private static int give(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        String id = StringArgumentType.getString(c, "id");
        ServerPlayer to = EntityArgument.getPlayer(c, "player");
        for (CorpseStore.Entry e : CorpseStore.get(c.getSource().getServer()).all()) {
            if (!e.id().toString().startsWith(id)) continue;
            int n = PlayerCorpses.giveTo(c.getSource().getServer(), e, to);
            c.getSource().sendSuccess(() -> Component.literal("Gave " + n + " stacks from " + e.ownerName() + "'s corpse to " + to.getScoreboardName()), true);
            return n;
        }
        c.getSource().sendFailure(Component.literal("No stored corpse starting with " + id));
        return 0;
    }
}
