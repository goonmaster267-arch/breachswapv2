package dev.breachswap;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MoveScreen extends Screen {
    private final Screen parent;

    public MoveScreen(Screen parent) {
        super(Component.literal("Move text"));
        this.parent = parent;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        Config c = Config.get();
        c.posX = (float) Math.max(0, Math.min(1, event.x() / width));
        c.posY = (float) Math.max(0, Math.min(1, event.y() / height));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Drag to move the text. Press Esc when done.", width / 2, 20, 0xFFFFFFFF);
        Hud.draw(g, 255);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
