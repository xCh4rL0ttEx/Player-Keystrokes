package info.xcharlottex.playerkeystrokes.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class KeystrokesMod implements ClientModInitializer {

    static final String ID = "playerkeystrokes";

    private static final int KEY = 22;
    private static final int GAP = 2;
    private static final int WIDTH = KEY * 3 + GAP * 2;
    private static final int MARGIN = 4;
    private static final int UP = 0x80000000;
    private static final int DOWN = 0xD0FFFFFF;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF000000;

    private KeystrokesConfig config;
    private final ClickCounter left = new ClickCounter();
    private final ClickCounter right = new ClickCounter();
    private KeyMapping toggle;
    private KeyMapping move;

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitializeClient() {
        config = KeystrokesConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerkeystrokes.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_K, category));
        move = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.playerkeystrokes.move", InputConstants.Type.KEYSYM, InputConstants.KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(id("keys"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!config.enabled || mc.player == null) return;
            Options options = mc.options;
            long now = System.currentTimeMillis();
            boolean lmb = options.keyAttack.isDown();
            boolean rmb = options.keyUse.isDown();
            left.update(lmb, now);
            right.update(rmb, now);

            int height = KEY * 3 + GAP * 2 + (config.showSpace ? GAP + 10 : 0);
            int screenW = mc.getWindow().getGuiScaledWidth();
            int screenH = mc.getWindow().getGuiScaledHeight();
            int x = config.corner % 2 == 0 ? MARGIN : screenW - WIDTH - MARGIN;
            int y = config.corner < 2 ? MARGIN : screenH - height - MARGIN;
            var font = mc.font;

            // one box: background, then the label in the middle
            record Box(int x, int y, int w, int h, String label, String small, boolean down) {}
            Box[] boxes = {
                    new Box(x + KEY + GAP, y, KEY, KEY, "W", null, options.keyUp.isDown()),
                    new Box(x, y + KEY + GAP, KEY, KEY, "A", null, options.keyLeft.isDown()),
                    new Box(x + KEY + GAP, y + KEY + GAP, KEY, KEY, "S", null, options.keyDown.isDown()),
                    new Box(x + (KEY + GAP) * 2, y + KEY + GAP, KEY, KEY, "D", null, options.keyRight.isDown()),
                    new Box(x, y + (KEY + GAP) * 2, (WIDTH - GAP) / 2, KEY, "LMB",
                            config.showCps ? left.cps() + " CPS" : null, lmb),
                    new Box(x + (WIDTH - GAP) / 2 + GAP, y + (KEY + GAP) * 2, WIDTH - (WIDTH - GAP) / 2 - GAP, KEY, "RMB",
                            config.showCps ? right.cps() + " CPS" : null, rmb),
            };
            for (Box box : boxes) {
                graphics.fill(box.x(), box.y(), box.x() + box.w(), box.y() + box.h(), box.down() ? DOWN : UP);
                int color = box.down() ? DARK : LIGHT;
                int middle = box.x() + box.w() / 2;
                if (box.small() == null) {
                    graphics.text(font, box.label(), middle - font.width(box.label()) / 2, box.y() + (box.h() - 8) / 2, color, false);
                } else {
                    graphics.text(font, box.label(), middle - font.width(box.label()) / 2, box.y() + 2, color, false);
                    graphics.text(font, box.small(), middle - font.width(box.small()) / 2, box.y() + 12, color, false);
                }
            }
            if (config.showSpace) {
                int top = y + (KEY + GAP) * 3;
                boolean jump = options.keyJump.isDown();
                graphics.fill(x, top, x + WIDTH, top + 10, jump ? DOWN : UP);
                graphics.fill(x + WIDTH / 2 - 10, top + 4, x + WIDTH / 2 + 10, top + 5, jump ? DARK : LIGHT);
            }
        });
    }

    private void tick(Minecraft mc) {
        while (toggle.consumeClick()) {
            config.enabled = !config.enabled;
            config.save();
            say(mc, config.enabled ? "Keystrokes shown" : "Keystrokes hidden");
        }
        while (move.consumeClick()) {
            config.corner = (config.corner + 1) % KeystrokesConfig.CORNERS.length;
            config.save();
            say(mc, "Keystrokes moved to " + KeystrokesConfig.CORNERS[config.corner].toLowerCase());
        }
    }

    private static void say(Minecraft mc, String message) {
        if (mc.player != null) mc.player.displayClientMessage(Component.literal(message), true);
    }
}
