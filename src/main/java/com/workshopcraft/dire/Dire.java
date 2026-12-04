package com.workshopcraft.dire;

import com.workshopcraft.dire.corpse.PlayerCorpses;
import com.workshopcraft.dire.meteor.Meteors;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class Dire {
    public static final String MOD_ID = "dire";
    public static final Logger LOG = LoggerFactory.getLogger("Dire");

    private Dire() {
    }

    public static Identifier id(String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
        //?} else {
        /*return new Identifier(MOD_ID, path);
        *///?}
    }

    public static Identifier mc(String path) {
        //? if >=1.21 {
        return Identifier.withDefaultNamespace(path);
        //?} else {
        /*return new Identifier(path);
        *///?}
    }

    public static void serverTick(MinecraftServer server) {
        Meteors.tick(server);
        DireRadiation.tickCarried(server);
        PlayerCorpses.track(server);
    }

    public static void init(Path configDir) {
        DireConfig.load(configDir);
        DireRadiation.register();
        LOG.info("Dire loaded");
    }
}
