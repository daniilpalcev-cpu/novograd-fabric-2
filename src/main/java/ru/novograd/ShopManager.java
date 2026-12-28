package ru.novograd;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ShopManager {

    private static final Map<String, Product> PRODUCTS =
            new HashMap<>();

    private static boolean initialized = false;

    private record Product(
            String name,
            Item item,
            int price
    ) {}

    public static void initialize() {

        if (initialized) return;
        initialized = true;

        PRODUCTS.put("bread",
                new Product("Хлеб", Items.BREAD, 50));

        PRODUCTS.put("apple",
                new Product("Яблоко", Items.APPLE, 35));

        PRODUCTS.put("meat",
                new Product("Жареная говядина",
                        Items.COOKED_BEEF, 120));

        PRODUCTS.put("water",
                new Product("Бутылка воды",
                        Items.POTION, 80));

        PRODUCTS.put("milk",
                new Product("Молоко",
                        Items.MILK_BUCKET, 100));

        PRODUCTS.put("carrot",
                new Product("Морковь",
                        Items.CARROT, 25));

        PRODUCTS.put("potato",
                new Product("Картофель",
                        Items.POTATO, 25));

        PRODUCTS.put("torch",
                new Product("Факел",
                        Items.TORCH, 20));

        UseEntityCallback.EVENT.register(
                (player, world, hand, entity, hit) -> {

            if (world.isClient()) {
                return ActionResult.PASS;
            }

            if (!(player instanceof ServerPlayerEntity)) {
                return ActionResult.PASS;
            }

            if (entity.getCustomName() == null) {
                return ActionResult.PASS;
            }

            String name =
                    entity.getCustomName().getString();

            if (!name.equals("Продавец")) {
                return ActionResult.PASS;
            }

            ServerPlayerEntity sp =
                    (ServerPlayerEntity) player;

            showShop(sp);

            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

            dispatcher.register(
                    literal("shop")
                            .executes(context -> {

                                showShop(context.getSource()
                                        .getPlayerOrThrow());

                                return 1;
                            })
            );

            dispatcher.register(
                    literal("buy")
                            .then(argument(
                                    "item",
                                    StringArgumentType.word()
                            ).executes(context -> {

                                ServerPlayerEntity player =
                                        context.getSource()
                                                .getPlayerOrThrow();

                                String item =
                                        StringArgumentType.getString(
                                                context,
                                                "item"
                                        );

                                buy(player, item);

                                return 1;
                            }))
            );
        });
    }

    private static void showShop(
            ServerPlayerEntity player
    ) {

        player.sendMessage(
                Text.literal("§6§lМАГАЗИН НОВОГРАДА"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy bread §7— Хлеб: 50 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy apple §7— Яблоко: 35 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy meat §7— Говядина: 120 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy water §7— Вода: 80 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy milk §7— Молоко: 100 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy carrot §7— Морковь: 25 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy potato §7— Картофель: 25 ₽"),
                false
        );

        player.sendMessage(
                Text.literal("§e/buy torch §7— Факел: 20 ₽"),
                false
        );
    }

    private static void buy(
            ServerPlayerEntity player,
            String itemName
    ) {

        Product product = PRODUCTS.get(itemName);

        if (product == null) {

            player.sendMessage(
                    Text.literal("§cТакого товара нет!"),
                    false
            );

            return;
        }

        ItemStack stack = new ItemStack(product.item());

        if (!player.getInventory().insertStack(
                stack.copy()
        )) {

            player.sendMessage(
                    Text.literal("§cНет места в инвентаре!"),
                    false
            );

            return;
        }

        if (!EconomyManager.removeMoney(
                player,
                product.price()
        )) {

            player.getInventory().remove(
                    stack.getItem(),
                    stack.getCount()
            );

            return;
        }

        player.sendMessage(
                Text.literal(
                        "§aПокупка совершена: §f"
                                + product.name()
                                + " §7за §e"
                                + product.price()
                                + " ₽"
                ),
                false
        );
    }
}