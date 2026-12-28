package ru.novograd;

import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class CityGenerator {

    private static final int CITY_SIZE = 201;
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
        buildRoads(world, centerX, centerZ, groundY);
        buildCentralSquare(world, centerX, centerZ, groundY);
        buildMonument(world, centerX, centerZ, groundY);
        buildBuildings(world, centerX, centerZ, groundY);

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

                for (int y = groundY - 5; y <= groundY + 30; y++) {

                    BlockPos pos = new BlockPos(
                            centerX + x,
                            y,
                            centerZ + z
                    );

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

    private static void buildRoads(
            ServerWorld world,
            int cx,
            int cz,
            int y
    ) {
        for (int i = -HALF_SIZE; i <= HALF_SIZE; i++) {

            for (int width = -4; width <= 4; width++) {

                set(world, cx + i, y, cz + width,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + width, y, cz + i,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + i, y, cz + 40 + width,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + i, y, cz - 40 + width,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + 40 + width, y, cz + i,
                        Blocks.GRAY_CONCRETE);

                set(world, cx - 40 + width, y, cz + i,
                        Blocks.GRAY_CONCRETE);
            }
        }

        for (int i = -HALF_SIZE; i <= HALF_SIZE; i++) {
            if (i % 12 == 0) {
                set(world, cx + i, y + 1, cz,
                        Blocks.WHITE_CONCRETE);

                set(world, cx, y + 1, cz + i,
                        Blocks.WHITE_CONCRETE);
            }
        }
    }

    private static void buildCentralSquare(
            ServerWorld world,
            int cx,
            int cz,
            int y
    ) {
        for (int x = -15; x <= 15; x++) {
            for (int z = -15; z <= 15; z++) {

                BlockPos pos = new BlockPos(cx + x, y, cz + z);

                world.setBlockState(
                        pos,
                        Blocks.SMOOTH_STONE.getDefaultState(),
                        3
                );

                if (Math.abs(x) == 15 || Math.abs(z) == 15) {
                    world.setBlockState(
                            pos,
                            Blocks.STONE_BRICKS.getDefaultState(),
                            3
                    );
                }
            }
        }

        for (int i = -12; i <= 12; i += 4) {
            set(world, cx + i, y + 1, cz - 12,
                    Blocks.LANTERN);

            set(world, cx + i, y + 1, cz + 12,
                    Blocks.LANTERN);
        }
    }

    private static void buildMonument(
            ServerWorld world,
            int cx,
            int cz,
            int y
    ) {
        int mx = cx;
        int mz = cz + 4;

        fill(world, mx - 3, y + 1, mz - 3,
                mx + 3, y + 3, mz + 3,
                Blocks.POLISHED_ANDESITE);

        fill(world, mx - 2, y + 4, mz - 2,
                mx + 2, y + 5, mz + 2,
                Blocks.BRICKS);

        fill(world, mx - 1, y + 6, mz - 1,
                mx + 1, y + 8, mz + 1,
                Blocks.CUT_COPPER);

        set(world, mx, y + 9, mz, Blocks.GOLD_BLOCK);
    }

    private static void buildBuildings(
            ServerWorld world,
            int cx,
            int cz,
            int y
    ) {
        int[] positions = {-85, -55, 55, 85};

        for (int x : positions) {
            for (int z : positions) {

                buildApartment(
                        world,
                        cx + x,
                        cz + z,
                        y,
                        5
                );
            }
        }

        buildApartment(world, cx - 55, cz, y, 4);
        buildApartment(world, cx + 55, cz, y, 4);
        buildApartment(world, cx, cz - 55, y, 5);
        buildApartment(world, cx, cz + 55, y, 5);
    }

    private static void buildApartment(
            ServerWorld world,
            int x,
            int z,
            int groundY,
            int floors
    ) {
        int width = 13;
        int depth = 11;
        int height = floors * 4;

        fill(
                world,
                x - width / 2,
                groundY + 1,
                z - depth / 2,
                x + width / 2,
                groundY + height,
                z + depth / 2,
                Blocks.BRICKS
        );

        for (int floor = 0; floor < floors; floor++) {

            int floorY = groundY + 1 + floor * 4;

            for (int dx = -width / 2 + 1;
                 dx < width / 2;
                 dx++) {

                for (int dz = -depth / 2 + 1;
                     dz < depth / 2;
                     dz++) {

                    set(world, x + dx, floorY, z + dz,
                            Blocks.AIR);

                    set(world, x + dx, floorY + 1, z + dz,
                            Blocks.AIR);
                }
            }

            for (int dx = -5; dx <= 5; dx += 2) {
                set(world, x + dx, floorY + 1,
                        z - depth / 2, Blocks.GLASS_PANE);

                set(world, x + dx, floorY + 1,
                        z + depth / 2, Blocks.GLASS_PANE);
            }

            for (int dz = -4; dz <= 4; dz += 2) {
                set(world, x - width / 2,
                        floorY + 1, z + dz,
                        Blocks.GLASS_PANE);

                set(world, x + width / 2,
                        floorY + 1, z + dz,
                        Blocks.GLASS_PANE);
            }
        }

        fill(
                world,
                x - width / 2 - 1,
                groundY + height + 1,
                z - depth / 2 - 1,
                x + width / 2 + 1,
                groundY + height + 1,
                z + depth / 2 + 1,
                Blocks.DARK_OAK_SLAB
        );

        set(world, x, groundY + 1, z - depth / 2,
                Blocks.OAK_DOOR);
    }

    private static void fill(
            ServerWorld world,
            int x1,
            int y1,
            int z1,
            int x2,
            int y2,
            int z2,
            net.minecraft.block.Block block
    ) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    set(world, x, y, z, block);
                }
            }
        }
    }

    private static void set(
            ServerWorld world,
            int x,
            int y,
            int z,
            net.minecraft.block.Block block
    ) {
        world.setBlockState(
                new BlockPos(x, y, z),
                block.getDefaultState(),
                3
        );
    }
}