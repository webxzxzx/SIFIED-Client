package dev.sified.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** SIFIED's purple/yellow client-side Click GUI. */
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

    private static boolean savedOptions = false;\n    private static int oldViewDistance, oldSimulationDistance, oldCloudDistance, oldMaxFps;\n    private static double oldEntityDistance;\n    private static GraphicsMode oldGraphicsMode;\n    private static CloudRenderMode oldCloudMode;\n    private static boolean oldEntityShadows, oldAo, oldVsync;\n\n    private static void applyExtremeFps(boolean enabled) {\n        MinecraftClient client = MinecraftClient.getInstance();\n        if (client == null) return;\n        var options = client.options;\n        if (enabled) {\n            if (!savedOptions) {\n                oldViewDistance = options.getViewDistance().getValue();\n                oldSimulationDistance = options.getSimulationDistance().getValue();\n                oldEntityDistance = options.getEntityDistanceScaling().getValue();\n                oldCloudMode = options.getCloudRenderMode().getValue();\n                oldCloudDistance = options.getCloudRenderDistance().getValue();\n                oldGraphicsMode = options.getGraphicsMode().getValue();\n                oldEntityShadows = options.getEntityShadows().getValue();\n                oldAo = options.getAo().getValue();\n                oldMaxFps = options.getMaxFps().getValue();\n                oldVsync = options.getEnableVsync().getValue();\n                savedOptions = true;\n            }\n            // Aggressive client-side profile: trades visuals and distant simulation for frame rate.\n            options.getViewDistance().setValue(6);\n            options.getSimulationDistance().setValue(4);\n            options.getEntityDistanceScaling().setValue(0.5);\n            options.getCloudRenderMode().setValue(CloudRenderMode.OFF);\n            options.getCloudRenderDistance().setValue(0);\n            options.getGraphicsMode().setValue(GraphicsMode.FAST);\n            options.getEntityShadows().setValue(false);\n            options.getAo().setValue(false);\n            options.getMaxFps().setValue(260);\n            options.getEnableVsync().setValue(false);\n        } else if (savedOptions) {\n            options.getViewDistance().setValue(oldViewDistance);\n            options.getSimulationDistance().setValue(oldSimulationDistance);\n            options.getEntityDistanceScaling().setValue(oldEntityDistance);\n            options.getCloudRenderMode().setValue(oldCloudMode);\n            options.getCloudRenderDistance().setValue(oldCloudDistance);\n            options.getGraphicsMode().setValue(oldGraphicsMode);\n            options.getEntityShadows().setValue(oldEntityShadows);\n            options.getAo().setValue(oldAo);\n            options.getMaxFps().setValue(oldMaxFps);\n            options.getEnableVsync().setValue(oldVsync);\n            savedOptions = false;\n        }\n    }\n\n    public static final class SifiedMenu extends Screen {
        private static final int BG = 0xFF180D2B;
        private static final int PANEL = 0xFF39205C;
        private static final int YELLOW = 0xFFFFD83D;
        private static final int PURPLE = 0xFFB88AFF;
        private static final int ROW = 24;

        public SifiedMenu() {
            super(Text.literal("SIFIED Client"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, BG);
            int x = width / 2 - 115;
            int y = height / 2 - 92;
            ctx.fill(x, y, x + 230, y + 224, PANEL);
            ctx.fill(x, y, x + 230, y + 4, YELLOW);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("SIFIED"), width / 2, y + 14, YELLOW);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLICK TO TOGGLE"), width / 2, y + 32, PURPLE);
            drawModule(ctx, "FPS HUD", fpsHud, x, y + 52, mouseX, mouseY);
            drawModule(ctx, "Keystrokes", keystrokes, x, y + 76, mouseX, mouseY);
            drawModule(ctx, "Armor HUD", armorHud, x, y + 100, mouseX, mouseY);
            drawModule(ctx, "Custom Crosshair", customCrosshair, x, y + 124, mouseX, mouseY);\n            drawModule(ctx, "EXTREME FPS", extremeFps, x, y + 148, mouseX, mouseY);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Extreme mode lowers visual quality"), width / 2, y + 190, 0xFFCCCCCC);\n            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Tap RIGHT SHIFT to close"), width / 2, y + 206, 0xFFCCCCCC);
            super.render(ctx, mouseX, mouseY, delta);
        }

        private void drawModule(DrawContext ctx, String label, boolean enabled, int x, int y, int mouseX, int mouseY) {
            boolean hover = mouseX >= x + 10 && mouseX <= x + 220 && mouseY >= y - 2 && mouseY <= y + 20;
            ctx.fill(x + 10, y - 2, x + 220, y + 20, hover ? 0xFF543477 : 0xFF24143C);
            ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 20, y + 4, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Text.literal(enabled ? "ON" : "OFF"), x + 184, y + 4, enabled ? YELLOW : PURPLE);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            int button = click.button();
            if (button != 0) return super.mouseClicked(click, doubled);
            int x = width / 2 - 115;
            int y = height / 2 - 92;
            if (mouseX >= x + 10 && mouseX <= x + 220) {
                if (mouseY >= y + 50 && mouseY <= y + 72) fpsHud = !fpsHud;
                else if (mouseY >= y + 74 && mouseY <= y + 96) keystrokes = !keystrokes;
                else if (mouseY >= y + 98 && mouseY <= y + 120) armorHud = !armorHud;
                else if (mouseY >= y + 122 && mouseY <= y + 144) customCrosshair = !customCrosshair;\n                else if (mouseY >= y + 146 && mouseY <= y + 168) {\n                    extremeFps = !extremeFps;\n                    applyExtremeFps(extremeFps);\n                }
                else return super.mouseClicked(click, doubled);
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
