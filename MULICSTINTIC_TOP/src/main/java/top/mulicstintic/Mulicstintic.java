package top.mulicstintic;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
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
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
            Hud.tick(client);
            Effects.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && player == client.player && Feature.HIT_PARTICLES.enabled) {
                for (int i = 0; i < 16; i++) {
                    client.world.addParticleClient(ParticleTypes.ENCHANTED_HIT,
                            entity.getX(), entity.getY() + entity.getHeight() / 2, entity.getZ(),
                            (Math.random() - 0.5), (Math.random() - 0.5), (Math.random() - 0.5));
                }
            }
            return ActionResult.PASS;
        });
    }
}
