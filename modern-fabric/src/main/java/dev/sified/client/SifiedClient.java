package dev.sified.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** SIFIED's purple-only client-side Click GUI. */
public final class SifiedClient implements ClientModInitializer {
    private static KeyBinding openMenu;

    public static boolean fpsHud = false;
    public static boolean keystrokes = false;
    public static boolean armorHud = false;
    public static boolean customCrosshair = false;
    public static boolean extremeFps = false;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sified.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("sified", "client"))
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new SifiedMenu());
                else if (client.currentScreen instanceof SifiedMenu) client.setScreen(null);
            }
        });
    }

    private static boolean savedOptions = false;
    private static int oldViewDistance, oldSimulationDistance, oldCloudDistance, oldMaxFps;
    private static double oldEntityDistance;
    private static CloudRenderMode oldCloudMode;
    private static boolean oldEntityShadows, oldAo, oldVsync;

    private static void applyExtremeFps(boolean enabled) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;
        var options = client.options;
        if (enabled) {
            if (!savedOptions) {
                oldViewDistance = options.getViewDistance().getValue();
                oldSimulationDistance = options.getSimulationDistance().getValue();
                oldEntityDistance = options.getEntityDistanceScaling().getValue();
                oldCloudMode = options.getCloudRenderMode().getValue();
                oldCloudDistance = options.getCloudRenderDistance().getValue();
                oldEntityShadows = options.getEntityShadows().getValue();
                oldAo = options.getAo().getValue();
                oldMaxFps = options.getMaxFps().getValue();
                oldVsync = options.getEnableVsync().getValue();
                savedOptions = true;
            }
            // Aggressive client-side profile: trades visuals and distant simulation for frame rate.
            options.getViewDistance().setValue(6);
            options.getSimulationDistance().setValue(4);
            options.getEntityDistanceScaling().setValue(0.5);
            options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            options.getCloudRenderDistance().setValue(0);
            options.getEntityShadows().setValue(false);
            options.getAo().setValue(false);
            options.getMaxFps().setValue(260);
            options.getEnableVsync().setValue(false);
        } else if (savedOptions) {
            options.getViewDistance().setValue(oldViewDistance);
            options.getSimulationDistance().setValue(oldSimulationDistance);
            options.getEntityDistanceScaling().setValue(oldEntityDistance);
            options.getCloudRenderMode().setValue(oldCloudMode);
            options.getCloudRenderDistance().setValue(oldCloudDistance);
            options.getEntityShadows().setValue(oldEntityShadows);
            options.getAo().setValue(oldAo);
            options.getMaxFps().setValue(oldMaxFps);
            options.getEnableVsync().setValue(oldVsync);
            savedOptions = false;
        }
    }

    public static final class SifiedMenu extends Screen {
        private static final int BG = 0xFF180D2B;
        private static final int PANEL = 0xFF39205C;
        private static final int ACCENT = 0xFFB88AFF;
        private static final int PURPLE = 0xFFB88AFF;
        private int section = 0; // 0 = HUD, 1 = Performance

        public SifiedMenu() {
            super(Text.literal("SIFIED Client"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, BG);
            int x = width / 2 - 145;
            int y = height / 2 - 115;
            ctx.fill(x, y, x + 290, y + 250, PANEL);
            ctx.fill(x, y, x + 290, y + 4, ACCENT);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("SIFIED  •  MODULE MANAGER"), width / 2, y + 14, ACCENT);
            drawTab(ctx, "HUD", x + 10, y + 38, section == 0, mouseX, mouseY);
            drawTab(ctx, "Performance", x + 150, y + 38, section == 1, mouseX, mouseY);
            ctx.drawTextWithShadow(textRenderer, Text.literal(section == 0 ? "HUD Modules" : "Performance Modules"), x + 16, y + 68, PURPLE);
            if (section == 0) {
                drawModule(ctx, "FPS HUD", fpsHud, x, y + 84, mouseX, mouseY);
                drawModule(ctx, "Keystrokes", keystrokes, x, y + 108, mouseX, mouseY);
                drawModule(ctx, "Armor HUD", armorHud, x, y + 132, mouseX, mouseY);
                drawModule(ctx, "Custom Crosshair", customCrosshair, x, y + 156, mouseX, mouseY);
            } else {
                drawModule(ctx, "Extreme FPS", extremeFps, x, y + 84, mouseX, mouseY);
                ctx.drawTextWithShadow(textRenderer, Text.literal("Lowers graphics settings for performance"), x + 16, y + 116, 0xFFCCCCCC);
            }
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLOSE MENU"), width / 2, y + 226, 0xFFCCCCCC);
            super.render(ctx, mouseX, mouseY, delta);
        }

        private void drawTab(DrawContext ctx, String label, int x, int y, boolean selected, int mouseX, int mouseY) {
            boolean hover = mouseX >= x && mouseX <= x + 130 && mouseY >= y && mouseY <= y + 22;
            ctx.fill(x, y, x + 130, y + 22, selected ? 0xFF7546A8 : hover ? 0xFF543477 : 0xFF24143C);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + 65, y + 7, selected ? 0xFFFFFFFF : PURPLE);
        }

        private void drawModule(DrawContext ctx, String label, boolean enabled, int x, int y, int mouseX, int mouseY) {
            boolean hover = mouseX >= x + 10 && mouseX <= x + 280 && mouseY >= y - 2 && mouseY <= y + 20;
            ctx.fill(x + 10, y - 2, x + 280, y + 20, hover ? 0xFF543477 : 0xFF24143C);
            ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 20, y + 4, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Text.literal(enabled ? "ON" : "OFF"), x + 244, y + 4, enabled ? ACCENT : PURPLE);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mx = click.x(), my = click.y();
            if (click.button() != 0) return super.mouseClicked(click, doubled);
            int x = width / 2 - 145, y = height / 2 - 115;
            if (my >= y + 38 && my <= y + 60) {
                if (mx >= x + 10 && mx <= x + 140) { section = 0; return true; }
                if (mx >= x + 150 && mx <= x + 280) { section = 1; return true; }
            }
            if (mx >= x + 10 && mx <= x + 280) {
                if (section == 0) {
                    if (my >= y + 82 && my <= y + 106) fpsHud = !fpsHud;
                    else if (my >= y + 106 && my <= y + 130) keystrokes = !keystrokes;
                    else if (my >= y + 130 && my <= y + 154) armorHud = !armorHud;
                    else if (my >= y + 154 && my <= y + 178) customCrosshair = !customCrosshair;
                    else return super.mouseClicked(click, doubled);
                } else if (my >= y + 82 && my <= y + 106) {
                    extremeFps = !extremeFps;
                    applyExtremeFps(extremeFps);
                } else return super.mouseClicked(click, doubled);
                return true;
            }
            return super.mouseClicked(click, doubled);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
}
