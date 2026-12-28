package ru.novograd;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JobManager {

    private static final Map<UUID, Job> JOBS =
            new ConcurrentHashMap<>();

    private static int ticks = 0;

    private static boolean initialized = false;

    private record Job(String name, long salary) {}

    public static void initialize() {

        if (initialized) return;
        initialized = true;

        UseEntityCallback.EVENT.register(
                (player, world, hand, entity, hitResult) -> {

                    if (world.isClient()) {
                        return ActionResult.PASS;
                    }

                    if (!(player instanceof ServerPlayerEntity serverPlayer)) {
                        return ActionResult.PASS;
                    }

                    if (entity.getCustomName() == null) {
                        return ActionResult.PASS;
                    }

                    String npcName =
                            entity.getCustomName().getString();

                    if (serverPlayer.isSneaking()) {
                        if (JOBS.remove(serverPlayer.getUuid()) != null) {
                            serverPlayer.sendMessage(
                                    Text.literal("§cВы уволились с работы."),
                                    false
                            );
                            return ActionResult.SUCCESS;
                        }
                    }

                    Job job = getJob(npcName);

                    if (job == null) {
                        return ActionResult.PASS;
                    }

                    JOBS.put(serverPlayer.getUuid(), job);

                    serverPlayer.sendMessage(
                            Text.literal(
                                    "§aВы устроились на работу: §f"
                                            + job.name()
                            ),
                            false
                    );

                    serverPlayer.sendMessage(
                            Text.literal(
                                    "§eЗарплата: §6"
                                            + job.salary()
                                            + " ₽ за игровые сутки."
                            ),
                            false
                    );

                    return ActionResult.SUCCESS;
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            ticks++;

            if (ticks >= 6000) {

                ticks = 0;

                for (ServerPlayerEntity player :
                        server.getPlayerManager().getPlayerList()) {

                    Job job = JOBS.get(player.getUuid());

                    if (job != null) {
                        EconomyManager.addMoney(
                                player,
                                job.salary()
                        );

                        player.sendMessage(
                                Text