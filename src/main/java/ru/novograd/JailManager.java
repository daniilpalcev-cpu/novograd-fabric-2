package ru.novograd;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.World;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JailManager {

    private static final int JAIL_TIME = 60;

    private static final double JAIL_X = 90.5;
    private static final double JAIL_Y = 81;
    private static final double JAIL_Z = 90.5;

    private static final Map<UUID, Long> PRISONERS =
            new HashMap<>();

    private static boolean tickRegistered = false;

    private static long lastCheck = 0;

    public static void initialize(MinecraftServer server) {

        load(server);

        if (tickRegistered) {
            return;
        }

        tickRegistered = true;

        ServerTickEvents.END_SERVER_TICK.register(currentServer -> {

            long now = System.currentTimeMillis();

            if (now - lastCheck < 1000) {
                return;
            }

            lastCheck = now;

            boolean changed = false;

            for (ServerPlayerEntity player :
                    currentServer.getPlayerManager().getPlayerList()) {

                UUID id = player.getUuid();

                Long releaseTime = PRISONERS.get(id);

                if (releaseTime == null) {
                    continue;
                }

                long remaining = releaseTime - now;

                if (remaining <= 0) {

                    PRISONERS.remove(id);

                    player.sendMessage(
                            Text.literal("§aТы освобождён!"),
                            false
                    );

                    changed = true;

                    continue;
                }

                ServerWorld world =
                        currentServer.getWorld(World.OVERWORLD);

                if (world == null) {
                    continue;
                }

                if (player.getServerWorld() != world ||
                        player.squaredDistanceTo(
                                JAIL_X,
                                JAIL_Y,
                                JAIL_Z
                        ) > 16) {

                    player.teleport(
                            world,
                            JAIL_X,
                            JAIL_Y,
                            JAIL_Z,
                            java.util.Set.of(),
                            player.getYaw(),
                            player.getPitch()
                    );
                }

                player.sendMessage(
                        Text.literal(
                                "§cДо освобождения: "
                                        + (remaining / 1000 + 1)
                                        + " сек."
                        ),
                        true
                );
            }

            if (changed) {
                save(currentServer);
            }
        });
    }

    public static void arrest(ServerPlayerEntity player) {

        long releaseTime =
                System.currentTimeMillis() + JAIL_TIME * 1000L;

        PRISONERS.put(player.getUuid(), releaseTime);

        ServerWorld world =
                player.getServerWorld()
                        .getServer()
                        .getWorld(World.OVERWORLD);

        if (world != null) {

            player.teleport(
                    world,
                    JAIL_X,
                    JAIL_Y,
                    JAIL_Z,
                    java.util.Set.of(),
                    player.getYaw(),
                    player.getPitch()
            );
        }

        player.sendMessage(
                Text.literal("§cТы арестован! Срок: 60 секунд."),
                false
        );

        save(player.getServer());
    }

    private static void save(MinecraftServer server) {

        Path file = server.getSavePath(WorldSavePath.ROOT)
                .resolve("novograd-prison.txt");

        StringBuilder data = new StringBuilder();

        PRISONERS.forEach((uuid, time) ->
                data.append(uuid)
                        .append("=")
                        .append(time)
                        .append("\n")
        );

        try {

            Files.writeString(file, data.toString());

        } catch (IOException e) {

            NovogradMod.LOGGER.error(
                    "Не удалось сохранить заключённых.",
                    e
            );
        }
    }

    private static void load(MinecraftServer server) {

        PRISONERS.clear();

        Path file = server.getSavePath(WorldSavePath.ROOT)
                .resolve("novograd-prison.txt");

        if (!Files.exists(file)) {
            return;
        }

        long now = System.currentTimeMillis();

        try {

            for (String line : Files.readAllLines(file)) {

                try {

                    String[] parts = line.trim().split("=", 2);

                    if (parts.length != 2) {
                        continue;
                    }

                    UUID uuid = UUID.fromString(parts[0].trim());

                    long time = Long.parseLong(parts[1].trim());

                    if (time > now) {

                        PRISONERS.put(uuid, time);
                    }

                } catch (IllegalArgumentException e) {

                    NovogradMod.LOGGER.warn(
                            "Пропущена повреждённая запись тюрьмы: {}",
                            line
                    );
                }
            }

        } catch (IOException e) {

            NovogradMod.LOGGER.error(
                    "Не удалось загрузить данные тюрьмы.",
                    e
            );
        }
    }
}