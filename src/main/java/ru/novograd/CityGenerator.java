package ru.novograd;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class CityGenerator {

    private static final int SIZE = 201;
    private static final int HALF = 100;
    private static final int BASE_Y = 80;

    public static void generate(ServerWorld world) {

        NovogradMod.LOGGER.info("Начинается строительство Новограда!");

        buildTerrain(world);
        buildRoads(world);
        buildSquare(world);
        buildMonument(world);

        buildResidentialDistrict(world);
        buildPrivateSector(world);

        buildCasino(world);
        buildFactory(world);
        buildShops(world);
        buildWarehouses(world);
        buildAdministration(world);

        buildParks(world);
        buildStreetLights(world);

        NovogradMod.LOGGER.info("Строительство Новограда завершено!");
    }

    // ОСНОВА ГОРОДА
    private static void buildTerrain(ServerWorld world) {

        BlockPos.Mutable pos = new BlockPos.Mutable();

        int bottomY = world.getBottomY();
        int topY = world.getTopY();

        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {

                // Очищаем пространство над площадкой.
                for (int y = BASE_Y + 1; y < topY; y++) {

                    pos.set(x, y, z);

                    if (!world.getBlockState(pos).isAir()) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState());
                    }
                }

                // Создаём каменное основание.
                for (int y = Math.max(bottomY, BASE_Y - 3);
                     y < BASE_Y;
                     y++) {

                    pos.set(x, y, z);

                    world.setBlockState(
                            pos,
                            Blocks.STONE.getDefaultState()
                    );
                }

                // Поверхность города.
                pos.set(x, BASE_Y, z);

                world.setBlockState(
                        pos,
                        Blocks.GRASS_BLOCK.getDefaultState()
                );
            }
        }
    }

    // ДОРОГИ
    private static void buildRoads(ServerWorld world) {

        for (int z = -HALF; z <= HALF; z++) {
            road(world, -40, z);
            road(world, 40, z);
        }

        for (int x = -HALF; x <= HALF; x++) {
            road(world, x, -40);
            road(world, x, 40);
        }

        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -2; z <= 2; z++) {
                set(world, x, BASE_Y, z, Blocks.GRAY_CONCRETE);
            }
        }
    }

    private static void road(ServerWorld world, int x, int z) {

        for (int i = -3; i <= 3; i++) {
            set(world, x + i, BASE_Y, z, Blocks.GRAY_CONCRETE);
        }

        set(world, x - 4, BASE_Y, z, Blocks.STONE_BRICKS);
        set(world, x + 4, BASE_Y, z, Blocks.STONE_BRICKS);

        if (z % 8 == 0) {
            set(world, x, BASE_Y + 1, z, Blocks.WHITE_CONCRETE);
        }
    }

    // ЦЕНТРАЛЬНАЯ ПЛОЩАДЬ
    private static void buildSquare(ServerWorld world) {

        fill(world, -18, BASE_Y, -18,
                18, BASE_Y, 18, Blocks.SMOOTH_STONE);

        fill(world, -12, BASE_Y + 1, -12,
                12, BASE_Y + 1, 12, Blocks.STONE_BRICKS);

        for (int x = -16; x <= 16; x += 8) {
            buildBench(world, x, -14);
            buildBench(world, x, 14);
        }

        buildStreetLight(world, -15, -15);
        buildStreetLight(world, 15, -15);
        buildStreetLight(world, -15, 15);
        buildStreetLight(world, 15, 15);
    }

    private static void buildMonument(ServerWorld world) {

        fill(world, -3, BASE_Y + 1, -3,
                3, BASE_Y + 3, 3, Blocks.STONE_BRICKS);

        fill(world, -2, BASE_Y + 4, -2,
                2, BASE_Y + 5, 2, Blocks.POLISHED_ANDESITE);

        set(world, 0, BASE_Y + 6, 0, Blocks.GOLD_BLOCK);
        set(world, 0, BASE_Y + 7, 0, Blocks.GOLD_BLOCK);
    }

    // ЖИЛЫЕ ДОМА
    private static void buildResidentialDistrict(ServerWorld world) {

        int[][] positions = {
                {-75, -75}, {-55, -75}, {-75, -55},
                {55, -75}, {75, -75}, {75, -55},
                {-75, 55}, {-55, 75}, {-75, 75},
                {55, 55}, {75, 55}, {75, 75}
        };

        for (int i = 0; i < positions.length; i++) {

            int x = positions[i][0];
            int z = positions[i][1];

            int floors = (i % 3 == 0) ? 9 : 5;

            buildApartment(world, x, z, floors, i % 2 == 0);
        }
    }

    private static void buildApartment(
            ServerWorld world,
            int x,
            int z,
            int floors,
            boolean brick
    ) {

        int height = floors * 4;

        Block wall = brick
                ? Blocks.BRICKS
                : Blocks.LIGHT_GRAY_CONCRETE;

        fill(world, x, BASE_Y + 1, z,
                x + 16, BASE_Y + height, z + 12, wall);

        fill(world, x + 1, BASE_Y + 2, z + 1,
                x + 15, BASE_Y + height - 1, z + 11,
                Blocks.AIR);

        for (int floor = 0; floor < floors; floor++) {

            int y = BASE_Y + 1 + floor * 4;

            fill(world, x + 1, y, z + 1,
                    x + 15, y, z + 11,
                    Blocks.SPRUCE_PLANKS);

            for (int wx = x + 2; wx <= x + 14; wx += 3) {
                set(world, wx, y + 2, z, Blocks.GLASS);
                set(world, wx, y + 2, z + 12, Blocks.GLASS);
            }

            for (int wz = z + 2; wz <= z + 10; wz += 3) {

                set(world, x, y + 2, wz, Blocks.GLASS);
                set(world, x + 16, y + 2, wz, Blocks.GLASS);
            }

            fill(world, x + 7, y + 1, z + 1,
                    x + 7, y + 3, z + 11, wall);

            fill(world, x + 8, y + 1, z + 6,
                    x + 15, y + 3, z + 6, wall);

            buildApartmentFurniture(world, x, y, z);
        }

        fill(world, x, BASE_Y + height + 1, z,
                x + 16, BASE_Y + height + 1, z + 12,
                Blocks.GRAY_CONCRETE);

        fill(world, x + 6, BASE_Y + 1, z - 1,
                x + 10, BASE_Y + 3, z - 1,
                Blocks.AIR);

        set(world, x + 8, BASE_Y + 1, z - 2,
                Blocks.STONE_BRICKS);
    }

    // МЕБЕЛЬ
    private static void buildApartmentFurniture(
            ServerWorld world,
            int x,
            int y,
            int z
    ) {

        set(world, x + 2, y + 1, z + 2, Blocks.SPRUCE_STAIRS);
        set(world, x + 3, y + 1, z + 2, Blocks.SPRUCE_STAIRS);

        set(world, x + 2, y + 2, z + 2, Blocks.WHITE_CARPET);
        set(world, x + 3, y + 2, z + 2, Blocks.WHITE_CARPET);

        fill(world, x + 4, y + 1, z + 1,
                x + 5, y + 3, z + 1,
                Blocks.BLACK_CONCRETE);

        fill(world, x + 2, y + 1, z + 4,
                x + 3, y + 3, z + 4,
                Blocks.BARREL);

        set(world, x + 9, y + 1, z + 2, Blocks.FURNACE);
        set(world, x + 10, y + 1, z + 2, Blocks.CRAFTING_TABLE);
        set(world, x + 11, y + 1, z + 2, Blocks.BARREL);

        set(world, x + 10, y + 1, z + 9, Blocks.CAULDRON);

        fill(world, x + 12, y + 1, z + 8,
                x + 14, y + 3, z + 8,
                Blocks.GLASS_PANE);

        set(world, x + 13, y + 1, z + 9, Blocks.LIGHT_BLUE_CARPET);

        set(world, x + 8, y + 3, z + 5, Blocks.LANTERN);
    }

    // ЧАСТНЫЙ СЕКТОР
    private static void buildPrivateSector(ServerWorld world) {

        int[][] houses = {
                {-90, 15}, {-75, 15}, {-90, 30},
                {55, 15}, {70, 15}, {85, 30},
                {-90, -15}, {-75, -30},
                {55, -15}, {70, -30}
        };

        for (int[] house : houses) {
            buildHouse(world, house[0], house[1]);
        }
    }

    private static void buildHouse(ServerWorld world, int x, int z) {

        fill(world, x, BASE_Y + 1, z,
                x + 10, BASE_Y + 5, z + 8,
                Blocks.BRICKS);

        fill(world, x + 1, BASE_Y + 2, z + 1,
                x + 9, BASE_Y + 4, z + 7,
                Blocks.AIR);

        fill(world, x, BASE_Y + 6, z,
                x + 10, BASE_Y + 6, z + 8,
                Blocks.DARK_OAK_PLANKS);

        set(world, x + 2, BASE_Y + 3, z, Blocks.GLASS);
        set(world, x + 8, BASE_Y + 3, z, Blocks.GLASS);

        set(world, x + 2, BASE_Y + 2, z + 3, Blocks.SPRUCE_STAIRS);
        set(world, x + 5, BASE_Y + 2, z + 2, Blocks.WHITE_CARPET);
        set(world, x + 7, BASE_Y + 2, z + 5, Blocks.BARREL);
        set(world, x + 5, BASE_Y + 2, z + 6, Blocks.CRAFTING_TABLE);

        buildFence(world, x - 1, z - 1, 12, 10);
    }

    private static void buildFence(
            ServerWorld world,
            int x,
            int z,
            int width,
            int depth
    ) {

        for (int i = 0; i < width; i++) {
            set(world, x + i, BASE_Y + 1, z, Blocks.OAK_FENCE);
            set(world, x + i, BASE_Y + 1, z + depth, Blocks.OAK_FENCE);
        }

        for (int i = 0; i <= depth; i++) {
            set(world, x, BASE_Y + 1, z + i, Blocks.OAK_FENCE);
            set(world, x + width, BASE_Y + 1, z + i, Blocks.OAK_FENCE);
        }
    }

    // КАЗИНО
    private static void buildCasino(ServerWorld world) {

        buildLargeBuilding(
                world, -25, -85, 25, 16,
                Blocks.RED_CONCRETE
        );

        fill(world, -20, BASE_Y + 2, -80,
                20, BASE_Y + 2, -80,
                Blocks.GOLD_BLOCK);

        set(world, 0, BASE_Y + 3, -85, Blocks.GOLD_BLOCK);

        fill(world, -8, BASE_Y + 2, -78,
                8, BASE_Y + 2, -78,
                Blocks.SPRUCE_PLANKS);

        for (int x = -12; x <= 12; x += 8) {
            fill(world, x, BASE_Y + 2, -72,
                    x + 3, BASE_Y + 2, -69,
                    Blocks.GREEN_WOOL);
        }

        set(world, -10, BASE_Y + 5, -73, Blocks.LANTERN);
        set(world, 10, BASE_Y + 5, -73, Blocks.LANTERN);
    }

    // ЗАВОД
    private static void buildFactory(ServerWorld world) {

        buildLargeBuilding(
                world, -95, 55, 35, 25,
                Blocks.GRAY_CONCRETE
        );

        for (int x = -85; x <= -65; x += 7) {

            fill(world, x, BASE_Y + 2, 65,
                    x + 3, BASE_Y + 3, 68,
                    Blocks.IRON_BLOCK);

            set(world, x + 1, BASE_Y + 4, 66,
                    Blocks.REDSTONE_LAMP);
        }

        fill(world, -90, BASE_Y + 26, 65,
                -87, BASE_Y + 30, 68,
                Blocks.IRON_BLOCK);
    }

    // МАГАЗИНЫ
    private static void buildShops(ServerWorld world) {

        for (int i = 0; i < 4; i++) {

            int x = -30 + i * 17;

            buildLargeBuilding(
                    world, x, 55, 12, 10,
                    Blocks.BRICKS
            );

            fill(world, x + 2, BASE_Y + 3, 55,
                    x + 9, BASE_Y + 3, 55,
                    Blocks.GLASS);

            fill(world, x + 3, BASE_Y + 2, 61,
                    x + 8, BASE_Y + 2, 61,
                    Blocks.SPRUCE_PLANKS);

            set(world, x + 4, BASE_Y + 2, 63, Blocks.BARREL);
            set(world, x + 7, BASE_Y + 2, 63, Blocks.CHEST);
        }
    }

    // СКЛАДЫ
    private static void buildWarehouses(ServerWorld world) {

        buildLargeBuilding(
                world, 55, 85, 30, 18,
                Blocks.LIGHT_GRAY_CONCRETE
        );

        for (int x = 60; x <= 78; x += 6) {
            set(world, x, BASE_Y + 2, 90, Blocks.BARREL);
            set(world, x, BASE_Y + 3, 90, Blocks.BARREL);
        }
    }

    // АДМИНИСТРАЦИЯ
    private static void buildAdministration(ServerWorld world) {

        buildLargeBuilding(
                world, -15, 55, 22, 14,
                Blocks.QUARTZ_BLOCK
        );

        fill(world, -10, BASE_Y + 2, 56,
                10, BASE_Y + 2, 56,
                Blocks.SMOOTH_QUARTZ);

        set(world, 0, BASE_Y + 5, 55, Blocks.GOLD_BLOCK);
    }

    // ОБЩЕЕ ЗДАНИЕ
    private static void buildLargeBuilding(
            ServerWorld world,
            int x,
            int z,
            int width,
            int depth,
            Block material
    ) {

        fill(world, x, BASE_Y + 1, z,
                x + width, BASE_Y + 9, z + depth,
                material);

        fill(world, x + 1, BASE_Y + 2, z + 1,
                x + width - 1, BASE_Y + 8, z + depth - 1,
                Blocks.AIR);

        fill(world, x, BASE_Y + 10, z,
                x + width, BASE_Y + 10, z + depth,
                Blocks.GRAY_CONCRETE);

        for (int wx = x + 2; wx < x + width - 1; wx += 3) {
            set(world, wx, BASE_Y + 4, z, Blocks.GLASS);
            set(world, wx, BASE_Y + 6, z, Blocks.GLASS);
        }

        fill(world, x + width / 2 - 1, BASE_Y + 1, z,
                x + width / 2 + 1, BASE_Y + 3, z,
                Blocks.AIR);
    }

    // ПАРКИ
    private static void buildParks(ServerWorld world) {

        for (int x = -90; x <= -55; x += 7) {
            for (int z = -20; z <= 20; z += 8) {
                buildTree(world, x, z);
            }
        }

        for (int x = 55; x <= 90; x += 7) {
            for (int z = -20; z <= 20; z += 8) {
                buildTree(world, x, z);
            }
        }
    }

    private static void buildTree(ServerWorld world, int x, int z) {

        fill(world, x, BASE_Y + 1, z,
                x, BASE_Y + 5, z, Blocks.OAK_LOG);

        fill(world, x - 2, BASE_Y + 4, z - 2,
                x + 2, BASE_Y + 7, z + 2,
                Blocks.OAK_LEAVES);
    }

    // ФОНАРИ
    private static void buildStreetLights(ServerWorld world) {

        for (int z = -90; z <= 90; z += 12) {
            buildStreetLight(world, -45, z);
            buildStreetLight(world, 45, z);
        }

        for (int x = -90; x <= 90; x += 12) {
            buildStreetLight(world, x, -45);
            buildStreetLight(world, x, 45);
        }
    }

    private static void buildStreetLight(
            ServerWorld world,
            int x,
            int z
    ) {

        fill(world, x, BASE_Y + 1, z,
                x, BASE_Y + 5, z, Blocks.IRON_BARS);

        set(world, x, BASE_Y + 6, z, Blocks.LANTERN);
    }

    // СКАМЕЙКИ
    private static void buildBench(
            ServerWorld world,
            int x,
            int z
    ) {

        set(world, x, BASE_Y + 1, z, Blocks.SPRUCE_STAIRS);
        set(world, x + 1, BASE_Y + 1, z, Blocks.SPRUCE_STAIRS);
    }

    // УСТАНОВКА БЛОКОВ
    private static void fill(
            ServerWorld world,
            int x1, int y1, int z1,
            int x2, int y2, int z2,
            Block block
    ) {

        for (int x = Math.min(x1, x2);
             x <= Math.max(x1, x2); x++) {

            for (int y = Math.min(y1, y2);
                 y <= Math.max(y1, y2); y++) {

                for (int z = Math.min(z1, z2);
                     z <= Math.max(z1, z2); z++) {

                    world.setBlockState(
                            new BlockPos(x, y, z),
                            block.getDefaultState()
                    );
                }
            }
        }
    }

    private static void set(
            ServerWorld world,
            int x,
            int y,
            int z,
            Block block
    ) {

        world.setBlockState(
                new BlockPos(x, y, z),
                block.getDefaultState()
        );
    }
}