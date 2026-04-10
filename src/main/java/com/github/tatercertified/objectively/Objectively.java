package com.github.tatercertified.objectively;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.scores.Objective;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class Objectively implements ModInitializer {
    public static final List<Objective> objectivesOnJoin = new ArrayList<>();
    private static final Path OBJECTIVELY_FILE_PATH = FabricLoader.getInstance().getConfigDir().resolve("objectively.json");
    private static final Logger LOGGER = LoggerFactory.getLogger("Objectively");

    public static final GameRule<Integer> SCOREBOARD_QUERY_FREQ = GameRuleBuilder.forInteger(1)
            .minValue(1)
            .category(GameRuleCategory.PLAYER)
            .buildAndRegister(Identifier.fromNamespaceAndPath("objectively", "scoreboard_query_frequency"));

    @Override
    public void onInitialize() {
        Command.register();
        Objectives.init();
        ServerLifecycleEvents.SERVER_STARTING.register(this::loadObjectives);

        ServerPlayConnectionEvents.JOIN.register((serverPlayNetworkHandler, packetSender, minecraftServer) -> {
            ServerPlayer player = serverPlayNetworkHandler.player;
            for (Objective objective : objectivesOnJoin) {
                if (Objectives.notHaveObjective(player, minecraftServer.getScoreboard(), objective)) {
                    minecraftServer.getScoreboard().getOrCreatePlayerScore(serverPlayNetworkHandler.player, objective);
                }
            }
        });
    }

    public static void saveObjectives() {
        List<String> objectiveNames = new ArrayList<>(objectivesOnJoin.size());
        for (Objective objective : objectivesOnJoin) {
            objectiveNames.add(objective.getName());
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(objectiveNames);

        try {
            if (Files.notExists(OBJECTIVELY_FILE_PATH)) {
                Files.createFile(OBJECTIVELY_FILE_PATH);
            }
            Files.writeString(OBJECTIVELY_FILE_PATH, json, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadObjectives(MinecraftServer server) {
        Gson gson = new GsonBuilder().create();
        try {
            if (Files.exists(OBJECTIVELY_FILE_PATH)) {
                String json = new String(Files.readAllBytes(OBJECTIVELY_FILE_PATH));
                List<String> objectiveNames = gson.fromJson(json, List.class);

                objectivesOnJoin.addAll(
                        server.getScoreboard().getObjectives().stream()
                                .filter(objective -> objectiveNames.contains(objective.getName()))
                                .toList()
                );
            }
        } catch (IOException e) {
            LOGGER.error("Failed to parse config: ", e);
        }
    }
}
