package top.mulicstintic;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class MainMenuScreen extends Screen {
    private static final String[] BUTTONS = {"Одиночная игра", "Сетевая игра", "Настройки",
            "Визуалы", "Аккаунты", "Обычное меню", "Выйти из игры"};
    public static boolean vanilla;
    private final float[] hover = new float[BUTTONS.length];

    public MainMenuScreen() {
        super(Text.literal("MULICSTINTIC_TOP"));
    }

    private int buttonY(int i) {
        return height / 2 - 50 + i * 24;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF0B0B14, Draw.alpha(mix(Config.color(0)), 255));
        double t = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 90; i++) {
            int x = (int) ((i * 97.3 + t * (6 + i % 7)) % width);
            int y = (int) (height - (i * 53.7 + t * (10 + i % 11)) % height);
            int size = 1 + i % 2;
            ctx.fill(x, y, x + size, y + size, Draw.alpha(Config.color(i), 140));
        }
    }

    private static int mix(int color) {
        return ((color >> 2) & 0x3F3F3F);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(width / 2f, height / 2f - 85);
        ctx.getMatrices().scale(2.5f, 2.5f);
        ctx.drawCenteredTextWithShadow(textRenderer, "MULICSTINTIC_TOP", 0, 0, Config.color(0));
        ctx.getMatrices().popMatrix();

        for (int i = 0; i < BUTTONS.length; i++) {
            int y = buttonY(i);
            boolean over = inside(mouseX, mouseY, y);
            hover[i] = Draw.approach(hover[i], over ? 1f : 0f, delta * 0.4f);
            int grow = (int) (hover[i] * 8);
            int x = width / 2 - 90 - grow;
            Draw.round(ctx, x, y, 180 + grow * 2, 20, 8, 0xC0151520);
            if (hover[i] > 0.05f) {
                Draw.round(ctx, x, y, 180 + grow * 2, 20, 8, Draw.alpha(Config.color(i), (int) (hover[i] * 100)));
            }
            ctx.drawCenteredTextWithShadow(textRenderer, BUTTONS[i], width / 2, y + 6, 0xFFFFFFFF);
        }
    }

    private boolean inside(double mx, double my, int y) {
        return mx >= width / 2.0 - 90 && mx < width / 2.0 + 90 && my >= y && my < y + 20;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < BUTTONS.length; i++) {
            if (!inside(click.x(), click.y(), buttonY(i))) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                case 3 -> client.setScreen(new MenuScreen(this));
                case 4 -> client.setScreen(new AccountScreen(this));
                case 5 -> {
                    vanilla = true;
                    client.setScreen(new TitleScreen());
                }
                default -> client.scheduleStop();
            }
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
