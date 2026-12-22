package info.xcharlottex.playerkeystrokes.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.resources.Identifier;

public final class KeystrokesMod implements ClientModInitializer {

    static final String ID = "playerkeystrokes";
    static KeystrokesConfig config;

    private final KeysRenderer renderer = new KeysRenderer();
    private final ClickCounter left = new ClickCounter();
    private final ClickCounter right = new ClickCounter();
    private KeyMapping toggle;
    private KeyMapping move;
    private KeyMapping settings;

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitializeClient() {
        config = KeystrokesConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerkeystrokes.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_K, category));
        move = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerkeystrokes.move", InputConstants.Type.KEYBOARD, InputConstants.KEY_J, category));
        settings = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerkeystrokes.settings", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(id("keys"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            // the settings screen draws its own copy
            if (!config.enabled || mc.player == null || mc.screen instanceof KeystrokesScreen) return;
            Options options = mc.options;
            long now = System.currentTimeMillis();
            left.update(options.keyAttack.isDown(), now);
            right.update(options.keyUse.isDown(), now);
            int[] at = KeysRenderer.position(config, graphics.guiWidth(), graphics.guiHeight());
            renderer.draw(graphics, mc.font, config, new KeysRenderer.Input() {
                public boolean down(String key) {
                    return switch (key) {
                        case "W" -> options.keyUp.isDown();
                        case "A" -> options.keyLeft.isDown();
                        case "S" -> options.keyDown.isDown();
                        case "D" -> options.keyRight.isDown();
                        case "LMB" -> options.keyAttack.isDown();
                        case "RMB" -> options.keyUse.isDown();
                        case "Shift" -> options.keyShift.isDown();
                        case "Sprint" -> options.keySprint.isDown();
                        case "Space" -> options.keyJump.isDown();
                        default -> false;
                    };
                }

                public int leftCps() {
                    return left.cps();
                }

                public int rightCps() {
                    return right.cps();
                }
            }, at[0], at[1], now);
        });
    }

    private void tick(Minecraft mc) {
        while (toggle.consumeClick()) {
            config.enabled = !config.enabled;
            config.save();
        }
        while (move.consumeClick()) {
            // corners go top left, top right, bottom right, bottom left
            if (config.y < 0.5f) {
                if (config.x < 0.5f) config.x = 1;
                else config.y = 1;
            } else {
                if (config.x > 0.5f) config.x = 0;
                else config.y = 0;
            }
            config.save();
        }
        while (settings.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new KeystrokesScreen(null));
        }
    }
}
