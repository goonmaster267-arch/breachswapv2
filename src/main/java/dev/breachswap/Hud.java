package dev.breachswap;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class Hud {
    static final String[] COLOR_NAMES = {"Green", "Blue", "Purple", "White"};
    private static final int[] COLORS = {0x4ADE80, 0x60A5FA, 0xC084FC, 0xFFFFFF};
    private static long start = -1;
    private static final int FADE_IN = 120;

    static void show() {
        Config c = Config.get();
        if (!c.enabled) return;
        long now = System.currentTimeMillis();
        // Already on screen: stay visible and restart the timer, without fading in again.
        start = start >= 0 && now - start < c.durationMs ? now - FADE_IN : now;
        if (c.sound) Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.6f, 0.5f));
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        if (start < 0) return;
        Config c = Config.get();
        long age = System.currentTimeMillis() - start;
        if (age >= c.durationMs) {
            start = -1;
            return;
        }
        float alpha = 1f;
        if (c.animations) alpha = Math.min(1f, Math.min(age / (float) FADE_IN, (c.durationMs - age) / 250f));
        int a = (int) (alpha * 255);
        if (a >= 8) draw(g, a);
    }

    static void draw(GuiGraphics g, int a) {
        Config c = Config.get();
        int color = a << 24 | COLORS[Math.floorMod(c.color, COLORS.length)];
        g.drawCenteredString(Minecraft.getInstance().font, c.message,
                (int) (g.guiWidth() * c.posX), (int) (g.guiHeight() * c.posY) - 4, color);
    }
}
