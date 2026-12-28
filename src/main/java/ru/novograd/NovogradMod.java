package ru.novograd;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NovogradMod implements ModInitializer {

    public static final String MOD_ID = "novograd";
    public static final Logger LOGGER =
            LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {

        LOGGER.info("НОВОГРАД запускается!");

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    dispatcher.register(
                            CommandManager.literal("ng")
                                    .then(CommandManager.literal("help")
                                            .executes(context -> {
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§6§lНОВОГРАД — команды"
                                                        ),
                                                        false
                                                );
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§e/ng help §7— помощь"
                                                        ),
                                                        false
                                                );
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§e/ng info §7— информация о городе"
                                                        ),
                                                        false
                                                );
                                                return 1;
                                            })
                                    )
                                    .then(CommandManager.literal("info")
                                            .executes(context -> {
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§6§lНОВОГРАД"
                                                        ),
                                                        false
                                                );
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§fВерсия: §e0.2.0"
                                                        ),
                                                        false
                                                );
                                                context.getSource().sendFeedback(
                                                        () -> Text.literal(
                                                                "§fИгровые сутки: §e5 минут"
                                                        ),
                                                        false
                                                );
                                                return 1;
                                            })
                                    )
                    );
                }
        );

        LOGGER.info("НОВОГРАД успешно загружен!");
    }
}