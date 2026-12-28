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

import java.util.LinkedHashMap;
import java.util.Map;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class ShopManager {

    private static final Map<String, Product> PRODUCTS =
            new LinkedHashMap<>();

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
                new Product("Говядина", Items.COOKED_BEEF, 120));

        PRODUCTS.put("water",
                new Product("Ведро воды", Items.WATER_BUCKET, 80));

        PRODUCTS.put("milk",
                new Product("Молоко", Items.MILK_BUCKET, 100));

        PRODUCTS.put("carrot",
                new Product("Морковь", Items.CARROT, 25));

        PRODUCTS.put("potato",
                new Product("Картофель", Items.POTATO, 25));

        PRODUCTS.put("torch",
                new Product("Факел", Items.TORCH, 20));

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

            if (!entity.getCustomName()
                    .getString().equals("Продавец")) {
                return ActionResult.PASS;
            }

            showShop((ServerPlayerEntity) player);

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
                                                context, "item");

                                buy(player, item);
                                return 1;
                            }))
            );

            dispatcher.register(
                    literal("sell")
                            .then(argument(
                                    "item",
                                    StringArgumentType.word()
                            ).executes(context -> {

                                ServerPlayerEntity player =
                                        context.getSource()
                                                .getPlayerOrThrow();

                                String item =
                                        StringArgumentType.getString(
                                                context, "item");

                                sell(player, item);
                                return 1;
                            }))
            );
        });
    }

    private static void showShop(ServerPlayerEntity player) {

        player.sendMessage(
                Text.literal("§6§lМАГАЗИН НОВОГРАДА"),
                false
        );

        for (Map.Entry<String, Product> entry
                : PRODUCTS.entrySet()) {

            Product product = entry.getValue();

            player.sendMessage(
                    Text.literal(
                            "§e/buy " + entry.getKey()
                                    + " §7— " + product.name()
                                    + ": " + product.price() + " ₽"
                    ),
                    false
            );
        }

        player.sendMessage(
                Text.literal(
                        "§7Продажа: §e/sell название_товара"
                ),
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

        if (EconomyManager.getBalance(player)
                < product.price()) {

            player.sendMessage(
                    Text.literal("§cНедостаточно денег!"),
                    false
            );
            return;
        }

        ItemStack stack = new ItemStack(product.item());

        if (!EconomyManager.removeMoney(
                player, product.price())) {

            player.sendMessage(
                    Text.literal("§cНе удалось списать деньги!"),
                    false
            );
            return;
        }

        if (!player.getInventory().insertStack(stack)) {

            EconomyManager.addMoney(
                    player, product.price());

            player.sendMessage(
                    Text.literal("§cНет места! Деньги возвращены."),
                    false
            );
            return;
        }

        player.sendMessage(
                Text.literal(
                        "§aКуплено: " + product.name()
                                + " за " + product.price() + " ₽"
                ),
                false
        );
    }

    private static void sell(
            ServerPlayerEntity player,
            String itemName
    ) {

        Product product = PRODUCTS.get(itemName);

        if (product == null) {
            player.sendMessage(
                    Text.literal(
                            "§cМагазин не принимает этот товар!"
                    ),
                    false
            );
            return;
        }

        int sellPrice = Math.max(1, product.price() / 2);

        for (int i = 0;
             i < player.getInventory().size();
             i++) {

            ItemStack stack =
                    player.getInventory().getStack(i);

            if (!stack.isEmpty()
                    && stack.getItem() == product.item()) {

                stack.decrement(1);

                EconomyManager.addMoney(
                        player, sellPrice);

                player.sendMessage(
                        Text.literal(
                                "§aПродано: " + product.name()
                                        + " за " + sellPrice + " ₽"
                        ),
                        false
                );

                return;
            }
        }

        player.sendMessage(
                Text.literal(
                        "§cУ тебя нет этого предмета!"
                ),
                false
        );
    }
}