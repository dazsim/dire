package com.workshopcraft.dire.meteor;

import com.mojang.brigadier.CommandDispatcher;
import com.workshopcraft.dire.corpse.CorpseCommand;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;

// /dire meteor <small|medium|large> <targets|pos> [delay seconds], plus shower, status and clear
public final class MeteorCommand {
    private MeteorCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> meteor = Commands.literal("meteor");
        for (MeteorSize size : MeteorSize.values()) {
            meteor.then(Commands.literal(size.id())
                    .then(Commands.argument("targets", EntityArgument.entities())
                            .executes(c -> atEntities(c, size, 0))
                            .then(Commands.argument("delay", IntegerArgumentType.integer(0, 3600))
                                    .executes(c -> atEntities(c, size, IntegerArgumentType.getInteger(c, "delay")))))
                    .then(Commands.argument("pos", BlockPosArgument.blockPos())
                            .executes(c -> atPos(c, size, 0))
                            .then(Commands.argument("delay", IntegerArgumentType.integer(0, 3600))
                                    .executes(c -> atPos(c, size, IntegerArgumentType.getInteger(c, "delay"))))));
        }
        LiteralArgumentBuilder<CommandSourceStack> shower = Commands.literal("shower");
        for (MeteorSize size : MeteorSize.values()) shower.then(Commands.literal(size.id()).executes(c -> shower(c, size)));
        meteor.then(shower);
        meteor.then(Commands.literal("status").executes(MeteorCommand::status));
        meteor.then(Commands.literal("clear").executes(MeteorCommand::clear));
        dispatcher.register(Commands.literal("dire")
                //? if >=26.1 {
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                //?} else {
                /*.requires(s -> s.hasPermission(2))
                *///?}
                .then(meteor)
                .then(CorpseCommand.node()));
    }

    private static int atEntities(CommandContext<CommandSourceStack> c, MeteorSize size, int delay) throws CommandSyntaxException {
        Collection<? extends Entity> targets = EntityArgument.getEntities(c, "targets");
        int n = 0;
        for (Entity e : targets) {
            if (n >= 16) break;
            ServerLevel level = (ServerLevel) e.level();
            if (delay > 0) {
                Meteors.queueCommandStrike(level, size, e, null, delay * 20);
            } else {
                Meteors.Launch l = Meteors.fire(level, size, Meteors.aimAt(e), true);
                report(c, size, e.getDisplayName().getString(), l);
            }
            n++;
        }
        if (delay > 0) {
            int count = n;
            c.getSource().sendSuccess(() -> Component.literal("Meteor (" + size.id() + ") for " + count + " target(s) in " + delay + " s plus flight time"), true);
        }
        return n;
    }

    private static int atPos(CommandContext<CommandSourceStack> c, MeteorSize size, int delay) throws CommandSyntaxException {
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(c, "pos");
        ServerLevel level = c.getSource().getLevel();
        if (delay > 0) {
            Meteors.queueCommandStrike(level, size, null, pos, delay * 20);
            c.getSource().sendSuccess(() -> Component.literal("Meteor (" + size.id() + ") for " + pos.toShortString() + " in " + delay + " s plus flight time"), true);
        } else {
            report(c, size, pos.toShortString(), Meteors.fire(level, size, Vec3.atCenterOf(pos), true));
        }
        return 1;
    }

    private static void report(CommandContext<CommandSourceStack> c, MeteorSize size, String what, Meteors.Launch l) {
        String msg = l.live()
                ? String.format("Meteor (%s) heading for %s, impact in about %.1f s", size.id(), what, l.ticks() / 20.0)
                : String.format("Meteor (%s) landed on %s at once (area not ticking)", size.id(), what);
        c.getSource().sendSuccess(() -> Component.literal(msg), true);
    }

    private static int shower(CommandContext<CommandSourceStack> c, MeteorSize size) {
        ServerLevel ow = c.getSource().getServer().overworld();
        MeteorData d = MeteorData.get(ow);
        long day = Meteors.day(ow);
        d.nextShowerDay = day + (size == MeteorSize.SMALL ? 1 : 7);
        Meteors.planShower(d, ow, size.ordinal());
        c.getSource().sendSuccess(() -> Component.literal("Planned a " + size.id() + " meteor shower, peak on day " + d.showerDay
                + " (today is day " + day + "), " + d.strikes.size() + " strikes pending"), true);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> c) {
        ServerLevel ow = c.getSource().getServer().overworld();
        MeteorData d = MeteorData.get(ow);
        long now = Meteors.clock(ow);
        long next = Long.MAX_VALUE;
        for (MeteorData.Strike s : d.strikes) if (!s.command()) next = Math.min(next, s.due());
        String nextStrike = next == Long.MAX_VALUE ? "none" : "in " + Math.max(0, (next - now) / 20) + " s of game time";
        String last = d.showerSize < 0 ? "none yet" : MeteorSize.byId(d.showerSize).id() + " peaking on day " + d.showerDay;
        String msg = "Day " + Math.floorDiv(now, 24000L) + ". Last planned shower: " + last + ". Next shower gets planned for about day " + d.nextShowerDay
                + ". Pending strikes: " + d.strikes.size() + ", next shower strike " + nextStrike + ".";
        c.getSource().sendSuccess(() -> Component.literal(msg), false);
        return d.strikes.size();
    }

    private static int clear(CommandContext<CommandSourceStack> c) {
        MeteorData d = MeteorData.get(c.getSource().getServer().overworld());
        int n = d.strikes.size();
        d.strikes.clear();
        d.changed();
        c.getSource().sendSuccess(() -> Component.literal("Cleared " + n + " pending meteor strikes"), true);
        return n;
    }
}
