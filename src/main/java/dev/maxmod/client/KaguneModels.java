package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.KaguneForm;
import dev.maxmod.client.veilfx.VeilFxBloom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class KaguneModels {
    private KaguneModels() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, int light, PlayerModel model,
                       AvatarRenderState player, MagicClient.TendrilPose form, boolean active,
                       MagicClient.DirectionalDodge dodge, KaguneProfiles.Profile profile) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        float tick = (KagunePreviewScreen.textureClock(level.getGameTime()) % 24_000 + player.partialTick)
                * dev.maxmod.BloodVitality.animationSpeed();
        float motionAge = level.getGameTime() - form.motionAt() + player.partialTick;
        float formation = active ? level.getGameTime() - form.stageAt() + player.partialTick
                : 12 - (form.until() - level.getGameTime() - player.partialTick);
        float assembly = active ? KaguneMotion.ease((formation + 5) / 16) : 1 - KaguneMotion.ease(formation / 12);
        if (assembly < .015f) return;
        double guard = form.guardBlend(level.getGameTime(), player.partialTick);
        int refinement=form.shape().refined()?MagicClient.kaguneResource(player.id):0;
        double hit = pulse(motionAge, switch (form.motion()) {
            case STRIKE -> 8;
            case BARRAGE, SWIPE, SLAM, PIERCER, PILLAR -> 15;
            default -> 0;
        });
        double spring = dodge == null
                ? form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.JUMP||form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.POUNCE
                    ? pulse(motionAge,13) : 0
                : pulse(dodge.progress(),1);
        double reach = Math.clamp(form.reach(), 1.5, 10);

        boolean left = player.mainArm == HumanoidArm.LEFT;
        ModelPart arm = left ? model.leftArm : model.rightArm;
        if(form.shape().dragon()&&form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.REFINE_MORPH&&motionAge>=0&&motionAge<18){
            dragonMorph(stack,collector,light,model,arm,left,form.shape()==KaguneForm.DRAGON_BLADE,motionAge,tick,profile);
            return;
        }
        Vec3[][] limbs = switch (form.shape()) {
            case DRAGON_BLADE -> new Vec3[][]{backToArm(model.body, arm, left)};
            case DRAGON_GUARD -> new Vec3[6][];
            default -> new Vec3[1][];
        };
        float[] growths = new float[limbs.length];
        for (int i = 0; i < limbs.length; i++) {
            int side = i % 2 == 0 ? -1 : 1;
            if (form.shape() == KaguneForm.DRAGON_GUARD) {
                // M1 sweeps the complete six-blade fan. Individually timed ranged shots remain separate.
                double individual = 0;
                if (form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.SWIPE)
                    individual = KaguneMotion.strikePulse(motionAge, 16f);
                else if (form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.BARRAGE)
                    individual = KaguneMotion.strikePulse(KaguneMotion.staggerAge(motionAge, i, form.limb(), 6, 7f), 7f);
                else if (form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.PIERCER)
                    individual = form.limb()==-2?KaguneMotion.strikePulse(motionAge-i*.65f,14):i == Math.floorMod(form.limb(), 6) ? KaguneMotion.strikePulse(motionAge, 12f) : 0;
                limbs[i] = swordFan(side, i / 2, tick, guard, individual, reach, spring, dodge);
                if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.SWIPE&&motionAge>=0&&motionAge<16){
                    int step=Math.floorMod(form.limb(),3),rank=i/2;
                    float age=motionAge-rank*.65f;
                    Vec3[] swept=sweepPath(limbs[i][0],side,step,age,Math.min(3.6,reach*.8)-rank*.24,true,rank);
                    double weight=KaguneMotion.sweepWeight(age);
                    for(int j=1;j<6;j++)limbs[i][j]=limbs[i][j].lerp(swept[j],weight);
                }
                if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.BLADE_SHOT&&form.limb()==i&&motionAge<7){
                    Vec3 muzzle=dev.maxmod.KaguneAnchors.bladeMuzzle(i);
                    limbs[i][4]=muzzle.add(0,0,.32);limbs[i][5]=muzzle;
                }
            } else if (form.shape() == KaguneForm.REFINED_CLAW) {
                limbs[i] = clawArm(left ? 1 : -1, tick, guard, hit, reach, spring, dodge,
                        form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.SLAM || form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.JUMP ? motionAge : -1,
                        form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.JUMP);
                if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.SWIPE&&motionAge>=0&&motionAge<16){
                    int step=Math.floorMod(form.limb(),3),hand=left?1:-1;
                    Vec3[] swept=sweepPath(limbs[i][0],hand,step,motionAge,Math.min(2.25,reach*.62),false,0);
                    for(int j=1;j<6;j++)limbs[i][j]=limbs[i][j].lerp(swept[j],KaguneMotion.sweepWeight(motionAge));
                }
                if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.CLAW_COMBO&&motionAge>=0&&motionAge<13){
                    int phase=form.limb()==3?2:Math.floorMod(form.limb(),2),hand=left?1:-1;
                    float swingAge=Math.min(9,motionAge*9/7);
                    Vec3[] swept=sweepPath(limbs[i][0],hand,phase,swingAge,Math.min(2.40,reach*.62),false,0);
                    // Carry the extension across the next beat; only recover if no new packet arrives.
                    double w=(phase==0?KaguneMotion.ease((motionAge+1)/2.5f):1)*(1-KaguneMotion.ease((motionAge-7)/6f));
                    for(int j=1;j<6;j++)limbs[i][j]=limbs[i][j].lerp(swept[j],w);
                }
                if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.GRAB&&motionAge<20){
                    var victim=level.getEntity(form.limb());var owner=level.getEntity(player.id);
                    if(victim!=null&&owner!=null){
                        Vec3 center=victim.getPosition(player.partialTick).add(0,victim.getBbHeight()*.5,0);
                        Vec3 target=dev.maxmod.KaguneAnchors.local(owner.getPosition(player.partialTick),player.bodyRot,center);
                        Vec3 root=limbs[i][0];
                        for(int j=1;j<6;j++){double t=j/5d;limbs[i][j]=root.lerp(target,t).add(side*.8*Math.sin(Math.PI*t),-.45*Math.sin(Math.PI*t),.36*Math.sin(Math.PI*t));}
                    }
                }
            }
            Vec3 attachedEnd = limbs[i][5];
            edit(limbs[i], profile.at(i));
            if (form.shape() == KaguneForm.DRAGON_BLADE || form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.GRAB || form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.BLADE_SHOT) {
                // Keep the end of the back confluence fastened to the posed arm even in authored profiles.
                limbs[i][5] = attachedEnd;
            }
            growths[i] = growth(profile.at(i), formation - i * .42f, active);
        }
        var material = profile.material();
        stack.pushPose();
        model.body.translateAndRotate(stack);
        KagunePreviewScreen.captureSpline(player.id, stack, limbs);
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, light, material);
            if (form.shape().dragon())
                backArmor(mesh, assembly * profile.armor(), form.shape() == KaguneForm.DRAGON_GUARD);
            for (int i = 0; i < limbs.length; i++) {
                float open = growths[i];
                if (open < .015f) continue;
                var limb = profile.at(i);
                double width = limb.width()*(1+.075*refinement);
                Vec3[] path = form.shape() == KaguneForm.DRAGON_BLADE ? limbs[i] : expanded(limbs[i], open);
                switch (form.shape()) {
                    case DRAGON_GUARD -> {
                        tendon(mesh, path, .12 * open * width, material, limb, 4);
                        Vec3 axis = path[5].subtract(path[4]).normalize();
                        crossSword(mesh, path[4].lerp(path[5], .13), axis,
                                (1.54 - i / 2 * .19) * open, .26 * open * width, material.aspect());
                    }
                    case REFINED_CLAW -> {
                        tendon(mesh, path, .235 * open * width, material, limb, 5);
                        if(refinement>0)for(int k=1;k<=refinement;k++){
                            Vec3 a=path[k],b=path[k+1];mesh.plate(a.lerp(b,.15),a.lerp(b,.70),.29*open*width,.18*open*width,KaguneMesh.CREST);
                        }
                        if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.REFINE_MORPH&&motionAge<12){
                            double mix=KaguneMotion.ease(motionAge/12);
                            for(int k=0;k<4;k++){
                                Vec3 a=path[0],b=path[3].add((k-1.5)*.60*(1-mix),-.30*(1-mix),.4*(1-mix));
                                mesh.plate(a,b,.12*open*(1-mix),.075*open*(1-mix),KaguneMesh.CARAPACE);
                            }
                        }
                        var talons = profile.at(2);
                        claw(mesh, path[5], path[5].subtract(path[4]), 1.65 * open * width * talons.width(),
                                1.65 * open * talons.length(), tick, hit, material.aspect(),
                                clawPalm(path[5],guard),
                                form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.GRAB&&motionAge>=0&&motionAge<20&&form.limb()>=0?1:form.motion() == dev.maxmod.MagicNetwork.TendrilMotion.PIERCER ? pulse(motionAge,15) : 0);
                    }
                    case DRAGON_BLADE -> tendon(mesh, path, .235 * open * width, material, limb, 5);
                }
            }
        });
        submitChannels(collector, stack, material, tick, (writer, emission, intensity) -> {
            for (int i = 0; i < limbs.length; i++) {
                float open = growths[i];
                if (open < .015f) continue;
                Vec3[] path = form.shape() == KaguneForm.DRAGON_BLADE ? limbs[i] : expanded(limbs[i], open);
                double width = profile.at(i).width();
                if (form.shape() == KaguneForm.DRAGON_GUARD) {
                    Vec3 axis = path[5].subtract(path[4]).normalize();
                    swordChannels(writer, path[4].lerp(path[5], .13), axis,
                            (1.54 - i / 2 * .19) * open, .26 * open * width, material.aspect(),
                            tick + i * 3, open, emission, intensity);
                }
                double radius = switch (form.shape()) {
                    case DRAGON_GUARD -> .12;
                    case REFINED_CLAW -> .235;
                    default -> .235;
                };
                int end = form.shape() == KaguneForm.DRAGON_GUARD ? 4 : 5;
                for (int segment = 0; segment < end; segment++) {
                    Vec3 a = path[segment], b = path[segment + 1];
                    double shell = radius * width * open * .88;
                    var frame = KaguneMesh.Basis.along(b.subtract(a));
                    for (int side = -1; side <= 1; side += 2) {
                        Vec3 from = frame.point(a.lerp(b, .15), side * shell, 0, 0);
                        Vec3 to = frame.point(a.lerp(b, .84), side * shell, 0, 0);
                        filament(writer, from, to, frame.up(), .017 * open, tick - segment * 3, open, emission, intensity);
                    }
                }
            }
        });
        stack.popPose();

        if (form.shape() == KaguneForm.DRAGON_BLADE) {
            stack.pushPose();
            arm.translateAndRotate(stack);
            if (growths[0] >= .015f) submitArmSword(stack, collector, light, profile, growths[0], tick);
            stack.popPose();
        }
    }

    /** Fixed exterior back/shoulder corridor, then an arc entirely in front.
     * No linear interpolation from the spine through the chest. */
    private static Vec3[] sweepPath(Vec3 root,int side,int step,float age,double radius,boolean blade,int rank){
        double t=KaguneMotion.ease((age-1)/8f);
        double theta=(step==0?-1.12+2.24*t:step==1?1.12-2.24*t:0);
        if(!blade)theta*= -side;
        double y=step==2?(blade?-2.15+3.0*KaguneMotion.ease((age-2.4f)/4.4f):-1.65+2.4*KaguneMotion.ease((age-2.4f)/4.4f)):-.22+rank*.19;
        Vec3 tip=new Vec3(Math.sin(theta)*radius+side*(blade?.11+rank*.15:0),y,-Math.cos(theta)*radius);
        Vec3 exterior=new Vec3(side*(blade?.76+rank*.28:1.10),.12,.65);
        Vec3 front=new Vec3(side*(blade?.89+rank*.30:1.20),step==2?Math.min(.2,y+.65):-.22,-1.12);
        if(blade)return new Vec3[]{root,root.add(side*.25,.04,.42),exterior,front,front.lerp(tip,.72),tip};
        // Moving shoulder corridor and elastic follow-through: each joint
        // follows a delayed portion of the same sweep, not a fixed elbow.
        double lag=KaguneMotion.ease((age-2)/8f);
        double a=(step==0?-1.12+2.24*lag:step==1?1.12-2.24*lag:0)*-side;
        double lift=step==2?y*.60:-.28-.19*Math.sin(t*Math.PI);
        Vec3 shoulder=root.add(side*(.40+.10*Math.sin(a)),.02+.11*Math.sin(t*Math.PI),.53);
        Vec3 bend=new Vec3(side*(1.15+.26*Math.cos(a)),lift*.35,.56+.20*Math.sin(a*side));
        Vec3 lead=new Vec3(side*(1.35+.22*Math.cos(a)),lift,-.78-.26*Math.cos(a));
        Vec3 wrist=lead.lerp(tip,.67).add(side*.15*Math.sin(t*Math.PI),-.20*Math.sin(t*Math.PI),-.13);
        return new Vec3[]{root,shoulder,bend,lead,wrist,tip};
    }
    private static void dragonMorph(PoseStack stack,SubmitNodeCollector collector,int light,PlayerModel model,ModelPart arm,boolean left,boolean toSword,float age,float tick,KaguneProfiles.Profile profile){
        double progress=KaguneMotion.ease(age/18f),fuse=toSword?progress:1-progress;
        Vec3[] merged=backToArm(model.body,arm,left);
        var material=profile.material();
        Vec3[][] paths=new Vec3[6][];
        for(int i=0;i<6;i++){
            int side=i%2==0?-1:1,rank=i/2;
            Vec3[] fan=swordFan(side,rank,tick,0,0,3,0,null);
            paths[i]=new Vec3[6];
            for(int j=0;j<6;j++){
                double spread=(1-fuse)*.10*(i-2.5)*Math.sin(Math.PI*j/5);
                paths[i][j]=fan[j].lerp(merged[j],fuse).add(spread,0,0);
            }
        }
        stack.pushPose();model.body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,KaguneMesh.SOLID,(pose,output)->{
            var mesh=new KaguneMesh(pose,output,light,material);
            backArmor(mesh,profile.armor(),!toSword);
            for(int i=0;i<6;i++){
                Vec3[] path=paths[i];double size=Math.max(.015,1-fuse);
                if(size>.04){
                    tendon(mesh,path,.12*size,material,profile.at(i),5);
                    crossSword(mesh,path[4],path[5].subtract(path[4]).normalize(),(1.54-i/2*.19)*size,.26*size,material.aspect());
                }
            }
            if(fuse>.02)tendon(mesh,merged,.235*fuse,material,profile.at(0),5);
        });
        submitChannels(collector,stack,material,tick,(writer,emission,intensity)->{
            for(int i=0;i<6;i++){
                Vec3[] path=paths[i];double size=1-fuse;
                if(size>.04)swordChannels(writer,path[4],path[5].subtract(path[4]).normalize(),(1.54-i/2*.19)*size,.26*size,material.aspect(),tick+i*3,(float)size,emission,intensity);
            }
        });
        stack.popPose();
        float blade=KaguneMotion.ease((float)((fuse-.58)/.42));
        if(blade>.015f){stack.pushPose();arm.translateAndRotate(stack);submitArmSword(stack,collector,light,profile,blade,tick);stack.popPose();}
    }

    /** Camera-space portions of the guard retain an open view down the middle. */
    static void guard(RenderHandEvent event, KaguneForm shape, float amount) {
        var player = Minecraft.getInstance().player;
        if (player == null || shape == KaguneForm.DRAGON_BLADE) return;
        var form = MagicClient.tendrils(player.getId());
        if (form == null) return;
        var profile = KaguneProfiles.render(player.getId(), form.anatomy());
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, event.getPackedLight(), profile.material());
            if (shape == KaguneForm.DRAGON_GUARD) {
                for (int side = -1; side <= 1; side += 2) {
                    for (int rank = 0; rank < 3; rank++) {
                        double x = side * (.69 + rank * .21 + .72 * (1 - amount));
                        crossSword(mesh, new Vec3(x, .21 - rank * .17, -1.15 + rank * .13),
                                new Vec3(side * (.28 + rank * .22), -1, -.12),
                                (.85 - rank * .13) * amount, .13 * amount, 1);
                    }
                }
            } else {
                int side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
                Vec3 shoulder = new Vec3(side * 1.19, -.52, -.67);
                Vec3 wrist = new Vec3(side * (.82 + .38 * (1 - amount)), -.08, -1.40);
                mesh.plate(shoulder, wrist, .21 * amount, .16 * amount, KaguneMesh.CARAPACE);
                claw(mesh, wrist, new Vec3(-side * .38, .21, -.69), 1.08 * amount, 1.12 * amount, 0, 0, 1, new Vec3(side*.35,0,1), 0);
            }
        });
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (player == null || game.level == null || player.isSpectator() || player.isInvisible()) return;
        boolean left = arm.x >= 0;
        if ((player.getMainArm() == HumanoidArm.LEFT) != left) return;
        var form = MagicClient.tendrils(player.getId());
        if (form == null || form.shape() != KaguneForm.DRAGON_BLADE) return;
        var profile = KaguneProfiles.render(player.getId(), form.anatomy());
        float partial = game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float age = game.level.getGameTime() - form.stageAt() + partial;
        float open = form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.REFINE_MORPH
                ?KaguneMotion.ease((KaguneMotion.ease((game.level.getGameTime()-form.motionAt()+partial)/18f)-.58f)/.42f)
                :growth(profile.at(0), age, true);
        if (open < .015f) return;
        float tick = game.level.getGameTime() % 24_000 + partial;
        stack.pushPose();
        arm.translateAndRotate(stack);
        submitArmSword(stack, collector, light, profile, open, tick);
        stack.popPose();
    }

    public static boolean showsArmSword(int owner) {
        var form = MagicClient.tendrils(owner);
        return form != null && form.shape() == KaguneForm.DRAGON_BLADE;
    }

    private static Vec3[] swordFan(int side, int rank, float tick, double guard, double hit, double reach,
                                   double spring, MagicClient.DirectionalDodge dodge) {
        double sway = .06 * Math.sin(tick * .115 + rank * 1.4 + side);
        Vec3 root = new Vec3(side * (.15 + rank * .025), .42 + rank * .08, .18);
        Vec3 crown = new Vec3(side * (.89 + rank * .52), -.27 + rank * .13 + sway, -.47 + rank * .15);
        Vec3 forward = new Vec3(side * (.06 + rank * .36), .89 - rank * .16, -.47);
        Vec3 braced = new Vec3(side * (.61 + rank * .40), -.18 + rank * .18, -.76 + rank * .08);
        crown = crown.lerp(braced, guard).lerp(new Vec3(side * (1.20 + rank * .56), .27 + rank * .12,
                -Math.min(reach * .54, 3.3) + rank * .17), hit);
        forward = forward.lerp(new Vec3(side * (-.35 + rank * .25), .19, -.80), hit);
        crown = crown.lerp(vaultPoint(root, side, dodge), spring);
        forward = forward.lerp(new Vec3(side * .19, 1, .12), spring);
        return new Vec3[]{root, root.add(side * .30, -.15, .30),
                new Vec3(side * (.73 + rank * .30), -.37 + rank * .12, .42),
                crown.add(side * .09, -.22, .27), crown, crown.add(forward.scale(.42))};
    }

    static Vec3[] clawArm(int side, float tick, double guard, double hit, double reach,
                                  double spring, MagicClient.DirectionalDodge dodge, float slamAge, boolean jump) {
        double sway = Math.sin(tick * .14 + side) * .13;
        Vec3 root = new Vec3(side * .06, .62, .17);
        Vec3[] path = {root, new Vec3(side * .49, .65, .63), new Vec3(side * 1.02, .10, .95),
                new Vec3(side * 1.52, -.67, .81), new Vec3(side * 1.98, -.98 + sway, .24),
                new Vec3(side * 2.00, -.55 + sway, -.42)};
        for (int i = 1; i < path.length; i++) {
            double t = i / 5d;
            Vec3 strike = root.add(side * (1.23 * Math.sin(t * 2.45) + .18 * t), -.52 * Math.sin(t * 2.22),
                    -Math.min(reach * .62, 2.40) * t);
            Vec3 brace = root.add(side * (1.08 * Math.sin(t * 2.42)), -.46 * t, -1.10 * t);
            if (slamAge >= 0 && slamAge < 15) {
                double raise = jump ? 1 : KaguneMotion.ease(slamAge / 4f);
                double impact = jump ? 1 : KaguneMotion.ease((slamAge - 4f) / 4f);
                double recovery = 1 - KaguneMotion.ease((slamAge - (jump ? 2f : 9f)) / (jump ? 9f : 6f));
                Vec3 overhead = root.add(side * .64 * t, -1.90 * t, -.50 * t);
                Vec3 ground = root.add(side * .45 * t, (jump ? 2.5 : 1.75) * t, jump ? .30 * t : -Math.min(reach,2.15)*t);
                path[i] = path[i].lerp(overhead.lerp(ground, impact), raise * recovery);
            } else path[i] = path[i].lerp(strike, hit);
            path[i] = path[i].lerp(brace, guard).lerp(root.lerp(vaultPoint(root, side, dodge), t), spring);
        }
        return path;
    }

    private static Vec3 vaultPoint(Vec3 root, int side, MagicClient.DirectionalDodge dodge) {
        double x = dodge == null ? 0 : dodge.right() * 2.1;
        double z = dodge == null ? .8 : dodge.forward() * 2.3;
        return root.add(side * .7 + x, 1.2, z);
    }

    private static Vec3[] backToArm(ModelPart torso, ModelPart arm, boolean left) {
        PoseStack anchors = new PoseStack();
        torso.translateAndRotate(anchors);
        Matrix4f modelToBody = new Matrix4f(anchors.last().pose()).invert();
        anchors.setIdentity();
        arm.translateAndRotate(anchors);
        modelToBody.mul(anchors.last().pose());
        int side = left ? 1 : -1;
        Vec3 shoulder = transform(modelToBody, new Vec3(side * .12, .12, .09));
        Vec3 elbow = transform(modelToBody, new Vec3(side * .12, .37, .095));
        Vec3 wrist = transform(modelToBody, new Vec3(side * .01, .56, .14));
        return new Vec3[]{ new Vec3(side * .06, .39, .17), new Vec3(side * .24, .21, .40),
                shoulder.add(side * .12, -.09, .17), shoulder, elbow, wrist };
    }

    private static Vec3 transform(Matrix4f matrix, Vec3 point) {
        Vector3f target = matrix.transformPosition((float) point.x, (float) point.y, (float) point.z, new Vector3f());
        return new Vec3(target.x, target.y, target.z);
    }

    private static void edit(Vec3[] points, KaguneProfiles.Limb profile) {
        Vec3 root = points[0];
        for (int i = 1; i < points.length; i++) {
            double progress = i / (double) (points.length - 1);
            var detail = profile.point(i);
            Vec3 offset = points[i].subtract(root);
            points[i] = root.add(offset.multiply(profile.length() * profile.spread(), profile.length(), profile.length()))
                    .add(detail.x(), detail.y() + profile.lift() * progress, detail.z());
        }
    }

    private static Vec3[] expanded(Vec3[] path, float growth) {
        if (growth >= 1) return path;
        Vec3[] points = new Vec3[path.length];
        for (int i = 0; i < path.length; i++) points[i] = path[0].lerp(path[i], growth);
        return points;
    }

    private static float growth(KaguneProfiles.Limb limb, float age, boolean active) {
        return limb.curve(!active).sample(active ? KaguneMotion.ease((age - limb.delay()) / 11) : 1 - KaguneMotion.ease(age / 12));
    }

    private static void tendon(KaguneMesh mesh, Vec3[] path, double width, KaguneProfiles.Material material,
                               KaguneProfiles.Limb edit, int end) {
        for (int i = 0; i < end; i++) {
            Vec3 a = path[i], b = path[i + 1];
            double radius = width * (1 - .26 * i / end) * (edit.point(i).radius() + edit.point(i + 1).radius()) * .5;
            mesh.taper(a, b, radius * .84, radius * .66, radius * .78, radius * .63, KaguneMesh.JOINT);
            mesh.plate(a.lerp(b, .03), a.lerp(b, .99), radius, radius * (.70 + material.ridge() * .09) * material.aspect(),
                    i < 2 ? KaguneMesh.CARAPACE : KaguneMesh.CREST);
        }
    }

    /** Model space Y increases downward. The hooked fingertips curl toward the palm normal. */
    private static Vec3 clawPalm(Vec3 palm,double guard) {
        Vec3 down=new Vec3(0,1,0);
        Vec3 inward=new Vec3(0,.65,0).subtract(palm).normalize();
        return down.lerp(inward,Math.clamp(guard,0,1)).normalize();
    }

    static void morphPalm(KaguneMesh mesh,Vec3[] path,double remaining,float tick,KaguneProfiles.Profile profile,int refinement){
        if(remaining<.015)return;
        var limb=profile.at(0);var talons=profile.at(2);
        double width=limb.width()*(1+.075*refinement);
        tendon(mesh,path,.235*remaining*width,profile.material(),limb,5);
        claw(mesh,path[5],path[5].subtract(path[4]),1.65*remaining*width*talons.width(),
                1.65*remaining*talons.length(),tick,0,profile.material().aspect(),new Vec3(0,1,0),0);
    }
    private static void claw(KaguneMesh mesh, Vec3 palm, Vec3 direction, double width, double length,
                             float tick, double hit, double aspect, Vec3 palmFacing, double grab) {
        Vec3 axis=direction.normalize();
        Vec3 curlDirection=palmFacing.subtract(axis.scale(palmFacing.dot(axis))).normalize();
        if(curlDirection.lengthSqr()<.01){
            Vec3 fallback=new Vec3(0,0,-1);
            curlDirection=fallback.subtract(axis.scale(fallback.dot(axis))).normalize();
        }
        // Finger tips are negative frame Y, so frame.up must point away from the palm.
        var frame=curlDirection.lengthSqr()<.01?KaguneMesh.Basis.along(direction)
                :new KaguneMesh.Basis(axis.cross(curlDirection).normalize(),curlDirection.scale(-1),axis);
        mesh.taper(frame.point(palm, 0, 0, -.24 * length), palm,
                .140 * width, .115 * width, .34 * width, .177 * width * aspect, KaguneMesh.CREST);
        mesh.keel(palm, frame.point(palm, 0, 0, .22 * length), frame,
                .34 * width, .18 * width * aspect, .288 * width, .14 * width * aspect,
                KaguneMesh.CARAPACE, KaguneMesh.CREST);
        for (int finger = -1; finger <= 1; finger++) {
            double curl = .11 + .045 * Math.sin(tick * .25 + finger) + .19 * hit + .25 * grab;
            Vec3 joint = frame.point(palm, finger * .202 * width, .045 * width, .15 * length);
            Vec3 knuckle = frame.point(joint, finger * .14 * width, .13 * length, (.39 - .075 * Math.abs(finger)) * length);
            Vec3 hook = frame.point(knuckle, -finger * .02 * width, -curl * length, (.22 - .12 * grab) * length);
            Vec3 tip = frame.point(hook, -finger * .08 * width, -(.27+.18*grab)*length,(-.12-.12*grab)*length);
            mesh.taper(joint, knuckle, .093 * width, .088 * width, .077 * width, .058 * width, KaguneMesh.CARAPACE);
            mesh.taper(knuckle, hook, .077 * width, .058 * width, .052 * width, .034 * width, KaguneMesh.CREST);
            mesh.taper(hook, tip, .052 * width, .034 * width, .002, .002, KaguneMesh.BLADE);
        }
        Vec3 heel = frame.point(palm, -.22 * width, .062 * width, -.10 * length);
        mesh.taper(heel, frame.point(heel, -.23 * width, .07 * width, -.14 * length),
                .12 * width, .080 * width, .009, .006, KaguneMesh.CREST);
    }

    private static void backArmor(KaguneMesh mesh, double growth, boolean fan) {
        Vec3 middle = new Vec3(0, .41, .19);
        mesh.plate(middle.add(0, -.26 * growth, .01), middle.add(0, .25 * growth, .035),
                .18 * growth, .11 * growth, KaguneMesh.UNDERPLATE);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 3; i++) {
                Vec3 start = middle.add(0, (i * .136 - .12) * growth, 0);
                Vec3 end = start.add(side * (.29 - i * .023) * growth, -.14 * growth, .09 * growth);
                mesh.plate(start, end, (fan ? .14 : .12) * growth, .105 * growth,
                        i == 0 ? KaguneMesh.CREST : KaguneMesh.CARAPACE);
            }
        }
    }

    private static void crossSword(KaguneMesh mesh, Vec3 hilt, Vec3 axis, double length, double width, double aspect) {
        var frame = bladeFrame(axis);
        Vec3 blade = frame.point(hilt, 0, 0, length * .22);
        Vec3 point = frame.point(hilt, 0, 0, length);
        double depth = width * .39 * aspect;
        mesh.keel(frame.point(hilt, 0, 0, -.34 * length), hilt, frame, width * .006, .003, width, depth,
                KaguneMesh.BLADE, KaguneMesh.CREST);
        mesh.keel(hilt, blade, frame, width, depth, width * .65, depth * .76, KaguneMesh.CARAPACE, KaguneMesh.CREST);
        mesh.keel(blade, point, frame, width * .65, depth * .76, .003, .002, KaguneMesh.BLADE, KaguneMesh.CREST);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 elbow = frame.point(hilt, side * width * 1.10, 0, .085 * length);
            Vec3 quillon = frame.point(hilt, side * width * 2.55, 0, -.19 * length);
            mesh.taper(hilt, elbow, width * .47, depth, width * .41, depth * .82, KaguneMesh.CARAPACE);
            mesh.taper(elbow, quillon, width * .41, depth * .82, .003, .002, KaguneMesh.CREST);
        }
    }

    private static KaguneMesh.Basis bladeFrame(Vec3 axis) {
        Vec3 length = axis.normalize();
        Vec3 across = KaguneMesh.X.subtract(length.scale(length.x)).normalize();
        if (across.lengthSqr() < .01) return KaguneMesh.Basis.along(axis);
        return new KaguneMesh.Basis(across, across.cross(length).normalize(), length);
    }

    private static void submitArmSword(PoseStack stack, SubmitNodeCollector collector, int light,
                                       KaguneProfiles.Profile profile, float growth, float tick) {
        var material = profile.material();
        var limb = profile.at(0);
        Vec3 cuff = new Vec3(0, .66, -.018);
        Vec3 axis = KaguneMesh.UP;
        double length = 2.48 * growth * limb.length();
        double width = .31 * growth * limb.width();
        double depth = width * .39 * material.aspect();
        var frame = bladeFrame(axis);
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, light, material);
            for (int plate = 0; plate < 4; plate++) {
                double y = .055 + plate * .143;
                double size = (.205 + plate * .02) * growth;
                Vec3 root = new Vec3(0, y, .013);
                mesh.plate(root, root.add(0, .215 * growth, 0),
                        size, size * .91, plate == 3 ? KaguneMesh.CREST : KaguneMesh.CARAPACE);
                Vec3 fin = root.add(0, .10 * growth, size * .64);
                mesh.keel(fin, fin.add(0, -.16 * growth, size * .69), frame,
                        size * .65, size * .35, size * .035, size * .025,
                        KaguneMesh.CARAPACE, KaguneMesh.CREST);
            }
            Vec3 shoulder = cuff.add(0, length * .22, 0);
            mesh.keel(cuff, shoulder, frame, width, depth, width * .65, depth * .76,
                    KaguneMesh.CARAPACE, KaguneMesh.CREST);
            mesh.keel(shoulder, cuff.add(0, length, 0), frame, width * .65, depth * .76, .002, .002,
                    KaguneMesh.BLADE, KaguneMesh.CREST);
            for (int side = -1; side <= 1; side += 2) {
                var guardFrame = new KaguneMesh.Basis(frame.up(), frame.length(), frame.side().scale(side));
                Vec3 crossbar = frame.point(cuff, width * 1.04 * side, 0, .029 * length);
                Vec3 tip = frame.point(cuff, width * (side > 0 ? 2.27 : 1.77) * side, 0, -.11 * length);
                mesh.keel(cuff, crossbar, guardFrame, width * .44, width * .45, width * .33, width * .22,
                        KaguneMesh.CARAPACE, KaguneMesh.CREST);
                mesh.keel(crossbar, tip, guardFrame, width * .33, width * .22, .003, .002,
                        KaguneMesh.BLADE, KaguneMesh.CREST);
            }
        });
        submitChannels(collector, stack, material, tick, (writer, emission, intensity) ->
                swordChannels(writer, cuff, axis, length, width, material.aspect(), tick, growth, emission, intensity));
    }

    private static void swordChannels(SpellSurfaces.Writer writer, Vec3 hilt, Vec3 axis, double length,
                                      double width, double aspect, float tick, float growth, boolean emission,
                                      float intensity) {
        var frame = bladeFrame(axis);
        for (int front = -1; front <= 1; front += 2) {
            for (int side = -1; side <= 1; side += 2) {
                Vec3 start = frame.point(hilt, side * width * .85, front * width * .095 * aspect, .01 * length);
                Vec3 shoulder = frame.point(hilt, side * width * .57, front * width * .092 * aspect, .22 * length);
                Vec3 tip = frame.point(hilt, side * width * .11, front * width * .035 * aspect, .84 * length);
                filament(writer, start, shoulder, frame.up(), .015 * growth, tick, growth, emission, intensity);
                filament(writer, shoulder, tip, frame.up(), .011 * growth, tick - 2, growth, emission, intensity);
            }
        }
    }

    @FunctionalInterface
    interface ChannelGeometry {
        void draw(SpellSurfaces.Writer writer, boolean emission, float intensity);
    }

    static void submitChannels(SubmitNodeCollector collector, PoseStack stack, KaguneProfiles.Material material,
                                       float tick, ChannelGeometry channels) {
        float intensity = material.glow(true);
        if (intensity <= 0) return;
        if (dev.maxmod.BloodVitality.layeredMaterial() && VeilFxBloom.prepareLegacy()) {
            SpellGeometry.submitEmission(collector, stack,
                    PortalMaterials.kaguneLayer(material, KaguneProfiles.TextureSlot.SHELL, true),
                    (pose, output) -> channels.draw(new SpellSurfaces.Writer(pose, output, tick), true, intensity));
        }
        var layer = dev.maxmod.BloodVitality.layeredMaterial() ? PortalMaterials.BLOOD : SpellSurfaces.WHITE.layer;
        SpellGeometry.submit(collector, stack, layer, (pose, output) -> {
            var writer = new SpellSurfaces.Writer(pose, output, tick);
            writer.opacityScale(Math.min(1, intensity));
            channels.draw(writer, false, intensity);
        });
    }

    static void filament(SpellSurfaces.Writer writer, Vec3 from, Vec3 to, Vec3 normal,
                                 double width, float tick, float growth, boolean emission, float intensity) {
        Vec3 axis = to.subtract(from).normalize();
        if (axis.lengthSqr() < .01) return;
        Vec3 edge = axis.cross(normal).normalize().scale(width);
        if (edge.lengthSqr() < 1e-8) return;
        int opacity = (int) (Math.clamp(growth, 0, 1) * (155 + 55 * Math.sin(tick * .21)));
        int color = (emission ? 0xa8000000 : opacity << 24) | 0xe72a4b;
        // Emission uses the same channel geometry and the Kagune shader's encoded gain band.
        float u = emission ? 2 * Math.round(intensity * growth * 16) : 0;
        writer.vertex(from.subtract(edge), color, u, 0);
        writer.vertex(from.add(edge), color, u + 1, 0);
        writer.vertex(to.add(edge), color, u + 1, .55f);
        writer.vertex(to.subtract(edge), color, u, .55f);
    }

    private static double pulse(float age, float life) {
        return life > 0 && age >= 0 && age < life ? Math.sin(Math.PI * age / life) : 0;
    }
}
