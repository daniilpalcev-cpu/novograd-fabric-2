package ru.novograd;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.WorldSavePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JobManager {

    private static final Map<UUID, String> jobs =
            new ConcurrentHashMap<>();

    private static final Map<String, Long> salaries =
            new ConcurrentHashMap<>();

    private static Path file;
    private static boolean initialized = false;
    private static int ticks = 0;

    public static void initialize() {

        if (initialized) return;
        initialized = true;

        salaries.put("Рабочий завода", 500L);
        salaries.put("Мастер производства", 800L);
        salaries.put("Начальник цеха", 1200L);
        salaries.put("Продавец", 450L);
        salaries.put("Кассир казино", 600L);
        salaries.put("Администратор казино", 900L);
        salaries.put("Сотрудник администрации", 700L);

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

                    if (jobs.remove(sp.getUuid()) != null) {
                        save();

                        sp.sendMessage(
                            Text.literal("§cВы уволились."),
                            false
                        );

                        return ActionResult.SUCCESS;
                    }
                }

                Long salary = salaries.get(name);

                if (salary == null) {
                    return ActionResult.PASS;
                }

                jobs.put(sp.getUuid(), name);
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

            if (file == null) {

                file = server.getSavePath(
                    WorldSavePath.ROOT
                ).resolve("novograd-jobs.txt");

                load();
            }

            ticks++;

            if (ticks < 6000) return;

            ticks = 0;

            for (ServerPlayerEntity player :
                server.getPlayerManager().getPlayerList()) {

                String job = jobs.get(player.getUuid());

                if (job == null) continue;

                long salary = salaries.get(job);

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
        return jobs.getOrDefault(
            uuid,
            "Безработный"
        );
    }

    public static boolean hasJob(UUID uuid) {
        return jobs.containsKey(uuid);
    }

    private static void save() {

        if (file == null) return;

        StringBuilder data = new StringBuilder();

        for (Map.Entry<UUID, String> entry :
            jobs.entrySet()) {

            data.append(entry.getKey());
            data.append("|");
            data.append(entry.getValue());
            data.append("\n");
        }

        try {
            Files.writeString(file, data.toString());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private static void load() {

        if (file == null) return;
        if (!Files.exists(file)) return;

        try {
            for (String line : Files.readAllLines(file)) {

                String[] parts = line.split("\\|", 2);

                if (parts.length != 2) continue;

                UUID uuid = UUID.fromString(parts[0]);

                if (salaries.containsKey(parts[1])) {
                    jobs.put(uuid, parts[1]);
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}