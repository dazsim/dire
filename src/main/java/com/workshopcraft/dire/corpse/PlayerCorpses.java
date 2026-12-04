package com.workshopcraft.dire.corpse;

import com.workshopcraft.dire.Dire;
import com.workshopcraft.dire.DireConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.server.permissions.Permissions;
//?}

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

// player deaths: the dropped inventory goes into a corpse the owner can right-click to take back
public final class PlayerCorpses {
    private record Ground(String dim, BlockPos pos) {}

    private static final Map<UUID, Ground> LAST_GROUND = new HashMap<>();
    // set by each loader
    public static Predicate<String> modLoaded = id -> false;

    private PlayerCorpses() {}

    static String dim(Level level) {
        //? if >=1.21.11 {
        return level.dimension().identifier().toString();
        //?} else {
        /*return level.dimension().location().toString();
        *///?}
    }

    private static int minY(Level level) {
        //? if >=1.21.2 {
        return level.getMinY();
        //?} else {
        /*return level.getMinBuildHeight();
        *///?}
    }

    private static int maxY(Level level) {
        //? if >=1.21.2 {
        return level.getMaxY();
        //?} else {
        /*return level.getMaxBuildHeight() - 1;
        *///?}
    }

    public static void track(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.onGround() && !p.isSpectator() && !p.isInLava()) LAST_GROUND.put(p.getUUID(), new Ground(dim(p.level()), p.blockPosition()));
        }
    }

    public static boolean enabled() {
        if (!DireConfig.corpses || !DireConfig.playerCorpses) return false;
        for (String id : DireConfig.playerCorpsesOffWithMods.split(",")) {
            String m = id.trim();
            if (!m.isEmpty() && modLoaded.test(m)) return false;
        }
        return true;
    }

    // called from Player.dropEquipment just before the inventory is dropped (keepInventory and vanishing curse already handled)
    public static void capture(Player player) {
        if (!(player instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel level) || sp.isSpectator() || !enabled()) return;
        Inventory inv = sp.getInventory();
        List<CorpseStore.Slot> slots = new ArrayList<>();
        List<Integer> taken = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            try {
                slots.add(new CorpseStore.Slot(i, CorpseStore.saveItem(s, level.registryAccess())));
                taken.add(i);
            } catch (Exception e) {
                Dire.LOG.warn("Item {} left to drop normally, it could not be saved into the corpse", s, e);
            }
        }
        if (slots.isEmpty()) return;
        Placement at = place(level, sp);
        if (at == null) return;
        UUID id = UUID.randomUUID();
        CorpseEntity c = CorpseEntity.create(at.level, CorpseKind.PLAYER, at.pos, sp.yBodyRot, sp.getBbWidth(), 1.8F);
        Vec3 shift = Corpses.fallShift(CorpseKind.PLAYER, sp.yBodyRot, 1.8F, 1);
        c.place(at.pos.x + shift.x, at.pos.y, at.pos.z + shift.z, sp.yBodyRot);
        c.setOwner(sp.getUUID(), profileName(sp));
        c.storeId = id;
        c.gasLeft = DireConfig.playerCorpseGasAmount;
        CorpseStore store = CorpseStore.get(level.getServer());
        store.put(new CorpseStore.Entry(id, sp.getUUID(), c.ownerName(), dim(at.level), BlockPos.containing(c.position()).asLong(),
                at.level.getGameTime(), CorpseStore.dataVersion(), slots));
        if (!at.level.addFreshEntity(c)) {
            store.take(id);
            return;
        }
        for (int i : taken) inv.setItem(i, ItemStack.EMPTY);
        Dire.LOG.info("{} died, {} stacks kept in a corpse at {} {}", c.ownerName(), slots.size(), dim(at.level), BlockPos.containing(c.position()).toShortString());
    }

    private record Placement(ServerLevel level, Vec3 pos) {}

    // somewhere solid and out of lava; void deaths go to the last ground the player stood on
    private static @Nullable Placement place(ServerLevel level, ServerPlayer p) {
        Vec3 pos = p.position();
        if (pos.y < minY(level) + 1) {
            if (DireConfig.playerCorpseVoid.equals("vanilla")) return null;
            Ground g = LAST_GROUND.get(p.getUUID());
            if (g != null && g.dim.equals(dim(level))) {
                pos = Vec3.atBottomCenterOf(g.pos);
            } else {
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getBlockX(), p.getBlockZ());
                if (top > minY(level)) {
                    pos = new Vec3(p.getX(), top, p.getZ());
                } else {
                    ServerLevel ow = level.getServer().overworld();
                    //? if >=26.1 {
                    BlockPos spawn = ow.getRespawnData().pos();
                    //?} else {
                    /*BlockPos spawn = ow.getSharedSpawnPos();
                    *///?}
                    int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
                    return new Placement(ow, new Vec3(spawn.getX() + 0.5, y, spawn.getZ() + 0.5));
                }
            }
        }
        BlockPos b = BlockPos.containing(pos);
        int max = maxY(level);
        for (int i = 0; i < 96 && b.getY() < max; i++) {
            BlockState st = level.getBlockState(b);
            if (!level.getFluidState(b).is(FluidTags.LAVA) && !st.isSuffocating(level, b)) break;
            b = b.above();
        }
        double y = b.getY() == BlockPos.containing(pos).getY() ? pos.y : b.getY();
        return new Placement(level, new Vec3(pos.x, y, pos.z));
    }

    static boolean stillStored(CorpseEntity c) {
        return c.storeId != null && c.level() instanceof ServerLevel level && CorpseStore.get(level.getServer()).get(c.storeId) != null;
    }

    static boolean canLoot(CorpseEntity c, Player p) {
        UUID owner = c.ownerUuid();
        if (owner == null || owner.equals(p.getUUID())) return true;
        //? if >=26.1 {
        if (DireConfig.playerCorpseOpsCanLoot && p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return true;
        //?} else {
        /*if (DireConfig.playerCorpseOpsCanLoot && p.hasPermissions(2)) return true;
        *///?}
        return switch (DireConfig.playerCorpseLooting) {
            case "anyone" -> true;
            case "team" -> {
                PlayerTeam team = c.level().getScoreboard().getPlayersTeam(c.ownerName());
                yield team != null && team == p.getTeam();
            }
            default -> false;
        };
    }

    static void recover(CorpseEntity c, Player p) {
        if (!(c.level() instanceof ServerLevel level) || c.isRemoved()) return;
        if (!canLoot(c, p)) {
            message(p, Component.translatable("message.dire.corpse_not_yours", c.ownerName()));
            return;
        }
        CorpseStore.Entry e = c.storeId == null ? null : CorpseStore.get(level.getServer()).take(c.storeId);
        c.recovered = true;
        c.discard();
        if (e == null) return;
        boolean owner = e.owner().equals(p.getUUID());
        Inventory inv = p.getInventory();
        List<ItemStack> rest = new ArrayList<>();
        for (CorpseStore.Slot s : e.items()) {
            ItemStack stack = CorpseStore.loadItem(s.item(), e.dataVersion(), level.registryAccess());
            if (stack.isEmpty()) continue;
            if (owner && s.slot() >= 0 && s.slot() < inv.getContainerSize() && inv.getItem(s.slot()).isEmpty()) inv.setItem(s.slot(), stack);
            else rest.add(stack);
        }
        for (ItemStack stack : rest) {
            inv.add(stack);
            if (!stack.isEmpty()) Containers.dropItemStack(level, p.getX(), p.getY() + 0.5, p.getZ(), stack);
        }
        p.containerMenu.broadcastChanges();
        level.playSound(null, c.getX(), c.getY(), c.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.PLAYERS, 1.0F, 1.0F);
        message(p, Component.translatable("message.dire.corpse_recovered", e.ownerName()));
    }

    private static String profileName(ServerPlayer p) {
        //? if >=1.21.9 {
        return p.getGameProfile().name();
        //?} else {
        /*return p.getGameProfile().getName();
        *///?}
    }

    static void message(Player p, Component msg) {
        //? if >=26.1 {
        p.sendOverlayMessage(msg);
        //?} else {
        /*p.displayClientMessage(msg, true);
        *///?}
    }

    // entity is going away for good without being looted: the items still must not vanish
    static void dropAll(CorpseEntity c) {
        if (!(c.level() instanceof ServerLevel level) || c.storeId == null) return;
        CorpseStore.Entry e = CorpseStore.get(level.getServer()).take(c.storeId);
        if (e == null) return;
        for (CorpseStore.Slot s : e.items()) {
            ItemStack stack = CorpseStore.loadItem(s.item(), e.dataVersion(), level.registryAccess());
            if (!stack.isEmpty()) Containers.dropItemStack(level, c.getX(), c.getY() + 0.3, c.getZ(), stack);
        }
    }

    static void despawn(CorpseEntity c) {
        if (!(c.level() instanceof ServerLevel level)) return;
        if (DireConfig.playerCorpseDespawnItems.equals("delete")) {
            if (c.storeId != null) CorpseStore.get(level.getServer()).take(c.storeId);
        } else {
            dropAll(c);
        }
        c.recovered = true;
        c.discard();
    }

    // admin fallback: hand a stored corpse's items to a player, the entity then clears itself
    public static int giveTo(MinecraftServer server, CorpseStore.Entry e, ServerPlayer to) {
        CorpseStore.get(server).take(e.id());
        int n = 0;
        for (CorpseStore.Slot s : e.items()) {
            ItemStack stack = CorpseStore.loadItem(s.item(), e.dataVersion(), to.level().registryAccess());
            if (stack.isEmpty()) continue;
            n++;
            to.getInventory().add(stack);
            if (!stack.isEmpty()) Containers.dropItemStack(to.level(), to.getX(), to.getY() + 0.5, to.getZ(), stack);
        }
        return n;
    }
}
