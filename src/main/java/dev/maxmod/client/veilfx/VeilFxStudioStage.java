package dev.maxmod.client.veilfx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Vector4f;

/** Optional neutral render stage. Filters extracted frame state only; never changes a world, entity or inventory. */
public final class VeilFxStudioStage {
    private VeilFxStudioStage(){}
    private static boolean enabled;
    private static boolean terrain,features,clearColor;
    public static boolean active(){return enabled&&VeilFxStudioCamera.active();}
    public static void set(boolean value){enabled=value;terrain=features=clearColor=false;VeilFxStudioViewport.invalidate();}
    public static void reset(){set(false);}
    public static void terrainHook(){if(active())terrain=true;}
    public static Vector4f color(Vector4f original){
        if(!active())return original;clearColor=true;return new Vector4f(.055f,.079f,.105f,1);
    }
    public static void filter(LevelRenderState state){
        if(!active())return;
        var player=Minecraft.getInstance().player;if(player==null)return;
        int id=player.getId();
        state.entityRenderStates.removeIf(s->!(s instanceof AvatarRenderState avatar)||avatar.id!=id);
        state.blockEntityRenderStates.clear();state.blockBreakingRenderStates.clear();state.blockOutlineRenderState=null;
        state.particlesRenderState.reset();state.weatherRenderState.reset();state.worldBorderRenderState.reset();
        state.cloudColor=0;state.shouldShowEntityOutlines=false;state.render3dCrosshair=false;
        features=true;
    }
    public static String status(){return !active()?"World camera":terrain&&features&&clearColor?"Stage render hooks active":"Stage hook verification pending";}
}
