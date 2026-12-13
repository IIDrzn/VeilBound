package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.Accessories;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class AccessoryLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.util.RandomSource ARM_CUBE = net.minecraft.util.RandomSource.create(0);
    // Solid wearable geometry must write depth, just like the vanilla entity model.
    // WHITE is a translucent spell material with depth writes disabled; never use it for solid parts.
    private static final RenderType ACCESSORY_SOLID = RenderTypes.entityCutout(
            MaxMod.id("textures/effect/surfaces/white.png"));
    private static final RenderType ACCESSORY_MARKING = ACCESSORY_SOLID;
    private static final RenderType ACCESSORY_TRANSLUCENT = SpellSurfaces.WHITE.layer;
    private static final int INK = 0xff130e14;
    private static final int SILVER = 0xffa9c6d8;
    private static final int REISHI = 0xffabefff;

    private AccessoryLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new AccessoryLayer(renderer));
        }
    }

    static boolean worn(int id, int kind) {
        var level = Minecraft.getInstance().level;
        return level != null && level.getEntity(id) instanceof Player player && Accessories.wearing(player, kind);
    }

    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                                 float yaw, float pitch) {
        if (player.isInvisible || player.isSpectator) return;
        var model = getParentModel();
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(player.id) instanceof Player wearer)) return;
        // Resolve the current avatar pose before capturing attached geometry.
        // Child skin overlays retain their bind pose; accessories use the parent anchor.
        float heian=MagicClient.heian(player.id);
        var armDraft=dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(player.id);
        boolean armPreview=armDraft!=null&&dev.maxmod.client.veilfx.VeilFxPhaseProjects.heianRig(armDraft.phase());
        if(armPreview)heian=armDraft.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.HEIAN_INCARNATION?Math.max(.01f,armDraft.age()/armDraft.phase().duration):2;
        if(RubberLimbVisuals.controls(player.id))model.setupAnim(player);
        var bends = BendAttachments.capture(player,wearer,model);
        boolean right = player.mainArm == HumanoidArm.RIGHT;
        boolean rightSleeve = wearer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        boolean leftSleeve = wearer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        double face = wearer.isModelPartShown(PlayerModelPart.HAT) ? -.284 : -.253;
        double chest = wearer.isModelPartShown(PlayerModelPart.JACKET) ? -.144 : -.128;
        if(heian>.35f||armPreview){
            float reveal=Math.clamp((heian-.35f)/.25f,0,1);
            float time=armPreview?armDraft.age():player.ageInTicks;
            var cast=armPreview?dev.maxmod.client.veilfx.VeilFxPhaseProjects.nativePreviewPose(armDraft,level.getGameTime()):MagicClient.pose(player.id);
            boolean chanting=cast!=null&&(cast.spell()==dev.maxmod.Spell.FUGA||cast.spell()==dev.maxmod.Spell.CURSED_INCANTATION||cast.spell()==dev.maxmod.Spell.REVERSE_CURSED_TECHNIQUE);
            boolean domain=cast!=null&&cast.spell()==dev.maxmod.Spell.SHRINE_DOMAIN;
            float guard=armPreview?0:MagicClient.guardBlend(player.id,player.partialTick);
            boolean slashing=cast!=null&&cast.spell()==dev.maxmod.Spell.DISMANTLE;
            float rightSwing=model.rightArm.xRot,leftSwing=model.leftArm.xRot;
            boolean slim=wearer instanceof AbstractClientPlayer ap&&ap.getSkin().model().name().equalsIgnoreCase("SLIM");
            int action=armPreview?0:MagicClient.heianAction(player.id);float actionWeight=armPreview?0:MagicClient.heianActionWeight(player.id,player.partialTick);
            var arms=HeianArmTracks.apply(player.id,player.partialTick,heianArms(time,armPreview?Math.max(.02f,reveal):reveal,heian,chanting,slashing,domain,guard,rightSwing,leftSwing,slim,action,actionWeight));
            if(armPreview)dev.maxmod.client.veilfx.VeilFxRigCapture.capture(stack,model,player);
            if(reveal>.02f){
            if(wearer instanceof AbstractClientPlayer skinPlayer){
                stack.pushPose();model.body.translateAndRotate(stack);
                for(var a:arms){
                    boolean isRight=arms.indexOf(a)==0;
                    if(armPreview)dev.maxmod.client.veilfx.VeilFxRigCapture.captureHeian(stack,player.id,HeianArmTracks.shoulder(isRight),HeianArmTracks.elbow(isRight),a.shoulder(),a.elbow(),a.hand());
                    duplicateSkinArm(stack,collector,light,skinPlayer,a,isRight,slim,isRight?rightSleeve:leftSleeve);
                }
                stack.popPose();
            }
            geometry(bends,stack,collector,model.body,ACCESSORY_MARKING,light,out->{markTorso(out,chest);heianTorso(out,chest);});
            float markPulse=reveal*(.42f+.28f*(float)Math.sin(time*.17)+.30f*actionWeight);
            heianMarkMaterial(bends,stack,collector,model.head,out->heianFaceCurrent(out,face,markPulse));
            heianMarkMaterial(bends,stack,collector,model.body,out->heianTorsoCurrent(out,chest,markPulse));
            if(MagicClient.divergentArms(player.id)){
                stack.pushPose();model.body.translateAndRotate(stack);
                for(var a:arms)DivergentFistLayer.heianWrist(stack,collector,a.elbow(),a.hand(),time+(a.hand().x<0?7:13),slim);
                stack.popPose();
            }
            geometry(bends,stack,collector,model.head,light,out->heianFace(out,face));
            geometry(bends,stack,collector,model.head,0xf000f0,out->{
                box(out,.101,-.318,face-.036,.145,-.300,face-.030,0xffe33d45);
                box(out,.147,-.238,face-.036,.181,-.220,face-.030,0xffe33d45);
            });
            }
        }
        if (heian<=.35f&&worn(player.id, Accessories.MARK)) {
            geometry(bends, stack, collector, model.head, ACCESSORY_MARKING, light, out -> markFace(out, face));
            geometry(bends, stack, collector, model.body, ACCESSORY_MARKING, light, out -> markTorso(out, chest));
            arm(bends, stack, collector, model.rightArm, true, rightSleeve, light, Accessories.MARK);
            arm(bends, stack, collector, model.leftArm, false, leftSleeve, light, Accessories.MARK);
        }
        var mainArm = right ? model.rightArm : model.leftArm;
        var offArm = right ? model.leftArm : model.rightArm;
        boolean mainSleeve = right ? rightSleeve : leftSleeve;
        boolean offSleeve = right ? leftSleeve : rightSleeve;
        if (worn(player.id, Accessories.GALE_BRACER)) arm(bends, stack, collector, offArm, !right, offSleeve, light, Accessories.GALE_BRACER);
        if (worn(player.id, Accessories.PUPPET_RING)) arm(bends, stack, collector, offArm, !right, offSleeve, light, Accessories.PUPPET_RING);
        if (worn(player.id, Accessories.DRAGON_EARRING)) geometry(bends, stack, collector, model.head, light, out -> {
            double x = -face + .005;
            box(out, x-.018, -.185, -.035, x+.015, -.13, .035, 0xffbc843b);
            ringXY(out, x+.010, -.12, -.045, .025, .009, 0xfff5cc75, 10);
            box(out, x+.002, -.10, -.055, x+.019, -.035, -.035, 0xffe9b65e);
            tapered(out, new Vec3(x+.011, -.042, -.044), new Vec3(x+.011, .055, -.044), .036, .002, 0xffa83148);
        });
        if (worn(player.id, Accessories.HALO)) geometry(bends, stack, collector, model.head, 0xf000f0, out -> {
            // Three genuinely separated three-dimensional halo arcs.
            for (int i = 0; i < 3; i++) {
                double a = i * Math.PI * 2 / 3;
                haloArc(out, a+.09, a+1.80, -.61, .35, .018, 0xffc99842);
                haloArc(out, a+.12, a+1.77, -.625, .35, .006, 0xffffe6a0);
            }
        });
        if (worn(player.id, Accessories.SOVEREIGN_HORN)) {
            geometry(bends, stack, collector, model.head, light, out -> sovereignHorn(out, face));
            geometry(bends, stack, collector, model.head, ACCESSORY_MARKING, light, out -> hornMark(out, face - .002));
        }
        if (worn(player.id, Accessories.MONOCLE)) {
            // Metal frame and mounting arm are opaque. The lens is a single translucent pane,
            // not a translucent box (which would blend its own front and back surfaces).
            double z = face - .032;
            geometry(bends, stack, collector, model.head, light, out -> {
                line(out, z-.002, -.238,-.310,-.062,-.310,.009,SILVER);
                line(out, z-.002, -.238,-.205,-.062,-.205,.009,SILVER);
                line(out, z-.002, -.062,-.310,-.062,-.205,.008,SILVER);
                line(out, z-.002, -.238,-.310,-.238,-.205,.008,SILVER);
                box(out, face-.024,-.318,z+.003,-.232,-.197,.04,0xff8399aa);
            });
            geometry(bends, stack, collector, model.head, ACCESSORY_TRANSLUCENT, 0xf000f0, out -> {
                quad(out, new Vec3(-.230,-.302,z), new Vec3(-.230,-.213,z),
                        new Vec3(-.070,-.213,z), new Vec3(-.070,-.302,z), 0x9970d8f2);
            });
        }
        if (worn(player.id, Accessories.TEMPORAL_CHARM)) geometry(bends, stack, collector, model.body, light, out -> {
            box(out,-.255,.62,-.06,-.225,.72,.01,0xffc6a36a);
            // Octagonal watch housing and dark dial.
            tapered(out,new Vec3(-.27,.76,-.135),new Vec3(-.27,.76,-.17),.082,.082,0xffbd9350);
            tapered(out,new Vec3(-.27,.76,-.171),new Vec3(-.27,.76,-.181),.067,.067,0xff282633);
            ringXY(out,-.27,.76,-.183,.062,.005,0xffe6c780,12);
            line(out,-.184,-.27,.76,-.27,.716,.004,0xffffe9b5);
            line(out,-.184,-.27,.76,-.238,.785,.004,0xffffe9b5);
        });
        if (worn(player.id, Accessories.SHRINE_TAG)) geometry(bends, stack, collector, model.body, light, out -> {
            box(out,.175,.61,-.159,.245,.668,-.123,0xffa34543);
            box(out,.164,.665,-.155,.251,.88,-.140,0xffe6d7b2);
            line(out,-.157,.177,.695,.237,.695,.004,0xffaa3d49);
            line(out,-.157,.207,.686,.207,.84,.005,0xffaa3d49);
            line(out,-.157,.179,.751,.235,.751,.005,0xffaa3d49);
            line(out,-.157,.177,.805,.236,.785,.005,0xffaa3d49);
        });
        if (worn(player.id, Accessories.LOTUS_ANKLET)) geometry(bends, stack, collector, model.rightLeg, light, out -> {
            band(out,.585,.023,.146,.146,0xff70538f);
            band(out,.56,.006,.150,.150,0xffc3a8e8);
            for (int i=-1;i<=1;i++) {
                Vec3 a=new Vec3(0,.585,-.154), b=new Vec3(i*.05,.53,-.163);
                tapered(out,a,b,.026,.004,0xffb8e9d0);
            }
            box(out,-.014,.578,-.181,.014,.607,-.152,0xffe0fff0);
        });
        if (worn(player.id, Accessories.MOONWALK_SASH)) geometry(bends, stack, collector, model.body, light, out -> {
            double d = -chest + .008;
            band(out,.655,.050,.273,d,0xff332e42);
            band(out,.610,.006,.277,d+.004,0xffafb9cc);
            band(out,.698,.006,.277,d+.004,0xff9c9db6);
            box(out,-.039,.624,chest-.027,.039,.690,chest-.010,0xffc8cadd);
            // Short, layered fabric tails, fixed to the sash rather than the moving legs.
            quad(out,new Vec3(-.035,.69,chest-.020),new Vec3(-.135,.69,chest-.016),
                    new Vec3(-.170,.94,chest-.040),new Vec3(-.105,.97,chest-.051),0xff41394f);
            quad(out,new Vec3(.035,.69,chest-.020),new Vec3(.105,.69,chest-.016),
                    new Vec3(.140,.86,chest-.039),new Vec3(.075,.88,chest-.045),0xff403849);
            line(out,chest-.053,-.133,.755,-.145,.923,.005,0xffaeb6c7);
        });
        if (worn(player.id, Accessories.BLOOD_CHOKER)) geometry(bends, stack, collector, model.body, light, out -> {
            double z = chest-.010;
            box(out,-.139,.010,z-.016,.139,.067,z,0xff211720);
            line(out,z-.018,-.130,.012,-.053,.012,.005,0xff713142);
            line(out,z-.018,.053,.012,.130,.012,.005,0xff713142);
            tapered(out,new Vec3(0,.051,z-.016),new Vec3(0,.051,z-.039),.052,.045,0xff84253a);
            tapered(out,new Vec3(0,.051,z-.040),new Vec3(0,.051,z-.046),.028,.025,0xffdc4058);
            line(out,z-.048,-.028,.041,0,.058,.005,0xfff1868c);
        });
        if (worn(player.id, Accessories.CINDER_EMBLEM)) geometry(bends, stack, collector, model.body, light, out -> {
            double x=-.171,y=.175,z=chest-.018;
            tapered(out,new Vec3(x,y,z+.010),new Vec3(x,y,z-.017),.070,.062,0xff372526);
            // Angular layered flame insignia on the wearer's right chest.
            quad(out,new Vec3(x-.035,y+.040,z-.021),new Vec3(x+.032,y+.040,z-.021),
                    new Vec3(x+.047,y-.012,z-.021),new Vec3(x-.007,y-.069,z-.021),0xffe0802d);
            quad(out,new Vec3(x-.020,y+.026,z-.024),new Vec3(x+.018,y+.026,z-.024),
                    new Vec3(x+.022,y-.004,z-.024),new Vec3(x-.006,y-.039,z-.024),0xffffc55b);
        });
        if (worn(player.id, Accessories.ONI_BEADS)) geometry(bends, stack, collector, model.body, light, out -> {
            for(int i=0;i<11;i++) {
                double t=i/10.0, x=(t-.5)*.39, y=.065+.188*Math.sin(Math.PI*t);
                bead(out,new Vec3(x,y,chest-.036),.027,.027,i==5?0xffbd8e45:0xff483329);
            }
            bead(out,new Vec3(0,.308,chest-.042),.038,.046,0xff90603a);
            line(out,chest-.087,-.015,.301,.015,.301,.006,0xffefd081);
            line(out,chest-.087,0,.284,0,.327,.005,0xffefd081);
        });
        if (worn(player.id, Accessories.IRON_ARMLET)) arm(bends, stack, collector, model.leftArm, false, leftSleeve, light, Accessories.IRON_ARMLET);
        if (worn(player.id, Accessories.SHADOW_KNOT)) geometry(bends, stack, collector, model.body, light, out -> {
            double x=-.129,y=.687,z=-chest+.032;
            box(out,x-.025,y-.070,z-.018,x+.025,y-.014,z+.009,0xff36303e);
            bead(out,new Vec3(x-.035,y,z),.036,.025,0xff30253d);
            bead(out,new Vec3(x+.035,y,z),.036,.025,0xff30253d);
            bead(out,new Vec3(x,y,z+.012),.028,.033,0xff563b72);
            line(out,z+.044,x-.038,y-.009,x+.038,y+.010,.007,0xffb28ae6);
            line(out,z+.040,x+.030,y+.018,x+.063,y+.156,.014,0xff3a284b);
            line(out,z+.039,x-.030,y+.018,x-.065,y+.167,.014,0xff3a284b);
        });
        if (worn(player.id, Accessories.DIVINE_EARRINGS)) geometry(bends, stack, collector, model.head, light, out -> {
            for(int side : new int[]{-1,1}) {
                double x=side*(-face+.025), z=.061;
                ringXY(out,x,-.143,z,.028,.008,0xffd3a34c,12);
                tapered(out,new Vec3(x,-.121,z),new Vec3(x,-.063,z),.012,.012,0xffefc66c);
                bead(out,new Vec3(x,-.027,z),.036,.038,0xff58b8ad);
                bead(out,new Vec3(x,-.053,z-.006),.023,.010,0xffeed28a);
            }
        });
        if (worn(player.id, Accessories.MONARCH_CREST)) geometry(bends, stack, collector, model.body, light, out -> {
            double x=.170,y=.173,z=chest-.021;
            // Shield-shaped metal plate with an inset violet diamond, opposite Cinder Emblem.
            quad(out,new Vec3(x-.062,y-.047,z),new Vec3(x+.062,y-.047,z),
                    new Vec3(x+.048,y+.035,z),new Vec3(x,y+.084,z),0xffc4acd9);
            quad(out,new Vec3(x-.062,y-.047,z),new Vec3(x,y+.084,z),
                    new Vec3(x-.048,y+.035,z),new Vec3(x-.062,y-.047,z),0xffc4acd9);
            quad(out,new Vec3(x-.048,y-.037,z-.004),new Vec3(x+.048,y-.037,z-.004),
                    new Vec3(x+.037,y+.029,z-.004),new Vec3(x,y+.064,z-.004),0xff382746);
            quad(out,new Vec3(x-.048,y-.037,z-.004),new Vec3(x,y+.064,z-.004),
                    new Vec3(x-.037,y+.029,z-.004),new Vec3(x-.048,y-.037,z-.004),0xff382746);
            quad(out,new Vec3(x,y-.028,z-.008),new Vec3(x+.026,y+.006,z-.008),
                    new Vec3(x,y+.041,z-.008),new Vec3(x-.026,y+.006,z-.008),0xff9569c8);
        });
        if (worn(player.id, Accessories.SPIRIT_GOURD)) geometry(bends, stack, collector, model.body, light, out -> {
            double x=.153,z=-chest+.085;
            box(out,x-.025,.600,z-.038,x+.025,.696,z+.006,0xff368e83);
            bead(out,new Vec3(x,.719,z),.064,.065,0xffc9b48e);
            bead(out,new Vec3(x,.829,z),.089,.094,0xffe0cda8);
            tapered(out,new Vec3(x,.638,z),new Vec3(x,.666,z),.024,.025,0xff876044);
            // Turquoise waist tie between the two lobes.
            ringXZ(out,x,.765,z,.059,.007,0xff3b9d90);
            line(out,z+.086,x-.040,.774,x+.043,.798,.007,0xff80cfc0);
        });
        if(worn(player.id,Accessories.SOLAR_WARD))geometry(bends,stack,collector,model.body,light,out->{
            double x=-.155,y=.26,z=chest-.035;
            ringXY(out,x,y,z,.052,.012,0xff9e6529,12);
            bead(out,new Vec3(x,y,z-.013),.036,.038,0xfff8a23e);
            for(int i=0;i<4;i++){double a=i*Math.PI/2;bead(out,new Vec3(x+.064*Math.cos(a),y+.064*Math.sin(a),z),.011,.016,0xffffcc70);}
        });
        if(worn(player.id,Accessories.CRYO_SEAL))geometry(bends,stack,collector,model.body,light,out->{
            double x=.142,y=.37,z=chest-.027;
            box(out,x-.037,y-.04,z-.011,x+.037,y+.041,z+.01,0xff406477);
            bead(out,new Vec3(x,y,z-.018),.034,.050,0xff8ce5f3);
            box(out,x-.006,y-.063,z-.023,x+.006,y+.063,z-.011,0xffd9f7ff);
        });
        if(worn(player.id,Accessories.VERDANT_CHARM))geometry(bends,stack,collector,model.body,light,out->{
            double x=.01,y=.49,z=chest-.041;
            tapered(out,new Vec3(x,y-.09,z),new Vec3(x,y+.02,z),.006,.011,0xff835c33);
            bead(out,new Vec3(x-.025,y-.03,z),.034,.060,0xff467f41);
            bead(out,new Vec3(x+.025,y-.04,z-.01),.027,.048,0xff80bd59);
        });
        if(worn(player.id,Accessories.GRAVITY_STABILIZER))geometry(bends,stack,collector,model.body,light,out->{
            double z=-chest+.027;
            box(out,-.065,.57,z-.024,.065,.68,z+.03,0xff4b435e);
            ringXY(out,0,.626,z+.034,.057,.012,0xffaa91e5,12);
            bead(out,new Vec3(0,.626,z+.04),.023,.029,0xffdfd0ff);
        });
        if(worn(player.id,Accessories.METEOR_PROSPECTOR))geometry(bends,stack,collector,model.head,light,out->{
            double x=-.153,y=-.29,z=face-.034;
            ringXY(out,x,y,z,.067,.012,0xffbd995d,12);
            bead(out,new Vec3(x,y,z+.005),.043,.035,0xff43505d);
            box(out,x-.092,y-.013,z+.004,x-.057,y+.013,z+.03,0xff6e747d);
        });
        if(worn(player.id,Accessories.NEUTRON_BRACE))geometry(bends,stack,collector,model.leftArm,light,out->{
            band(out,.24,.067,.151,.151,0xff3d5357);
            band(out,.176,.012,.155,.155,0xff87d7d2);
            band(out,.304,.012,.155,.155,0xff87d7d2);
            box(out,-.025,.211,-.172,.025,.268,-.144,0xff79eddf);
        });
        if(worn(player.id,Accessories.ASTRAL_LENS))geometry(bends,stack,collector,model.head,light,out->{
            double x=.148,y=-.29,z=face-.044;
            ringXY(out,x,y,z,.057,.009,0xffd7adeb,12);
            bead(out,new Vec3(x,y,z+.005),.042,.031,0xff785eaa);
            line(out,z-.005,x-.025,y-.017,x+.025,y+.017,.004,0xfff1dfff);
        });
        if(worn(player.id,Accessories.VOID_ANCHOR))geometry(bends,stack,collector,model.leftLeg,light,out->{
            band(out,.44,.025,.153,.153,0xff45315f);
            band(out,.41,.008,.157,.157,0xffa97ed4);
            ringXY(out,0,.52,-.17,.048,.009,0xff8158b1,10);
            box(out,-.009,.47,-.176,.009,.565,-.159,0xffd1b2f1);
        });
        if(worn(player.id,Accessories.SANDEVISTAN))geometry(bends,stack,collector,model.body,light,out->{
            // Dorsal implant: segmented dark alloy, inset graphite rails and green indicator bars.
            box(out,-.045,-.018,.128,.045,.69,.196,0xff293239);
            box(out,-.065,-.035,.139,.065,.09,.222,0xff434e55);
            box(out,-.022,-.024,.222,.022,.046,.235,0xff77dc40);
            for(int i=0;i<6;i++){
                double y=.105+i*.092,w=i<3?.066:.052;
                box(out,-w,y,.144,w,y+.072,.233,0xff172027);
                box(out,-w-.028,y+.014,.134,-w,y+.055,.197,0xff525e65);
                box(out,w,y+.014,.134,w+.028,y+.055,.197,0xff525e65);
                box(out,-.025,y+.020,.234,.025,y+.037,.243,dev.maxmod.Accessories.sandevistanActive(wearer)?0xff8dff46:0xff426a38);
            }
        });
        SandevistanVisual.capture(stack,model,player,wearer);
        if (worn(player.id, Accessories.PENDANT)) arm(bends, stack, collector, mainArm, right, mainSleeve, light, Accessories.PENDANT);
        if (worn(player.id, Accessories.SPEEDSTER)) arm(bends, stack, collector, mainArm, right, mainSleeve, light, Accessories.SPEEDSTER);
        if (worn(player.id, Accessories.ANKLET)) geometry(bends, stack, collector, model.leftLeg, light, out -> {
            band(out, .602, .019, .146, .146, 0xff797e9d);
            band(out, .587, .006, .150, .150, 0xff98e5df);
        });
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light, boolean sleeve) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible() || player.isSpectator()) return;
        boolean right = arm.x < 0;
        if (worn(player.getId(), Accessories.MARK)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.MARK);
        if (!right && worn(player.getId(), Accessories.IRON_ARMLET)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.IRON_ARMLET);
        if (right != (player.getMainArm() == HumanoidArm.RIGHT)) {
            if (worn(player.getId(), Accessories.GALE_BRACER)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.GALE_BRACER);
            if (worn(player.getId(), Accessories.PUPPET_RING)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.PUPPET_RING);
            return;
        }
        if (worn(player.getId(), Accessories.PENDANT)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.PENDANT);
        if (worn(player.getId(), Accessories.SPEEDSTER)) arm(null, stack, collector, arm, right, sleeve, light, Accessories.SPEEDSTER);
    }

    private static void arm(BendAttachments.Frame bends, PoseStack stack, SubmitNodeCollector collector, ModelPart arm, boolean right,
                            boolean sleeve, int light, int kind) {
        stack.pushPose();
        arm.translateAndRotate(stack);
        var cube = arm.getRandomCube(ARM_CUBE);
        boolean slim = cube.maxX - cube.minX < 3.5f;
        // Center on actual classic/slim arm; reserve clearance for the optional skin sleeve.
        double radius = (slim ? .09375 : .125) + (sleeve ? .015625 : 0) + .004;
        double depth = .125 + (sleeve ? .015625 : 0) + .004;
        double front = -depth;
        double center=(right ? -1 : 1) * (slim ? .03125 : .0625);
        var deform=BendAttachments.mapping(bends,arm,new Vec3(center,0,0));
        stack.translate(center, 0, 0);
        collector.submitCustomGeometry(stack, kind == Accessories.MARK ? ACCESSORY_MARKING : ACCESSORY_SOLID, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0, light).deform(deform);
            if (kind == Accessories.PENDANT) {
                band(out, .49, .013, radius+.006, depth+.006, SILVER);
                strip(out, new Vec3(0, .48, front-.012), new Vec3(0, .63, front-.012), .019, REISHI);
                strip(out, new Vec3(-.06, .56, front-.012), new Vec3(.06, .56, front-.012), .017, REISHI);
            } else if (kind == Accessories.SPEEDSTER) {
                double x = right ? -.054 : .054;
                strip(out, new Vec3(x - .039, .596, front - .009), new Vec3(x + .039, .596, front - .009), .021, 0xffd49d3f);
                strip(out, new Vec3(x - .019, .596, front - .013), new Vec3(x + .019, .596, front - .013), .021, 0xfffce28e);
                strip(out, new Vec3(x - .010, .589, front - .016), new Vec3(x + .014, .603, front - .016), .010, 0xffeaffac);
            } else if (kind == Accessories.GALE_BRACER) {
                band(out,.38,.078,radius+.009,depth+.012,0xff30454c);
                band(out,.307,.009,radius+.012,depth+.016,0xff83cdbc);
                band(out,.453,.009,radius+.012,depth+.016,0xff83cdbc);
                box(out,-.042,.346,front-.042,.042,.414,front-.013,0xff8fdfc9);
                line(out,front-.046,-.027,.39,0,.364,.007,0xffe0fff2);
                line(out,front-.046,0,.364,.027,.39,.007,0xffe0fff2);
            } else if (kind == Accessories.PUPPET_RING) {
                double x = right ? .05 : -.05;
                box(out,x-.036,.568,front-.035,x+.036,.594,front-.002,SILVER);
                box(out,x-.016,.562,front-.052,x+.016,.600,front-.032,0xffb59be3);
            } else if (kind == Accessories.IRON_ARMLET) {
                band(out,.155,.057,radius+.018,depth+.018,0xff515b65);
                band(out,.100,.010,radius+.022,depth+.022,0xffb3bec8);
                band(out,.210,.010,radius+.022,depth+.022,0xff9ba7b4);
                box(out,-.037,.112,front-.042,.037,.198,front-.016,0xff31363e);
                box(out,-.021,.137,front-.049,.021,.173,front-.040,0xffc6a766);
            } else if (kind == Accessories.MARK) {
                // Two bold bicep bands and two narrow wrist bands, with shoulder circle.
                band(out,.183,.018,radius,depth,INK);
                band(out,.251,.018,radius,depth,INK);
                band(out,.511,.014,radius,depth,INK);
                band(out,.565,.014,radius,depth,INK);
                shoulderRing(out, right ? -radius-.001 : radius+.001, .061, 0, .077, .012, INK);
            }
        });
        if (kind == Accessories.PUPPET_RING) collector.submitCustomGeometry(stack, ACCESSORY_TRANSLUCENT, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0).deform(deform);
            double x = right ? .05 : -.05;
            for (int i=-1;i<=1;i++) line(out,front-.049,x,.58,x+i*.028,.63,.002,0x99d4c2ff);
        });
        stack.popPose();
    }

    private static void geometry(BendAttachments.Frame bends, PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light,
                                 java.util.function.Consumer<SpellSurfaces.Writer> render) {
        geometry(bends, stack, collector, part, ACCESSORY_SOLID, light, render);
    }
    private static void geometry(BendAttachments.Frame bends, PoseStack stack, SubmitNodeCollector collector, ModelPart part, RenderType material, int light,
                                 java.util.function.Consumer<SpellSurfaces.Writer> render) {
        var deform=BendAttachments.mapping(bends,part,Vec3.ZERO);
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, material,
                (pose, vertices) -> render.accept(new SpellSurfaces.Writer(pose, vertices, 0, light).deform(deform)));
        stack.popPose();
    }

    private static void markFace(SpellSurfaces.Writer out, double z) {
        // Disgraced Mark: paired pointed forehead hooks, central teardrop,
        // a tapered nose arch and angular jaw tracery. No horizontal eye bands.
        // forehead drop
        faceTriangle(out,z,0.00000,-0.46700,-0.00756,-0.46560,-0.01080,-0.46000);
        faceTriangle(out,z,0.00972,-0.44110,-0.01080,-0.45230,-0.00648,-0.44110);
        faceTriangle(out,z,-0.00648,-0.44110,0.00216,-0.43270,0.00972,-0.44110);
        faceTriangle(out,z,-0.01080,-0.45230,0.01512,-0.45300,0.01404,-0.46000);
        faceTriangle(out,z,-0.01080,-0.46000,0.00972,-0.46490,0.00000,-0.46700);
        faceTriangle(out,z,0.01404,-0.46000,-0.01080,-0.46000,-0.01080,-0.45230);
        faceTriangle(out,z,-0.01080,-0.45230,0.00972,-0.44110,0.01512,-0.45300);
        faceTriangle(out,z,0.00972,-0.46490,-0.01080,-0.46000,0.01404,-0.46000);
        // left forehead hook
        faceTriangle(out,z,-0.04320,-0.44810,-0.04104,-0.46350,-0.05184,-0.44670);
        faceTriangle(out,z,-0.04968,-0.39910,-0.06804,-0.40820,-0.06156,-0.39350);
        faceTriangle(out,z,-0.06804,-0.40820,-0.07128,-0.38440,-0.06156,-0.39350);
        faceTriangle(out,z,-0.01944,-0.37740,-0.03456,-0.38790,-0.02916,-0.37390);
        faceTriangle(out,z,-0.02916,-0.37390,-0.01620,-0.35920,-0.01944,-0.37740);
        faceTriangle(out,z,-0.03996,-0.41940,-0.02268,-0.41870,-0.03240,-0.42500);
        faceTriangle(out,z,-0.02268,-0.41870,-0.02916,-0.43900,-0.03240,-0.42500);
        faceTriangle(out,z,-0.04104,-0.46350,-0.03672,-0.46140,-0.02916,-0.47400);
        faceTriangle(out,z,-0.06804,-0.40820,-0.05292,-0.41520,-0.06156,-0.42710);
        faceTriangle(out,z,-0.02052,-0.39910,-0.03456,-0.38790,-0.01944,-0.37740);
        faceTriangle(out,z,-0.02268,-0.41870,-0.03780,-0.40120,-0.02052,-0.39910);
        faceTriangle(out,z,-0.04104,-0.46350,-0.04320,-0.44810,-0.03672,-0.46140);
        faceTriangle(out,z,-0.03456,-0.38790,-0.02052,-0.39910,-0.03780,-0.40120);
        faceTriangle(out,z,-0.04968,-0.42990,-0.04320,-0.44810,-0.05184,-0.44670);
        faceTriangle(out,z,-0.02268,-0.41870,-0.03996,-0.41940,-0.03780,-0.40120);
        faceTriangle(out,z,-0.06156,-0.42710,-0.04968,-0.42990,-0.05184,-0.44670);
        faceTriangle(out,z,-0.05292,-0.41520,-0.03780,-0.40120,-0.03996,-0.41940);
        faceTriangle(out,z,-0.04968,-0.42990,-0.06156,-0.42710,-0.05292,-0.41520);
        faceTriangle(out,z,-0.03780,-0.40120,-0.05292,-0.41520,-0.04968,-0.39910);
        faceTriangle(out,z,-0.06804,-0.40820,-0.04968,-0.39910,-0.05292,-0.41520);
        // right forehead hook
        faceTriangle(out,z,0.03240,-0.42500,0.02916,-0.43900,0.02268,-0.41870);
        faceTriangle(out,z,0.03456,-0.38790,0.01944,-0.37740,0.02916,-0.37390);
        faceTriangle(out,z,0.01944,-0.37740,0.01620,-0.35920,0.02916,-0.37390);
        faceTriangle(out,z,0.02052,-0.39910,0.03780,-0.40120,0.02268,-0.41870);
        faceTriangle(out,z,0.06156,-0.39350,0.07128,-0.38440,0.06804,-0.40820);
        faceTriangle(out,z,0.04104,-0.46350,0.04320,-0.44810,0.05184,-0.44670);
        faceTriangle(out,z,0.03672,-0.46140,0.04104,-0.46350,0.02916,-0.47400);
        faceTriangle(out,z,0.03996,-0.41940,0.03240,-0.42500,0.02268,-0.41870);
        faceTriangle(out,z,0.01944,-0.37740,0.03456,-0.38790,0.02052,-0.39910);
        faceTriangle(out,z,0.04968,-0.39910,0.06156,-0.39350,0.06804,-0.40820);
        faceTriangle(out,z,0.04320,-0.44810,0.04104,-0.46350,0.03672,-0.46140);
        faceTriangle(out,z,0.03780,-0.40120,0.03996,-0.41940,0.02268,-0.41870);
        faceTriangle(out,z,0.03780,-0.40120,0.02052,-0.39910,0.03456,-0.38790);
        faceTriangle(out,z,0.05292,-0.41520,0.04968,-0.39910,0.06804,-0.40820);
        faceTriangle(out,z,0.04968,-0.42990,0.05184,-0.44670,0.04320,-0.44810);
        faceTriangle(out,z,0.03996,-0.41940,0.03780,-0.40120,0.05292,-0.41520);
        faceTriangle(out,z,0.05184,-0.44670,0.04968,-0.42990,0.06156,-0.42710);
        faceTriangle(out,z,0.04968,-0.39910,0.05292,-0.41520,0.03780,-0.40120);
        faceTriangle(out,z,0.05292,-0.41520,0.06156,-0.42710,0.04968,-0.42990);
        faceTriangle(out,z,0.06156,-0.42710,0.05292,-0.41520,0.06804,-0.40820);
        // nose arch
        faceTriangle(out,z,-0.03696,-0.25000,-0.04620,-0.23950,-0.03192,-0.24370);
        faceTriangle(out,z,-0.02856,-0.25980,-0.02184,-0.25070,-0.01344,-0.26050);
        faceTriangle(out,z,0.04956,-0.24790,0.03780,-0.24440,0.05124,-0.24160);
        faceTriangle(out,z,0.06048,-0.24370,0.05124,-0.24160,0.07056,-0.23880);
        faceTriangle(out,z,0.05124,-0.24160,0.06048,-0.24370,0.04956,-0.24790);
        faceTriangle(out,z,0.01008,-0.27800,0.01092,-0.26680,0.02016,-0.27380);
        faceTriangle(out,z,0.00336,-0.26890,0.01008,-0.27800,0.00084,-0.27870);
        faceTriangle(out,z,-0.00420,-0.26680,-0.00840,-0.27660,-0.01932,-0.26960);
        faceTriangle(out,z,-0.02184,-0.25070,-0.03696,-0.25000,-0.03192,-0.24370);
        faceTriangle(out,z,-0.04620,-0.23950,-0.04872,-0.24370,-0.06216,-0.23810);
        faceTriangle(out,z,0.03780,-0.25420,0.03780,-0.24440,0.04956,-0.24790);
        faceTriangle(out,z,0.01932,-0.25980,0.02016,-0.27380,0.01092,-0.26680);
        faceTriangle(out,z,-0.01344,-0.26050,-0.01932,-0.26960,-0.02856,-0.25980);
        faceTriangle(out,z,-0.04620,-0.23950,-0.03696,-0.25000,-0.04872,-0.24370);
        faceTriangle(out,z,0.03780,-0.24440,0.03780,-0.25420,0.02772,-0.25070);
        faceTriangle(out,z,-0.03696,-0.25000,-0.02184,-0.25070,-0.02856,-0.25980);
        faceTriangle(out,z,0.02940,-0.26470,0.02772,-0.25070,0.03780,-0.25420);
        faceTriangle(out,z,-0.01932,-0.26960,-0.01344,-0.26050,-0.00420,-0.26680);
        faceTriangle(out,z,0.02772,-0.25070,0.02940,-0.26470,0.01932,-0.25980);
        faceTriangle(out,z,0.00336,-0.26890,-0.00840,-0.27660,-0.00420,-0.26680);
        faceTriangle(out,z,0.02016,-0.27380,0.01932,-0.25980,0.02940,-0.26470);
        faceTriangle(out,z,-0.00840,-0.27660,0.00336,-0.26890,0.00084,-0.27870);
        faceTriangle(out,z,0.01008,-0.27800,0.00336,-0.26890,0.01092,-0.26680);
        // left outer cheek and jaw
        faceTriangle(out,z,-0.21504,-0.25210,-0.22428,-0.25140,-0.21504,-0.23950);
        faceTriangle(out,z,-0.21084,-0.22830,-0.22176,-0.22620,-0.21840,-0.21220);
        faceTriangle(out,z,-0.19320,-0.17510,-0.20916,-0.18420,-0.19824,-0.15340);
        faceTriangle(out,z,-0.15036,-0.11210,-0.18648,-0.12400,-0.15708,-0.10090);
        faceTriangle(out,z,-0.07308,-0.05610,-0.11592,-0.06870,-0.07476,-0.04280);
        faceTriangle(out,z,-0.05292,-0.04910,-0.02772,-0.02390,-0.05460,-0.06940);
        faceTriangle(out,z,-0.21840,-0.21220,-0.20160,-0.20100,-0.21084,-0.22830);
        faceTriangle(out,z,-0.21504,-0.23950,-0.20412,-0.23740,-0.20664,-0.24440);
        faceTriangle(out,z,-0.21840,-0.26400,-0.21000,-0.26330,-0.21504,-0.27450);
        faceTriangle(out,z,-0.21504,-0.27450,-0.22512,-0.28290,-0.21840,-0.26400);
        faceTriangle(out,z,-0.20160,-0.20100,-0.21840,-0.21220,-0.20916,-0.18420);
        faceTriangle(out,z,-0.11508,-0.08480,-0.15708,-0.10090,-0.11592,-0.06870);
        faceTriangle(out,z,-0.06216,-0.05190,-0.05292,-0.04910,-0.05460,-0.06940);
        faceTriangle(out,z,-0.21504,-0.23950,-0.20664,-0.24440,-0.21504,-0.25210);
        faceTriangle(out,z,-0.21000,-0.26330,-0.21840,-0.26400,-0.21504,-0.25210);
        faceTriangle(out,z,-0.22176,-0.22620,-0.21084,-0.22830,-0.21504,-0.23950);
        faceTriangle(out,z,-0.07308,-0.05610,-0.06216,-0.05190,-0.05460,-0.06940);
        faceTriangle(out,z,-0.22428,-0.25140,-0.21504,-0.25210,-0.21840,-0.26400);
        faceTriangle(out,z,-0.06216,-0.05190,-0.07308,-0.05610,-0.07476,-0.04280);
        faceTriangle(out,z,-0.20412,-0.23740,-0.21504,-0.23950,-0.21084,-0.22830);
        faceTriangle(out,z,-0.11592,-0.06870,-0.07308,-0.05610,-0.11508,-0.08480);
        faceTriangle(out,z,-0.20916,-0.18420,-0.19320,-0.17510,-0.20160,-0.20100);
        faceTriangle(out,z,-0.15708,-0.10090,-0.11508,-0.08480,-0.15036,-0.11210);
        faceTriangle(out,z,-0.17724,-0.13520,-0.19320,-0.17510,-0.19824,-0.15340);
        faceTriangle(out,z,-0.18648,-0.12400,-0.15036,-0.11210,-0.17724,-0.13520);
        faceTriangle(out,z,-0.18648,-0.12400,-0.17724,-0.13520,-0.19824,-0.15340);
        // left upper fork
        faceTriangle(out,z,-0.19908,-0.25420,-0.20664,-0.25910,-0.20412,-0.24720);
        faceTriangle(out,z,-0.18816,-0.24370,-0.16884,-0.23740,-0.17556,-0.24370);
        faceTriangle(out,z,-0.20412,-0.24720,-0.18900,-0.25000,-0.19908,-0.25420);
        faceTriangle(out,z,-0.20664,-0.25910,-0.19992,-0.27170,-0.20748,-0.28150);
        faceTriangle(out,z,-0.18900,-0.25000,-0.18816,-0.24370,-0.17556,-0.24370);
        faceTriangle(out,z,-0.19992,-0.27170,-0.20664,-0.25910,-0.19908,-0.25420);
        faceTriangle(out,z,-0.18816,-0.24370,-0.18900,-0.25000,-0.20412,-0.24720);
        // left lower fork
        faceTriangle(out,z,-0.19824,-0.23250,-0.20916,-0.23040,-0.19992,-0.22270);
        faceTriangle(out,z,-0.18396,-0.22620,-0.16884,-0.21500,-0.17892,-0.22970);
        faceTriangle(out,z,-0.19068,-0.22760,-0.18984,-0.23600,-0.19824,-0.23250);
        faceTriangle(out,z,-0.20916,-0.23040,-0.19824,-0.23250,-0.21252,-0.24020);
        faceTriangle(out,z,-0.18984,-0.23600,-0.18396,-0.22620,-0.17892,-0.22970);
        faceTriangle(out,z,-0.19824,-0.23250,-0.19992,-0.22270,-0.19068,-0.22760);
        faceTriangle(out,z,-0.18396,-0.22620,-0.18984,-0.23600,-0.19068,-0.22760);
        // left chin spike
        faceTriangle(out,z,-0.02016,-0.05610,-0.02520,-0.03720,-0.01596,-0.02110);
        faceTriangle(out,z,-0.02520,-0.03720,-0.02016,-0.05610,-0.03444,-0.05890);
        // right outer cheek and jaw
        faceTriangle(out,z,0.21840,-0.26400,0.21504,-0.27450,0.21000,-0.26330);
        faceTriangle(out,z,0.21504,-0.23950,0.20412,-0.23740,0.21084,-0.22830);
        faceTriangle(out,z,0.17724,-0.13520,0.19824,-0.15340,0.19320,-0.17510);
        faceTriangle(out,z,0.05460,-0.06940,0.02772,-0.02390,0.05292,-0.04910);
        faceTriangle(out,z,0.07308,-0.05610,0.07476,-0.04280,0.11592,-0.06870);
        faceTriangle(out,z,0.15036,-0.11210,0.18648,-0.12400,0.17724,-0.13520);
        faceTriangle(out,z,0.22176,-0.22620,0.21084,-0.22830,0.21840,-0.21220);
        faceTriangle(out,z,0.21084,-0.22830,0.22176,-0.22620,0.21504,-0.23950);
        faceTriangle(out,z,0.21504,-0.25210,0.22428,-0.25140,0.21840,-0.26400);
        faceTriangle(out,z,0.21504,-0.27450,0.21840,-0.26400,0.22512,-0.28290);
        faceTriangle(out,z,0.20412,-0.23740,0.21504,-0.23950,0.20664,-0.24440);
        faceTriangle(out,z,0.06216,-0.05190,0.05460,-0.06940,0.05292,-0.04910);
        faceTriangle(out,z,0.07476,-0.04280,0.07308,-0.05610,0.06216,-0.05190);
        faceTriangle(out,z,0.20160,-0.20100,0.21840,-0.21220,0.21084,-0.22830);
        faceTriangle(out,z,0.21840,-0.26400,0.21000,-0.26330,0.21504,-0.25210);
        faceTriangle(out,z,0.05460,-0.06940,0.06216,-0.05190,0.07308,-0.05610);
        faceTriangle(out,z,0.21840,-0.21220,0.20160,-0.20100,0.20916,-0.18420);
        faceTriangle(out,z,0.22428,-0.25140,0.21504,-0.25210,0.21504,-0.23950);
        faceTriangle(out,z,0.11508,-0.08480,0.07308,-0.05610,0.11592,-0.06870);
        faceTriangle(out,z,0.20664,-0.24440,0.21504,-0.23950,0.21504,-0.25210);
        faceTriangle(out,z,0.15708,-0.10090,0.11508,-0.08480,0.11592,-0.06870);
        faceTriangle(out,z,0.19320,-0.17510,0.20916,-0.18420,0.20160,-0.20100);
        faceTriangle(out,z,0.11508,-0.08480,0.15708,-0.10090,0.15036,-0.11210);
        faceTriangle(out,z,0.20916,-0.18420,0.19320,-0.17510,0.19824,-0.15340);
        faceTriangle(out,z,0.18648,-0.12400,0.15036,-0.11210,0.15708,-0.10090);
        faceTriangle(out,z,0.19824,-0.15340,0.17724,-0.13520,0.18648,-0.12400);
        // right upper fork
        faceTriangle(out,z,0.20664,-0.25910,0.19992,-0.27170,0.19908,-0.25420);
        faceTriangle(out,z,0.18816,-0.24370,0.18900,-0.25000,0.17556,-0.24370);
        faceTriangle(out,z,0.17556,-0.24370,0.16884,-0.23740,0.18816,-0.24370);
        faceTriangle(out,z,0.19908,-0.25420,0.20412,-0.24720,0.20664,-0.25910);
        faceTriangle(out,z,0.19992,-0.27170,0.20664,-0.25910,0.20748,-0.28150);
        faceTriangle(out,z,0.20412,-0.24720,0.18900,-0.25000,0.18816,-0.24370);
        faceTriangle(out,z,0.18900,-0.25000,0.20412,-0.24720,0.19908,-0.25420);
        // right lower fork
        faceTriangle(out,z,0.18396,-0.22620,0.18984,-0.23600,0.17892,-0.22970);
        faceTriangle(out,z,0.17892,-0.22970,0.16884,-0.21500,0.18396,-0.22620);
        faceTriangle(out,z,0.19824,-0.23250,0.19992,-0.22270,0.20916,-0.23040);
        faceTriangle(out,z,0.20916,-0.23040,0.21252,-0.24020,0.19824,-0.23250);
        faceTriangle(out,z,0.19068,-0.22760,0.18984,-0.23600,0.18396,-0.22620);
        faceTriangle(out,z,0.19992,-0.22270,0.19824,-0.23250,0.19068,-0.22760);
        faceTriangle(out,z,0.18984,-0.23600,0.19068,-0.22760,0.19824,-0.23250);
        // right chin spike
        faceTriangle(out,z,0.02520,-0.03720,0.02016,-0.05610,0.01596,-0.02110);
        faceTriangle(out,z,0.02016,-0.05610,0.02520,-0.03720,0.03444,-0.05890);
    }

    private static void faceTriangle(SpellSurfaces.Writer out, double z, double ax, double ay,
                                     double bx, double by, double cx, double cy) {
        Vec3 a = new Vec3(ax, ay, z), b = new Vec3(bx, by, z), c = new Vec3(cx, cy, z);
        quad(out, a, b, c, c, 0xff09090b);
    }


    private static void markTorso(SpellSurfaces.Writer out, double z) {
        // Paired angular collar/pectoral hooks, segmented rather than joined across the chest.
        for (int side : new int[]{-1, 1}) {
            line(out,z,side*.102,.008,side*.102,.065,.021,INK);
            line(out,z,side*.109,.087,side*.142,.142,.025,INK);
            line(out,z,side*.153,.170,side*.185,.239,.027,INK);
            line(out,z,side*.185,.239,side*.121,.288,.027,INK);
            line(out,z,side*.121,.288,side*.074,.237,.025,INK);
            // Rear torso stripes mirror the separated upper back and tapered shoulder blade marks.
            double rear = -z;
            line(out,rear,side*.123,.008,side*.134,.098,.025,INK);
            line(out,rear,side*.145,.128,side*.162,.212,.027,INK);
            line(out,rear,side*.162,.212,side*.137,.288,.026,INK);
            line(out,rear,side*.137,.321,side*.084,.428,.020,INK);
            line(out,rear,side*.084,.428,side*.049,.490,.010,INK);
        }
    }

    private static void bead(SpellSurfaces.Writer out, Vec3 center, double radius, double height, int color) {
        int steps=6, sides=10;
        for(int i=0;i<steps;i++) {
            double a=-Math.PI/2+i*Math.PI/steps, b=-Math.PI/2+(i+1)*Math.PI/steps;
            for(int j=0;j<sides;j++) {
                double u=j*Math.PI*2/sides,v=(j+1)*Math.PI*2/sides;
                Vec3 p=center.add(radius*Math.cos(a)*Math.cos(u),height*Math.sin(a),radius*Math.cos(a)*Math.sin(u));
                Vec3 q=center.add(radius*Math.cos(a)*Math.cos(v),height*Math.sin(a),radius*Math.cos(a)*Math.sin(v));
                Vec3 r=center.add(radius*Math.cos(b)*Math.cos(v),height*Math.sin(b),radius*Math.cos(b)*Math.sin(v));
                Vec3 t=center.add(radius*Math.cos(b)*Math.cos(u),height*Math.sin(b),radius*Math.cos(b)*Math.sin(u));
                quad(out,t,r,q,p,color);
            }
        }
    }
    private static void ringXZ(SpellSurfaces.Writer out,double x,double y,double z,double r,double half,int color) {
        for(int i=0;i<12;i++) {
            double a=i*Math.PI/6,b=(i+1)*Math.PI/6;
            tapered(out,new Vec3(x+r*Math.cos(a),y,z+r*Math.sin(a)),
                    new Vec3(x+r*Math.cos(b),y,z+r*Math.sin(b)),half,half,color);
        }
    }

    private static void shoulderRing(SpellSurfaces.Writer out,double x,double y,double z,double r,double half,int color) {
        for(int i=0;i<16;i++) {
            double a=i*Math.PI/8,b=(i+1)*Math.PI/8;
            Vec3 p = new Vec3(x,y+Math.cos(a)*(r-half),z+Math.sin(a)*(r-half));
            Vec3 q = new Vec3(x,y+Math.cos(b)*(r-half),z+Math.sin(b)*(r-half));
            Vec3 r0 = new Vec3(x,y+Math.cos(b)*(r+half),z+Math.sin(b)*(r+half));
            Vec3 r1 = new Vec3(x,y+Math.cos(a)*(r+half),z+Math.sin(a)*(r+half));
            if (x < 0) quad(out,p,q,r0,r1,color);
            else quad(out,r1,r0,q,p,color);
        }
    }

    private static void sovereignHorn(SpellSurfaces.Writer out, double face) {
        // Head-local axes: +X = wearer's left, -Y = up, -Z = forward.
        // Anchor the horn on the left temple, above the ear, not the crown.
        // The face clearance also tracks the outer hat layer on the side.
        double side = -face;
        Vec3[] spine = {
                new Vec3(side - .020, -.300, face + .220), // embedded side root
                new Vec3(side + .077, -.373, face + .080), // outward angular shoulder
                new Vec3(side + .077, -.373, face - .205), // straight forward ridge
                new Vec3(side + .022, -.300, face - .395), // hard downward elbow
                new Vec3(.125, -.151, face - 1.020) // unchanged long forward tip
        };
        double[] widths = {.074, .087, .075, .048, .0015};
        double[] heights = {.075, .060, .057, .044, .0015};
        // Flat six-sided sections, with broad top/bottom facets and sharp edges.
        // Keeping these sections in the XY plane prevents any backward sweep.
        double[] sx = {-.65, .65, 1, .65, -.65, -1};
        double[] sy = {-1, -1, 0, 1, 1, 0};
        int[] colors = {0xfff2eadc, 0xffe1d8c9, 0xffc9c0b3,
                0xffb8afa4, 0xffd3cabd, 0xffe8dfd2};
        int sides = sx.length;
        Vec3[][] rings = new Vec3[spine.length][sides];
        for (int i = 0; i < spine.length; i++) {
            for (int j = 0; j < sides; j++) {
                rings[i][j] = spine[i].add(sx[j] * widths[i], sy[j] * heights[i], 0);
            }
        }
        // Connected surface: no overlapping segments or hidden internal caps.
        for (int i = 0; i < spine.length - 1; i++) {
            for (int j = 0; j < sides; j++) {
                int k = (j + 1) % sides;
                quad(out, rings[i][j], rings[i + 1][j],
                        rings[i + 1][k], rings[i][k], colors[j]);
            }
        }
        int tip = spine.length - 1;
        for (int j = 0; j < sides; j++) {
            int k = (j + 1) % sides;
            quad(out, spine[0], rings[0][j], rings[0][k], spine[0], 0xffd4cabe);
            quad(out, spine[tip], rings[tip][k], rings[tip][j], spine[tip], 0xffeee6d8);
        }
    }

    private static void hornMark(SpellSurfaces.Writer out,double z) {
        // Broad black stripes from the horn's root, around the left eye and down the cheek.
        // Keep the actual skin's eye visible; no transformation or eye texture replacement.
        line(out,z,.078,-.490,.080,-.337,.023,INK);
        line(out,z,.080,-.337,.057,-.292,.019,INK);
        line(out,z,.160,-.490,.170,-.330,.041,INK);
        line(out,z,.170,-.330,.209,-.273,.030,INK);
        line(out,z,.209,-.273,.199,-.175,.027,INK);
        line(out,z,.199,-.175,.154,-.073,.028,INK);
        line(out,z,.154,-.073,.154,-.027,.021,INK);
    }
    private static void line(SpellSurfaces.Writer out, double z, double x1, double y1, double x2, double y2, double width, int color) {
        Vec3 a = new Vec3(x1,y1,z), b = new Vec3(x2,y2,z);
        if (z <= 0) strip(out,a,b,width,color);
        else {
            Vec3 offset = b.subtract(a).cross(new Vec3(0,0,1)).normalize().scale(width);
            quad(out,a.add(offset),b.add(offset),b.subtract(offset),a.subtract(offset),color);
        }
    }
    // Surface-locked ink channels with an independent native parallax/emission pass.
    // Black markings remain the solid baseline; only the narrow inner current glows.
    private static void heianMarkMaterial(BendAttachments.Frame bends,PoseStack stack,SubmitNodeCollector collector,
                                          ModelPart part,java.util.function.Consumer<SpellSurfaces.Writer> render){
        var deform=BendAttachments.mapping(bends,part,Vec3.ZERO);
        stack.pushPose();part.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,PortalMaterials.HEIAN,
                (pose,vertices)->render.accept(new SpellSurfaces.Writer(pose,vertices,0).deform(deform)));
        if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(collector,stack,PortalMaterials.heianEmission(),
                    (pose,vertices)->render.accept(new SpellSurfaces.Writer(pose,vertices,0).deform(deform)));
        stack.popPose();
    }
    private static void current(SpellSurfaces.Writer out,double z,double x1,double y1,double x2,double y2,double width,float alpha){
        Vec3 a=new Vec3(x1,y1,z),b=new Vec3(x2,y2,z);
        Vec3 w=b.subtract(a).cross(new Vec3(0,0,1)).normalize().scale(width);
        int color=(Math.round(255*Math.clamp(alpha,0,1))<<24)|0xff5265;
        if(z<0){
            out.vertex(a.subtract(w),color,0,0);out.vertex(b.subtract(w),color,0,1);
            out.vertex(b.add(w),color,1,1);out.vertex(a.add(w),color,1,0);
        }else{
            out.vertex(a.add(w),color,0,0);out.vertex(b.add(w),color,0,1);
            out.vertex(b.subtract(w),color,1,1);out.vertex(a.subtract(w),color,1,0);
        }
    }
    private static void heianFaceCurrent(SpellSurfaces.Writer out,double z,float alpha){
        current(out,z-.036,.095,-.345,.195,-.363,.0035,alpha);
        current(out,z-.036,.145,-.265,.218,-.278,.003,alpha);
    }
    private static void heianTorsoCurrent(SpellSurfaces.Writer out,double z,float alpha){
        for(int s:new int[]{-1,1}){
            current(out,z-.003,s*.102,.008,s*.102,.065,.006,alpha);
            current(out,z-.003,s*.109,.087,s*.142,.142,.007,alpha);
            current(out,z-.003,s*.153,.170,s*.185,.239,.008,alpha);
            current(out,z-.003,s*.185,.239,s*.121,.288,.008,alpha);
            current(out,-z+.003,s*.123,.008,s*.134,.098,.007,alpha);
            current(out,-z+.003,s*.145,.128,s*.162,.212,.007,alpha);
            current(out,-z+.003,s*.137,.321,s*.084,.428,.006,alpha);
        }
        current(out,z-.008,-.145,.425,0,.466,.004,alpha);
        current(out,z-.008,0,.466,.145,.425,.004,alpha);
    }
    private static void heianFace(SpellSurfaces.Writer out,double z){
        markFace(out,z-.003);
        // A stepped asymmetric plate, contained within the native head bounds.
        // Leave the ordinary eye and central nose/mouth readable.
        box(out,.104,-.444,z-.019,.220,-.365,z-.002,0xffaa7971);
        box(out,.074,-.365,z-.027,.231,-.278,z-.002,0xffbd8c7e);
        box(out,.122,-.278,z-.023,.231,-.191,z-.002,0xffb18175);
        box(out,.178,-.191,z-.015,.230,-.165,z-.002,0xffaa7971);
        box(out,.085,-.331,z-.032,.205,-.291,z-.027,0xff28191f);
        box(out,.135,-.248,z-.032,.213,-.213,z-.027,0xff28191f);
        line(out,z-.034,.095,-.345,.195,-.363,.008,INK);
        line(out,z-.034,.145,-.265,.218,-.278,.007,INK);
    }
    private static void heianTorso(SpellSurfaces.Writer out,double z){
        // Stylized closed abdominal mouth marking, not a floating face plate.
        line(out,z-.005,-.145,.425,0,.466,.012,INK);
        line(out,z-.005,0,.466,.145,.425,.012,INK);
        line(out,z-.005,-.145,.425,0,.407,.010,INK);
        line(out,z-.005,0,.407,.145,.425,.010,INK);
    }
    private static final int HEIAN_SKIN=0xffbd9784;
    record HeianArm(Vec3 shoulder,Vec3 elbow,Vec3 hand,double half){}
    static HeianArm upperArm(ModelPart arm,boolean firstPerson){
        var cube=arm.getRandomCube(ARM_CUBE);
        double x=(cube.minX+cube.maxX)/32d,z=(cube.minZ+cube.maxZ)/32d;
        double start=cube.minY/16d,end=cube.maxY/16d,half=(cube.maxX-cube.minX)/32d;
        Vec3 shoulder=new Vec3(x,start,z),hand=new Vec3(x,end,z);
        double side=arm.x<0?-1:1;
        Vec3 elbow=shoulder.lerp(hand,.51).add(side*(firstPerson?.06:.14),0,firstPerson?.05:.085);
        return new HeianArm(shoulder,elbow,hand,half);
    }
    private static void heianNativeArm(BendAttachments.Frame bends,PoseStack stack,SubmitNodeCollector collector,ModelPart arm,int light){
        HeianArm a=upperArm(arm,bends==null);
        geometry(bends,stack,collector,arm,light,out->drawHeianArm(out,a));
    }
    private static void duplicateSkinArm(PoseStack stack,SubmitNodeCollector collector,int light,AbstractClientPlayer wearer,HeianArm arm,boolean right,boolean slim,boolean sleeve){
        var skin=RenderTypes.entityCutout(wearer.getSkin().body().texturePath());
        collector.submitCustomGeometry(stack,skin,(pose,vertices)->{
            skinSegment(pose,vertices,light,arm.shoulder(),arm.elbow(),arm.half(),right,slim,false,0,0.5);
            skinSegment(pose,vertices,light,arm.elbow(),arm.hand(),arm.half(),right,slim,false,0.5,1);
        });
        if(sleeve){
            var outer=RenderTypes.entityTranslucent(wearer.getSkin().body().texturePath());
            collector.submitCustomGeometry(stack,outer,(pose,vertices)->{
                skinSegment(pose,vertices,light,arm.shoulder(),arm.elbow(),arm.half()+.015625,right,slim,true,0,0.5);
                skinSegment(pose,vertices,light,arm.elbow(),arm.hand(),arm.half()+.015625,right,slim,true,0.5,1);
            });
        }
    }
    private static void skinSegment(PoseStack.Pose pose,com.mojang.blaze3d.vertex.VertexConsumer out,int light,Vec3 a,Vec3 b,double half,boolean right,boolean slim,boolean outer,double t0,double t1){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 x=new Vec3(1,0,0).subtract(axis.scale(axis.x)).normalize();if(x.lengthSqr()<.001)x=new Vec3(0,0,1);
        Vec3 z=x.cross(axis).normalize();
        double depth=half*(slim?4.0/3.0:1);
        Vec3[] q={x.scale(-half).add(z.scale(-depth)),x.scale(half).add(z.scale(-depth)),x.scale(half).add(z.scale(depth)),x.scale(-half).add(z.scale(depth))};
        int w=slim?3:4,u=right?40:outer?48:32,v=right?(outer?32:16):48;
        int[] us={u+4,u+4+w,u+8+w,u},ws={w,4,w,4};
        for(int i=0;i<4;i++){
            int j=(i+1)%4;Vec3 n=q[i].add(q[j]).normalize();
            float U=us[i]/64f,V=(us[i]+ws[i])/64f,y=(float)((v+4+12*t0)/64),Y=(float)((v+4+12*t1)/64);
            skinVertex(pose,out,a.add(q[i]),U,y,n,light);skinVertex(pose,out,b.add(q[i]),U,Y,n,light);
            skinVertex(pose,out,b.add(q[j]),V,Y,n,light);skinVertex(pose,out,a.add(q[j]),V,y,n,light);
        }
        for(int end=0;end<2;end++){
            if(end==0&&t0>0||end==1&&t1<1)continue;
            Vec3 center=end==0?a:b,n=axis.scale(end==0?-1:1);
            int[] order=end==0?new int[]{0,1,2,3}:new int[]{3,2,1,0};
            for(int i:order)skinVertex(pose,out,center.add(q[i]),(u+4+end*w+(i==1||i==2?w:0))/64f,(v+(i>=2?4:0))/64f,n,light);
        }
    }
    private static void skinVertex(PoseStack.Pose pose,com.mojang.blaze3d.vertex.VertexConsumer out,Vec3 p,float u,float v,Vec3 n,int light){
        out.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setColor(0xffffffff).setUv(u,v).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }
    private static void drawHeianArm(SpellSurfaces.Writer out,HeianArm a){
        Vec3 s=a.shoulder(),e=a.elbow(),h=a.hand();double w=a.half();
        Vec3 upper=e.subtract(s).normalize(),lower=h.subtract(e).normalize();
        limbBox(out,s,e.add(upper.scale(.028)),w,w,HEIAN_SKIN);
        limbBox(out,e.subtract(lower.scale(.045)),h,w*.94,w*.96,HEIAN_SKIN);
        box(out,e.x-w*.82,e.y-w*.82,e.z-w*.82,e.x+w*.82,e.y+w*.82,e.z+w*.82,HEIAN_SKIN);
        limbBox(out,s.lerp(e,.34),s.lerp(e,.49),w+.004,w+.004,0xff28141d);
        limbBox(out,e.lerp(h,.67),e.lerp(h,.80),w*.98,w,0xff28141d);
    }
    private static java.util.List<HeianArm> heianArms(float age,float reveal,float phase,boolean chant,boolean slash,boolean domain,float guard,float rightSwing,float leftSwing,boolean slim,int action,float actionWeight){
        var result=new java.util.ArrayList<HeianArm>();
        if(reveal<.02)return result;
        for(int sign:new int[]{-1,1}){
            double sway=Math.sin(age*.13+sign*1.6)*.018;
            double strike=Math.clamp(-(sign<0?rightSwing:leftSwing),0,1.1);
            Vec3 shoulder=new Vec3(sign*.235,.39,.025);
            Vec3 restElbow=new Vec3(sign*.19,.23,-.055);
            Vec3 elbowDirection=restElbow;
            if(phase<2){double open=Math.clamp((phase-.42)/.48,0,1);elbowDirection=restElbow.lerp(new Vec3(sign*.24,.16,-.12),Math.sin(open*Math.PI));}
            Vec3 goal=domain?new Vec3(sign*.43,.66,-.36):chant?new Vec3(sign*.34,.57,-.42):
                slash?new Vec3(sign*.64,.69,-.24):guard>.4?new Vec3(sign*.27,.66,-.29):
                new Vec3(sign*.40,.62,-.40+sway-.045*strike);
            if(action==5){goal=goal.lerp(new Vec3(sign*.16,.56,-.53),actionWeight);elbowDirection=elbowDirection.lerp(new Vec3(sign*.18,.13,-.20),actionWeight);}
            else if(action>=1&&action<=4&&!domain&&!slash){
                boolean acting=action==4?(!chant&&guard<=.4||sign<0):action==1&&sign<0||action==2&&sign>0||action==3&&sign<0;
                if(acting){
                    Vec3 swingGoal=action==3?new Vec3(sign*.12,.57,-.66):action==4?new Vec3(sign*.44,.45,-.67):new Vec3(sign*.31,.52,-.69);
                    Vec3 swingElbow=action==3?new Vec3(sign*.08,.17,-.24):action==4?new Vec3(sign*.23,.10,-.19):new Vec3(sign*.14,.14,-.24);
                    goal=goal.lerp(swingGoal,actionWeight);elbowDirection=elbowDirection.lerp(swingElbow,actionWeight);
                }
            }
            if(guard>.4&&(chant||slash||domain||action==5)&&action==0)goal=goal.lerp(new Vec3(sign*.27,.66,-.29),guard*.35);
            Vec3 elbow=shoulder.add(elbowDirection.normalize().scale(restElbow.length()*reveal));
            Vec3 direction=goal.subtract(elbow).normalize();
            Vec3 hand=elbow.add(direction.scale(.31*reveal));
            result.add(new HeianArm(shoulder,elbow,hand,(slim?.094:.112)*reveal));
        }
        return result;
    }
    private static void limbBox(SpellSurfaces.Writer out,Vec3 a,Vec3 b,double w,double h,int color){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 u=axis.cross(new Vec3(0,0,1)).normalize();if(u.lengthSqr()<.001)u=axis.cross(new Vec3(1,0,0)).normalize();
        Vec3 v=axis.cross(u).normalize();u=u.scale(w);v=v.scale(h);
        Vec3[] q={u.add(v),u.subtract(v),u.scale(-1).subtract(v),v.subtract(u)};
        for(int i=0;i<4;i++){int k=(i+1)%4;quad(out,a.add(q[k]),a.add(q[i]),b.add(q[i]),b.add(q[k]),color);}
        quad(out,a.add(q[0]),a.add(q[1]),a.add(q[2]),a.add(q[3]),color);
        quad(out,b.add(q[3]),b.add(q[2]),b.add(q[1]),b.add(q[0]),color);
    }
    private static void box(SpellSurfaces.Writer out,double x,double y,double z,double X,double Y,double Z,int color) {
        Vec3 a=new Vec3(x,y,z),b=new Vec3(X,y,z),c=new Vec3(X,Y,z),d=new Vec3(x,Y,z);
        Vec3 e=new Vec3(x,y,Z),f=new Vec3(X,y,Z),g=new Vec3(X,Y,Z),h=new Vec3(x,Y,Z);
        quad(out,d,c,b,a,color); quad(out,g,h,e,f,color); quad(out,h,d,a,e,color);
        quad(out,c,g,f,b,color); quad(out,a,b,f,e,color); quad(out,h,g,c,d,color);
    }
    private static void ringXY(SpellSurfaces.Writer out,double x,double y,double z,double r,double half,int color,int sides) {
        for(int i=0;i<sides;i++) {
            double a=i*Math.PI*2/sides,b=(i+1)*Math.PI*2/sides;
            quad(out,new Vec3(x+Math.cos(a)*(r-half),y+Math.sin(a)*(r-half),z),
                    new Vec3(x+Math.cos(b)*(r-half),y+Math.sin(b)*(r-half),z),
                    new Vec3(x+Math.cos(b)*(r+half),y+Math.sin(b)*(r+half),z),
                    new Vec3(x+Math.cos(a)*(r+half),y+Math.sin(a)*(r+half),z),color);
        }
    }
    private static void haloArc(SpellSurfaces.Writer out,double start,double end,double y,double radius,double half,int color) {
        for(int i=0;i<12;i++) {
            double a=start+(end-start)*i/12,b=start+(end-start)*(i+1)/12;
            tapered(out,new Vec3(Math.cos(a)*radius,y,Math.sin(a)*radius),
                    new Vec3(Math.cos(b)*radius,y,Math.sin(b)*radius),half,half,color);
        }
    }
    private static void tapered(SpellSurfaces.Writer out,Vec3 from,Vec3 to,double r1,double r2,int color) {
        Vec3 axis=to.subtract(from).normalize();
        Vec3 u=axis.cross(Math.abs(axis.y)>.90?new Vec3(1,0,0):new Vec3(0,1,0)).normalize();
        Vec3 v=axis.cross(u).normalize();
        for(int i=0;i<8;i++) {
            double a=i*Math.PI/4,b=(i+1)*Math.PI/4;
            Vec3 p=u.scale(Math.cos(a)).add(v.scale(Math.sin(a))),q=u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
            quad(out,from.add(p.scale(r1)),from.add(q.scale(r1)),to.add(q.scale(r2)),to.add(p.scale(r2)),color);
            // Degenerate quads close the ends without introducing a new primitive type.
            quad(out,from,from.add(q.scale(r1)),from.add(p.scale(r1)),from,color);
            quad(out,to,to.add(p.scale(r2)),to.add(q.scale(r2)),to,color);
        }
    }
    private static void band(SpellSurfaces.Writer out, double y, double half, double w, double d, int color) {
        Vec3[] corners = {new Vec3(-w, y, -d), new Vec3(w, y, -d),
                new Vec3(w, y, d), new Vec3(-w, y, d)};
        for (int i = 0; i < corners.length; i++) {
            Vec3 a = corners[i], b = corners[(i + 1) % corners.length];
            quad(out, a.add(0, half, 0), b.add(0, half, 0), b.add(0, -half, 0), a.add(0, -half, 0), color);
        }
    }

    private static void strip(SpellSurfaces.Writer out, Vec3 a, Vec3 b, double width, int color) {
        Vec3 offset = b.subtract(a).cross(new Vec3(0, 0, 1)).normalize().scale(width);
        quad(out, a.subtract(offset), b.subtract(offset), b.add(offset), a.add(offset), color);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        out.vertex(a, color);
        out.vertex(b, color);
        out.vertex(c, color);
        out.vertex(d, color);
    }
}
