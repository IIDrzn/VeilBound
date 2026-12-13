package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxNativeImpactLayers;
import dev.maxmod.client.veilfx.VeilFxPickCapture;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class DivergentFistLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final Map<Integer, Long> WIND = new HashMap<>();
    private static final net.minecraft.util.RandomSource FIST_CUBE = net.minecraft.util.RandomSource.create(0);

    static void wind(int playerId, long until) {
        if (until == 0) WIND.remove(playerId);
        else WIND.put(playerId, until);
    }

    private record Jet(long until, boolean storm) {}
    private static final Map<Integer, Jet> JETS = new HashMap<>();

    static void jet(int id, long until, boolean storm) {
        if (until == 0) JETS.remove(id);
        else JETS.put(id, new Jet(until, storm));
    }

    private record Thunder(long updated, long until, float from, float target) {
        float strength(float now) {
            return net.minecraft.util.Mth.lerp(Math.clamp((now - updated) / 6f, 0, 1), from, target);
        }
    }

    private static final Map<Integer, Thunder> THUNDER = new HashMap<>();

    static void thunder(int id, long now, float strength) {
        Thunder prior = THUNDER.get(id);
        float previous = prior == null || prior.until() <= now ? 0 : prior.strength(now);
        THUNDER.put(id, new Thunder(now, now + (strength == 0 ? 6 : 16), previous, strength));
    }

    private static float thunderStrength(int id, long now) {
        THUNDER.values().removeIf(thunder -> thunder.until() <= now);
        Thunder thunder = THUNDER.get(id);
        return thunder == null ? 0 : thunder.strength(now + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    private record LightningHand(long until, float strength) {}
    private static final Map<Integer, LightningHand> LIGHTNING_HANDS = new HashMap<>();

    static void lightningHands(int id, long now, float strength) {
        LIGHTNING_HANDS.put(id, new LightningHand(now + 8, strength));
    }

    static float handLightning(int id, long now) {
        LIGHTNING_HANDS.values().removeIf(hand -> hand.until() <= now);
        var hand = LIGHTNING_HANDS.get(id);
        return hand == null ? 0 : hand.strength();
    }

    private static final Map<Integer, LightningHand> CLOAKS = new HashMap<>();

    static void cloak(int id, long now, float strength) {
        CLOAKS.put(id, new LightningHand(now + 10, strength));
    }

    private static float cloakStrength(int id, long now) {
        CLOAKS.values().removeIf(cloak -> cloak.until() <= now);
        var cloak = CLOAKS.get(id);
        return cloak == null ? 0 : cloak.strength();
    }

    static void clearWind() { WIND.clear(); JETS.clear(); THUNDER.clear(); LIGHTNING_HANDS.clear(); CLOAKS.clear(); }

    private static Jet airflow(int id, long now) {
        JETS.values().removeIf(jet -> jet.until() <= now);
        return JETS.get(id);
    }

    public static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase jetLimbPhase(int id,long now){
        Jet jet=airflow(id,now);
        return jet==null?null:jet.storm()?dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.JET_STREAM_STORM_LIMBS:dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.JET_STREAM_LIMBS;
    }
    public static boolean windActive(int id) {
        var level = Minecraft.getInstance().level;
        if (level == null) return false;
        WIND.values().removeIf(until -> until <= level.getGameTime());
        return WIND.containsKey(id);
    }

    private DivergentFistLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new DivergentFistLayer(renderer));
        }
    }

    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                                 float yaw, float pitch) {
        if (player.isInvisible || player.isSpectator) return;
        boolean flame = (MagicClient.divergentArms(player.id)||dev.maxmod.client.veilfx.VeilFxMoveProfiles.handPreview(player.id))&&dev.maxmod.client.veilfx.VeilFxPhaseProjects.handOriginalVisible(player.id), wind = studioWind(player.id);
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var model = getParentModel();
        dev.maxmod.client.veilfx.VeilFxRigCapture.capture(stack,model,player);
        if(dev.maxmod.client.veilfx.VeilFxClient.renderSessionActive()){
            boolean right=player.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT;
            var main=right?model.rightArm:model.leftArm;
            var off=right?model.leftArm:model.rightArm;
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,main,player.id,
                    dev.maxmod.client.veilfx.VeilFxGraph.Attachment.MAIN_HAND);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,off,player.id,
                    dev.maxmod.client.veilfx.VeilFxGraph.Attachment.OFF_HAND);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,model.head,player.id,Attachment.HEAD);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,model.rightArm,player.id,Attachment.RIGHT_ARM);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,model.leftArm,player.id,Attachment.LEFT_ARM);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,model.rightLeg,player.id,Attachment.RIGHT_LEG);
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,model.leftLeg,player.id,Attachment.LEFT_LEG);
        }
        if(level.getEntity(player.id) instanceof net.minecraft.world.entity.LivingEntity scaled){
            var effect=scaled.getEffect(MaxMod.FLOWING_SCALES_EFFECT);
            if(scaled.hasEffect(MaxMod.BLOOD_COATED_EFFECT)){
                coatedMark(stack,collector,model.body,player.ageInTicks);
                coatedMark(stack,collector,model.rightArm,player.ageInTicks+2);
                coatedMark(stack,collector,model.leftArm,player.ageInTicks+5);
                coatedMark(stack,collector,model.rightLeg,player.ageInTicks+8);
                coatedMark(stack,collector,model.leftLeg,player.ageInTicks+11);
            }
            if(effect!=null){float age=1000000-effect.getDuration()+player.partialTick;
                scalesMark(stack,collector,model.head,age,effect.getAmplifier()>0);
            }
        }
        if(level.getEntity(player.id) instanceof net.minecraft.world.entity.LivingEntity wearer&&wearer.hasEffect(MaxMod.HARDENED_BLOOD_EFFECT)){
            var effect=wearer.getEffect(MaxMod.HARDENED_BLOOD_EFFECT);
            float age=effect==null?24:Math.max(0,400-effect.getDuration()+player.partialTick);
            hardenedBlood(stack,collector,model.rightArm,player.ageInTicks,age);
            hardenedBlood(stack,collector,model.leftArm,player.ageInTicks+4,age);
        }
        meleeCharge(stack,collector,player.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?model.rightArm:model.leftArm,player.id,player.ageInTicks,true);
        meleeCharge(stack,collector,player.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?model.leftArm:model.rightArm,player.id,player.ageInTicks,false);
        var strike=MagicClient.stylePose(player.id,player.partialTick);
        if(strike!=null&&MagicClient.pose(player.id)==null&&MagicClient.dodge(player.id,player.partialTick)==0
                &&MagicClient.clashPose(player.id)==null&&!player.isFallFlying&&!player.isVisuallySwimming
                &&!player.isPassenger&&level.getEntity(player.id) instanceof net.minecraft.world.entity.player.Player actual
                &&CombatAnimationLibrary.eligible(actual,strike.style())){
            boolean rightMain=player.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT;
            boolean kick=strike.style().kick(strike.step());
            boolean primary=CursedComboAnimation.mainLimb(strike);
            boolean right=primary==rightMain;
            var limb=kick?(right?model.rightLeg:model.leftLeg):(right?model.rightArm:model.leftArm);
            if(strike.style().sword()){
                CursedComboAnimation.swordTrail(stack,collector,rightMain?model.rightArm:model.leftArm,strike);
            }else{
                // Attached ribbons use the actual elbow/knee bend; retain the
                // historical rigid sweep only in the non-bending fallback.
                if(!PalCombatBridge.owns(actual)&&!BendAttachments.nativeBendAvailable())
                    CursedComboAnimation.sweep(stack,collector,limb,strike,rightMain,primary,kick);
                CursedComboAnimation.trail(stack,collector,limb,strike,kick);
                if(strike.style()==dev.maxmod.FightingStyle.GHOUL&&strike.step()>=2){
                    var off=right?model.leftArm:model.rightArm;
                    CursedComboAnimation.trail(stack,collector,off,strike,false);
                }
            }
        }
        crimsonBlade(stack, collector, player.mainArm == net.minecraft.world.entity.HumanoidArm.RIGHT
                ? model.rightArm : model.leftArm, player.id, level.getGameTime());
        float charge = SpellVisuals.chidoriCharge(player.id, level.getGameTime());
        float thunder = thunderStrength(player.id, level.getGameTime());
        float lightning = handLightning(player.id, level.getGameTime());
        float cloak = cloakStrength(player.id, level.getGameTime());
        Jet jet = studioJet(player.id,level.getGameTime());
        if (!flame && !wind && jet == null && charge == 0 && thunder <= 0 && lightning <= 0 && cloak <= 0) return;
        if (cloak > 0 && thunder <= 0) {
            float time = player.ageInTicks * 1.45f;
            thunderPart(stack, collector, model.rightArm, time, cloak * .77f, .195, .174, .55, false);
            thunderPart(stack, collector, model.leftArm, time + 11, cloak * .77f, .195, .174, .55, false);
            thunderPart(stack, collector, model.rightLeg, time + 6, cloak, .194, .177, .68, false);
            thunderPart(stack, collector, model.leftLeg, time + 13, cloak, .194, .177, .68, false);
            thunderPart(stack, collector, model.body, time + 3, cloak * .66f, .298, .185, .49, false);
        }
        if (lightning > 0) {
            lightningHand(stack, collector, model.rightArm, true, player.ageInTicks, lightning);
            lightningHand(stack, collector, model.leftArm, false, player.ageInTicks + 6, lightning);
        }
        if (thunder > 0) {
            float time = player.ageInTicks;
            thunderPart(stack, collector, model.rightArm, time, thunder, .18, .17, .60, true);
            thunderPart(stack, collector, model.leftArm, time + 7, thunder, .18, .17, .60, true);
            thunderPart(stack, collector, model.rightLeg, time + 3, thunder, .17, .17, .67, false);
            thunderPart(stack, collector, model.leftLeg, time + 5, thunder, .17, .17, .67, false);
            thunderPart(stack, collector, model.body, time + 9, thunder, .29, .16, .52, false);
            thunderSparks(stack, collector, model.body, time + 4, thunder, .28, .12);
            thunderSparks(stack, collector, model.rightArm, time + 9, thunder, .16, .46);
            thunderSparks(stack, collector, model.leftArm, time + 17, thunder, .16, .46);
            thunderSparks(stack, collector, model.rightLeg, time + 2, thunder, .15, .56);
            thunderSparks(stack, collector, model.leftLeg, time + 20, thunder, .15, .56);
            stack.pushPose();
            model.head.translateAndRotate(stack);
            SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) -> {
                int alpha = Math.clamp((int) (thunder * 190), 0, 255);
                int color = alpha << 24 | 0xeafaff;
                var out = new SpellSurfaces.Writer(pose, vertices, 0);
                InfernalBoneLayer.box(out, -.108, -.235, -.251, .046, .018, .008, color);
                InfernalBoneLayer.box(out, .108, -.235, -.251, .046, .018, .008, color);
            });
            stack.popPose();
        }
        if (jet != null) {
            windLimb(stack,collector,model.rightLeg,player.ageInTicks,jet.storm(),player.id,Attachment.RIGHT_LEG);
            windLimb(stack,collector,model.leftLeg,player.ageInTicks+7,jet.storm(),player.id,Attachment.LEFT_LEG);
            if (!wind) {
                windLimb(stack,collector,model.rightArm,player.ageInTicks,jet.storm(),player.id,Attachment.RIGHT_ARM);
                windLimb(stack,collector,model.leftArm,player.ageInTicks+7,jet.storm(),player.id,Attachment.LEFT_ARM);
            }
        }
        boolean rightMain = player.mainArm == net.minecraft.world.entity.HumanoidArm.RIGHT;
        handCharge(stack, collector, rightMain ? model.rightArm : model.leftArm, rightMain,player.ageInTicks,charge,player.id);
        boolean cursed = MagicClient.heian(player.id)>.35f||AccessoryLayer.worn(player.id, dev.maxmod.Accessories.MARK);
        fist(stack, collector, model.rightArm, player.ageInTicks, true, cursed, flame, wind,true,dev.maxmod.client.veilfx.VeilFxMoveProfiles.handStyle(player.id),dev.maxmod.client.veilfx.VeilFxMoveProfiles.handAge(player.id,player.ageInTicks),player.id,rightMain);
        fist(stack, collector, model.leftArm, player.ageInTicks+3, false, cursed, flame, wind,true,dev.maxmod.client.veilfx.VeilFxMoveProfiles.handStyle(player.id),dev.maxmod.client.veilfx.VeilFxMoveProfiles.handAge(player.id,player.ageInTicks)+3,player.id,!rightMain);
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm) {
        var game = Minecraft.getInstance();
        if (game.level == null || game.player == null) return;
        int id = game.player.getId();
        boolean flame = (MagicClient.divergentArms(id)||dev.maxmod.client.veilfx.VeilFxMoveProfiles.handPreview(id))&&dev.maxmod.client.veilfx.VeilFxPhaseProjects.handOriginalVisible(id), wind = studioWind(id);
        float time = game.player.tickCount + game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean right = arm.x < 0;
        if(dev.maxmod.client.veilfx.VeilFxClient.renderSessionActive())
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,arm,id,
                    right==(game.player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT)
                    ?dev.maxmod.client.veilfx.VeilFxGraph.Attachment.MAIN_HAND
                    :dev.maxmod.client.veilfx.VeilFxGraph.Attachment.OFF_HAND);
        var hardening=game.player.getEffect(MaxMod.HARDENED_BLOOD_EFFECT);
        if(hardening!=null)hardenedBlood(stack,collector,arm,time,Math.max(0,400-hardening.getDuration()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
        meleeCharge(stack,collector,arm,id,time,right==(game.player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT));
        if (right == (game.player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT))
            crimsonBlade(stack, collector, arm, id, game.level.getGameTime());
        float lightning = handLightning(id, game.level.getGameTime());
        if (lightning > 0) lightningHand(stack, collector, arm, right, time, lightning);
        float thunder = thunderStrength(id, game.level.getGameTime());
        if (thunder > 0) thunderPart(stack, collector, arm, time, thunder, .18, .17, .60, true);
        if (thunder > 0) thunderSparks(stack, collector, arm, time, thunder, .16, .47);
        else {
            float cloak = cloakStrength(id, game.level.getGameTime());
            if (cloak > 0) thunderPart(stack, collector, arm, time * 1.45f, cloak * .77f, .18, .17, .55, false);
        }
        if (right == (game.player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT))
            handCharge(stack,collector,arm,right,time,SpellVisuals.chidoriCharge(id,game.level.getGameTime()),id);
        Jet jet = studioJet(id,game.level.getGameTime());
        Attachment limb=right?Attachment.RIGHT_ARM:Attachment.LEFT_ARM;
        if(dev.maxmod.client.veilfx.VeilFxClient.renderSessionActive())
            dev.maxmod.client.veilfx.VeilFxRenderer.submitAttachment(stack,collector,arm,id,limb);
        if(jet!=null&&!wind)windLimb(stack,collector,arm,time,jet.storm(),id,limb);
        if (!flame && !wind) return;
        fist(stack, collector, arm, time,
                arm.x < 0, MagicClient.heian(id)>.35f||AccessoryLayer.worn(id, dev.maxmod.Accessories.MARK), flame, wind,false,dev.maxmod.client.veilfx.VeilFxMoveProfiles.handStyle(id),dev.maxmod.client.veilfx.VeilFxMoveProfiles.handAge(id,time),id,right==(game.player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT));
    }

    /** Flat magical stain ribbons hug animated parts rather than floating around a hitbox. */
    private static void coatedMark(PoseStack stack,SubmitNodeCollector collector,ModelPart part,float time){
        var cube=part.getRandomCube(FIST_CUBE);
        double x0=cube.minX/16d,x1=cube.maxX/16d,y0=cube.minY/16d,y1=cube.maxY/16d;
        double z0=cube.minZ/16d-.012,z1=cube.maxZ/16d+.012;
        stack.pushPose();part.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,SpellSurfaces.CURSE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,time*.025f);
            for(double z:new double[]{z0,z1})for(int i=0;i<3;i++){
                double x=x0+(x1-x0)*(.24+.25*i),height=(y1-y0)*(.30+.08*i),start=y0+(y1-y0)*(.17+.09*i);
                Vec3 left=null,right=null;
                for(int j=0;j<=12;j++){
                    double u=j/12d,y=start+height*u,xx=x+.020*Math.sin(u*5+i);
                    double w=(x1-x0)*(.055+.13*Math.sin(Math.PI*u))*(.85+.15*Math.sin(u*11+i));
                    Vec3 l=new Vec3(xx-w,y,z),r=new Vec3(xx+w,y,z);
                    if(left!=null){out.vertex(left,0xb8781731);out.vertex(right,0xd5a9213e);out.vertex(r,0xd2b32c44);out.vertex(l,0xc16e132a);}
                    left=l;right=r;
                }
            }
        });stack.popPose();
    }

    /** Thin body-attached crimson markings. No armor shell or persistent aura. */
    private static void scalesMark(PoseStack stack,SubmitNodeCollector collector,ModelPart part,float age,boolean evolved){
        double g=Math.clamp(age/4d,0,1);if(g<=0)return;
        var cube=part.getRandomCube(FIST_CUBE);
        double x0=cube.minX/16d,x1=cube.maxX/16d,y0=cube.minY/16d,y1=cube.maxY/16d;
        double mid=(x0+x1)*.5,w=x1-x0,h=y1-y0,z=cube.minZ/16d-.034;
        double y=y0+h*.57;
        stack.pushPose();part.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,SpellSurfaces.CURSE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            int ink=0xff42121f;
            scalesLine(out,new Vec3(mid-w*.47*g,y,z),new Vec3(mid+w*.47*g,y,z),.012,ink);
            for(int s:new int[]{-1,1}){
                Vec3 a=new Vec3(mid+s*w*.28,y,z),b=a.add(0,h*.24*g,0);
                scalesLine(out,a,b,.010,ink);
                if(evolved){
                    for(int j=0;j<3;j++){
                        Vec3 tip=b.add(0,-j*.022,0);
                        scalesLine(out,tip.add(-.022,-.023,0),tip,.006,ink);
                        scalesLine(out,tip.add(.022,-.023,0),tip,.006,ink);
                    }
                    for(int j=0;j<2;j++){
                        Vec3 tip=new Vec3(mid+s*w*(.46-j*.045),y,z);
                        scalesLine(out,tip.add(-s*.021,-.019,0),tip,.006,ink);
                        scalesLine(out,tip.add(-s*.021,.019,0),tip,.006,ink);
                    }
                }
            }
        });stack.popPose();
    }
    private static void scalesLine(SpellSurfaces.Writer out,Vec3 a,Vec3 b,double w,int color){
        Vec3 n=new Vec3(-(b.y-a.y),b.x-a.x,0).normalize().scale(w);
        out.vertex(a.subtract(n),color);out.vertex(a.add(n),color);out.vertex(b.add(n),color);out.vertex(b.subtract(n),color);
    }

    /** A flowing magical coating solidifies from upper forearm to the knuckles over 24 ticks. */
    private static void hardenedBlood(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,float time,float age){
        var cube=arm.getRandomCube(FIST_CUBE);
        double rx=(cube.maxX-cube.minX)/32d+.038,rz=(cube.maxZ-cube.minZ)/32d+.038;
        double top=cube.minY/16d+(cube.maxY-cube.minY)/16d*.35,bottom=cube.maxY/16d+.038;
        double handed=arm.x<0?1:-1;
        stack.pushPose();arm.translateAndRotate(stack);
        stack.translate((cube.minX+cube.maxX)/32d,0,(cube.minZ+cube.maxZ)/32d);
        SpellGeometry.submit(collector,stack,dev.maxmod.BloodVitality.layeredMaterial()?PortalMaterials.BLOOD:SpellSurfaces.CURSE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,time*.025f);
            double wet=Math.clamp(age/17d,0,1),solid=Math.clamp((age-5)/19d,0,1);
            // Real square-arm clearance, uneven tapered upper edge and a compact closed fist.
            double[] xs={-rx+.009,rx-.009,rx,rx,rx-.009,-rx+.009,-rx,-rx};
            double[] zs={-rz,-rz,-rz+.009,rz-.009,rz,rz,rz-.009,-rz+.009};
            double[] cuff={-.09,.04,-.03,.10,-.045,.07,-.12,.015};
            double[] rows={0,.19,.43,.69,.88,1};
            Vec3[] prev=null;
            for(int row=0;row<rows.length;row++){
                double u=Math.min(wet,rows[row]);if(row>0&&u<=rows[row-1])break;
                Vec3[] ring=new Vec3[8];
                for(int i=0;i<8;i++){
                    double bulge=1+.075*Math.sin(Math.PI*u)+.035*Math.sin(i*2.4+handed)*Math.sin(Math.PI*u);
                    double y=top+(bottom-top)*u+cuff[(i+(handed<0?3:0))%8]*(1-u)*(1-u);
                    ring[i]=new Vec3(xs[i]*bulge,y,zs[i]*bulge);
                }
                if(prev!=null)for(int i=0;i<8;i++){
                    int j=(i+1)%8;
                    int c=solid<u-.1?0xff651128:new int[]{0xff8e1834,0xff601026,0xffa82842,0xff75152b,0xff961b37,0xff511020,0xffb32c45,0xff72152c}[i];
                    out.vertex(prev[i],c);out.vertex(prev[j],c);out.vertex(ring[j],c);out.vertex(ring[i],c);
                }
                prev=ring;if(u>=wet)break;
            }
            if(prev!=null&&wet>=1){
                Vec3 center=new Vec3(0,bottom+.012,0);
                for(int i=0;i<8;i++){out.vertex(prev[i],0xff82172e);out.vertex(prev[(i+1)%8],0xffa1243d);out.vertex(center,0xff641127);out.vertex(center,0xff641127);}
            }
            // Long uneven tapered accents rather than repeated diamonds.
            for(int i=0;i<5;i++){
                double a=(i+.31)*Math.TAU/5, nx=Math.cos(a),nz=Math.sin(a);
                double t=Math.min(rx/Math.max(.001,Math.abs(nx)),rz/Math.max(.001,Math.abs(nz)));
                double u=.38+i*.075,g=Math.clamp((solid-u)*5,0,1);if(g<=0)continue;
                Vec3 root=new Vec3(nx*(t+.018),top+(bottom-top)*u,nz*(t+.018));
                Vec3 tangent=new Vec3(-nz,0,nx).scale((.027+.009*(i%3))*g);
                Vec3 tip=root.add(0,-(.13+.055*(i%3))*g,0),end=root.add(0,.17*g,0);
                Vec3 ridge=root.add(nx*.025*g,.035*g,nz*.025*g);
                out.vertex(tip,0xff72142a);out.vertex(root.add(tangent),0xff9e213b);out.vertex(end,0xff7d142d);out.vertex(ridge,0xffc63b51);
                out.vertex(tip,0xff6b1226);out.vertex(ridge,0xffb32b44);out.vertex(end,0xff81172f);out.vertex(root.subtract(tangent),0xff641127);
            }
            if(age<24&&wet>0)for(int i=0;i<4;i++){
                double a=(i+.5)*Math.TAU/4,nx=Math.cos(a),nz=Math.sin(a),r=Math.min(rx/Math.abs(nx),rz/Math.abs(nz))+.018;
                Vec3 from=new Vec3(nx*r,top+(bottom-top)*Math.max(0,wet-.24),nz*r),to=new Vec3(nx*r,top+(bottom-top)*wet,nz*r);
                Vec3 t=new Vec3(-nz,0,nx).scale(.017);
                out.vertex(from.subtract(t),0xff79142c);out.vertex(from.add(t),0xff9a2138);out.vertex(to.add(t),0xffb83247);out.vertex(to.subtract(t),0xff72142b);
            }
        });stack.popPose();
    }

    static void lightningHand(PoseStack stack, SubmitNodeCollector collector, ModelPart arm,
                                      boolean right, float time, float strength) {
        stack.pushPose();
        arm.translateAndRotate(stack);
        stack.translate(right ? -.058 : .058, .57, 0);
        SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) ->
                SpellVisuals.lightningFist(pose, new SpellSurfaces.Writer(pose, vertices, 0), time, strength));
        stack.popPose();
    }

    private static void crimsonBlade(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int id, long now) {
        var cast = MagicClient.pose(id);
        if (cast == null || cast.spell() != dev.maxmod.Spell.CRIMSON_EDGE) return;
        float age = now - cast.start() + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (age < 0 || age >= 6) return;
        stack.pushPose();
        arm.translateAndRotate(stack);
        stack.translate(0, .54, 0);
        SpellGeometry.submit(collector, stack, dev.maxmod.BloodVitality.layeredMaterial() ? PortalMaterials.BLOOD
                : SpellSurfaces.CURSE.layer, (pose, vertices) ->
                SpellVisuals.crimsonHandBlade(pose, new SpellSurfaces.Writer(pose, vertices, age * .08f), age));
        stack.popPose();
    }

    private static void thunderSparks(PoseStack stack, SubmitNodeCollector collector, ModelPart part, float time,
                                      float strength, double width, double height) {
        if (time % 17 >= 5) return;
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) ->
                SpellVisuals.thunderSparks(pose, new SpellSurfaces.Writer(pose, vertices, 0),
                        time, strength, width, height));
        stack.popPose();
    }

    private static void thunderPart(PoseStack stack, SubmitNodeCollector collector, ModelPart part, float time,
                                    float strength, double width, double depth, double length, boolean wrist) {
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) ->
                SpellVisuals.thunderCurrents(pose, new SpellSurfaces.Writer(pose, vertices, 0),
                        time, strength, width, depth, length, wrist));
        stack.popPose();
    }

    private static void meleeCharge(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,int id,float time,boolean main){
        var cast=MagicClient.pose(id);var level=Minecraft.getInstance().level;
        if(cast==null||level==null||cast.phase()!=dev.maxmod.MagicNetwork.CastPhase.CHARGE)return;
        boolean flame=cast.spell()==dev.maxmod.Spell.FLAME_FIST&&main;
        boolean cero=cast.spell()==dev.maxmod.Spell.POINT_BLANK_CERO&&!main;
        if(!flame&&!cero)return;
        float age=level.getGameTime()-cast.start()+Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float growth=Math.clamp(age/(flame?11f:26f),.08f,1);
        var cube=arm.getRandomCube(FIST_CUBE);
        double width=(cube.maxX-cube.minX)/32d+.045,depth=(cube.maxZ-cube.minZ)/32d+.045;
        stack.pushPose();arm.translateAndRotate(stack);
        stack.translate((cube.minX+cube.maxX)/32d,cube.maxY/16d-(flame?.13:-.06),(cube.minZ+cube.maxZ)/32d);
        if(flame){
            SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,out)->{
                int tint=((int)(growth*255)<<24)|0xff7929;
                wrap(pose,out,time,tint,width*(.8+.3*growth),depth*(.8+.3*growth),width<.16);
                shed(pose,out,time,0xff8629,width,depth,width<.16);
            });
        }else{
            SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,out)->
                SpellVisuals.pointBlankCharge(pose,new SpellSurfaces.Writer(pose,out,0),time,growth));
        }
        stack.popPose();
    }

    private static void handCharge(PoseStack stack, SubmitNodeCollector collector, ModelPart arm,
                                   boolean right,float time,float radius,int owner) {
        if(radius==0)return;
        var level=Minecraft.getInstance().level;
        var visual=VeilFxPhaseProjects.heldVisual(owner,dev.maxmod.MagicNetwork.Effect.CHIDORI_CHARGE,SpellVisuals.chidoriVisual(owner,level.getGameTime()));
        var draft=VeilFxPhaseProjects.previewForOwner(owner);
        final float clock=draft!=null&&draft.visual()==visual?draft.age():time;
        stack.pushPose();
        arm.translateAndRotate(stack);
        stack.translate(right?-.050:.050,.63,-.04);
        dev.maxmod.client.veilfx.VeilFxRigCapture.captureHeld(stack,owner,Attachment.MAIN_HAND);
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            VeilFxHeldDraw.draw(out,owner,visual,mask->SpellVisuals.chidoriHand(pose,out,radius,clock,mask));
        });
        stack.popPose();
    }

    private static void fist(PoseStack stack, SubmitNodeCollector collector, ModelPart arm,
                             float tick, boolean right, boolean cursed, boolean flame, boolean wind,boolean worldPass,dev.maxmod.client.veilfx.VeilFxMoveProfiles.Style style,float flameTick,int owner,boolean main) {
        stack.pushPose();
        arm.translateAndRotate(stack);
        if (flame) {
            // Derive local dimensions from the real animated model part; no classic-arm assumption.
            var cube = arm.getRandomCube(FIST_CUBE);
            boolean slim = cube.maxX - cube.minX < 3.5f;
            double width = (slim ? 4.8 : 5.8) / 32d;
            double depth = 5.7 / 32d;
            stack.pushPose();
            stack.translate((cube.minX + cube.maxX) / 32d, cube.maxY / 16d - .14,
                    (cube.minZ + cube.maxZ) / 32d);
            stack.scale((float)style.width(),(float)style.height(),(float)style.width());
            var sample=VeilFxPhaseProjects.handSample(owner);
            if(sample==null||VeilFxNativeImpactLayers.unmodified(sample.project().graph(),sample.phase()))submitFist(stack,collector,flameTick,cursed,width,depth,slim,worldPass,style.opacity());
            else submitAuthoredFist(stack,collector,flameTick,cursed,width,depth,slim,worldPass,style.opacity(),sample,main);
            stack.popPose();
        }
        if (wind) {
            stack.translate(right ? -.049 : .049, .55, 0);
            submitWindFist(stack,collector,tick,owner,main);
        }
        stack.popPose();
    }

    private static void submitWindFist(PoseStack stack,SubmitNodeCollector collector,float tick,int owner,boolean main){
        var sample=VeilFxPhaseProjects.windHandSample(owner);
        if(sample==null){SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->WindSurfaces.limb(pose,out,tick,false,true));return;}
        if(!sample.project().originalVisible())return;
        var draft=VeilFxPhaseProjects.previewForOwner(owner);
        var style=draft==null?dev.maxmod.client.veilfx.VeilFxMoveProfiles.saved(sample.phase()):dev.maxmod.client.veilfx.VeilFxMoveProfiles.style(draft.visual());
        float clock=draft==null?tick:(float)(sample.normalized()*sample.phase().duration);
        stack.pushPose();
        try{
            stack.scale((float)style.width(),(float)style.height(),(float)style.width());
            if(draft==null&&VeilFxNativeImpactLayers.unmodified(sample.project().graph(),sample.phase())){
                SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->WindSurfaces.limb(pose,out,clock,false,true,3,0xffffff,style.opacity()));
                return;
            }
            Attachment attachment=main?Attachment.MAIN_HAND:Attachment.OFF_HAND;
            for(Node node:sample.project().graph().nodes()){
                if(!node.renderer().nativeHand()||node.renderer().nativeHeld()||node.attachment()!=attachment||!node.enabled()||!node.window().active(sample.normalized()))continue;
                double local=node.window().local(sample.normalized()),sx=node.width().sample(local),sy=node.height().sample(local),sz=node.depth().sample(local);
                double alpha=Math.clamp(style.opacity()*node.opacity().sample(local)*node.nativeLook().strength(1),0,1);
                if(sx<=0||sy<=0||sz<=0||alpha<=0)continue;
                var spatial=node.spatialAt(local);
                stack.pushPose();
                try{
                    stack.translate(spatial.x(),spatial.y(),spatial.z());
                    stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)spatial.yaw()));
                    stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees((float)spatial.pitch()));
                    stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float)spatial.roll()));
                    stack.scale((float)sx,(float)sy,(float)sz);
                    int mask=node.renderer()==Renderer.NATIVE_HAND_WRAP?1:2,tint=node.nativeLook().tint(0xffffff);
                    SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->{
                        VeilFxPickCapture.beginGraph(node);
                        try{WindSurfaces.limb(pose,out,clock,false,true,mask,tint,alpha);}finally{VeilFxPickCapture.endGraph();}
                    });
                }finally{stack.popPose();}
            }
        }finally{stack.popPose();}
    }

    private static void submitFist(PoseStack stack,SubmitNodeCollector collector,float tick,boolean cursed,double width,double depth,boolean slim,boolean worldPass,double opacity){
        SpellGeometry.submit(collector,stack,PortalMaterials.FIST,(pose,out)->{
            int tint=cursed?0xcf2047:0x4aeaff;
            wrap(pose,out,tick,((int)Math.round(255*opacity)<<24)|tint,width,depth,slim);
            shed(pose,out,tick,tint,width,depth,slim,opacity);
        });
        if(worldPass&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(collector,stack,PortalMaterials.fistEmission(),(pose,out)->{
                int tint=cursed?0xcf2047:0x4aeaff;
                wrap(pose,out,tick,((int)Math.round(255*opacity)<<24)|tint,width,depth,slim);
                shed(pose,out,tick,tint,width,depth,slim,opacity);
            });
    }
    private static void submitAuthoredFist(PoseStack stack,SubmitNodeCollector collector,float tick,boolean cursed,double width,double depth,boolean slim,boolean worldPass,double opacity,VeilFxPhaseProjects.HandSample sample,boolean main){
        Attachment hand=main?Attachment.MAIN_HAND:Attachment.OFF_HAND;
        for(Node n:sample.project().graph().nodes()){
            if(!n.renderer().nativeHand()||n.attachment()!=hand||!n.enabled()||!n.window().active(sample.normalized()))continue;
            double local=n.window().local(sample.normalized()),sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local);
            double alpha=Math.clamp(opacity*n.opacity().sample(local)*n.nativeLook().strength(1),0,1);
            if(sx<=0||sy<=0||sz<=0||alpha<=0)continue;
            var spatial=n.spatialAt(local);
            stack.pushPose();try{
                stack.translate(spatial.x(),spatial.y(),spatial.z());
                stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)spatial.yaw()));
                stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees((float)spatial.pitch()));
                stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float)spatial.roll()));
                stack.scale((float)sx,(float)sy,(float)sz);
                int tint=n.nativeLook().tint(cursed?0xcf2047:0x4aeaff);
                int emissionOverlay=dev.maxmod.client.veilfx.VeilFxLegacyEmission.overlay(OverlayTexture.NO_OVERLAY,n.emissiveMultiplier().sample(local));
                SubmitNodeCollector.CustomGeometryRenderer geometry=(pose,out)->{
                    VeilFxPickCapture.beginGraph(n);
                    try{
                        if(n.renderer()==Renderer.NATIVE_HAND_WRAP)wrap(pose,out,tick,((int)Math.round(255*alpha)<<24)|tint,width,depth,slim,emissionOverlay);
                        else shed(pose,out,tick,tint,width,depth,slim,alpha,emissionOverlay);
                    }finally{VeilFxPickCapture.endGraph();}
                };
                SpellGeometry.submit(collector,stack,PortalMaterials.FIST,geometry);
                if(worldPass&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())SpellGeometry.submitEmission(collector,stack,PortalMaterials.fistEmission(),geometry);
            }finally{stack.popPose();}
        }
    }
    static void heianWrist(PoseStack stack,SubmitNodeCollector collector,Vec3 elbow,Vec3 hand,float tick,boolean slim){
        Vec3 d=hand.subtract(elbow).normalize();if(d.lengthSqr()<.001)return;
        Vec3 at=hand.subtract(d.scale(.14));
        stack.pushPose();stack.translate(at.x,at.y,at.z);
        stack.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,(float)d.x,(float)d.y,(float)d.z));
        submitFist(stack,collector,tick,true,(slim?4.8:5.8)/32d,5.7/32d,slim,true,1);
        stack.popPose();
    }
    private static boolean studioWind(int owner){
        var draft=VeilFxPhaseProjects.previewForOwner(owner);
        return draft==null?windActive(owner):VeilFxNativeImpactLayers.windHand(draft.phase());
    }
    private static Jet studioJet(int owner,long now){
        var draft=VeilFxPhaseProjects.previewForOwner(owner);
        if(draft!=null){
            if(!VeilFxNativeImpactLayers.jetLimbs(draft.phase()))return null;
            return new Jet(now+1,draft.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.JET_STREAM_STORM_LIMBS);
        }
        return airflow(owner,now);
    }
    private static void windLimb(PoseStack stack,SubmitNodeCollector collector,ModelPart limb,
                                 float time,boolean storm,int owner,Attachment attachment){
        stack.pushPose();
        try{
            limb.translateAndRotate(stack);
            stack.translate(0,.53,0);
            var sample=VeilFxPhaseProjects.jetLimbSample(owner);
            if(sample==null){SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->WindSurfaces.limb(pose,out,time,storm,false));return;}
            if(!sample.project().originalVisible())return;
            var draft=VeilFxPhaseProjects.previewForOwner(owner);
            var style=draft==null?dev.maxmod.client.veilfx.VeilFxMoveProfiles.saved(sample.phase()):dev.maxmod.client.veilfx.VeilFxMoveProfiles.style(draft.visual());
            float clock=draft==null?time:(float)(sample.normalized()*sample.phase().duration)+(attachment==Attachment.LEFT_ARM||attachment==Attachment.LEFT_LEG?7:0);
            stack.scale((float)style.width(),(float)style.height(),(float)style.width());
            if(draft==null&&VeilFxNativeImpactLayers.unmodified(sample.project().graph(),sample.phase())){
                SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->WindSurfaces.limb(pose,out,clock,storm,false,7,0xffffff,style.opacity()));
                return;
            }
            for(Node node:sample.project().graph().nodes()){
                if(!node.renderer().nativeLimb()||node.attachment()!=attachment||!node.enabled()||!node.window().active(sample.normalized()))continue;
                double local=node.window().local(sample.normalized()),sx=node.width().sample(local),sy=node.height().sample(local),sz=node.depth().sample(local);
                double alpha=Math.clamp(style.opacity()*node.opacity().sample(local)*node.nativeLook().strength(1),0,1);
                if(sx<=0||sy<=0||sz<=0||alpha<=0)continue;
                var spatial=node.spatialAt(local);
                stack.pushPose();
                try{
                    stack.translate(spatial.x(),spatial.y(),spatial.z());
                    stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)spatial.yaw()));
                    stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees((float)spatial.pitch()));
                    stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float)spatial.roll()));
                    stack.scale((float)sx,(float)sy,(float)sz);
                    int mask=switch(node.renderer()){case NATIVE_LIMB_PRIMARY->1;case NATIVE_LIMB_SECONDARY->2;case NATIVE_LIMB_STORM->4;default->0;};
                    int tint=node.nativeLook().tint(0xffffff);
                    SpellGeometry.submit(collector,stack,PortalMaterials.WIND,(pose,out)->{
                        VeilFxPickCapture.beginGraph(node);
                        try{WindSurfaces.limb(pose,out,clock,storm,false,mask,tint,alpha);}finally{VeilFxPickCapture.endGraph();}
                    });
                }finally{stack.popPose();}
            }
        }finally{stack.popPose();}
    }

    private static void wrap(PoseStack.Pose pose, VertexConsumer out, float tick, int color, double width, double depth, boolean slim){wrap(pose,out,tick,color,width,depth,slim,OverlayTexture.NO_OVERLAY);}
    private static void wrap(PoseStack.Pose pose, VertexConsumer out, float tick, int color, double width, double depth, boolean slim,int overlay) {
        int segments = 32, rows = 16, bottomRows = 4;
        for (int segment = 0; segment < segments; segment++) {
            double a = segment * Math.TAU / segments;
            double b = (segment + 1) * Math.TAU / segments;
            for (int row = 0; row < rows; row++) {
                float v0 = row / (float) rows, v1 = (row + 1) / (float) rows;
                vertex(pose, out, shell(a, v0, tick, width, depth, slim), flameU(a, v0, tick), v0, color,overlay);
                vertex(pose, out, shell(b, v0, tick, width, depth, slim), flameU(b, v0, tick), v0, color,overlay);
                vertex(pose, out, shell(b, v1, tick, width, depth, slim), flameU(b, v1, tick), v1, color,overlay);
                vertex(pose, out, shell(a, v1, tick, width, depth, slim), flameU(a, v1, tick), v1, color,overlay);
            }
            float ua = flameU(a, 1, tick), ub = flameU(b, 1, tick);
            Vec3 heelA = shell(a, 1, tick, width, depth, slim), heelB = shell(b, 1, tick, width, depth, slim);
            for (int row = 0; row < bottomRows; row++) {
                double from = row / (double) bottomRows, to = (row + 1) / (double) bottomRows;
                quad(pose, out, underside(heelA, from), underside(heelB, from),
                        underside(heelB, to), underside(heelA, to), ua, ub,
                        (float) (1 + from * .25), (float) (1 + to * .25), color,overlay);
            }
        }
    }

    private static float flameU(double angle, double v, float tick) {
        double wave = Math.sin(2 * angle - v * 8.5 - tick * .27) * .057 * (1 - v);
        return (float) (angle / Math.TAU + tick * .006 + wave);
    }

    private static Vec3 shell(double angle, double v, float tick, double width, double depth, boolean slim) {
        double rise = 1 - v;
        double curl = Math.sin(angle * 3 + tick * .30 - v * 7);
        double flicker = Math.sin(angle * 7 - tick * .39 - v * 13);
        double flare = (slim ? .105 : .13) * rise * (.45 + .55 * rise) * Math.max(0, .55 + .30 * curl + .15 * flicker);
        double twist = angle + rise * .09 * Math.sin(angle * 2 + v * 4 - tick * .23);
        // Rounded rectangular cross-section follows the skin and sleeve rather than a sphere.
        double x = Math.copySign(Math.pow(Math.abs(Math.cos(twist)), .28), Math.cos(twist));
        double z = Math.copySign(Math.pow(Math.abs(Math.sin(twist)), .28), Math.sin(twist));
        // Keep the dense wrist coating, but let the upper edge climb the forearm in irregular tongues.
        double height = -.405 + .565 * v - rise * rise * (.10 * Math.max(0, curl) + .046 * Math.max(0, flicker));
        return new Vec3((width + flare) * x, height, (depth + flare) * z);
    }

    private static Vec3 underside(Vec3 rim, double t) {
        double theta = t * Math.PI * .5;
        double width = Math.cos(theta);
        return new Vec3(rim.x * width, rim.y + .020 * Math.sin(theta), rim.z * width);
    }

    private static void shed(PoseStack.Pose pose, VertexConsumer out, float tick, int tint, double width, double depth, boolean slim) {
        shed(pose,out,tick,tint,width,depth,slim,1);
    }
    private static void shed(PoseStack.Pose pose, VertexConsumer out, float tick, int tint, double width, double depth, boolean slim,double opacity){shed(pose,out,tick,tint,width,depth,slim,opacity,OverlayTexture.NO_OVERLAY);}
    private static void shed(PoseStack.Pose pose, VertexConsumer out, float tick, int tint, double width, double depth, boolean slim,double opacity,int overlay) {
        int strands = 6, sections = 8, sides = 7;
        for (int index = 0; index < strands; index++) {
            double period = 43 + index * 3;
            double offset = index * 13.1;
            double cycle = Math.floor((tick + offset) / period);
            double born = cycle * period - offset;
            double age = (tick - born) / (period - 4);
            if (age >= 1) continue;

            double angle = index * 2.399963 + cycle * 1.737;
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 tangent = new Vec3(-radial.z, 0, radial.x);
            double seed = index * 2.0 + cycle * 1.7;
            double shrink = Math.pow(1 - age, .65);
            double length = ((slim ? .235 : .29) + .055 * Math.sin(seed)) * shrink;
            double thickness = (.025 + .007 * Math.cos(seed)) * shrink;
            double fade = Math.min(1, age * 17) * (1 - Math.pow(age, 2.0));
            int color = (int) (245 * fade * opacity) << 24 | tint;
            Vec3 root = shell(angle, .40, (float) born, width, depth, slim)
                    .add(radial.scale(.012 + .055 * age)).add(0, -.095 * age, 0)
                    .add(tangent.scale(Math.sin(age * 7 + seed) * .025 * age));
            float flow = (float) (seed * .13 + age * .62);

            for (int section = 0; section < sections; section++) {
                double from = section / (double) sections, to = (section + 1) / (double) sections;
                for (int side = 0; side < sides; side++) {
                    double u0 = side / (double) sides, u1 = (side + 1) / (double) sides;
                    quad(pose, out, wispPoint(root, radial, tangent, from, u0, age, seed, length, thickness),
                            wispPoint(root, radial, tangent, from, u1, age, seed, length, thickness),
                            wispPoint(root, radial, tangent, to, u1, age, seed, length, thickness),
                            wispPoint(root, radial, tangent, to, u0, age, seed, length, thickness),
                            flow + (float) u0, flow + (float) u1, (float) (-1 - from), (float) (-1 - to), color,overlay);
                }
            }
        }
    }

    private static Vec3 wispPoint(Vec3 root, Vec3 radial, Vec3 tangent, double t, double u,
                                  double age, double seed, double length, double thickness) {
        double wave = Math.sin(seed + age * 15 - t * 5.4);
        double bend = t * t * length;
        Vec3 along = root.add(radial.scale(bend * .44))
                .add(tangent.scale(wave * bend * .71)).add(0, -t * length, 0);
        double roll = u * Math.TAU + seed + age * 5 + t * 1.8;
        double radius = thickness * Math.pow(Math.sin(Math.PI * t), .67);
        return along.add(radial.scale(radius * Math.cos(roll) * .68))
                .add(tangent.scale(radius * Math.sin(roll)));
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                             float u0, float u1, float v0, float v1, int tint,int overlay) {
        vertex(pose, out, a, u0, v0, tint,overlay);
        vertex(pose, out, b, u1, v0, tint,overlay);
        vertex(pose, out, c, u1, v1, tint,overlay);
        vertex(pose, out, d, u0, v1, tint,overlay);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 point, float u, float v, int color,int overlay) {
        VeilFxPickCapture.vertex(pose,new dev.maxmod.client.veilfx.VeilFxTransforms.V(point.x,point.y,point.z),color);
        out.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color)
                .setUv(u, v).setOverlay(overlay).setLight(0xf000f0).setNormal(pose, 0, 1, 0);
    }
}
