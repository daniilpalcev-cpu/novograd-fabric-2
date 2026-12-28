package ru.novograd;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class NovogradClient implements ClientModInitializer {

    private static long balance = 10000;
    private static long debt = 0;
    private static int day = 1;
    private static int minute = 480;

    @Override
    public void onInitializeClient() {

        ClientPlayNetworking.registerGlobalReceiver(
                NovogradHudPayload.ID,
                (payload, context) -> {

                    context.client().execute(() -> {
                        balance = payload.balance();
                        debt = payload.debt();
                        day = payload.day();
                        minute = payload.minute();
                    });
                }
        );

        HudRenderCallback.EVENT.register(
                (drawContext, tickCounter) -> renderHud(drawContext)
        );
    }

    private static void renderHud(DrawContext context) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }

        int x = 10;
        int y = 10;

        int width = 190;
        int height = 116;

        context.fill(
                x,
                y,
                x + width,
                y + height,
                0xD9000000
        );

        context.fill(
                x,
                y,
                x + width,
                y + 2,
                0xFF3B82F6
        );

        context.drawText(
                client.textRenderer,
                "НОВОГРАД",
                x + 10,
                y + 9,
                0xFFFFFFFF,
                false
        );

        context.fill(
                x + 8,
                y + 24,
                x + width - 8,
                y + 25,
                0xFF555555
        );

        context.drawText(
                client.textRenderer,
                "День: " + day,
                x + 10,
                y + 32,
                0xFFE0E0E0,
                false
        );

        int hours = minute / 60;
        int minutes = minute % 60;

        String time = String.format(
                "%02d:%02d",
                hours,
                minutes
        );

        context.drawText(
                client.textRenderer,
                "Время: " + time,
                x + 10,
                y + 45,
                0xFFE0E0E0,
                false
        );

        context.drawText(
                client.textRenderer,
                "Баланс:",
                x + 10,
                y + 65,
                0xFFFFFFFF,
                false
        );

        context.drawText(
                client.textRenderer,
                formatMoney(balance) + " ₽",
                x + 82,
                y + 65,
                0xFF55FF55,
                false
        );

        context.drawText(
                client.textRenderer,
                "Долг:",
                x + 10,
                y + 79,
                0xFFFFFFFF,
                false
        );

        context.drawText(
                client.textRenderer,
                formatMoney(debt) + " ₽",
                x + 82,
                y + 79,
                0xFFFF5555,
                false
        );

        context.fill(
                x + 8,
                y + 96,
                x + width - 8,
                y + 97,
                0xFF555555
        );

        context.drawText(
                client.textRenderer,
                "Городская жизнь",
                x + 10,
                y + 101,
                0xFFAAAAAA,
                false
        );
    }

    private static String formatMoney(long amount) {

        return String.format(
                "%,d",
                amount
        ).replace(',', ' ');
    }
}