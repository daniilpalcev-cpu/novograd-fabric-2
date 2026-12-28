package ru.novograd;

import net.minecraft.block.Blocks;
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

                int worldX = centerX + x;
                int worldZ = centerZ + z;

                for (int y = groundY - 5; y <= groundY + 15; y++) {

                    BlockPos pos = new BlockPos(worldX, y, worldZ);

                    if (y < groundY - 1) {
                        world.setBlockState(
                                pos,
                                Blocks.STONE.getDefaultState(),
                                3
                        );
                    } else if (y == groundY - 1) {
                        world.setBlockState(
                                pos,
                                Blocks.DIRT.getDefaultState(),
                                3
                        );
                    } else if (y == groundY) {
                        world.setBlockState(
                                pos,
                                Blocks.GRASS_BLOCK.getDefaultState(),
                                3
                        );
                    } else {
                        world.setBlockState(
                                pos,
                                Blocks.AIR.getDefaultState(),
                                3
                        );
                    }
                }
            }
        }
    }

    private static void buildCentralSquare(
            ServerWorld world,
            int centerX,
            int centerZ,
            int groundY
    ) {

        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {

                BlockPos pos = new BlockPos(
                        centerX + x,
                        groundY,
                        centerZ + z
                );

                world.setBlockState(
                        pos,
                        Blocks.SMOOTH_STONE.getDefaultState(),
                        3
                );
            }
        }

        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {

                if (Math.abs(x) == 12 || Math.abs(z) == 12) {

                    BlockPos pos = new BlockPos(
                            centerX + x,
                            groundY,
                            centerZ + z
                    );

                    world.setBlockState(
                            pos,
                            Blocks.STONE_BRICKS.getDefaultState(),
                            3
                    );
                }
            }
        }
    }

    private static void buildMonument(
            ServerWorld world,
            int centerX,
            int centerZ,
            int groundY
    ) {

        int monumentX = centerX;
        int monumentZ = centerZ + 5;

        for (int y = 1; y <= 3; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {

                    world.setBlockState(
                            new BlockPos(
                                    monumentX + x,
                                    groundY + y,
                                    monumentZ + z
                            ),
                            Blocks.POLISHED_ANDESITE.getDefaultState(),
                            3
                    );
                }
            }
        }

        for (int y = 4; y <= 6; y++) {
            world.setBlockState(
                    new BlockPos(
                            monumentX,
                            groundY + y,
                            monumentZ
                    ),
                    Blocks.GOLD_BLOCK.getDefaultState(),
                    3
            );
        }

        world.setBlockState(
                new BlockPos(monumentX, groundY + 7, monumentZ),
                Blocks.PLAYER_HEAD.getDefaultState(),
                3
        );

        world.setBlockState(
                new BlockPos(monumentX + 3, groundY + 2, monumentZ),
                Blocks.OAK_SIGN.getDefaultState(),
                3
        );
    }

    private static void buildRoads(
            ServerWorld world,
            int centerX,
            int centerZ,
            int groundY
    ) {

        for (int i = -HALF_SIZE; i <= HALF_SIZE; i++) {

            world.setBlockState(
                    new BlockPos(centerX + i, groundY, centerZ - 25),
                    Blocks.GRAY_CONCRETE.getDefaultState(),
                    3
            );

            world.setBlockState(
                    new BlockPos(centerX + i, groundY, centerZ + 25),
                    Blocks.GRAY_CONCRETE.getDefaultState(),
                    3
            );

            world.setBlockState(
                    new BlockPos(centerX - 25, groundY, centerZ + i),
                    Blocks.GRAY_CONCRETE.getDefaultState(),
                    3
            );

            world.setBlockState(
                    new BlockPos(centerX + 25, groundY, centerZ + i),
                    Blocks.GRAY_CONCRETE.getDefaultState(),
                    3
            );
        }
    }
}