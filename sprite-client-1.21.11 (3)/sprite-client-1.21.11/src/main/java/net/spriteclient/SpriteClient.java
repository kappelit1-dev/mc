package net.spriteclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpriteClient implements ClientModInitializer {
    public static KeyBinding openMenu;
    public static KeyBinding zoomKey;

    /** Smoothed speed in blocks/second, read by the HUD. */
    public static double bps;

    private static double lastX, lastZ;
    private static boolean zooming;
    private static int savedFov;
    private static boolean nightVisionApplied;
    private static boolean flightApplied;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("spriteclient", "main"));

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spriteclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spriteclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(SpriteClient::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            resetZoom(client);
            Config.save();
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of("spriteclient", "hud"),
                SpriteHud::render);
    }

    private static void resetZoom(MinecraftClient mc) {
        if (zooming) {
            mc.options.getFov().setValue(savedFov);
            zooming = false;
        }
    }

    private static void tick(MinecraftClient mc) {
        while (openMenu.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new SpriteScreen());
        }

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            nightVisionApplied = false;
            flightApplied = false;
            resetZoom(mc);
            return;
        }

        // Speed (blocks per second, smoothed)
        double dx = p.getX() - lastX;
        double dz = p.getZ() - lastZ;
        bps = bps * 0.7 + Math.sqrt(dx * dx + dz * dz) * 20.0 * 0.3;
        lastX = p.getX();
        lastZ = p.getZ();

        // Auto Sprint
        if (Modules.AUTO_SPRINT.enabled
                && mc.options.forwardKey.isPressed()
                && !p.isSneaking()
                && !p.horizontalCollision) {
            p.setSprinting(true);
        }

        // Always Sneak
        if (Modules.ALWAYS_SNEAK.enabled) {
            mc.options.sneakKey.setPressed(true);
        }

        // Fullbright (client-side night vision)
        if (Modules.FULLBRIGHT.enabled) {
            if (!p.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 100000, 0, false, false, false));
                nightVisionApplied = true;
            }
        } else if (nightVisionApplied) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            nightVisionApplied = false;
        }

        // Flight (double-tap space like creative)
        var abilities = p.getAbilities();
        if (Modules.FLIGHT.enabled) {
            abilities.allowFlying = true;
            flightApplied = true;
        } else if (flightApplied) {
            flightApplied = false;
            if (!p.isCreative() && !p.isSpectator()) {
                abilities.allowFlying = false;
                abilities.flying = false;
            }
        }

        // Zoom (hold key)
        boolean wantZoom = Modules.ZOOM.enabled && zoomKey.isPressed() && mc.currentScreen == null;
        if (wantZoom && !zooming) {
            savedFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
            zooming = true;
        } else if (!wantZoom && zooming) {
            resetZoom(mc);
        }
    }
}
