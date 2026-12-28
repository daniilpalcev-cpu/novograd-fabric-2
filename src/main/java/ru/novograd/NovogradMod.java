package ru.novograd;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EconomyManager {

    private static final long START_BALANCE = 10000;
    private static final long DAY_LENGTH = 6000;

    private static final Map<UUID, Long> BALANCES =
            new ConcurrentHashMap<>();

    private static Path DATA_FILE;

    private static long totalTicks = 0;
    private static long serverTicks = 0;

    private static boolean initialized = false;

    public static void registerPayload() {
        PayloadTypeRegistry.playS2C().register(
                NovogradHudPayload.ID,
                NovogradHudPayload.CODEC
        );
    }

    public static void initialize(MinecraftServer server) {

        if (initialized) return;
        initialized = true;

        DATA_FILE = server.getSavePath(WorldSavePath.ROOT)
                .resolve("novograd-economy.txt");

        load();

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, minecraftServer) -> {

                    UUID id = handler.player.getUuid();

                    BALANCES.putIfAbsent(id, START_BALANCE);

                    save();

                    sendData(handler.player);
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(
                minecraftServer -> {

                    totalTicks++;
                    serverTicks++;

                    if (serverTicks % 20 == 0) {

                        for (ServerPlayerEntity player :
                                minecraftServer.getPlayerManager()
                                        .getPlayerList()) {

                            sendData(player);
                        }
                    }

                    if (serverTicks % 200 == 0) {
                        save();
                    }
                }
        );
    }

    public static long getBalance(UUID id) {
        return BALANCES.getOrDefault(id, START_BALANCE);
    }

    public static long getBalance(ServerPlayerEntity player) {
        return getBalance(player.getUuid());
    }

    public static void addMoney(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return;

        UUID id = player.getUuid();

        long current = getBalance(id);

        if (current > Long.MAX_VALUE - amount) return;

        BALANCES.put(id, current + amount);

        save();
        sendData(player);
    }

    public static boolean removeMoney(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return false;

        UUID id = player.getUuid();

        long current = getBalance(id);

        if (current < amount) return false;

        BALANCES.put(id, current - amount);

        save();
        sendData(player);

        return true;
    }

    public static void setBalance(
            ServerPlayerEntity player,
            long amount
    ) {

        BALANCES.put(
                player.getUuid(),
                Math.max(0, amount)
        );

        save();
        sendData(player);
    }

    public static int getDay() {
        return (int) (totalTicks / DAY_LENGTH) + 1;
    }

    public static int getMinuteOfDay() {

        return (int) (
                (totalTicks % DAY_LENGTH) * 1440 / DAY_LENGTH
        );
    }

    private static void sendData(ServerPlayerEntity player) {

        ServerPlayNetworking.send(
                player,
                new NovogradHudPayload(
                        getBalance(player),
                        0,
                        getDay(),
                        getMinuteOfDay()
                )
        );
    }

    private static void save() {

        if (DATA_FILE == null) return;

        StringBuilder data = new StringBuilder();

        data.append("CLOCK=")
                .append(totalTicks)
                .append("\n");

        for (Map.Entry<UUID, Long> entry :
                BALANCES.entrySet()) {

            data.append(entry.getKey())
                    .append("=")
                    .append(entry.getValue())
                    .append("\n");
        }

        try {

            Files.writeString(DATA_FILE, data.toString());

        } catch (Exception e) {

            NovogradMod.LOGGER.error(
                    "Ошибка сохранения экономики",
                    e
            );
        }
    }

    private static void load() {

        BALANCES.clear();

        if (!Files.exists(DATA_FILE)) return;

        try {

            for (String line : Files.readAllLines(DATA_FILE)) {

                if (line.startsWith("CLOCK=")) {

                    totalTicks = Long.parseLong(
                            line.substring(6)
                    );

                    continue;
                }

                String[] parts = line.split("=");

                if (parts.length != 2) continue;

                UUID id = UUID.fromString(parts[0]);

                long balance = Long.parseLong(parts[1]);

                if (balance >= 0) {
                    BALANCES.put(id, balance);
                }
            }

        } catch (Exception e) {

            NovogradMod.LOGGER.error(
                    "Ошибка загрузки экономики",
                    e
            );
        }
    }
}