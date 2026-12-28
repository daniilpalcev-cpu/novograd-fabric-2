package ru.novograd;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EconomyManager {

    private static final long START_BALANCE = 10000;
    private static final int TICKS_PER_DAY = 6000;

    private static final Map<UUID, Long> BALANCES =
            new ConcurrentHashMap<>();

    private static final Map<UUID, Long> DEBTS =
            new ConcurrentHashMap<>();

    private static Path DATA_FILE;
    private static MinecraftServer server;

    private static int day = 1;
    private static int dayTicks = 0;

    private static boolean initialized = false;

    public static void registerPayload() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
                .playS2C()
                .register(
                        NovogradHudPayload.ID,
                        NovogradHudPayload.CODEC
                );
    }

    public static void initialize(MinecraftServer minecraftServer) {

        if (initialized && server == minecraftServer) {
            return;
        }

        initialized = true;
        server = minecraftServer;

        BALANCES.clear();
        DEBTS.clear();

        day = 1;
        dayTicks = 0;

        DATA_FILE = server.getSavePath(WorldSavePath.ROOT)
                .resolve("novograd-economy.txt");

        load();

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, currentServer) -> {

                    ServerPlayerEntity player = handler.getPlayer();

                    BALANCES.putIfAbsent(
                            player.getUuid(),
                            START_BALANCE
                    );

                    DEBTS.putIfAbsent(
                            player.getUuid(),
                            0L
                    );

                    save();
                    sync(player);
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(
                currentServer -> {

                    if (currentServer != server) {
                        return;
                    }

                    dayTicks++;

                    if (dayTicks >= TICKS_PER_DAY) {
                        dayTicks = 0;
                        day++;
                        save();
                    }

                    if (dayTicks % 20 == 0) {
                        syncAll();
                    }
                }
        );

        for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {

            BALANCES.putIfAbsent(
                    player.getUuid(),
                    START_BALANCE
            );

            DEBTS.putIfAbsent(
                    player.getUuid(),
                    0L
            );

            sync(player);
        }

        save();
    }

    public static long getBalance(UUID playerId) {
        return BALANCES.getOrDefault(
                playerId,
                START_BALANCE
        );
    }

    public static long getBalance(ServerPlayerEntity player) {
        return getBalance(player.getUuid());
    }

    public static long getDebt(UUID playerId) {
        return DEBTS.getOrDefault(
                playerId,
                0L
        );
    }

    public static long getDebt(ServerPlayerEntity player) {
        return getDebt(player.getUuid());
    }

    public static int getDay() {
        return day;
    }

    public static int getMinute() {
        return (int) (
                (long) dayTicks * 1440 / TICKS_PER_DAY
        );
    }

    public static void addMoney(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return;

        UUID id = player.getUuid();
        long balance = getBalance(id);

        if (Long.MAX_VALUE - balance < amount) {
            return;
        }

        BALANCES.put(id, balance + amount);

        save();
        sync(player);

        player.sendMessage(
                Text.literal("§a+" + amount + " ₽"),
                false
        );
    }

    public static boolean removeMoney(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return false;

        UUID id = player.getUuid();
        long balance = getBalance(id);

        if (balance < amount) {

            player.sendMessage(
                    Text.literal("§cНедостаточно денег!"),
                    false
            );

            return false;
        }

        BALANCES.put(id, balance - amount);

        save();
        sync(player);

        player.sendMessage(
                Text.literal("§c-" + amount + " ₽"),
                false
        );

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
        sync(player);
    }

    public static void addDebt(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return;

        UUID id = player.getUuid();
        long debt = getDebt(id);

        if (Long.MAX_VALUE - debt < amount) {
            return;
        }

        DEBTS.put(id, debt + amount);

        save();
        sync(player);
    }

    public static boolean removeDebt(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return false;

        UUID id = player.getUuid();
        long debt = getDebt(id);

        if (debt < amount) {
            return false;
        }

        DEBTS.put(id, debt - amount);

        save();
        sync(player);

        return true;
    }

    public static void showBalance(
            ServerPlayerEntity player
    ) {

        player.sendMessage(
                Text.literal(
                        "§6НОВОГРАД §7| §fБаланс: §a"
                                + getBalance(player)
                                + " ₽ §7| §fДолг: §c"
                                + getDebt(player)
                                + " ₽"
                ),
                false
        );
    }

    public static void sync(ServerPlayerEntity player) {

        if (server == null) return;

        ServerPlayNetworking.send(
                player,
                new NovogradHudPayload(
                        getBalance(player),
                        getDebt(player),
                        day,
                        getMinute()
                )
        );
    }

    private static void syncAll() {

        if (server == null) return;

        for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {

            sync(player);
        }
    }

    private static void save() {

        if (DATA_FILE == null) return;

        StringBuilder data = new StringBuilder();

        data.append("DAY=")
                .append(day)
                .append("\n");

        data.append("DAY_TICKS=")
                .append(dayTicks)
                .append("\n");

        for (Map.Entry<UUID, Long> entry :
                BALANCES.entrySet()) {

            data.append("BALANCE:")
                    .append(entry.getKey())
                    .append("=")
                    .append(entry.getValue())
                    .append("\n");
        }

        for (Map.Entry<UUID, Long> entry :
                DEBTS.entrySet()) {

            data.append("DEBT:")
                    .append(entry.getKey())
                    .append("=")
                    .append(entry.getValue())
                    .append("\n");
        }

        try {

            Files.writeString(
                    DATA_FILE,
                    data.toString()
            );

        } catch (IOException e) {

            System.err.println(
                    "Ошибка сохранения экономики Новограда: "
                            + e.getMessage()
            );
        }
    }

    private static void load() {

        BALANCES.clear();
        DEBTS.clear();

        if (DATA_FILE == null || !Files.exists(DATA_FILE)) {
            return;
        }

        try {

            for (String line : Files.readAllLines(DATA_FILE)) {

                try {

                    if (line.startsWith("DAY=")) {

                        day = Math.max(
                                1,
                                Integer.parseInt(line.substring(4))
                        );

                        continue;
                    }

                    if (line.startsWith("DAY_TICKS=")) {

                        dayTicks = Math.max(
                                0,
                                Integer.parseInt(line.substring(10))
                        );

                        dayTicks %= TICKS_PER_DAY;

                        continue;
                    }

                    if (line.startsWith("BALANCE:")) {

                        String[] parts =
                                line.substring(8).split("=");

                        if (parts.length != 2) continue;

                        UUID uuid = UUID.fromString(parts[0]);
                        long balance = Long.parseLong(parts[1]);

                        BALANCES.put(
                                uuid,
                                Math.max(0, balance)
                        );

                        continue;
                    }

                    if (line.startsWith("DEBT:")) {

                        String[] parts =
                                line.substring(5).split("=");

                        if (parts.length != 2) continue;

                        UUID uuid = UUID.fromString(parts[0]);
                        long debt = Long.parseLong(parts[1]);

                        DEBTS.put(
                                uuid,
                                Math.max(0, debt)
                        );
                    }

                } catch (Exception e) {

                    System.err.println(
                            "Пропущена повреждённая запись экономики: "
                                    + line
                    );
                }
            }

        } catch (IOException e) {

            System.err.println(
                    "Ошибка загрузки экономики Новограда: "
                            + e.getMessage()
            );
        }
    }
}