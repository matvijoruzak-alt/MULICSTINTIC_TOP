package top.mulicstintic;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class AccountScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget input;
    private String status = "";

    public AccountScreen(Screen parent) {
        super(Text.literal("Аккаунты"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<String> names = Accounts.load();
        int left = width / 2 - 100;

        input = new TextFieldWidget(textRenderer, left, 46, 140, 20, Text.literal("Ник"));
        input.setMaxLength(16);
        addDrawableChild(input);
        addDrawableChild(ButtonWidget.builder(Text.literal("Добавить"), b -> {
            String name = input.getText().trim();
            if (!Accounts.valid(name)) {
                status = "Ник: 3-16 символов, латиница, цифры и _";
            } else if (names.contains(name) || names.size() >= Accounts.MAX) {
                status = "Такой ник уже есть или список полон";
            } else {
                names.add(name);
                Accounts.save(names);
                clearAndInit();
            }
        }).dimensions(left + 144, 46, 56, 20).build());

        int y = 72;
        for (String name : names) {
            addDrawableChild(ButtonWidget.builder(Text.literal(name), b ->
                    status = Accounts.use(client, name) ? "Выбран ник " + name : "Не удалось сменить ник"
            ).dimensions(left, y, 176, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> {
                names.remove(name);
                Accounts.save(names);
                clearAndInit();
            }).dimensions(left + 180, y, 20, 20).build());
            y += 22;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Вернуть исходный"), b ->
                status = Accounts.restore(client) ? "Исходный аккаунт восстановлен" : "Не удалось восстановить"
        ).dimensions(left, height - 28, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> close())
                .dimensions(left + 134, height - 28, 66, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xFF0E0E15);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Аккаунты (только серверы без лицензии)", width / 2, 14, Config.color(0));
        ctx.drawCenteredTextWithShadow(textRenderer, "Сейчас: " + client.getSession().getUsername(), width / 2, 28, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, status, width / 2, height - 42, 0xFFFFD060);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
