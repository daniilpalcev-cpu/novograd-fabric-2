package ru.novograd;

import net.minecraft.block.Block;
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

        int cx = spawn.getX();
        int cz = spawn.getZ();

        int groundY = world.getTopY(
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                cx,
                cz
        );

        buildFlatArea(world, cx, cz, groundY);
        buildRoads(world, cx, cz, groundY);
        buildCentralSquare(world, cx, cz, groundY);
        buildMonument(world, cx, cz, groundY);
        buildDistricts(world, cx, cz, groundY);

        world.setSpawnPos(
                new BlockPos(cx, groundY + 1, cz),
                0
        );
    }

    private static void buildFlatArea(
            ServerWorld world, int cx, int cz, int y
    ) {
        for (int x = -HALF_SIZE; x <= HALF_SIZE; x++) {
            for (int z = -HALF_SIZE; z <= HALF_SIZE; z++) {

                for (int h = y - 5; h <= y + 40; h++) {

                    Block block;

                    if (h < y - 1) {
                        block = Blocks.STONE;
                    } else if (h == y - 1) {
                        block = Blocks.DIRT;
                    } else if (h == y) {
                        block = Blocks.GRASS_BLOCK;
                    } else {
                        block = Blocks.AIR;
                    }

                    set(world, cx + x, h, cz + z, block);
                }
            }
        }
    }

    private static void buildRoads(
            ServerWorld world, int cx, int cz, int y
    ) {
        for (int i = -100; i <= 100; i++) {
            for (int w = -4; w <= 4; w++) {

                set(world, cx + i, y, cz + w,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + w, y, cz + i,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + i, y, cz + 40 + w,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + i, y, cz - 40 + w,
                        Blocks.GRAY_CONCRETE);

                set(world, cx + 40 + w, y, cz + i,
                        Blocks.GRAY_CONCRETE);

                set(world, cx - 40 + w, y, cz + i,
                        Blocks.GRAY_CONCRETE);
            }
        }
    }

    private static void buildCentralSquare(
            ServerWorld world, int cx, int cz, int y
    ) {
        fill(world, cx - 15, y, cz - 15,
                cx + 15, y, cz + 15,
                Blocks.SMOOTH_STONE);

        for (int x = -15; x <= 15; x++) {
            for (int z = -15; z <= 15; z++) {
                if (Math.abs(x) == 15 || Math.abs(z) == 15) {
                    set(world, cx + x, y, cz + z,
                            Blocks.STONE_BRICKS);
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
            ServerWorld world, int cx, int cz, int y
    ) {
        fill(world, cx - 3, y + 1, cz,
                cx + 3, y + 3, cz + 7,
                Blocks.POLISHED_ANDESITE);

        fill(world, cx - 2, y + 4, cz + 1,
                cx + 2, y + 5, cz + 5,
                Blocks.BRICKS);

        fill(world, cx - 1, y + 6, cz + 2,
                cx + 1, y + 8, cz + 4,
                Blocks.CUT_COPPER);

        set(world, cx, y + 9, cz + 3,
                Blocks.GOLD_BLOCK);
    }

    private static void buildDistricts(
            ServerWorld world, int cx, int cz, int y
    ) {

        // Хрущёвки
        buildApartment(world, cx - 65, cz - 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        buildApartment(world, cx + 65, cz - 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        buildApartment(world, cx - 65, cz + 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        buildApartment(world, cx + 65, cz + 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        // Панельные девятиэтажки
        buildApartment(world, cx - 65, cz, y,
                9, Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_CONCRETE);

        buildApartment(world, cx + 65, cz, y,
                9, Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_CONCRETE);

        // Кирпичные пятиэтажки
        buildApartment(world, cx, cz - 65, y,
                5, Blocks.BRICKS, Blocks.RED_TERRACOTTA);

        buildApartment(world, cx, cz + 65, y,
                5, Blocks.BRICKS, Blocks.RED_TERRACOTTA);
    }

    private static void buildApartment(
            ServerWorld world,
            int x,
            int z,
            int groundY,
            int floors,
            Block wall,
            Block decoration
    ) {

        int width = 17;
        int depth = 13;
        int height = floors * 4;

        // Наружные стены
        fill(world,
                x - width / 2, groundY + 1, z - depth / 2,
                x + width / 2, groundY + height, z + depth / 2,
                wall);

        // Внутреннее пространство
        fill(world,
                x - width / 2 + 1, groundY + 1, z - depth / 2 + 1,
                x + width / 2 - 1, groundY + height - 1, z + depth / 2 - 1,
                Blocks.AIR);

        // Этажи, окна и балконы
        for (int floor = 0; floor < floors; floor++) {

            int fy = groundY + 1 + floor * 4;

            fill(world,
                    x - width / 2 + 1, fy, z - depth / 2 + 1,
                    x + width / 2 - 1, fy, z + depth / 2 - 1,
                    Blocks.SPRUCE_PLANKS);

            for (int dx = -6; dx <= 6; dx += 3) {

                set(world, x + dx, fy + 2,
                        z - depth / 2, Blocks.GLASS_PANE);

                set(world, x + dx, fy + 2,
                        z + depth / 2, Blocks.GLASS_PANE);
            }

            for (int dz = -4; dz <= 4; dz += 3) {

                set(world, x - width / 2,
                        fy + 2, z + dz, Blocks.GLASS_PANE);

                set(world, x + width / 2,
                        fy + 2, z + dz, Blocks.GLASS_PANE);
            }

            // Декоративные полосы фасада
            fill(world,
                    x - width / 2, fy + 3, z - depth / 2,
                    x + width / 2, fy + 3, z + depth / 2,
                    decoration);

            // Балконы
            if (floor > 0) {
                buildBalcony(world, x, fy, z - depth / 2 - 1);
                buildBalcony(world, x, fy, z + depth / 2 + 1);
            }
        }

        // Крыша
        fill(world,
                x - width / 2 - 1, groundY + height + 1, z - depth / 2 - 1,
                x + width / 2 + 1, groundY + height + 1, z + depth / 2 + 1,
                Blocks.DARK_OAK_SLAB);

        // Входная площадка
        fill(world,
                x - 2, groundY + 1, z - depth / 2 - 2,
                x + 2, groundY + 1, z - depth / 2,
                Blocks.STONE_BRICKS);

        set(world, x, groundY + 1, z - depth / 2,
                Blocks.OAK_DOOR);

        // Подъездное освещение
        set(world, x - 2, groundY + 3, z - depth / 2,
                Blocks.LANTERN);

        set(world, x + 2, groundY + 3, z - depth / 2,
                Blocks.LANTERN);
    }

    private static void buildBalcony(
            ServerWorld world, int x, int y, int z
    ) {
        fill(world,
                x - 2, y, z - 1,
                x + 2, y, z + 1,
                Blocks.STONE_BRICKS);

        fill(world,
                x - 2, y + 1, z,
                x + 2, y + 1, z,
                Blocks.IRON_BARS);
    }

    private static void fill(
            ServerWorld world,
            int x1, int y1, int z1,
            int x2, int y2, int z2,
            Block block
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
            int x, int y, int z,
            Block block
    ) {
        world.setBlockState(
                new BlockPos(x, y, z),
                block.getDefaultState(),
                3
        );
    }
}