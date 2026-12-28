package ru.novograd;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.World;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NovogradMod implements ModInitializer {

    public static final String MOD_ID = "novograd";

    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        LOGGER.info("НОВОГРАД запускается!");

        // Регистрация сетевого пакета HUD
        EconomyManager.registerPayload();

        // Подключение полиции
        PoliceManager.initialize();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {

            ServerWorld world =
                    server.getWorld(World.OVERWORLD);

            if (world == null) {
                return;
            }

            // Загрузка экономики
            EconomyManager.initialize(server);

            // Генерация города один раз
            Path marker = server
                    .getSavePath(WorldSavePath.ROOT)
                    .resolve("novograd-generated.txt");

            if (!Files.exists(marker)) {

                LOGGER.info("Строительство Новограда!");

                CityGenerator.generate(world);

                try {
                    Files.writeString(
                            marker,
                            "Novograd generated successfully"
                    );
                } catch (IOException e) {
                    LOGGER.error(
                            "Ошибка сохранения города.",
                            e
                    );
                }
            }

            // Создание работников
            NpcManager.spawnWorkers(world);

            // Загрузка тюрьмы
            JailManager.initialize(server);

            LOGGER.info("Все системы Новограда загружены!");
        });
    }
}