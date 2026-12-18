package dev.sified.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** SIFIED's purple/yellow client-side menu starter. */
public final class SifiedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // TODO: Register a client keybind to open SifiedMenu.
    }

    public static final class SifiedMenu extends Screen {
        private static final int BG = 0xFF180D2B;
        private static final int PANEL = 0xFF39205C;
        private static final int YELLOW = 0xFFFFD83D;
        private static final int PURPLE = 0xFFB88AFF;

        public SifiedMenu() {
            super(Text.literal("SIFIED Client"));
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(0, 0, width, height, BG);
            int x = width / 2 - 110;
            int y = height / 2 - 80;
            ctx.fill(x, y, x + 220, y + 160, PANEL);
            ctx.fill(x, y, x + 220, y + 4, YELLOW);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("SIFIED"), width / 2, y + 18, YELLOW);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("PURPLE  /  YELLOW"), width / 2, y + 38, PURPLE);
            drawModule(ctx, "FPS HUD", x, y + 62);
            drawModule(ctx, "Keystrokes", x, y + 84);
            drawModule(ctx, "Armor HUD", x, y + 106);
            drawModule(ctx, "Crosshair", x, y + 128);
            super.render(ctx, mouseX, mouseY, delta);
        }

        private void drawModule(DrawContext ctx, String label, int x, int y) {
            ctx.fill(x + 12, y - 2, x + 208, y + 17, 0xFF24143C);
            ctx.drawTextWithShadow(textRenderer, Text.literal(label), x + 22, y + 2, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Text.literal("SOON"), x + 170, y + 2, YELLOW);
        }
    }
}
