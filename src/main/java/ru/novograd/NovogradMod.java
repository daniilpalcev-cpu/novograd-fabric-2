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

        EconomyManager.registerPayload();

        PoliceManager.initialize();

        JobManager.initialize();

        ShopManager.initialize();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {

            ServerWorld world =
                    server.getWorld(World.OVERWORLD);

            if (world == null) return;

            EconomyManager.initialize(server);

            Path marker = server.getSavePath(
                    WorldSavePath.ROOT
            ).resolve("novograd-generated.txt");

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
                            "Ошибка генерации города.",
                            e
                    );
                }
            }

            NpcManager.spawnWorkers(world);

            JailManager.initialize(server);

            LOGGER.info(
                    "Все системы Новограда загружены!"
            );
        });
    }
}