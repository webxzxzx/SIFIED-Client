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

    private static boolean savedOptions = false;
    private static int oldViewDistance, oldSimulationDistance, oldCloudDistance, oldMaxFps;
    private static double oldEntityDistance;
    private static GraphicsMode oldGraphicsMode;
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
                oldGraphicsMode = options.getGraphicsMode().getValue();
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
            options.getGraphicsMode().setValue(GraphicsMode.FAST);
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
            options.getGraphicsMode().setValue(oldGraphicsMode);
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
            drawModule(ctx, "Custom Crosshair", customCrosshair, x, y + 124, mouseX, mouseY);
            drawModule(ctx, "EXTREME FPS", extremeFps, x, y + 148, mouseX, mouseY);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Extreme mode lowers visual quality"), width / 2, y + 190, 0xFFCCCCCC);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Tap RIGHT SHIFT to close"), width / 2, y + 206, 0xFFCCCCCC);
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
                else if (mouseY >= y + 122 && mouseY <= y + 144) customCrosshair = !customCrosshair;
                else if (mouseY >= y + 146 && mouseY <= y + 168) {
                    extremeFps = !extremeFps;
                    applyExtremeFps(extremeFps);
                }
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
