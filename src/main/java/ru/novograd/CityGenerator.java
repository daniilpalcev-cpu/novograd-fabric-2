package ru.novograd;

import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class CityGenerator {

    private static final int CITY_SIZE = 101;
    private static final int HALF_SIZE = CITY_SIZE / 2;

    private CityGenerator() {
    }

    public static void generate(ServerWorld world) {

        BlockPos spawn = world.getSpawnPos();

        int centerX = spawn.getX();
        int centerZ = spawn.getZ();

        int groundY = world.getTopY(
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                centerX,
                centerZ
        );

        buildFlatArea(world, centerX, centerZ, groundY);
        buildCentralSquare(world, centerX, centerZ, groundY);
        buildMonument(world, centerX, centerZ, groundY);
        buildRoads(world, centerX, centerZ, groundY);

        world.setSpawnPos(
                new BlockPos(centerX, groundY + 1, centerZ),
                0
        );
    }

    private static void buildFlatArea(
            ServerWorld world,
            int centerX,
            int centerZ,
            int groundY
    ) {

        for (int x = -HALF_SIZE; x <= HALF_SIZE; x++) {
            for (int z = -HALF_SIZE; z <= HALF_SIZE; z++) {

                int world