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
        private static final int BG=0xE8100718, PANEL=0xF51C1030, SIDEBAR=0xF5170C27, ACCENT=0xFFB88AFF, ROW=0xFF29183F, TEXT=0xFFF4EAFE, MUTED=0xFFB9A5D2;
        private static final String[] SECTIONS={"Launcher","Dashboard","Module Manager","HUD Editor","Performance","Visuals","Cosmetics","Crosshair","Animations","Graphics","Audio","Multiplayer","Friends","World Hosting","SkyBlock","Profiles","Keybinds","Settings","Resource Packs","Updates","Notifications","Accounts","Extensions","Search","Diagnostics","Security","User Experience","Config Sync","Client Info","Integration"};
        private int selected=2, scroll=0;
        public SifiedMenu(){super(Text.literal("SIFIED Client"));}
        private void rounded(DrawContext c,int x,int y,int w,int h,int r,int color){if(w<=0||h<=0)return;for(int i=0;i<h;i++){int inset=0;if(i<r){double dy=r-i-0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}else if(i>=h-r){double dy=i-(h-r)+0.5;inset=(int)Math.ceil(r-Math.sqrt(Math.max(0,r*r-dy*dy)));}c.fill(x+inset,y+i,x+w-inset,y+i+1,color);}}
        @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
            ctx.fill(0,0,width,height,BG);
            int w=Math.min(920,width-28),h=Math.min(570,height-28),x=(width-w)/2,y=(height-h)/2;
            rounded(ctx,x,y,w,h,16,PANEL);rounded(ctx,x,y,w,5,3,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("◆ SIFIED"),x+22,y+17,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal("MINECRAFT CLIENT"),x+105,y+20,MUTED);
            rounded(ctx,x+w-190,y+12,168,28,14,ROW);ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("CLIENT HUB  •  MODULES"),x+w-106,y+21,TEXT);
            rounded(ctx,x+16,y+52,232,h-70,12,SIDEBAR);
            rounded(ctx,x+26,y+62,212,30,9,ROW);ctx.drawTextWithShadow(textRenderer,Text.literal("⌕  SECTIONS"),x+38,y+72,MUTED);
            int visible=Math.max(1,(h-118)/22);
            for(int n=0;n<visible;n++){int i=scroll+n;if(i>=SECTIONS.length)break;int sy=y+100+n*22;if(i==selected)rounded(ctx,x+25,sy-2,214,20,7,0xFF7546A8);ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[i]),x+38,sy+4,i==selected?TEXT:MUTED);}
            int rx=x+266,rw=w-284;
            ctx.drawTextWithShadow(textRenderer,Text.literal(SECTIONS[selected]),rx,y+66,ACCENT);
            ctx.drawTextWithShadow(textRenderer,Text.literal(selected==2?"Manage and configure client modules":"SECTION OVERVIEW"),rx,y+85,MUTED);
            rounded(ctx,rx,y+108,rw,h-144,12,0xFF160D29);
            int rowY=y+124;
            if(selected==2||selected==3||selected==4||selected==7){
                if(selected==2||selected==3){drawModule(ctx,"FPS HUD","In-game FPS counter",fpsHud,rx+12,rowY,rw-24,mouseX,mouseY);rowY+=54;drawModule(ctx,"Keystrokes","Show keyboard input overlay",keystrokes,rx+12,rowY,rw-24,mouseX,mouseY);rowY+=54;drawModule(ctx,"Armor HUD","Armor status display",armorHud,rx+12,rowY,rw-24,mouseX,mouseY);rowY+=54;drawModule(ctx,"Custom Crosshair","Personalized aiming reticle",customCrosshair,rx+12,rowY,rw-24,mouseX,mouseY);rowY+=54;}
                if(selected==2||selected==4)drawModule(ctx,"Extreme FPS","Apply performance-focused game settings",extremeFps,rx+12,rowY,rw-24,mouseX,mouseY);
                if(selected==7)ctx.drawTextWithShadow(textRenderer,Text.literal("Crosshair settings are managed in Module Manager."),rx+16,y+140,TEXT);
            }else{
                rounded(ctx,rx+12,rowY,rw-24,64,9,ROW);ctx.drawTextWithShadow(textRenderer,Text.literal("Planned feature section"),rx+24,rowY+14,TEXT);ctx.drawTextWithShadow(textRenderer,Text.literal("Not implemented yet — shown on the SIFIED roadmap."),rx+24,rowY+34,MUTED);
            }
            ctx.drawTextWithShadow(textRenderer,Text.literal("30 SECTIONS  •  RIGHT SHIFT TO CLOSE"),rx,y+h-26,MUTED);
            super.render(ctx,mouseX,mouseY,delta);
        }
        private void drawModule(DrawContext c,String name,String desc,boolean enabled,int x,int y,int w,int mx,int my){boolean hover=mx>=x&&mx<=x+w&&my>=y&&my<=y+46;rounded(c,x,y,w,46,9,hover?0xFF382450:ROW);c.drawTextWithShadow(textRenderer,Text.literal(name),x+13,y+8,TEXT);c.drawTextWithShadow(textRenderer,Text.literal(desc),x+13,y+25,MUTED);rounded(c,x+w-62,y+12,50,22,11,enabled?0xFF8655BA:0xFF49365C);c.drawCenteredTextWithShadow(textRenderer,Text.literal(enabled?"ON":"OFF"),x+w-37,y+18,TEXT);}
        @Override public boolean mouseClicked(Click click,boolean doubled){if(click.button()!=0)return super.mouseClicked(click,doubled);int w=Math.min(920,width-28),h=Math.min(570,height-28),x=(width-w)/2,y=(height-h)/2;double mx=click.x(),my=click.y();int visible=Math.max(1,(h-118)/22);if(mx>=x+16&&mx<=x+248&&my>=y+98&&my<y+98+visible*22){int i=scroll+(int)((my-(y+98))/22);if(i<SECTIONS.length){selected=i;return true;}}int rx=x+266,rw=w-284,rowY=y+124;if(mx>=rx&&mx<=rx+rw){if(selected==2||selected==3){if(my>=rowY&&my<rowY+46)fpsHud=!fpsHud;else if(my>=rowY+54&&my<rowY+100)keystrokes=!keystrokes;else if(my>=rowY+108&&my<rowY+154)armorHud=!armorHud;else if(my>=rowY+162&&my<rowY+208)customCrosshair=!customCrosshair;else if(selected==2&&my>=rowY+216&&my<rowY+262){extremeFps=!extremeFps;applyExtremeFps(extremeFps);}else return super.mouseClicked(click,doubled);return true;}if(selected==4&&my>=rowY&&my<rowY+46){extremeFps=!extremeFps;applyExtremeFps(extremeFps);return true;}}return super.mouseClicked(click,doubled);}
        @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){int h=Math.min(570,height-28),visible=Math.max(1,(h-118)/22);scroll=Math.max(0,Math.min(SECTIONS.length-visible,scroll-(int)verticalAmount));return true;}
        @Override public boolean shouldPause(){return false;}
    }
}
}
