package net.spriteclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class SpriteScreen extends Screen {
    private static final int W = 480;
    private static final int MAX_H = 310;
    private static final int SIDEBAR = 116;
    private static final int ROW_H = 34, ROW_GAP = 5;
    private static final int HEADER = 36;

    private static int category = 0;
    private float scroll;
    private long openTime;

    public SpriteScreen() {
        super(Text.literal("Sprite Client"));
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        scroll = 0;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** Own backdrop, so skip vanilla blur. */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}

    @Override
    public void removed() {
        Config.save();
    }

    // ---------- helpers ----------
    private static int argb(int a, int rgb) {
        return (Math.max(0, Math.min(255, a)) << 24) | (rgb & 0xFFFFFF);
    }

    /** alpha 0 would render opaque for text, so clamp. */
    private static int textArgb(int a, int rgb) {
        return argb(Math.max(a, 8), rgb);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int mix(int c1, int c2, float t) {
        int r = (int) lerp((c1 >> 16) & 255, (c2 >> 16) & 255, t);
        int g = (int) lerp((c1 >> 8) & 255, (c2 >> 8) & 255, t);
        int b = (int) lerp(c1 & 255, c2 & 255, t);
        return (r << 16) | (g << 8) | b;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private float ease() {
        float t = Math.min(1f, (System.currentTimeMillis() - openTime) / 260f);
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    private int panelH() {
        return Math.min(MAX_H, height - 20);
    }

    private static void border(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    // layout of the scrolling module list
    private int listX(int left) { return left + SIDEBAR + 16; }
    private int listW() { return W - SIDEBAR - 32; }
    private int viewTop(int top) { return top + HEADER; }
    private int viewH() { return panelH() - HEADER - 10; }

    private float maxScroll(int count) {
        int content = count * (ROW_H + ROW_GAP) + 4;
        return Math.max(0, content - viewH());
    }

    // ---------- render ----------
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float e = ease();
        int a = (int) (e * 255);
        int ph = panelH();

        ctx.fill(0, 0, width, height, argb((int) (e * 170), 0x000000));

        int left = (width - W) / 2;
        int top = (height - ph) / 2 + (int) ((1f - e) * 16);

        // shadow, panel, border
        ctx.fill(left - 2, top - 2, left + W + 2, top + ph + 2, argb((int) (e * 90), 0x000000));
        ctx.fill(left, top, left + W, top + ph, argb(a, 0x0A0A0A));
        border(ctx, left, top, W, ph, argb(a, 0xFFFFFF));

        // sidebar
        ctx.fill(left + 1, top + 1, left + SIDEBAR, top + ph - 1, argb(a, 0x000000));
        ctx.fill(left + SIDEBAR, top + 1, left + SIDEBAR + 1, top + ph - 1, argb(a, 0x2A2A2A));

        // logo mark (3 squares)
        ctx.fill(left + 14, top + 16, left + 22, top + 24, argb(a, 0xFFFFFF));
        ctx.fill(left + 24, top + 16, left + 32, top + 24, argb(a, 0x555555));
        ctx.fill(left + 14, top + 26, left + 22, top + 34, argb(a, 0x555555));

        // logo text (2x)
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(left + 40, top + 14);
        ctx.getMatrices().scale(2f, 2f);
        ctx.drawText(textRenderer, Text.literal("SPRITE").formatted(Formatting.BOLD), 0, 0, textArgb(a, 0xFFFFFF), false);
        ctx.getMatrices().popMatrix();
        ctx.drawText(textRenderer, "C L I E N T", left + 41, top + 34, textArgb(a, 0x8A8A8A), false);
        ctx.fill(left + 14, top + 50, left + SIDEBAR - 14, top + 51, argb(a, 0x2A2A2A));

        // category tabs
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            int ty = top + 62 + i * 26;
            boolean sel = i == category;
            boolean hov = hit(mouseX, mouseY, left + 10, ty, SIDEBAR - 20, 22);
            if (sel) {
                ctx.fill(left + 10, ty, left + SIDEBAR - 10, ty + 22, argb(a, 0xFFFFFF));
                ctx.drawText(textRenderer, Modules.CATEGORIES[i], left + 20, ty + 7, textArgb(a, 0x000000), false);
            } else {
                if (hov) ctx.fill(left + 10, ty, left + SIDEBAR - 10, ty + 22, argb(a, 0x1A1A1A));
                ctx.drawText(textRenderer, Modules.CATEGORIES[i], left + 20, ty + 7,
                        textArgb(a, hov ? 0xFFFFFF : 0x8A8A8A), false);
            }
        }

        ctx.drawText(textRenderer, "RSHIFT to close", left + 15, top + ph - 26, textArgb(a, 0x555555), false);
        ctx.drawText(textRenderer, "v1.1 | 1.21.11", left + 15, top + ph - 15, textArgb(a, 0x3A3A3A), false);

        // header
        int cx = listX(left);
        int cw = listW();
        String catName = Modules.CATEGORIES[category];
        List<Module> mods = Modules.inCategory(catName);
        long on = mods.stream().filter(m -> m.enabled).count();

        ctx.drawText(textRenderer, Text.literal(catName.toUpperCase()).formatted(Formatting.BOLD),
                cx, top + 16, textArgb(a, 0xFFFFFF), false);
        String count = on + "/" + mods.size() + " enabled";
        ctx.drawText(textRenderer, count, cx + cw - textRenderer.getWidth(count), top + 16, textArgb(a, 0x8A8A8A), false);
        ctx.fill(cx, top + 30, cx + cw, top + 31, argb(a, 0x2A2A2A));

        // scrolling list
        scroll = Math.max(0, Math.min(scroll, maxScroll(mods.size())));
        int vt = viewTop(top);
        int vh = viewH();
        ctx.enableScissor(cx - 2, vt, cx + cw + 2, vt + vh);

        for (int i = 0; i < mods.size(); i++) {
            Module mod = mods.get(i);
            int ry = vt + 4 + i * (ROW_H + ROW_GAP) - (int) scroll;
            boolean hov = hit(mouseX, mouseY, cx, ry, cw, ROW_H) && mouseY >= vt && mouseY < vt + vh;

            mod.anim = lerp(mod.anim, mod.enabled ? 1f : 0f, 0.28f);

            ctx.fill(cx, ry, cx + cw, ry + ROW_H, argb(a, hov ? 0x1A1A1A : 0x111111));
            ctx.fill(cx, ry, cx + 2, ry + ROW_H, argb(a, mix(0x2A2A2A, 0xFFFFFF, mod.anim)));

            ctx.drawText(textRenderer, mod.name, cx + 12, ry + 7, textArgb(a, 0xFFFFFF), false);
            if (mod.singleplayerOnly) {
                int bx = cx + 12 + textRenderer.getWidth(mod.name) + 6;
                ctx.fill(bx, ry + 5, bx + 16, ry + 16, argb(a, 0x2A2A2A));
                ctx.drawText(textRenderer, "SP", bx + 3, ry + 7, textArgb(a, 0xBBBBBB), false);
            }
            ctx.drawText(textRenderer, mod.description, cx + 12, ry + 20, textArgb(a, 0x7A7A7A), false);

            // switch
            int sw = 30, sh = 14;
            int sx = cx + cw - sw - 12, sy = ry + (ROW_H - sh) / 2;
            ctx.fill(sx, sy, sx + sw, sy + sh, argb(a, mix(0x2A2A2A, 0xFFFFFF, mod.anim)));
            int kx = sx + 2 + (int) (mod.anim * (sw - sh));
            ctx.fill(kx, sy + 2, kx + sh - 4, sy + sh - 2, argb(a, mix(0xFFFFFF, 0x000000, mod.anim)));
        }
        ctx.disableScissor();

        // scrollbar
        float max = maxScroll(mods.size());
        if (max > 0) {
            int trackX = cx + cw + 4;
            int barH = Math.max(18, (int) (vh * (vh / (vh + max))));
            int barY = vt + (int) ((vh - barH) * (scroll / max));
            ctx.fill(trackX, vt, trackX + 2, vt + vh, argb(a, 0x1A1A1A));
            ctx.fill(trackX, barY, trackX + 2, barY + barH, argb(a, 0xFFFFFF));
        }
    }

    // ---------- input ----------
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        if (click.button() == 0) {
            int ph = panelH();
            int left = (width - W) / 2;
            int top = (height - ph) / 2;

            for (int i = 0; i < Modules.CATEGORIES.length; i++) {
                if (hit(mx, my, left + 10, top + 62 + i * 26, SIDEBAR - 20, 22)) {
                    if (category != i) scroll = 0;
                    category = i;
                    return true;
                }
            }

            int cx = listX(left);
            int cw = listW();
            int vt = viewTop(top);
            int vh = viewH();
            List<Module> mods = Modules.inCategory(Modules.CATEGORIES[category]);
            for (int i = 0; i < mods.size(); i++) {
                int ry = vt + 4 + i * (ROW_H + ROW_GAP) - (int) scroll;
                if (hit(mx, my, cx, ry, cw, ROW_H) && hit(mx, my, cx, vt, cw, vh)) {
                    mods.get(i).toggle();
                    Config.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        List<Module> mods = Modules.inCategory(Modules.CATEGORIES[category]);
        scroll = Math.max(0, Math.min(scroll - (float) verticalAmount * 18f, maxScroll(mods.size())));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.getKeycode() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }
}
