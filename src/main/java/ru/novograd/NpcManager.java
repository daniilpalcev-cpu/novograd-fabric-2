package ru.novograd;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class NpcManager {

    private static final String MARKER =
            "novograd-workers-created.txt";

    public static void spawnWorkers(ServerWorld world) {

        Path marker = world.getServer()
                .getSavePath(WorldSavePath.ROOT)
                .resolve(MARKER);

        if (Files.exists(marker)) {
            NovogradMod.LOGGER.info(
                    "Работники Новограда уже созданы."
            );
            return;
        }

        NovogradMod.LOGGER.info(
                "Создание работников Новограда..."
        );

        List<VillagerEntity> createdWorkers =
                new ArrayList<>();

        boolean success = true;

        // КАЗИНО

        success &= spawnWorker(world, createdWorkers,
                -17, 81, -76, "Кассир казино");

        success &= spawnWorker(world, createdWorkers,
                -10, 81, -76, "Администратор казино");

        success &= spawnWorker(world, createdWorkers,
                5, 81, -76, "Охранник казино");

        // ЗАВОД

        success &= spawnWorker(world, createdWorkers,
                -82, 81, 65, "Рабочий завода");

        success &= spawnWorker(world, createdWorkers,
                -72, 81, 65, "Мастер производства");

        success &= spawnWorker(world, createdWorkers,
                -62, 81, 65, "Начальник цеха");

        // МАГАЗИНЫ

        success &= spawnWorker(world, createdWorkers,
                -24, 81, 60, "Продавец");

        success &= spawnWorker(world, createdWorkers,
                -7, 81, 60, "Продавец");

        success &= spawnWorker(world, createdWorkers,
                10, 81, 60, "Продавец");

        success &= spawnWorker(world, createdWorkers,
                27, 81, 60, "Продавец");

        // АДМИНИСТРАЦИЯ

        success &= spawnWorker(world, createdWorkers,
                -5, 81, 62, "Сотрудник администрации");

        if (!success) {

            for (VillagerEntity villager : createdWorkers) {
                villager.discard();
            }

            NovogradMod.LOGGER.error(
                    "Не удалось создать всех работников. "
                            + "Повторная попытка будет доступна."
            );

            return;
        }

        try {

            Files.writeString(
                    marker,
                    "Novograd workers created"
            );

            NovogradMod.LOGGER.info(
                    "Все 11 работников Новограда успешно созданы!"
            );

        } catch (Exception e) {

            for (VillagerEntity villager : createdWorkers) {
                villager.discard();
            }

            NovogradMod.LOGGER.error(
                    "Ошибка сохранения работников.",
                    e
            );
        }
    }

    private static boolean spawnWorker(
            ServerWorld world,
            List<VillagerEntity> createdWorkers,
            double x,
            double y,
            double z,
            String name
    ) {

        VillagerEntity villager =
                EntityType.VILLAGER.create(world);

        if (villager == null) {
            NovogradMod.LOGGER.error(
                    "Не удалось создать NPC: " + name
            );
            return false;
        }

        villager.refreshPositionAndAngles(
                x + 0.5,
                y,
                z + 0.5,
                180.0F,
                0.0F
        );

        villager.setCustomName(Text.literal(name));
        villager.setCustomNameVisible(true);
        villager.setAiDisabled(true);
        villager.setInvulnerable(true);
        villager.setPersistent();

        if (!world.spawnEntity(villager)) {

            NovogradMod.LOGGER.error(
                    "Не удалось добавить NPC в мир: " + name
            );

            villager.discard();

            return false;
        }

        createdWorkers.add(villager);

        return true;
    }
}