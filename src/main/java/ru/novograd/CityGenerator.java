package ru.novograd;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class CityGenerator {

    private static final int SIZE = 201;
    private static final int HALF = 100;

    private CityGenerator() {
    }

    public static void generate(ServerWorld world) {

        BlockPos spawn = world.getSpawnPos();

        int cx = spawn.getX();
        int cz = spawn.getZ();

        int y = world.getTopY(
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                cx,
                cz
        );

        buildTerrain(world, cx, cz, y);
        buildRoads(world, cx, cz, y);
        buildSquare(world, cx, cz, y);
        buildMonument(world, cx, cz, y);

        buildResidentialDistrict(world, cx, cz, y);
        buildShops(world, cx, cz, y);
        buildPrivateSector(world, cx, cz, y);

        buildParks(world, cx, cz, y);
        buildBusStops(world, cx, cz, y);

        world.setSpawnPos(
                new BlockPos(cx, y + 1, cz),
                0
        );
    }

    // ==========================================
    // ТЕРРИТОРИЯ
    // ==========================================

    private static void buildTerrain(
            ServerWorld world, int cx, int cz, int y
    ) {
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {

                for (int h = y - 4; h <= y + 25; h++) {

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

    // ==========================================
    // ДОРОГИ И ТРОТУАРЫ
    // ==========================================

    private static void buildRoads(
            ServerWorld world, int cx, int cz, int y
    ) {

        for (int i = -100; i <= 100; i++) {

            // Главные дороги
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

            // Тротуары
            for (int w : new int[]{-7, 7}) {

                set(world, cx + i, y, cz + w,
                        Blocks.STONE_BRICKS);

                set(world, cx + w, y, cz + i,
                        Blocks.STONE_BRICKS);

                set(world, cx + i, y, cz + 40 + w,
                        Blocks.STONE_BRICKS);

                set(world, cx + i, y, cz - 40 + w,
                        Blocks.STONE_BRICKS);

                set(world, cx + 40 + w, y, cz + i,
                        Blocks.STONE_BRICKS);

                set(world, cx - 40 + w, y, cz + i,
                        Blocks.STONE_BRICKS);
            }

            // Фонари
            if (i % 20 == 0) {
                buildStreetLight(world, cx + i, y, cz + 10);
                buildStreetLight(world, cx + i, y, cz - 10);
                buildStreetLight(world, cx + 10, y, cz + i);
                buildStreetLight(world, cx - 10, y, cz + i);
            }
        }

        // Разметка
        for (int i = -90; i <= 90; i += 12) {
            set(world, cx + i, y + 1, cz,
                    Blocks.WHITE_CONCRETE);

            set(world, cx, y + 1, cz + i,
                    Blocks.WHITE_CONCRETE);
        }
    }

    private static void buildStreetLight(
            ServerWorld world, int x, int y, int z
    ) {
        fill(world,
                x, y + 1, z,
                x, y + 5, z,
                Blocks.IRON_BLOCK);

        set(world, x + 1, y + 5, z,
                Blocks.IRON_BLOCK);

        set(world, x + 1, y + 5, z + 1,
                Blocks.LANTERN);
    }

    // ==========================================
    // ЦЕНТРАЛЬНАЯ ПЛОЩАДЬ
    // ==========================================

    private static void buildSquare(
            ServerWorld world, int cx, int cz, int y
    ) {
        fill(world,
                cx - 15, y, cz - 15,
                cx + 15, y, cz + 15,
                Blocks.SMOOTH_STONE);

        for (int i = -14; i <= 14; i += 4) {
            set(world, cx + i, y + 1, cz - 13,
                    Blocks.LANTERN);

            set(world, cx + i, y + 1, cz + 13,
                    Blocks.LANTERN);
        }

        buildBench(world, cx - 10, y, cz - 10);
        buildBench(world, cx + 10, y, cz - 10);
        buildBench(world, cx - 10, y, cz + 10);
        buildBench(world, cx + 10, y, cz + 10);
    }

    private static void buildMonument(
            ServerWorld world, int cx, int cz, int y
    ) {
        fill(world,
                cx - 3, y + 1, cz - 3,
                cx + 3, y + 3, cz + 3,
                Blocks.POLISHED_ANDESITE);

        fill(world,
                cx - 2, y + 4, cz - 2,
                cx + 2, y + 5, cz + 2,
                Blocks.BRICKS);

        fill(world,
                cx - 1, y + 6, cz - 1,
                cx + 1, y + 8, cz + 1,
                Blocks.CUT_COPPER);

        set(world, cx, y + 9, cz,
                Blocks.GOLD_BLOCK);
    }

    // ==========================================
    // ЖИЛЫЕ РАЙОНЫ
    // ==========================================

    private static void buildResidentialDistrict(
            ServerWorld world, int cx, int cz, int y
    ) {

        // Хрущёвки
        apartment(world, cx - 65, cz - 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        apartment(world, cx + 65, cz - 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        apartment(world, cx - 65, cz + 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        apartment(world, cx + 65, cz + 65, y,
                5, Blocks.BRICKS, Blocks.BROWN_TERRACOTTA);

        // Панельные девятиэтажки
        apartment(world, cx - 65, cz, y,
                9, Blocks.LIGHT_GRAY_CONCRETE,
                Blocks.WHITE_CONCRETE);

        apartment(world, cx + 65, cz, y,
                9, Blocks.LIGHT_GRAY_CONCRETE,
                Blocks.WHITE_CONCRETE);

        // Кирпичные пятиэтажки
        apartment(world, cx, cz - 65, y,
                5, Blocks.BRICKS,
                Blocks.RED_TERRACOTTA);

        apartment(world, cx, cz + 65, y,
                5, Blocks.BRICKS,
                Blocks.RED_TERRACOTTA);
    }

    private static void apartment(
            ServerWorld world,
            int x,
            int z,
            int y,
            int floors,
            Block wall,
            Block decoration
    ) {

        int width = 17;
        int depth = 13;
        int height = floors * 4;

        // Стены здания
        fill(world,
                x - 8, y + 1, z - 6,
                x + 8, y + height, z + 6,
                wall);

        // Внутреннее пространство
        fill(world,
                x - 7, y + 2, z - 5,
                x + 7, y + height - 1, z + 5,
                Blocks.AIR);

        for (int floor = 0; floor < floors; floor++) {

            int fy = y + 1 + floor * 4;

            // Пол этажа
            fill(world,
                    x - 7, fy, z - 5,
                    x + 7, fy, z + 5,
                    Blocks.SPRUCE_PLANKS);

            // Окна
            for (int dx = -6; dx <= 6; dx += 3) {

                set(world, x + dx, fy + 2,
                        z - 6, Blocks.GLASS_PANE);

                set(world, x + dx, fy + 2,
                        z + 6, Blocks.GLASS_PANE);
            }

            // Декоративная полоса
            fill(world,
                    x - 8, fy + 3, z - 6,
                    x + 8, fy + 3, z + 6,
                    decoration);

            // Балконы
            if (floor > 0) {
                balcony(world, x, fy, z - 7);
                balcony(world, x, fy, z + 7);
            }

            // Мебель в квартирах
            furnishApartment(world, x, fy, z);
        }

        // Крыша
        fill(world,
                x - 9, y + height + 1, z - 7,
                x + 9, y + height + 1, z + 7,
                Blocks.DARK_OAK_SLAB);

        // Вход
        fill(world,
                x - 2, y + 1, z - 8,
                x + 2, y + 1, z - 6,
                Blocks.STONE_BRICKS);

        set(world, x, y + 1, z - 6,
                Blocks.OAK_DOOR);

        set(world, x - 2, y + 3, z - 6,
                Blocks.LANTERN);

        set(world, x + 2, y + 3, z - 6,
                Blocks.LANTERN);
    }

    private static void balcony(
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

    // ==========================================
    // ОБСТАНОВКА В КВАРТИРАХ
    // ==========================================

    private static void furnishApartment(
            ServerWorld world, int x, int y, int z
    ) {

        // Гостиная
        set(world, x - 4, y + 1, z - 3,
                Blocks.SPRUCE_STAIRS);

        set(world, x - 3, y + 1, z - 3,
                Blocks.SPRUCE_STAIRS);

        set(world, x - 4, y + 1, z - 1,
                Blocks.WHITE_CARPET);

        set(world, x - 2, y + 1, z - 1,
                Blocks.BOOKSHELF);

        // Кухня
        set(world, x + 4, y + 1, z - 3,
                Blocks.CRAFTING_TABLE);

        set(world, x + 3, y + 1, z - 3,
                Blocks.FURNACE);

        set(world, x + 4, y + 1, z - 4,
                Blocks.BARREL);

        set(world, x + 2, y + 1, z - 4,
                Blocks.CHEST);

        // Спальня
        set(world, x + 4, y + 1, z + 3,
                Blocks.BOOKSHELF);

        set(world, x + 3, y + 1, z + 3,
                Blocks.BARREL);

        set(world, x + 2, y + 1, z + 3,
                Blocks.WHITE_CARPET);

        // Освещение
        set(world, x, y + 3, z,
                Blocks.LANTERN);
    }

    // ==========================================
    // МАГАЗИНЫ
    // ==========================================

    private static void buildShops(
            ServerWorld world, int cx, int cz, int y
    ) {
        shop(world, cx - 30, cz - 60, y);
        shop(world, cx + 30, cz - 60, y);
        shop(world, cx - 30, cz + 60, y);
        shop(world, cx + 30, cz + 60, y);
    }

    private static void shop(
            ServerWorld world, int x, int z, int y
    ) {

        fill(world,
                x - 7, y + 1, z - 5,
                x + 7, y + 5, z + 5,
                Blocks.BRICKS);

        fill(world,
                x - 6, y + 2, z - 4,
                x + 6, y + 4, z + 4,
                Blocks.AIR);

        // Витрины
        for (int dx = -5; dx <= 5; dx += 2) {
            set(world, x + dx, y + 3, z - 5,
                    Blocks.GLASS_PANE);
        }

        // Вход
        set(world, x, y + 1, z - 5,
                Blocks.OAK_DOOR);

        // Касса
        set(world, x, y + 2, z,
                Blocks.CRAFTING_TABLE);

        // Полки
        set(world, x - 4, y + 2, z + 2,
                Blocks.BARREL);

        set(world, x + 4, y + 2, z + 2,
                Blocks.BARREL);

        set(world, x - 4, y + 2, z - 1,
                Blocks.BOOKSHELF);

        set(world, x + 4, y + 2, z - 1,
                Blocks.BOOKSHELF);

        set(world, x, y + 5, z,
                Blocks.LANTERN);

        // Крыша
        fill(world,
                x - 8, y + 6, z - 6,
                x + 8, y + 6, z + 6,
                Blocks.STONE_BRICKS);
    }

    // ==========================================
    // ЧАСТНЫЙ СЕКТОР
    // ==========================================

    private static void buildPrivateSector(
            ServerWorld world, int cx, int cz, int y
    ) {

        house(world, cx - 85, cz, y);
        house(world, cx + 85, cz, y);
        house(world, cx - 85, cz + 25, y);
        house(world, cx + 85, cz + 25, y);
    }

    private static void house(
            ServerWorld world, int x, int z, int y
    ) {

        // Дом
        fill(world,
                x - 5, y + 1, z - 5,
                x + 5, y + 5, z + 5,
                Blocks.BRICKS);

        // Внутреннее помещение
        fill(world,
                x - 4, y + 2, z - 4,
                x + 4, y + 4, z + 4,
                Blocks.AIR);

        // Пол
        fill(world,
                x - 4, y + 1, z - 4,
                x + 4, y + 1, z + 4,
                Blocks.OAK_PLANKS);

        // Крыша
        fill(world,
                x - 6, y + 6, z - 6,
                x + 6, y + 6, z + 6,
                Blocks.DARK_OAK_PLANKS);

        // Окна
        set(world, x - 2, y + 3, z - 5,
                Blocks.GLASS_PANE);

        set(world, x + 2, y + 3, z - 5,
                Blocks.GLASS_PANE);

        // Дверь
        set(world, x, y + 2, z - 5,
                Blocks.OAK_DOOR);

        // Мебель
        set(world, x - 2, y + 2, z + 2,
                Blocks.BARREL);

        set(world, x + 2, y + 2, z + 2,
                Blocks.CRAFTING_TABLE);

        set(world, x, y + 2, z,
                Blocks.WHITE_CARPET);

        // Забор
        fill(world,
                x - 8, y + 1, z - 8,
                x + 8, y + 1, z - 8,
                Blocks.OAK_FENCE);

        fill(world,
                x - 8, y + 1, z + 8,
                x + 8, y + 1, z + 8,
                Blocks.OAK_FENCE);

        fill(world,
                x - 8, y + 1, z - 8,
                x - 8, y + 1, z + 8,
                Blocks.OAK_FENCE);

        fill(world,
                x + 8, y + 1, z - 8,
                x + 8, y + 1, z + 8,
                Blocks.OAK_FENCE);
    }

    // ==========================================
    // ПАРКИ И ДЕКОРАЦИИ
    // ==========================================

    private static void buildParks(
            ServerWorld world, int cx, int cz, int y
    ) {

        for (int x = -90; x <= 90; x += 20) {
            for (int z = -90; z <= 90; z += 20) {

                if (Math.abs(x) < 30 && Math.abs(z) < 30) {
                    continue;
                }

                if (Math.abs(x) == 40 || Math.abs(z) == 40) {
                    continue;
                }

                buildTree(world, cx + x, y, cz + z);
            }
        }

        buildBench(world, cx - 25, y, cz - 25);
        buildBench(world, cx + 25, y, cz + 25);
    }

    private static void buildTree(
            ServerWorld world, int x, int y, int z
    ) {

        fill(world,
                x, y + 1, z,
                x, y + 5, z,
                Blocks.OAK_LOG);

        fill(world,
                x - 2, y + 4, z - 2,
                x + 2, y + 7, z + 2,
                Blocks.OAK_LEAVES);

        set(world, x, y + 8, z,
                Blocks.OAK_LEAVES);
    }

    private static void buildBench(
            ServerWorld world, int x, int y, int z
    ) {
        fill(world,
                x - 1, y + 1, z,
                x + 1, y + 1, z,
                Blocks.SPRUCE_SLAB);

        set(world, x - 1, y + 1, z - 1,
                Blocks.SPRUCE_STAIRS);

        set(world, x + 1, y + 1, z - 1,
                Blocks.SPRUCE_STAIRS);
    }

    // ==========================================
    // АВТОБУСНЫЕ ОСТАНОВКИ
    // ==========================================

    private static void buildBusStops(
            ServerWorld world, int cx, int cz, int y
    ) {
        busStop(world, cx - 20, cz + 40, y);
        busStop(world, cx + 20, cz - 40, y);
        busStop(world, cx - 40, cz - 20, y);
        busStop(world, cx + 40, cz + 20, y);
    }

    private static void busStop(
            ServerWorld world, int x, int z, int y
    ) {

        // Площадка
        fill(world,
                x - 3, y + 1, z - 2,
                x + 3, y + 1, z + 2,
                Blocks.STONE_BRICKS);

        // Стойки
        fill(world,
                x - 3, y + 2, z - 2,
                x - 3, y + 4, z - 2,
                Blocks.IRON_BLOCK);

        fill(world,
                x + 3, y + 2, z - 2,
                x + 3, y + 4, z - 2,
                Blocks.IRON_BLOCK);

        // Крыша
        fill(world,
                x - 3, y + 5, z - 2,
                x + 3, y + 5, z + 2,
                Blocks.GRAY_CONCRETE);

        // Скамейка
        buildBench(world, x, y, z + 1);

        // Освещение
        set(world, x + 3, y + 4, z + 2,
                Blocks.LANTERN);
    }

    // ==========================================
    // ОБЩИЕ МЕТОДЫ
    // ==========================================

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