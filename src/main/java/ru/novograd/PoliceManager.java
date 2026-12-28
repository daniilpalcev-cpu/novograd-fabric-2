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

    private static final int CAPTURE_DISTANCE = 2;

    public static void initialize() {

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                UUID policeId = POLICE.get(player.getUuid());

                if (policeId == null) {
                    continue;
                }

                ServerWorld world = player.getServerWorld();

                if (!(world.getEntity(policeId) instanceof VindicatorEntity police)) {
                    POLICE.remove(player.getUuid());
                    continue;
                }

                police.setTarget(player);

                if (police.squaredDistanceTo(player) <= CAPTURE_DISTANCE * CAPTURE_DISTANCE) {

                    player.sendMessage(
                            Text.literal("§cПОЛИЦИЯ ПОЙМАЛА ТЕБЯ!"),
                            false
                    );

                    police.discard();
                    POLICE.remove(player.getUuid());

                    WANTED.remove(player.getUuid());

                    NovogradMod.LOGGER.info(
                            "Игрок {} задержан полицией.",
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

        WANTED.remove(player.getUuid());

        UUID policeId = POLICE.remove(player.getUuid());

        if (policeId != null) {
            player.getServerWorld()
                    .getEntity(policeId);

            if (player.getServerWorld().getEntity(policeId) != null) {
                player.getServerWorld()
                        .getEntity(policeId)
                        .discard();
            }
        }
    }

    private static void spawnPolice(ServerPlayerEntity player) {

        ServerWorld world = player.getServerWorld();

        BlockPos pos = player.getBlockPos().add(8, 0, 8);

        VindicatorEntity police =
                EntityType.VINDICATOR.create(world);

        if (police == null) {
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

        world.spawnEntity(police);

        POLICE.put(player.getUuid(), police.getUuid());

        player.sendMessage(
                Text.literal("§cЗа тобой выехала полиция!"),
                false
        );
    }

    public static int getWantedLevel(ServerPlayerEntity player) {

        return WANTED.getOrDefault(player.getUuid(), 0);
    }
}