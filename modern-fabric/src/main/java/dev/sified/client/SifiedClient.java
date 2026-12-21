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
        private static final int BG=0xFF180D2B, PANEL=0xFF39205C, ACCENT=0xFFB88AFF, ROW=0xFF24143C;
        private static final String[] SECTIONS={"Launcher","Dashboard","Module Manager","HUD Editor","Performance","Visuals","Cosmetics","Crosshair","Animations","Graphics","Audio","Multiplayer","Friends","World Hosting","SkyBlock","Profiles","Keybinds","Settings","Resource Packs","Updates","Notifications","Accounts","Extensions","Search","Diagnostics","Security","User Experience","Config Sync","Client Info","Integration"};
        private int selected=2;
        public SifiedMenu(){super(Text.literal("SIFIED Client"));}
        @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
            ctx.fill(0,0,width,height,BG); int x=width/2-210,y=height/2-140;
            ctx.fill(x,y,x+420,y+280,PANEL); ctx.fill(x,y,x+420,y+3,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("SIFIED  •  CLIENT HUB"),x+14,y+12,ACCENT);
            ctx.fill(x+10,y+34,x+142,y+264,ROW);
            for(int i=0;i<SECTIONS.length;i++){int sy=y+38+i*7; if(i==selected)ctx.fill(x+12,sy-1,x+140,sy+7,0xFF7546A8); if(sy<y+260)ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[i]),x+16,sy, i==selected?0xFFFFFFFF:ACCENT);}
            ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[selected]),x+158,y+42,ACCENT);
            if(selected==2||selected==4||selected==7||selected==3){
                ctx.drawTextWithShadow(textRenderer,Text.literal("Available modules"),x+158,y+60,0xFFCCCCCC);
                if(selected==2||selected==3){drawModule(ctx,"FPS HUD",fpsHud,x+148,y+78,mouseX,mouseY);drawModule(ctx,"Keystrokes",keystrokes,x+148,y+102,mouseX,mouseY);drawModule(ctx,"Armor HUD",armorHud,x+148,y+126,mouseX,mouseY);drawModule(ctx,"Custom Crosshair",customCrosshair,x+148,y+150,mouseX,mouseY);}
                if(selected==2||selected==4){drawModule(ctx,"Extreme FPS",extremeFps,x+148,y+174,mouseX,mouseY);}
                if(selected==7)ctx.drawTextWithShadow(textRenderer,Text.literal("Custom Crosshair • toggle in Module Manager"),x+158,y+80,0xFFFFFFFF);
            }else{
                ctx.drawTextWithShadow(textRenderer,Text.literal("Feature group / roadmap"),x+158,y+60,0xFFCCCCCC);
                ctx.drawTextWithShadow(textRenderer,Text.literal("This section is planned; not implemented yet."),x+158,y+82,0xFFFFFFFF);
            }
            ctx.drawTextWithShadow(textRenderer,Text.literal("RIGHT SHIFT • CLOSE"),x+158,y+244,ACCENT); super.render(ctx,mouseX,mouseY,delta);
        }
        private void drawModule(DrawContext c,String name,boolean enabled,int x,int y,int mx,int my){boolean h=mx>=x&&mx<=x+250&&my>=y&&my<=y+20;c.fill(x,y,x+250,y+22,h?0xFF543477:ROW);c.drawTextWithShadow(textRenderer,Text.literal(name),x+8,y+6,0xFFFFFFFF);c.drawTextWithShadow(textRenderer,Text.literal(enabled?"ON":"OFF"),x+218,y+6,ACCENT);}
        @Override public boolean mouseClicked(Click click,boolean doubled){if(click.button()!=0)return super.mouseClicked(click,doubled);int x=width/2-210,y=height/2-140;double mx=click.x(),my=click.y();if(mx>=x+10&&mx<=x+142&&my>=y+38&&my<y+260){int idx=(int)((my-(y+38))/7);if(idx>=0&&idx<SECTIONS.length){selected=idx;return true;}}if(mx>=x+148&&mx<=x+398){int row=(int)((my-(y+78))/24);if(selected==2||selected==3){if(row==0)fpsHud=!fpsHud;else if(row==1)keystrokes=!keystrokes;else if(row==2)armorHud=!armorHud;else if(row==3)customCrosshair=!customCrosshair;else if((selected==2&&row==4)||(selected==4&&row==4)){extremeFps=!extremeFps;applyExtremeFps(extremeFps);}else return super.mouseClicked(click,doubled);return true;}if(selected==4&&row==4){extremeFps=!extremeFps;applyExtremeFps(extremeFps);return true;}}return super.mouseClicked(click,doubled);}
        @Override public boolean shouldPause(){return false;}
    }
}
}
