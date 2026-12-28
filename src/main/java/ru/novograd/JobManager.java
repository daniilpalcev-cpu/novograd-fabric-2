package ru.novograd;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JobManager {

    private static final Map<UUID, String> JOBS =
            new ConcurrentHashMap<>();

    private static final Map<String, Long> SALARIES =
            new ConcurrentHashMap<>();

    private static Path dataFile;

    private static boolean initialized = false;

    private static int ticks = 0;

    public static void initialize() {

        if (initialized) return;

        initialized = true;

        SALARIES.put("Рабочий завода", 500L);
        SALARIES.put("Мастер производства", 800L);
        SALARIES.put("Начальник цеха", 1200L);
        SALARIES.put("Продавец", 450L);
        SALARIES.put("Кассир казино", 600L);
        SALARIES.put("Администратор казино", 900L);
        SALARIES.put("Сотрудник администрации", 700L);

        UseEntityCallback.EVENT.register(
                (player, world, hand, entity, hit) -> {

                    if (world.isClient()) {
                        return ActionResult.PASS;
                    }

                    if (!(player instanceof ServerPlayerEntity)) {
                        return ActionResult.PASS;
                    }

                    ServerPlayerEntity sp =
                            (ServerPlayerEntity) player;

                    if (entity.getCustomName() == null) {
                        return ActionResult.PASS;
                    }

                    String name =
                            entity.getCustomName().getString();

                    if (sp.isSneaking()) {

                        if (JOBS.remove(sp.getUuid()) != null) {

                            save();

                            sp.sendMessage(
                                    Text.literal("§cВы уволились."),
                                    false
                            );

                            return ActionResult.SUCCESS;
                        }
                    }

                    Long salary = SALARIES.get(name);

                    if (salary == null) {
                        return ActionResult.PASS;
                    }

                    JOBS.put(sp.getUuid(), name);

                    save();

                    sp.sendMessage(
                            Text.literal("§aВы устроились на работу!"),
                            false
                    );

                    sp.sendMessage(
                            Text.literal("§eПрофессия: " + name),
                            false
                    );

                    sp.sendMessage(
                            Text.literal("§aЗарплата: " + salary + " ₽"),
                            false
                    );

                    return ActionResult.SUCCESS;
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            if (dataFile == null) {

                dataFile = server.getSavePath(
                        WorldSavePath.ROOT
                ).resolve("novograd-jobs.txt");

                load();
            }

            ticks++;

            if (ticks < 6000) return;

            ticks = 0;

            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {

                String job = JOBS.get(player.getUuid());

                if (job == null) continue;

                Long salary = SALARIES.get(job);

                if (salary == null) continue;

                EconomyManager.addMoney(player, salary);

                player.sendMessage(
                        Text.literal(
                                "§aЗарплата: " + salary + " ₽"
                        ),
                        false
                );
            }
        });
    }

    public static String getJobName(UUID uuid) {

        return JOBS.getOrDefault(
                uuid,
                "Безработный"
        );
    }

    public static boolean hasJob(UUID uuid) {

        return JOBS.containsKey(uuid);
    }

    private static void save() {

        if (dataFile == null) return;

        StringBuilder data = new StringBuilder();

        for (Map.Entry<UUID, String> entry :
                JOBS.entrySet()) {

            data.append(entry.getKey());
            data.append("|");
            data.append(entry.getValue());
            data.append("\n");
        }

        try {

            Files.writeString(
                    dataFile,
                    data.toString()
            );

        } catch (IOException e) {

            NovogradMod.LOGGER.error(
                    "Ошибка сохранения профессий.",
                    e
            );
        }
    }

    private static void load() {

        if (dataFile == null) return;

        JOBS.clear();

        if (!Files.exists(dataFile)) return;

        try {

            for (String line : Files.readAllLines(dataFile)) {

                try {

                    String[] parts = line.split("\\|", 2);

                    if (parts.length != 2) {
                        continue;
                    }

                    UUID uuid = UUID.fromString(
                            parts[0].trim()
                    );

                    String job = parts[1].trim();

                    if (SALARIES.containsKey(job)) {

                        JOBS.put(uuid, job);
                    }

                } catch (IllegalArgumentException e) {

                    NovogradMod.LOGGER.warn(
                            "Пропущена повреждённая запись профессии: {}",
                            line
                    );
                }
            }

        } catch (IOException e) {

            NovogradMod.LOGGER.error(
                    "Ошибка загрузки профессий.",
                    e
            );
        }
    }
}