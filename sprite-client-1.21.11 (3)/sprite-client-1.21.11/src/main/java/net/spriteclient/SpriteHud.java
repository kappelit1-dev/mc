package net.spriteclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public final class SpriteHud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFF8A8A8A;
    private static final int BG = 0xB0000000;

    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean prevLeft, prevRight;

    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] DIRS = {"S (+Z)", "W (-X)", "N (-Z)", "E (+X)"};

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;

        pollClicks(mc);

        int x = 6;
        int y = 6;

        if (Modules.WATERMARK.enabled) {
            String title = "SPRITE";
            String sub = " client";
            int w = tr.getWidth(title) + tr.getWidth(sub) + 12;
            ctx.fill(x, y, x + w, y + 16, 0xE6000000);
            ctx.fill(x, y, x + 2, y + 16, WHITE);
            ctx.drawText(tr, title, x + 7, y + 4, WHITE, false);
            ctx.drawText(tr, sub, x + 7 + tr.getWidth(title), y + 4, GRAY, false);
            y += 20;
        }
        if (Modules.FPS.enabled) {
            y += pill(ctx, tr, x, y, mc.getCurrentFps() + " FPS");
        }
        if (Modules.COORDS.enabled) {
            y += pill(ctx, tr, x, y, String.format("XYZ %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (Modules.SPEED.enabled) {
            y += pill(ctx, tr, x, y, String.format("%.1f b/s", SpriteClient.bps));
        }
        if (Modules.CPS.enabled) {
            y += pill(ctx, tr, x, y, "CPS " + LEFT_CLICKS.size() + " | " + RIGHT_CLICKS.size());
        }
        if (Modules.COMPASS.enabled) {
            float yaw = ((mc.player.getYaw() % 360f) + 360f) % 360f;
            int idx = ((int) ((yaw + 45f) / 90f)) % 4;
            y += pill(ctx, tr, x, y, DIRS[idx]);
        }
        if (Modules.CLOCK.enabled) {
            y += pill(ctx, tr, x, y, LocalTime.now().format(CLOCK_FMT));
        }

        if (Modules.ARMOR.enabled) renderArmor(ctx, tr, mc);
        if (Modules.KEYSTROKES.enabled) renderKeystrokes(ctx, tr, mc);
    }

    private static int pill(DrawContext ctx, TextRenderer tr, int x, int y, String text) {
        int w = tr.getWidth(text) + 10;
        ctx.fill(x, y, x + w, y + 14, BG);
        ctx.fill(x, y, x + 1, y + 14, WHITE);
        ctx.drawText(tr, text, x + 5, y + 3, WHITE, false);
        return 17;
    }

    private static void pollClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        if (l && !prevLeft) LEFT_CLICKS.addLast(now);
        if (r && !prevRight) RIGHT_CLICKS.addLast(now);
        prevLeft = l;
        prevRight = r;
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000) LEFT_CLICKS.pollFirst();
        while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000) RIGHT_CLICKS.pollFirst();
    }

    private static void renderArmor(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = 6;
        int y = ctx.getScaledWindowHeight() / 2 - 40;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(slots[i]);
            int iy = y + i * 20;
            if (stack.isEmpty()) continue;
            ctx.fill(x - 2, iy - 2, x + 56, iy + 18, BG);
            ctx.fill(x - 2, iy - 2, x - 1, iy + 18, WHITE);
            ctx.drawItem(stack, x + 1, iy);
            String s = stack.getMaxDamage() > 0
                    ? ((stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage()) + "%"
                    : "";
            ctx.drawText(tr, s, x + 22, iy + 4, WHITE, false);
        }
    }

    private static void renderKeystrokes(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        var o = mc.options;
        int bx = ctx.getScaledWindowWidth() - 80;
        int by = ctx.getScaledWindowHeight() - 100;
        key(ctx, tr, bx + 24, by, 22, 22, "W", o.forwardKey.isPressed());
        key(ctx, tr, bx, by + 24, 22, 22, "A", o.leftKey.isPressed());
        key(ctx, tr, bx + 24, by + 24, 22, 22, "S", o.backKey.isPressed());
        key(ctx, tr, bx + 48, by + 24, 22, 22, "D", o.rightKey.isPressed());
        key(ctx, tr, bx, by + 48, 34, 22, "LMB", o.attackKey.isPressed());
        key(ctx, tr, bx + 36, by + 48, 34, 22, "RMB", o.useKey.isPressed());
        key(ctx, tr, bx, by + 72, 70, 14, "SPACE", o.jumpKey.isPressed());
    }

    private static void key(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean down) {
        ctx.fill(x, y, x + w, y + h, down ? WHITE : BG);
        if (!down) {
            ctx.fill(x, y, x + w, y + 1, 0xFF3A3A3A);
            ctx.fill(x, y + h - 1, x + w, y + h, 0xFF3A3A3A);
            ctx.fill(x, y, x + 1, y + h, 0xFF3A3A3A);
            ctx.fill(x + w - 1, y, x + w, y + h, 0xFF3A3A3A);
        }
        int tw = tr.getWidth(label);
        ctx.drawText(tr, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF000000 : WHITE, false);
    }

    private SpriteHud() {}
}
