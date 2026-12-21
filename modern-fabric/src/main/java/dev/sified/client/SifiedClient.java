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
        private static final int BG=0xE8100A1D, PANEL=0xF5221538, SIDEBAR=0xF51A102B, ACCENT=0xFFB88AFF, ROW=0xFF2C1B45;
        private static final String[] SECTIONS={"Launcher","Dashboard","Module Manager","HUD Editor","Performance","Visuals","Cosmetics","Crosshair","Animations","Graphics","Audio","Multiplayer","Friends","World Hosting","SkyBlock","Profiles","Keybinds","Settings","Resource Packs","Updates","Notifications","Accounts","Extensions","Search","Diagnostics","Security","User Experience","Config Sync","Client Info","Integration"};
        private int selected=2, scroll=0;
        public SifiedMenu(){super(Text.literal("SIFIED Client"));}
        private void rounded(DrawContext c,int x,int y,int w,int h,int r,int color){for(int i=0;i<h;i++){int inset=0;if(i<r){double dy=r-i-0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}else if(i>=h-r){double dy=i-(h-r)+0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}c.fill(x+inset,y+i,x+w-inset,y+i+1,color);}}
        @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
            ctx.fill(0,0,width,height,BG);int w=Math.min(620,width-24),h=Math.min(400,height-24),x=(width-w)/2,y=(height-h)/2;
            rounded(ctx,x,y,w,h,12,PANEL);rounded(ctx,x,y,w,4,2,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("SIFIED"),x+20,y+16,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("CLIENT  •  MODULE MANAGER"),x+72,y+16,0xFFDDD0F5);
            rounded(ctx,x+14,y+42,220,h-58,9,SIDEBAR);
            int visible=(h-74)/20;
            for(int n=0;n<visible;n++){int i=scroll+n;if(i>=SECTIONS.length)break;int sy=y+50+n*20;if(i==selected)rounded(ctx,x+20,sy-2,208,18,6,0xFF7546A8);ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[i]),x+30,sy+3,i==selected?0xFFFFFFFF:0xFFCCB7EA);}
            int rx=x+252, rw=w-270;
            ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[selected]),rx,y+52,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("MODULES"),rx,y+76,0xFFBFA9D9);
            int rowY=y+94;
            if(selected==2||selected==3||selected==4||selected==7){
                if(selected==2||selected==3){drawModule(ctx,"FPS HUD","On-screen FPS counter",fpsHud,rx,rowY,rw,mouseX,mouseY);rowY+=48;drawModule(ctx,"Keystrokes","Show movement and key input",keystrokes,rx,rowY,rw,mouseX,mouseY);rowY+=48;drawModule(ctx,"Armor HUD","Armor status display",armorHud,rx,rowY,rw,mouseX,mouseY);rowY+=48;drawModule(ctx,"Custom Crosshair","Custom aiming reticle",customCrosshair,rx,rowY,rw,mouseX,mouseY);rowY+=48;}
                if(selected==2||selected==4)drawModule(ctx,"Extreme FPS","Apply low-graphics performance settings",extremeFps,rx,rowY,rw,mouseX,mouseY);
                if(selected==7)ctx.drawTextWithShadow(textRenderer,Text.literal("Crosshair toggle is in Module Manager."),rx,y+100,0xFFE9DDF7);
            }else{rounded(ctx,rx,y+94,rw,62,8,ROW);ctx.drawTextWithShadow(textRenderer,Text.literal("Coming in a future SIFIED update"),rx+14,y+108,0xFFFFFFFF);ctx.drawTextWithShadow(textRenderer,Text.literal("This section is planned, not active yet."),rx+14,y+128,0xFFBFA9D9);}
            ctx.drawTextWithShadow(textRenderer,Text.literal("Scroll sections  •  RIGHT SHIFT to close"),rx,y+h-30,0xFFBFA9D9);super.render(ctx,mouseX,mouseY,delta);
        }
        private void drawModule(DrawContext c,String name,String desc,boolean enabled,int x,int y,int w,int mx,int my){boolean hover=mx>=x&&mx<=x+w&&my>=y&&my<=y+40;rounded(c,x,y,w,40,7,hover?0xFF3B2858:ROW);c.drawTextWithShadow(textRenderer,Text.literal(name),x+12,y+7,0xFFFFFFFF);c.drawTextWithShadow(textRenderer,Text.literal(desc),x+12,y+23,0xFFBFA9D9);rounded(c,x+w-54,y+10,42,20,10,enabled?0xFF8655BA:0xFF49365C);c.drawCenteredTextWithShadow(textRenderer,Text.literal(enabled?"ON":"OFF"),x+w-33,y+16,0xFFFFFFFF);}
        @Override public boolean mouseClicked(Click click,boolean doubled){if(click.button()!=0)return super.mouseClicked(click,doubled);int w=Math.min(620,width-24),h=Math.min(400,height-24),x=(width-w)/2,y=(height-h)/2;double mx=click.x(),my=click.y();int visible=(h-74)/20;if(mx>=x+14&&mx<=x+234&&my>=y+48&&my<y+48+visible*20){int i=scroll+(int)((my-(y+48))/20);if(i<SECTIONS.length){selected=i;return true;}}int rx=x+252,rw=w-270,rowY=y+94;if(mx>=rx&&mx<=rx+rw){if(selected==2||selected==3){if(my>=rowY&&my<rowY+40)fpsHud=!fpsHud;else if(my>=rowY+48&&my<rowY+88)keystrokes=!keystrokes;else if(my>=rowY+96&&my<rowY+136)armorHud=!armorHud;else if(my>=rowY+144&&my<rowY+184)customCrosshair=!customCrosshair;else if(selected==2&&my>=rowY+192&&my<rowY+232){extremeFps=!extremeFps;applyExtremeFps(extremeFps);}else return super.mouseClicked(click,doubled);return true;}if(selected==4&&my>=rowY&&my<rowY+40){extremeFps=!extremeFps;applyExtremeFps(extremeFps);return true;}}return super.mouseClicked(click,doubled);}
        @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){int h=Math.min(400,height-24),visible=(h-74)/20;scroll=Math.max(0,Math.min(SECTIONS.length-visible,scroll-(int)verticalAmount));return true;}
        @Override public boolean shouldPause(){return false;}
    }
}
}
