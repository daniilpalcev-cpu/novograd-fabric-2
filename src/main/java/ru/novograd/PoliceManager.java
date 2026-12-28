package ru.novograd;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PoliceManager {

    private static final Map<UUID, UUID> POLICE =
            new HashMap<>();

    private static final Map<UUID, Integer> WANTED =
            new HashMap<>();

    private static final double CAPTURE_DISTANCE = 2.0;

    private static boolean initialized = false;

    public static void initialize() {

        if (initialized) return;
        initialized = true;

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {

                UUID playerId = player.getUuid();
                UUID policeId = POLICE.get(playerId);

                if (policeId == null) continue;

                ServerWorld world = player.getServerWorld();

                if (!(world.getEntity(policeId)
                        instanceof VindicatorEntity police)) {

                    POLICE.remove(playerId);
                    continue;
                }

                police.setTarget(player);

                if (police.squaredDistanceTo(player)
                        <= CAPTURE_DISTANCE * CAPTURE_DISTANCE) {

                    police.discard();

                    POLICE.remove(playerId);
                    WANTED.remove(playerId);

                    JailManager.arrest(player);

                    NovogradMod.LOGGER.info(
                            "Игрок {} арестован.",
                            player.getName().getString()
                    );
                }
            }
        });
    }

    public static void setWanted(
            ServerPlayerEntity player,
            int level
    ) {

        if (level <= 0) {
            removeWanted(player);
            return;
        }

        WANTED.put(player.getUuid(), level);

        player.sendMessage(
                Text.literal("§cУРОВЕНЬ РОЗЫСКА: " + level),
                false
        );

        if (!POLICE.containsKey(player.getUuid())) {
            spawnPolice(player);
        }
    }

    public static void removeWanted(ServerPlayerEntity player) {

        UUID id = player.getUuid();

        WANTED.remove(id);

        UUID policeId = POLICE.remove(id);

        if (policeId != null) {

            var entity = player.getServerWorld()
                    .getEntity(policeId);

            if (entity != null) {
                entity.discard();
            }
        }

        player.sendMessage(
                Text.literal("§aРозыск снят."),
                false
        );
    }

    private static void spawnPolice(ServerPlayerEntity player) {

        ServerWorld world = player.getServerWorld();

        BlockPos pos = player.getBlockPos().add(8, 0, 8);

        VindicatorEntity police =
                EntityType.VINDICATOR.create(world);

        if (police == null) {

            NovogradMod.LOGGER.error(
                    "Не удалось создать полицейского для игрока {}",
                    player.getName().getString()
            );

            return;
        }

        police.refreshPositionAndAngles(
                pos,
                0,
                0
        );

        police.setCustomName(
                Text.literal("§9Полицейский")
        );

        police.setCustomNameVisible(true);
        police.setPersistent();
        police.setInvulnerable(true);
        police.setTarget(player);

        if (!world.spawnEntity(police)) {

            police.discard();

            NovogradMod.LOGGER.error(
                    "Не удалось добавить полицейского в мир."
            );

            return;
        }

        POLICE.put(
                player.getUuid(),
                police.getUuid()
        );

        player.sendMessage(
                Text.literal("§cЗа тобой выехала полиция!"),
                false
        );
    }

    public static int getWantedLevel(
            ServerPlayerEntity player
    ) {

        return WANTED.getOrDefault(
                player.getUuid(),
                0
        );
    }
}