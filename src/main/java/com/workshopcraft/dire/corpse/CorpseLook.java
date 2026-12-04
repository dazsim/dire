package com.workshopcraft.dire.corpse;

import com.workshopcraft.dire.Dire;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
//?}

import java.util.List;

// what a corpse needs to look like (and loot like) the mob it was: its saved data minus the live state
public final class CorpseLook {
    private static final List<String> DROP = List.of("Pos", "Motion", "Rotation", "UUID", "Passengers", "Leash", "leash", "Brain", "Attributes",
            "attributes", "ActiveEffects", "active_effects", "Health", "HurtTime", "HurtByTimestamp", "DeathTime", "Fire", "Air", "FallDistance",
            "fall_distance", "OnGround", "PortalCooldown", "CustomName", "CustomNameVisible", "Tags", "ForgeData", "ForgeCaps", "neoforge:attachments",
            "fabric:attachments", "cardinal_components", "Invulnerable", "AbsorptionAmount", "SleepingX", "SleepingY", "SleepingZ", "sleeping_pos",
            "Motive", "AngerTime", "AngryAt", "anger_end_time", "angry_at", "Glowing", "NoAI", "Silent", "NoGravity", "TicksFrozen");
    private static final List<String> HEAVY = List.of("ArmorItems", "HandItems", "equipment", "body_armor_item", "ArmorDropChances", "HandDropChances", "drop_chances");
    private static final int MAX_LENGTH = 16000;

    private CorpseLook() {}

    public static String capture(Entity e) {
        try {
            CompoundTag tag;
            //? if >=26.1 {
            TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, e.level().registryAccess());
            e.saveWithoutId(out);
            tag = out.buildResult();
            //?} else {
            /*tag = e.saveWithoutId(new CompoundTag());
            *///?}
            for (String k : DROP) tag.remove(k);
            String s = tag.toString();
            if (s.length() > MAX_LENGTH) {
                for (String k : HEAVY) tag.remove(k);
                s = tag.toString();
            }
            return s.length() > MAX_LENGTH ? "" : s;
        } catch (Exception ex) {
            Dire.LOG.debug("Could not read corpse look for {}", e, ex);
            return "";
        }
    }

    public static @Nullable EntityType<?> type(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(key).orElse(null);
    }

    public static @Nullable Entity make(Level level, String mobId, String look) {
        EntityType<?> type = type(mobId);
        if (type == null) return null;
        Entity e;
        try {
            //? if >=26.1 {
            e = type.create(level, EntitySpawnReason.LOAD);
            //?} else {
            /*e = type.create(level);
            *///?}
        } catch (Exception ex) {
            Dire.LOG.warn("Could not make a corpse stand-in for {}", mobId, ex);
            return null;
        }
        if (e == null) return null;
        if (!look.isEmpty()) {
            try {
                //? if >=26.1 {
                CompoundTag tag = TagParser.parseCompoundFully(look);
                e.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
                //?} else {
                /*CompoundTag tag = TagParser.parseTag(look);
                e.load(tag);
                *///?}
            } catch (Exception ex) {
                Dire.LOG.debug("Could not apply corpse look for {}", mobId, ex);
            }
        }
        return e;
    }
}
