package com.example.tpsmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class TpsMod implements ModInitializer {
    private static long lastTick = -1;
    private static long lastTime;
    private static double tps = 20;

    private boolean visible = true;
    private boolean extra = false;
    private boolean background = true;
    private int corner = 0;

    public static void update(long tick) {
        long now = System.nanoTime();
        if (lastTick >= 0 && tick > lastTick) {
            tps = Math.min(20, (tick - lastTick) * 1e9 / (now - lastTime));
        }
        lastTick = tick;
        lastTime = now;
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
            name, InputConstants.Type.KEYSYM, code, "TPS Mod"));
    }

    @Override
    public void onInitialize() {
        KeyMapping show = key("Pokaz/ukryj", GLFW.GLFW_KEY_H);
        KeyMapping move = key("Zmien rog", GLFW.GLFW_KEY_J);
        KeyMapping more = key("Dodatkowe info", GLFW.GLFW_KEY_K);
        KeyMapping back = key("Tlo", GLFW.GLFW_KEY_N);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (show.consumeClick()) visible = !visible;
            while (move.consumeClick()) corner = (corner + 1) % 4;
            while (more.consumeClick()) extra = !extra;
            while (back.consumeClick()) background = !background;
        });

        HudRenderCallback.EVENT.register((graphics, delta) -> draw(graphics));
    }

    private void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!visible || mc.player == null) return;

        List<String> lines = new ArrayList<>();
        lines.add(String.format("TPS: %.1f", tps));
        if (extra) {
            lines.add("FPS: " + mc.getFps());
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) lines.add("Ping: " + info.getLatency() + " ms");
            var pos = mc.player.blockPosition();
            lines.add("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        }

        int width = 0;
        for (String s : lines) width = Math.max(width, mc.font.width(s));
        int height = lines.size() * 10;
        int x = corner % 2 == 0 ? 5 : g.guiWidth() - width - 5;
        int y = corner < 2 ? 5 : g.guiHeight() - height - 5;

        if (background) g.fill(x - 2, y - 2, x + width + 2, y + height, 0x90000000);

        for (int i = 0; i < lines.size(); i++) {
            int color = 0xFFFFFFFF;
            if (i == 0) color = tps >= 18 ? 0xFF55FF55 : tps >= 12 ? 0xFFFFFF55 : 0xFFFF5555;
            g.drawString(mc.font, lines.get(i), x, y + i * 10, color);
        }
    }
}
