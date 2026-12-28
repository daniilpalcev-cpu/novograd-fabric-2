package ru.novograd;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EconomyManager {

    private static final long START_BALANCE = 10000;

    private static final Map<UUID, Long> BALANCES =
            new ConcurrentHashMap<>();

    private static Path DATA_FILE;

    public static void initialize(MinecraftServer server) {

        DATA_FILE = server.getSavePath(WorldSavePath.ROOT)
                .resolve("novograd-economy.txt");

        load();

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

    public static void addMoney(
            ServerPlayerEntity player,
            long amount
    ) {

        if (amount <= 0) return;

        UUID id = player.getUuid();

        long balance = getBalance(id);

        BALANCES.put(id, balance + amount);

        save();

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
    }

    public static void showBalance(
            ServerPlayerEntity player
    ) {

        long balance = getBalance(player);

        player.sendMessage(
                Text.literal(
                        "§6НОВОГРАД §7| §fБаланс: §a"
                                + balance + " ₽"
                ),
                false
        );
    }

    private static void save() {

        if (DATA_FILE == null) return;

        StringBuilder data = new StringBuilder();

        for (Map.Entry<UUID, Long> entry : BALANCES.entrySet()) {

            data.append(entry.getKey())
                    .append("=")
                    .append(entry.getValue())
                    .append("\n");
        }

        try {

            Files.writeString(DATA_FILE, data.toString());

        } catch (IOException e) {

            System.err.println(
                    "Ошибка сохранения экономики Новограда: "
                            + e.getMessage()
            );
        }
    }

    private static void load() {

        BALANCES.clear();

        if (DATA_FILE == null || !Files.exists(DATA_FILE)) {
            return;
        }

        try {

            for (String line : Files.readAllLines(DATA_FILE)) {

                String[] parts = line.split("=");

                if (parts.length != 2) continue;

                UUID uuid = UUID.fromString(parts[0]);

                long balance = Long.parseLong(parts[1]);

                BALANCES.put(uuid, balance);
            }

        } catch (Exception e) {

            System.err.println(
                    "Ошибка загрузки экономики Новограда: "
                            + e.getMessage()
            );
        }
    }
}