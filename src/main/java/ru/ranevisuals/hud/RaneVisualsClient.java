package ru.ranevisuals.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RaneVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "ranevisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger("ranevisuals");

    private static KeyBinding menuKey;
    private static KeyBinding menuKeyShift;

    @Override
    public void onInitializeClient() {
        HudRenderer.register();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ranevisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.ranevisuals"
        ));

        menuKeyShift = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                                                                "key.ranevisuals.menu_shift",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.ranevisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean pressed = false;
            while (menuKey.wasPressed()) {
                pressed = true;
            }
            while (menuKeyShift.wasPressed()) {
                pressed = true;
            }
            if (pressed) {
                client.setScreen(new RaneConfigScreen());
            }
        });
    }
}
