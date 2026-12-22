package top.mulicstintic;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("MULICSTINTIC_TOP"));
    }

    @Override
    protected void init() {
        Feature[] all = Feature.values();
        int columns = 3, w = 116, h = 18, gap = 3;
        int startX = (width - columns * w - (columns - 1) * gap) / 2;
        int startY = 30;

        for (int i = 0; i < all.length; i++) {
            Feature f = all[i];
            addDrawableChild(ButtonWidget.builder(label(f), button -> {
                f.enabled = !f.enabled;
                button.setMessage(label(f));
            }).dimensions(startX + i % columns * (w + gap), startY + i / columns * (h + gap), w, h).build());
        }

        int bottom = startY + (all.length + columns - 1) / columns * (h + gap) + 4;
        addDrawableChild(ButtonWidget.builder(themeLabel(), button -> {
            Config.theme = (Config.theme + 1) % Config.THEMES.length;
            button.setMessage(themeLabel());
        }).dimensions(width / 2 - 80, bottom, 160, h).build());
    }

    private static Text label(Feature f) {
        return Text.literal((f.enabled ? "§a● " : "§7○ ") + f.title);
    }

    private static Text themeLabel() {
        return Text.literal("Тема: " + Config.THEMES[Config.theme]);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "MULICSTINTIC_TOP", width / 2, 12, Config.color(0));
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
