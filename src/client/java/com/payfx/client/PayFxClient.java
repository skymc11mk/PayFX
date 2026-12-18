package com.payfx.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PayFxClient implements ClientModInitializer {
    private static final Pattern[] PAYMENT_PATTERNS = new Pattern[] {
        Pattern.compile("(?i)(?:you\\s+)?(?:have\\s+)?received\\s+([€$£]?\\s*[0-9][0-9,.]*(?:\\s*[kmb])?)\\s+(?:from|by)\\s+([A-Za-z0-9_]{1,16})"),
        Pattern.compile("(?i)([A-Za-z0-9_]{1,16})\\s+(?:has\\s+)?(?:paid|sent)\\s+you\\s+([€$£]?\\s*[0-9][0-9,.]*(?:\\s*[kmb])?)"),
        Pattern.compile("(?i)\\+\\s*([€$£]?\\s*[0-9][0-9,.]*(?:\\s*[kmb])?).{0,30}(?:from|by)\\s+([A-Za-z0-9_]{1,16})")
    };

    private static volatile String sender = "Someone";
    private static volatile String amount = "$0";
    private static volatile long shownAt = 0L;
    private static volatile boolean active = false;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> inspect(message));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, profile, params, timestamp) -> inspect(message));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("payfx", "payment_notification"),
                (graphics, deltaTracker) -> render(graphics));
    }

    private static void inspect(Component message) {
        if (message == null) return;
        String text = message.getString().replace('\u00a0', ' ').trim();
        String lower = text.toLowerCase(Locale.ROOT);
        if (!(lower.contains("pay") || lower.contains("paid") || lower.contains("sent") || lower.contains("received") || lower.contains("deposit"))) return;

        for (int i = 0; i < PAYMENT_PATTERNS.length; i++) {
            Matcher matcher = PAYMENT_PATTERNS[i].matcher(text);
            if (!matcher.find()) continue;
            if (i == 1) {
                show(matcher.group(1), matcher.group(2));
            } else {
                show(matcher.group(2), matcher.group(1));
            }
            return;
        }
    }

    private static void show(String from, String value) {
        sender = from;
        amount = value.trim();
        shownAt = System.currentTimeMillis();
        active = true;
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.player == null || mc.gui.hud.isHidden()) return;
        long elapsed = System.currentTimeMillis() - shownAt;
        if (elapsed >= 4200L) {
            active = false;
            return;
        }

        float progress = Math.min(1.0f, elapsed / 320.0f);
        float fadeOut = elapsed > 3500L ? (4200L - elapsed) / 700.0f : 1.0f;
        int alpha = (int)(Math.max(0.0f, Math.min(1.0f, Math.min(progress, fadeOut))) * 230.0f);
        int white = (alpha << 24) | 0x00FFFFFF;
        int panel = (alpha << 24) | 0x00120F19;
        int gold = (alpha << 24) | 0x00F5C451;

        int width = mc.getWindow().getGuiScaledWidth();
        int x = width - 224;
        int y = 34;
        graphics.fill(x, y, x + 206, y + 58, panel);
        graphics.fill(x, y, x + 4, y + 58, gold);
        graphics.text(mc.font, "PAYMENT RECEIVED", x + 14, y + 9, gold, true);
        graphics.text(mc.font, sender + "  +" + amount, x + 14, y + 30, white, true);
    }

}
