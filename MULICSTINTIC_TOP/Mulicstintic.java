package top.mulicstintic;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Mulicstintic implements ClientModInitializer {
    public static KeyBinding zoomKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("mulicstintic_top", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mulicstintic_top.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mulicstintic_top.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

        HudElementRegistry.addLast(Identifier.of("mulicstintic_top", "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen(null));
            Feature.onServer = client.getCurrentServerEntry() != null;
            if (!MainMenuScreen.vanilla && Feature.MAIN_MENU.active() && client.currentScreen instanceof TitleScreen) {
                client.setScreen(new MainMenuScreen());
            }
            Extras.tick(client);
            Info.tick(client);
            Hud.tick(client);
            Target.tick(client);
            Effects.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && player == client.player && entity instanceof LivingEntity living
                    && !living.isInvisible()) {
                Target.set(living);
                Extras.hit();
                if (Feature.HIT_SOUND.active()) {
                    client.player.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 0.5f, 1.2f);
                }
                if (Feature.HIT_PARTICLES.active()) Effects.hit(client, living);
                if (Feature.HIT_HEARTS.active()) Effects.burst(client, ParticleTypes.HEART, living);
                if (Feature.HIT_FLAME.active()) Effects.burst(client, ParticleTypes.FLAME, living);
            }
            return ActionResult.PASS;
        });
    }
}
