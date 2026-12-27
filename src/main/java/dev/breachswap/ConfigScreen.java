package dev.breachswap;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private int row;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Breach Swap Indicator"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        row = 0;
        option(() -> "Indicator: " + onOff(c.enabled), () -> c.enabled = !c.enabled);
        option(() -> "Sound: " + onOff(c.sound), () -> c.sound = !c.sound);
        option(() -> "Animations: " + onOff(c.animations), () -> c.animations = !c.animations);
        option(() -> "Duration: " + c.durationMs + " ms",
                () -> c.durationMs = c.durationMs >= 1500 ? 1000 : c.durationMs + 250);
        option(() -> "Color: " + Hud.COLOR_NAMES[Math.floorMod(c.color, 4)], () -> c.color = (c.color + 1) % 4);
        option(() -> "Min charge: " + c.requiredCharge + "%",
                () -> c.requiredCharge = c.requiredCharge >= 100 ? 0 : c.requiredCharge + 10);
        option(() -> "Instant: " + onOff(c.instant), () -> c.instant = !c.instant);
        option(() -> "Move text", () -> minecraft.setScreen(new MoveScreen(this)));
        text("Message", c.message, v -> c.message = v, height / 2 + 36);
        addRenderableWidget(Button.builder(Component.literal("Preview"), b -> {
            onClose();
            Hud.show();
        }).bounds(width / 2 - 154, height / 2 + 76, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 + 4, height / 2 + 76, 150, 20).build());
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void option(Supplier<String> label, Runnable change) {
        int x = width / 2 + (row % 2 == 0 ? -154 : 4);
        int y = height / 2 - 80 + (row / 2) * 24;
        row++;
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            change.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 150, 20).build());
    }

    private void text(String name, String value, Consumer<String> set, int y) {
        EditBox box = new EditBox(font, width / 2 - 154, y, 308, 20, Component.literal(name));
        box.setMaxLength(48);
        box.setValue(value);
        box.setResponder(set);
        addRenderableWidget(box);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 100, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
