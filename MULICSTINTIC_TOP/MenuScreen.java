package top.mulicstintic;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int W = 360, H = 220, SIDE = 84, COL = 132, ROW = 17;
    private static final float[] anim = new float[Feature.values().length];
    private static Feature.Category tab = Feature.Category.HUD;
    private final Screen parent;
    private static final int PAGE = 14;
    private static int page;
    private float open;

    public MenuScreen(Screen parent) {
        super(Text.literal("MULICSTINTIC_TOP"));
        this.parent = parent;
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xA0000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        open = Draw.approach(open, 1f, delta * 0.35f);
        int x = left(), y = top() + (int) ((1f - open) * 40);

        Draw.round(ctx, x, y, W, H, 10, 0xF00E0E15);
        Draw.round(ctx, x, y, SIDE, H, 10, 0xFF15151F);
        Draw.accent(ctx, x + 10, y, W - 20, 2);
        ctx.drawCenteredTextWithShadow(textRenderer, "MULIC", x + SIDE / 2, y + 10, Config.color(0));
        ctx.drawCenteredTextWithShadow(textRenderer, "STINTIC", x + SIDE / 2, y + 20, Config.color(4));

        int ty = y + 34;
        for (Feature.Category category : Feature.Category.values()) {
            if (category == tab) Draw.round(ctx, x + 6, ty, SIDE - 12, 18, 6, Draw.alpha(Config.color(0), 90));
            ctx.drawTextWithShadow(textRenderer, category.title, x + 14, ty + 5,
                    category == tab ? 0xFFFFFFFF : 0xFF9090A0);
            ty += 21;
        }
        Draw.round(ctx, x + 6, y + H - 24, SIDE - 12, 18, 6, 0xFF22222F);
        ctx.drawCenteredTextWithShadow(textRenderer, Config.THEMES[Config.theme], x + SIDE / 2, y + H - 19, Config.color(0));

        ctx.drawTextWithShadow(textRenderer, tab.title, x + SIDE + 12, y + 12, 0xFFFFFFFF);
        int index = 0;
        for (Feature f : visible()) {
            int fx = x + SIDE + 8 + index % 2 * (COL + 4);
            int fy = y + 30 + index / 2 * (ROW + 3);
            int i = f.ordinal();
            anim[i] = Draw.approach(anim[i], f.enabled ? 1f : 0f, delta * 0.3f);
            boolean hover = inside(mouseX, mouseY, fx, fy, COL, ROW);
            Draw.round(ctx, fx, fy, COL, ROW, 5, hover ? 0xFF2A2A3A : 0xFF191924);
            ctx.drawTextWithShadow(textRenderer, f.title, fx + 5, fy + 5,
                    f.blocked() ? 0xFFE0A040 : f.enabled ? 0xFFFFFFFF : 0xFF808090);
            Draw.round(ctx, fx + COL - 22, fy + 5, 18, 8, 4, 0xFF333344);
            if (anim[i] > 0.05f) {
                Draw.round(ctx, fx + COL - 22, fy + 5, 18, 8, 4, Draw.alpha(Config.color(index), (int) (anim[i] * 255)));
            }
            Draw.round(ctx, fx + COL - 21 + (int) (anim[i] * 10), fy + 6, 6, 6, 3, 0xFFFFFFFF);
            index++;
        }
        String pages = "<   " + (page + 1) + " / " + pageCount() + "   >";
        Draw.round(ctx, x + W - 90, y + H - 24, 80, 18, 6, 0xFF22222F);
        ctx.drawCenteredTextWithShadow(textRenderer, pages, x + W - 50, y + H - 19, 0xFFFFFFFF);
        if (client.player != null) {
            Draw.round(ctx, x + W - 170, y + H - 24, 74, 18, 6, Draw.alpha(Config.color(0), 110));
            ctx.drawCenteredTextWithShadow(textRenderer, "Двигать HUD", x + W - 133, y + H - 19, 0xFFFFFFFF);
        }
        if (Feature.onServer && Feature.SERVER_SAFE.enabled) {
            ctx.drawTextWithShadow(textRenderer, "Жёлтые: выкл.", x + SIDE + 12, y + H - 19, 0xFFE0A040);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left(), y = top();
        int ty = y + 34;
        for (Feature.Category category : Feature.Category.values()) {
            if (inside(mx, my, x + 6, ty, SIDE - 12, 18)) {
                tab = category;
                page = 0;
                return true;
            }
            ty += 21;
        }
        if (inside(mx, my, x + 6, y + H - 24, SIDE - 12, 18)) {
            Config.theme = (Config.theme + 1) % Config.THEMES.length;
            return true;
        }
        if (client.player != null && inside(mx, my, x + W - 170, y + H - 24, 74, 18)) {
            client.setScreen(new HudEditorScreen());
            return true;
        }
        if (inside(mx, my, x + W - 90, y + H - 24, 80, 18)) {
            turn(mx < x + W - 50 ? -1 : 1);
            return true;
        }
        int index = 0;
        for (Feature f : visible()) {
            int fx = x + SIDE + 8 + index % 2 * (COL + 4);
            int fy = y + 30 + index / 2 * (ROW + 3);
            if (inside(mx, my, fx, fy, COL, ROW)) {
                f.enabled = !f.enabled;
                Hud.notify(f);
                return true;
            }
            index++;
        }
        return super.mouseClicked(click, doubled);
    }

    private static List<Feature> inTab() {
        return Arrays.stream(Feature.values()).filter(f -> f.category == tab).toList();
    }

    private static int pageCount() {
        return Math.max(1, (inTab().size() + PAGE - 1) / PAGE);
    }

    private static List<Feature> visible() {
        List<Feature> all = inTab();
        return all.subList(page * PAGE, Math.min(all.size(), (page + 1) * PAGE));
    }

    private static void turn(int step) {
        page = Math.floorMod(page + step, pageCount());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (vertical != 0) turn(vertical > 0 ? -1 : 1);
        return true;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void close() {
        client.setScreen(parent);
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
