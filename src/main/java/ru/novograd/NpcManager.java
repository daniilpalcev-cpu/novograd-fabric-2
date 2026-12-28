package ru.novograd;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.nio.file.Files;
import java.nio.file.Path;

public class NpcManager {

    private static final String MARKER =
            "novograd-workers-created.txt";

    public static void spawnWorkers(ServerWorld world) {

        Path marker = world.getServer()
                .getSavePath(net.minecraft.util.WorldSavePath.ROOT)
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

        // КАЗИНО

        spawnWorker(world, -17, 81, -76,
                "Кассир казино");

        spawnWorker(world, -10, 81, -76,
                "Администратор казино");

        spawnWorker(world, 5, 81, -76,
                "Охранник казино");

        // ЗАВОД

        spawnWorker(world, -82, 81, 65,
                "Рабочий завода");

        spawnWorker(world, -72, 81, 65,
                "Мастер производства");

        spawnWorker(world, -62, 81, 65,
                "Начальник цеха");

        // МАГАЗИНЫ

        spawnWorker(world, -24, 81, 60,
                "Продавец");

        spawnWorker(world, -7, 81, 60,
                "Продавец");

        spawnWorker(world, 10, 81, 60,
                "Продавец");

        spawnWorker(world, 27, 81, 60,
                "Продавец");

        // АДМИНИСТРАЦИЯ

        spawnWorker(world, -5, 81, 62,
                "Сотрудник администрации");

        try {
            Files.writeString(
                    marker,
                    "Novograd workers created"
            );

            NovogradMod.LOGGER.info(
                    "Работники Новограда созданы!"
            );

        } catch (Exception e) {
            NovogradMod.LOGGER.error(
                    "Ошибка сохранения работников.",
                    e
            );
        }
    }

    private static void spawnWorker(
            ServerWorld world,
            double x,
            double y,
            double z,
            String name
    ) {

        VillagerEntity villager =
                EntityType.VILLAGER.create(world);

        if (villager == null) {
            return;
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

        world.spawnEntity(villager);
    }
}