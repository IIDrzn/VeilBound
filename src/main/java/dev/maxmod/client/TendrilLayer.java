package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.KaguneForm;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class TendrilLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RenderType KAGUNE = RenderTypes.entityCutout(MaxMod.id("textures/entity/kagune/reworked_rinkaku.png"));
    private static RenderType bloodMaterial() {
        return dev.maxmod.BloodVitality.layeredMaterial() ? PortalMaterials.TENDRIL : KAGUNE;
    }
    private static final RenderType WATER = PortalMaterials.WATER;
    private static final RenderType ARMOR = RenderTypes.entityCutout(MaxMod.id("textures/entity/kagune/reworked_chitin.png"));
    private static final RenderType MASK = RenderTypes.entityCutout(MaxMod.id("textures/entity/centipede_mask.png"));
    private static final RenderType SEAMS = SpellSurfaces.WHITE.layer;
    private static final double[] RADII = {0.12, 0.145, 0.115, 0.075, 0.035, 0.004};

    private record Grab(Vec3 previous,Vec3 target,long tick,int victim){}
    private static final java.util.Map<Integer,Grab> GRABS=new java.util.HashMap<>();
    static void grab(MagicNetwork.Visual v,long now){
        if(v.scale()==-7){GRABS.remove(v.source());return;}
        var old=GRABS.get(v.source());GRABS.put(v.source(),new Grab(old==null?v.end():old.target(),v.end(),now,v.scale()<=-8?Math.round(-v.scale()-8):-1));
    }
    static void clearGrabs(){GRABS.clear();}
    private TendrilLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new TendrilLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                       float yaw, float pitch) {
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level == null) return;
        var active = MagicClient.tendrils(player.id);
        var form = active == null ? MagicClient.retractingTendrils(player.id) : active;
        if (player.isInvisible || player.isSpectator) return;
        var preview=KagunePreviewScreen.current(player.id);
        var dodge=preview==null?MagicClient.directionalDodge(player.id,player.partialTick):KagunePreviewScreen.vaultPreview(player.id);
        boolean vault=dodge!=null&&dodge.spell()==dev.maxmod.Spell.KAGUNE_VAULT.ordinal();
        long grabTick=game.level.getGameTime();
        GRABS.entrySet().removeIf(e->grabTick-e.getValue().tick()>6);
        var grab=preview==null?GRABS.get(player.id):null;
        var cast=preview==null?MagicClient.pose(player.id):null;
        if(preview!=null&&KagunePreviewScreen.impalePreview(player.id)){
            var entity=game.level.getEntity(player.id);
            if(entity!=null){Vec3 target=entity.position().add(Vec3.directionFromRotation(0,player.bodyRot).scale(3)).add(0,.95,0);grab=new Grab(target,target,grabTick,-1);cast=preview.impalePose();}
        }
        boolean impale=grab!=null&&cast!=null&&cast.spell()==dev.maxmod.Spell.KAGUNE_IMPALE&&cast.phase()==MagicNetwork.CastPhase.CHARGE;
        if(form==null&&!vault&&!impale)return;
        if (form != null && form.centipedeCount() > 0) {
            float maskDrain = KaguneProfiles.render(player.id,form.anatomy()).strain(form.drain(game.level.getGameTime(), player.partialTick));
            float reveal = active == null ? Mth.clamp((form.until()-game.level.getGameTime()-player.partialTick)/12f,0,1)
                    : Mth.clamp((game.level.getGameTime()-form.formedAt()+player.partialTick-5)/13f,0,1);
            if (reveal > .01f) {
                stack.pushPose();
                getParentModel().head.translateAndRotate(stack);
                var maskMaterial = KaguneProfiles.render(player.id, form.anatomy()).material();
                if (nativeMaterial(maskMaterial, KaguneProfiles.TextureSlot.MASK) && (preview == null || !preview.originalMesh())) {
                    collector.submitCustomGeometry(stack, RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png")),
                            (pose, out) -> kanekiMask(pose, out, form.anatomy(), maskDrain, reveal, light));
                } else {
                    collector.submitCustomGeometry(stack, PortalMaterials.kaguneLayer(maskMaterial,KaguneProfiles.TextureSlot.MASK,false),
                            (pose,out) -> sculptMask(pose,out,form.anatomy(),maskDrain,reveal,light));
                }
                stack.popPose();
            }
        }
        if (form != null && form.shape() == KaguneForm.DRAGON_BURROW) return;
        if(active!=null&&form.shape().refined()&&form.motion()==MagicNetwork.TendrilMotion.REFINE_MORPH){
            float elapsed=game.level.getGameTime()-form.motionAt()+player.partialTick;
            if(elapsed>=0&&elapsed<KaguneMotion.REFINED_MORPH_TICKS){
                submitRefinedMorph(stack,collector,light,player,form,elapsed);return;
            }
        }
        if (impale && preview == null) {
            submitGrab(stack, collector, light, player, grab, cast, form != null && !form.water() ? form : null);
            return;
        }
        if (form != null && (form.shape() == KaguneForm.REFINED_CLAW || form.shape().dragon())) {
            var profile = KaguneProfiles.render(player.id, form.anatomy());
            if ((preview == null || !preview.originalMesh())
                    && profile.material().textures().isEmpty() && profile.material().atlases().isEmpty()) {
                KaguneModels.submit(stack, collector, light, getParentModel(), player, form, active != null,
                        vault ? dodge : null, profile);
                return;
            }
        }
        if(impale){submitGrab(stack,collector,light,player,grab,cast,form!=null&&!form.water()?form:null);return;}
        boolean refinedTendrils = form != null && form.shape() == KaguneForm.REFINED_TENDRIL;
        boolean blood = form != null && form.shape() == KaguneForm.BLOOD;
        boolean frayed = blood && form.stage() == KaguneForm.BLOOD_FRAYED;
        if(vault && !refinedTendrils && !blood){submitVault(stack,collector,light,dodge,form!=null&&!form.water()?form:null,player.id);return;}
        long tick = game.level.getGameTime();
        float partialTick = player.partialTick;
        float now = ((float) (tick % 24000) + partialTick) * dev.maxmod.BloodVitality.animationSpeed();
        float guard = form.guardBlend(tick, partialTick);
        float motionAge = tick - form.motionAt() + partialTick;
        float age=active==null?12-(form.until()-tick-partialTick):tick-form.formedAt()+partialTick;
        float bloom = active == null ? 1-KaguneMotion.ease(age/12f)
                : form.water() ? 1 : KaguneMotion.reveal(form.anatomy(),age);
        var profile=KaguneProfiles.render(player.id,form.anatomy());
        float drain = form.water() ? 0 : profile.strain(form.drain(tick, partialTick));
        if (bloom <= .001f) return;
        float lash = switch (form.motion()) {
            case STRIKE -> pulse(motionAge, 12);
            case REFINED_WHIP, REFINE_CONVERGE -> pulse(motionAge,12);
            case BARRAGE -> pulse(motionAge + 1, 6);
            case SWIPE, SLAM -> pulse(motionAge, 17);
            case PIERCER -> pulse(motionAge, 14);
            default -> 0;
        };
        float push = vault ? pulse(dodge.progress(), 1)
                : form.motion() == MagicNetwork.TendrilMotion.JUMP || form.motion() == MagicNetwork.TendrilMotion.POUNCE
                ? pulse(motionAge, 13) : 0;
        var entity = game.level.getEntity(player.id);
        Vec3 feet = entity == null ? null : entity.getPosition(partialTick);
        double horizontal = entity == null ? 0 : Math.hypot(entity.getX() - entity.xo, entity.getZ() - entity.zo);
        boolean moving = preview!=null?preview.moving():horizontal > .018 || form.climbing() && entity != null && Math.abs(entity.getY() - entity.yo) > .02;
        boolean heldBurrow=form.motion()==MagicNetwork.TendrilMotion.PILLAR&&form.limb()<0&&motionAge<-form.limb();
        boolean supportMotion = form.shape().extendedMovement(form.stage()) && form.striding()&&!heldBurrow;
        boolean floorAligned = (form.alternate() && !form.evolved() && !refinedTendrils || supportMotion) && preview==null;
        int count = form.limbCount();
        int centipedes = form.centipedeCount();
        int previousCount = form.priorStage() == 0 ? 0 : limbCount(form.priorStage(), form.evolved(), form.water());
        float stageAge = tick - form.stageAt() + partialTick;
        float spread = form.evolved() && form.stage() == 3
                ? KaguneMotion.ease((stageAge - 2) / 10) : 0;
        Vec3[][] limbs = new Vec3[count][];
        float[] growths = new float[count];
        for (int i = 0; i < count; i++) {
            boolean armor = i < centipedes;
            int organic = i - centipedes;
            boolean upper = organic % 4 < 2;
            int side = i % 2 == 0 ? -1 : 1;
            var limb=profile.at(i);
            float visualAge=active==null?age:Math.clamp(age-limb.delay()*(1-Math.clamp(age/KaguneMotion.duration(form.anatomy()),0,1)),0,KaguneMotion.duration(form.anatomy()));
            float growth = form.water()?bloom:limb.curve(active==null).sample(KaguneMotion.limb(form.anatomy(),i,visualAge,drain,active==null));
            if (preview == null && active != null && !form.water() && i >= previousCount) {
                float growthAge = (stageAge - Math.max(0, i - previousCount) * .7f) / 11;
                if (form.evolved() && form.priorStage() > 0) {
                    growth = limb.curve(false).sample(KaguneMotion.ease(growthAge - limb.delay() / 11));
                } else {
                    growth = Math.min(growth, KaguneMotion.ease(growthAge));
                }
            }
            Vec3[] points = armor ? armoredIdle(side, now + i * 5, centipedes, spread) : (floorAligned || preview != null && form.alternate())
                    ? longLimbs(side, upper, now, form.striding(), form.climbing(), moving, player.walkAnimationPos) : idle(side, upper, now + i * 5);
            if (frayed && !form.striding() && !form.climbing()) {
                points = frenzyIdle(side, i / 2, now);
            } else if (form.anatomy() == 5 && !armor && !form.striding() && !form.climbing()) {
                points = combinedTendril(side, upper, now + i * 5);
            }
            if (refinedTendrils && !supportMotion) {
                points=refinedIdle(i,now);
            } else if (form.anatomy() >= 6 && !supportMotion) {
                points = advancedIdle(form.anatomy(), i, now, moving);
            }
            if(supportMotion) {
                points=longLimbs(side,i/2%2==0,now+i*3,true,form.climbing(),moving,player.walkAnimationPos);
                if(i>=4)for(int j=1;j<points.length;j++)points[j]=points[j].add(side*.35*j/5,0,.85*j/5);
            }
            if (blood && !supportMotion) {
                Vec3 anchor = points[0];
                double scale = KaguneForm.bloodLength(form.stage());
                for (int j = 1; j < points.length; j++) {
                    double t = j / (double)(points.length - 1);
                    points[j] = anchor.add(points[j].subtract(anchor).scale(scale));
                    if (form.stage() == KaguneForm.BLOOD_SINGLE)
                        points[j] = points[j].add(.045 * t * Math.sin(now * .27 - j), .08 * t, .045 * t * Math.cos(now * .19 - j));
                    else if (frayed)
                        points[j] = points[j].add(.075 * t * Math.sin(now * .29 + i - j), .055 * t * Math.cos(now * .24 - j + i), 0);
                }
            }
            boolean slamming = form.motion() == MagicNetwork.TendrilMotion.SLAM;
            boolean fullSwipe = form.motion() == MagicNetwork.TendrilMotion.SWIPE || slamming;
            float individualAge = motionAge;
            float lashScale = i == form.limb() || fullSwipe && armor
                    ? lash : fullSwipe && (form.evolved() || refinedTendrils) ? .48f * lash : 0;
            if (form.evolved() && fullSwipe) {
                int selected = Math.floorMod(form.limb(), centipedes);
                float duration = count == 6 ? 9f : 17f;
                lashScale = form.limb()==-2 ? KaguneMotion.strikePulse(motionAge,17f)*(armor?1f:.8f) : i == selected ? KaguneMotion.strikePulse(motionAge,duration) : 0;
                individualAge = motionAge * 17f / duration;
            } else if (form.evolved() && form.motion() == MagicNetwork.TendrilMotion.BARRAGE) {
                individualAge = KaguneMotion.staggerAge(motionAge, i, form.limb(), count, 6f);
                lashScale = KaguneMotion.strikePulse(individualAge, 8f) * (armor ? 1f : .78f);
            }
            if(form.limb()==-2 && form.motion()==MagicNetwork.TendrilMotion.PIERCER)
                lashScale=KaguneMotion.strikePulse(motionAge-i*.65f,14);
            if(refinedTendrils && form.motion()==MagicNetwork.TendrilMotion.REFINED_WHIP)lashScale=i==Math.floorMod(form.limb(),4)?lash:0;
            if(refinedTendrils&&form.motion()==MagicNetwork.TendrilMotion.REFINE_CONVERGE)lashScale=lash;
            if(refinedTendrils && form.motion()==MagicNetwork.TendrilMotion.SWIPE)lashScale=i==Math.floorMod(form.limb(),count)?lash:0;
            if(blood && slamming && count==4)lashScale=KaguneMotion.strikePulse(motionAge,17);
            if(form.motion()==MagicNetwork.TendrilMotion.PIERCER && form.limb()==-3)lashScale=i==0?KaguneMotion.strikePulse(motionAge,14):0;
            Vec3[] strike = lashScale == 0 ? points : armor
                    ? armoredStrike(side, form.reach(), slamming, individualAge, form.alternate()) : strike(side, upper, form.reach(), form.alternate(), slamming);
            if(refinedTendrils&&form.motion()!=MagicNetwork.TendrilMotion.PILLAR&&lashScale>0){
                for(int j=1;j<strike.length;j++){double t=j/(double)(strike.length-1);strike[j]=strike[j].add(side*Math.sin(Math.PI*t)*1.05*Math.cos(motionAge*.22),-.42*Math.sin(Math.PI*t),0);}
            }
            if(refinedTendrils&&(form.motion()==MagicNetwork.TendrilMotion.REFINED_WHIP||form.motion()==MagicNetwork.TendrilMotion.REFINE_CONVERGE)&&lashScale>0&&feet!=null){
                var victim=game.level.getEntity(Math.floorDiv(form.limb(),4));
                if(victim!=null){
                    Vec3 center=victim.getPosition(partialTick).add(0,victim.getBbHeight()*.5,0);
                    Vec3 contact=dev.maxmod.KaguneAnchors.local(feet,player.bodyRot,center);
                    Vec3 root=points[0];
                    for(int j=0;j<strike.length;j++){double t=j/(double)(strike.length-1);
                        strike[j]=root.lerp(contact,t).add(side*Math.sin(Math.PI*t)*1.25*Math.cos(motionAge*.23),-.55*Math.sin(Math.PI*t),.24*Math.sin(Math.PI*t));
                    }
                }
            }
            if(form.motion()==MagicNetwork.TendrilMotion.PIERCER && form.limb()==-3 && lashScale>0)for(int j=1;j<strike.length;j++)strike[j]=strike[j].add(0,-1.8*j/5,0);
            if(form.motion()==MagicNetwork.TendrilMotion.PIERCER&&form.limb()==-2&&lashScale>0){
                Vec3 target=new Vec3(0,.25,-Math.clamp(form.reach(),2,12));
                for(int j=1;j<strike.length;j++)strike[j]=strike[j].lerp(target,Math.pow(j/(double)(strike.length-1),2));
            }
            Vec3[] spring = spring(side, upper);
            if(armor&&centipedes==1){
                // Preserve the tail's actual root, length and arc while it presses down and back.
                spring=centipedeSpring(points[0],0,0);
                if(form.motion()==MagicNetwork.TendrilMotion.JUMP)push=1-KaguneMotion.ease((motionAge-3)/9f);
            }
            boolean largeBurrow=blood&&form.stage()==KaguneForm.BLOOD_LARGE&&form.motion()==MagicNetwork.TendrilMotion.PILLAR&&form.limb()<0;
            if((refinedTendrils||largeBurrow)&&!supportMotion&&guard<.1f&&form.motion()!=MagicNetwork.TendrilMotion.JUMP){
                float burrow=switch(form.motion()){
                    case PILLAR->{float duration=form.limb()<0?-form.limb():15;yield KaguneMotion.ease(motionAge/4f)*(1-KaguneMotion.ease((motionAge-duration+7)/7f));}
                    default->0;
                };
                if(burrow>0){
                    Vec3 root=points[0];
                    double reach=Math.clamp(form.reach(),1.2,5);
                    for(int j=1;j<points.length;j++){
                        double t=j/5d;
                        // Exit the back downwards, then bend beneath the floor.
                        // Do not take a diagonal path through the torso.
                        double down=2.45*KaguneMotion.ease((float)Math.min(1,t*2.4));
                        double advance=reach*.8*KaguneMotion.ease((float)Math.max(0,(t-.43)/.57));
                        Vec3 underground=root.add(side*(.27+.22*(i/2))*Math.sin(t*Math.PI*.8),down,.48*Math.sin(Math.PI*t)-advance);
                        points[j]=points[j].lerp(underground,burrow);
                    }
                    lashScale*=1-burrow;
                    strike=points.clone();
                }
            }
            if (vault) {
                for (int j = 1; j < spring.length; j++) {
                    double t = j / (double) (spring.length - 1);
                    spring[j] = spring[j].add(dodge.right() * 2.3 * t, -.18 * t, dodge.forward() * 2.3 * t);
                }
            }
            Vec3[] shield = shield(side, upper);
            if (floorAligned) {
                for (int j = 1; j < shield.length; j++) {
                    shield[j] = shield[j].multiply(3.7, 1.25, 1.25).add(0, 0, (upper ? -.17 : .17) * j / 5);
                }
            }
            for (int j = 0; j < points.length; j++) {
                points[j] = points[j].lerp(strike[j], lashScale).lerp(spring[j], push).lerp(shield[j], guard);
                if (form.evolved() && form.alternate() && !armor && lashScale == 0 && j > 0) {
                    float recoil = pulse(motionAge - (i % 3) * 1.5f, 17) * lash * j / 5;
                    points[j] = points[j].add(side * .21 * recoil, -.27 * recoil, .28 * recoil);
                }
                if(j>0&&form.motion()==MagicNetwork.TendrilMotion.INSTABILITY&&motionAge>=0&&motionAge<12){double w=Math.sin(Math.PI*motionAge/12)*j/5;points[j]=points[j].add(.30*w*Math.sin(now*.8+i*3+j),.22*w*Math.cos(now*.62+i+j),.16*w*Math.sin(now*.55-i));}
                if (j > 0 && drain > 0) {
                    double weight = j / (double)(points.length - 1);
                    double irregular = Math.sin(now * .24 + i * 2.1 + j * 1.8);
                    points[j] = points[0].lerp(points[j], 1 + drain * profile.strainShape() * weight * (armor ? .28 : .17))
                            .add(side * drain * profile.strainShape() * weight * .17 * irregular,
                                 drain * profile.strainShape() * weight * .12 * Math.cos(now * .21 + j * 2.2 + i), 0);
                }
                if (form.anatomy() >= 7 && j > 0) {
                    double t = j / (double)(points.length - 1);
                    // Guard folds the additional limbs around the body; sprint opens an outer fan.
                    double adaptive = form.anatomy() == 8 ? 1 : .65;
                    points[j] = points[j].add(side * t * adaptive * (moving ? .34 : 0) * (1 - guard),
                            -t * adaptive * (moving ? .28 : 0) * (1 - guard), 0);
                }
                if (j>0&&!form.water()&&moving&&form.anatomy()<6&&!form.alternate()&&guard<.1f&&lash<.1f){
                    double t=j/(double)(points.length-1);
                    points[j]=points[j].add(-side*.13*t,.12*t,.32*t);
                }
                if(j>0&&!form.water()){
                    Vec3 delta=points[j].subtract(points[0]);
                    double t=j/(double)(points.length-1);
                    var edit=limb.point(j);
                    points[j]=points[j].lerp(points[0].add(delta.x*limb.length()*limb.spread()+edit.x(),delta.y*limb.length()+limb.lift()*t+edit.y(),delta.z*limb.length()+edit.z()),1-lashScale*t);
                }
                if (growth < 1) points[j] = points[0].lerp(points[j], growth * growth);
            }
            if(supportMotion && feet!=null && entity!=null && guard<.1f && lashScale<.1f)attachSupport(game.level,entity,feet,player.bodyRot,points,form.climbing());
            else if (floorAligned && feet != null && !supportMotion) clipToFloor(game.level, entity, feet, player.bodyRot, points);
            limbs[i] = points;
            growths[i] = growth;
        }
        stack.pushPose();
        getParentModel().body.translateAndRotate(stack);
        KagunePreviewScreen.captureSpline(player.id,stack,limbs);
        boolean layered = !form.water() && dev.maxmod.BloodVitality.layeredMaterial();
        float plateBlend = form.anatomy() == 3 ? Math.max(0, drain - .45f) * 1.6f
                : form.anatomy() == 4 ? .22f + .55f * drain
                : form.anatomy() == 5 ? .48f + .48f * drain
                : form.anatomy() >= 7 ? guard * (form.anatomy() == 8 ? 1f : .72f) : 0f;
        if (plateBlend * bloom > .025f) {
            float coverage = Math.clamp(plateBlend * bloom * profile.armor(),0,1);
            SubmitNodeCollector.CustomGeometryRenderer plates=(pose,vertices)->kakujaPlates(pose, vertices, coverage, light, form.anatomy(), drain, layered,profile.material());
            collector.submitCustomGeometry(stack, layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,false):ARMOR, plates);
            if(layered&&profile.material().glow(true)>0&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector,stack,PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,true),plates);
        }
        // Additional surfaces physically unfold between the outer paired appendages.
        // Unlike scaling a tube, this produces a new defensive or movement silhouette.
        if (form.anatomy() >= 7) {
            float morph = form.anatomy() == 8 ? Math.max(guard, moving?.70f:0) : guard*.72f;
            if (morph*bloom > .025f) {
                final float shape = morph*bloom;
                SubmitNodeCollector.CustomGeometryRenderer web=(pose,out)->adaptiveShell(pose,out,limbs,shape,guard,drain,form.anatomy(),light,layered,profile.material());
                collector.submitCustomGeometry(stack, layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,false):ARMOR, web);
                if(layered&&profile.material().glow(true)>0&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                    SpellGeometry.submitEmission(collector,stack,PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,true),web);
            }
        }
        boolean nativeShell = centipedes > 0 && (preview == null || !preview.originalMesh())
                && nativeMaterial(profile.material(), KaguneProfiles.TextureSlot.SHELL);
        if (nativeShell) {
            var tails = new KaguneCarapace.Tail[centipedes];
            double girth = (centipedes == 1 ? .40 : .36 + .075 * spread) * (1 + .12 * drain);
            for (int i = 0; i < tails.length; i++) {
                if (growths[i] > .06f) tails[i] = KaguneCarapace.tail(limbs[i], growths[i], girth,
                        profile.at(i), profile.material().aspect());
            }
            KaguneCarapace.submit(stack, collector, light, tails, profile.material(), now);
        } else if (centipedes > 0) {
            SubmitNodeCollector.CustomGeometryRenderer shell = (pose, vertices) -> {
                for (int i = 0; i < centipedes; i++) if (growths[i] > .01f)
                    sculptTube(pose, vertices, limbs[i], (centipedes == 1 ? 3.38 : 2.82 + .72 * spread)
                                    * growths[i] * (1 + .13 * drain) * profile.at(i).width(),
                            true, light, floorAligned, form.anatomy(), drain, layered,profile.at(i),profile.material());
            };
            collector.submitCustomGeometry(stack, layered ? PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,false) : ARMOR, shell);
            if (layered && dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector, stack, PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,true), shell);
            if (!layered) SpellGeometry.submit(collector, stack, SEAMS, (pose, vertices) -> {
                var out = new SpellSurfaces.Writer(pose, vertices, 0);
                for (int limb = 0; limb < centipedes; limb++) {
                    if (growths[limb] <= .01f) continue;
                    Vec3[] points = limbs[limb];
                    for (int segment = 1; segment < points.length; segment++) {
                        Vec3 from = points[segment - 1], to = points[segment];
                        Vec3 normal = to.subtract(from).cross(new Vec3(1, 0, 0)).normalize();
                        Vec3 offset = normal.scale(.15 * (1 - segment / 6d) * bloom);
                        Vec3 a = from.add(offset), b = to.add(offset);
                        Vec3 edge = normal.cross(to.subtract(from)).normalize().scale(.018 * bloom);
                        int alpha = (int) Math.clamp(Math.min(255, 105 + 75 * drain + 55 * Math.sin(now * .28 - segment * 1.8 + limb)) * bloom * profile.material().glow(true),0,255);
                        int tint = alpha << 24 | 0xf03254;
                        out.vertex(a.subtract(edge), tint);
                        out.vertex(a.add(edge), tint);
                        out.vertex(b.add(edge), tint);
                        out.vertex(b.subtract(edge), tint);
                    }
                }
            });
        }
        float hub = centipedes > 0 && form.stage() == 3 ? bloom * profile.armor() : 0;
        if (hub > .015f) {
            collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
                var mesh = new KaguneMesh(pose, output, light, profile.material());
                Vec3 junction = new Vec3(0, .65, .23);
                mesh.plate(junction.add(0, -.23 * hub, -.04), junction.add(0, .12 * hub, .09),
                        .23 * hub, .12 * hub, KaguneMesh.CARAPACE);
                for (int side = -1; side <= 1; side += 2) {
                    mesh.taper(junction, junction.add(side * .38 * hub, -.13 * hub, .15 * hub),
                            .135 * hub, .12 * hub, .042 * hub, .033 * hub, KaguneMesh.CREST);
                }
            });
        }
        if (limbs.length > centipedes) {
            SubmitNodeCollector.CustomGeometryRenderer tissue = (pose, vertices) -> {
                for (int i = centipedes; i < limbs.length; i++)
                    if (growths[i] > .01f) {
                        double width = (form.alternate() && !form.evolved() ? 1.32 : 1)
                                * growths[i] * (1 + .16 * drain) * (form.water()?1:profile.at(i).width()) * (form.anatomy() == 6 ? .72 : form.anatomy() == 7 ? 1.12 : form.anatomy() == 8 ? (moving ? .82 : 1.22) : 1);
                        if (form.water()) tube(pose, vertices, limbs[i], width, false, light, floorAligned);
                        else sculptTube(pose, vertices, limbs[i], width * (refinedTendrils ? 1.82*(1+.075*MagicClient.kaguneResource(player.id)) : blood ? KaguneForm.bloodWidth(form.stage()) : 1),
                                false, light, floorAligned, refinedTendrils ? 2 : form.anatomy(), drain,
                                layered,profile.at(i),profile.material());
                    }
            };
            SpellGeometry.submit(collector, stack, form.water() ? WATER : layered ? PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,false) : KAGUNE, tissue);
            if (layered && dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector, stack, PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,true), tissue);
        }
        float frayAmount=dev.maxmod.KaguneInstinct.fraying(form.sanity());
        if ((blood||form.evolved())&&frayAmount>0 && (preview == null || !preview.originalMesh())) {
            submitFrays(stack, collector, light, limbs, profile, now, i -> growths[i]*frayAmount*(i<centipedes?.36:1));
        }
        stack.popPose();
    }

    private static int limbCount(int stage, boolean centipede, boolean water) {
        if (water) return 4;
        return centipede ? stage == 3 ? 6 : Math.clamp(stage, 1, 2) : KaguneForm.bloodLimbCount(stage);
    }

    private static boolean nativeMaterial(KaguneProfiles.Material material, KaguneProfiles.TextureSlot slot) {
        return !material.textures().containsKey(slot) && !material.atlases().containsKey(slot)
                && !material.textures().containsKey(KaguneProfiles.TextureSlot.CHANNELS)
                && !material.atlases().containsKey(KaguneProfiles.TextureSlot.CHANNELS);
    }

    @SubscribeEvent
    public static void firstPersonGuard(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (MagicClient.kaguneBurrowHidesAvatar(player.getId(), player.level().getGameTime(), event.getPartialTick())) {
            event.setCanceled(true);
            return;
        }
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        var form = MagicClient.tendrils(player.getId());
        if (form == null) return;
        float amount = form.guardBlend(player.level().getGameTime(), event.getPartialTick());
        if (amount <= 0.02) return;
        if (form.shape() == KaguneForm.DRAGON_BURROW) return;
        if (form.shape() == KaguneForm.REFINED_CLAW || form.shape().dragon()) {
            KaguneModels.guard(event, form.shape(), amount);
            return;
        }
        boolean layered = !form.water() && dev.maxmod.BloodVitality.layeredMaterial();
        var profile=KaguneProfiles.render(player.getId(),form.anatomy());
        float drain = form.water()?0:profile.strain(form.drain(player.level().getGameTime(),event.getPartialTick()));
        if (form.centipedeCount() > 0) {
            if (nativeMaterial(profile.material(), KaguneProfiles.TextureSlot.SHELL)) {
                var tails = new KaguneCarapace.Tail[form.centipedeCount()];
                for (int i = 0; i < tails.length; i++) {
                    var edit = profile.at(i);
                    Vec3[] points = guardPoints(i, tails.length, true, form.alternate(), amount);
                    shape(points, edit, 0);
                    tails[i] = KaguneCarapace.tail(points, amount, .145, edit, profile.material().aspect());
                }
                KaguneCarapace.submit(event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(),
                        tails, profile.material(), (player.level().getGameTime() % 24_000) + event.getPartialTick());
            } else {
                submitGuard(event, layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,false):ARMOR, form.centipedeCount(), true, form.alternate(), amount,form.anatomy(),drain,layered,false,profile,0);
            }
        }
        int flexible = form.limbCount() - form.centipedeCount();
        if (flexible > 0) submitGuard(event, form.water() ? WATER : layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,false):KAGUNE,
                flexible, false, form.alternate(), amount,form.anatomy(),drain,layered,form.water(),profile,form.centipedeCount());
    }

    private static void submitGuard(RenderHandEvent event, RenderType material, int count, boolean segmented,
                                    boolean alternate, float amount,int stage,float drain,boolean layered,boolean water,KaguneProfiles.Profile profile,int offset) {
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), material, (pose, vertices) -> {
        for (int i = 0; i < count; i++) {
            Vec3[] points = guardPoints(i, count, segmented, alternate, amount);
            double width=segmented?.83:alternate?.54:.42;
            if(water)tube(pose,vertices,points,width,segmented,event.getPackedLight(),false);
            else {
                var edit=profile.at(i+offset); shape(points,edit,0);
                sculptTube(pose,vertices,points,width*(1+.14*drain)*edit.width(),segmented,event.getPackedLight(),false,stage,drain,layered,edit,profile.material());
            }
        }
        });
    }

    private static Vec3[] guardPoints(int limb, int count, boolean segmented, boolean alternate, float amount) {
        double side = limb % 2 == 0 ? -1 : 1;
        double rise = segmented ? .62 : count > 4 ? 1 - 2.0 * (limb / 2) / (count / 2 - 1) : limb < 2 ? 1 : -1;
        double retract = (1 - amount) * .65;
        Vec3[] points = {
                new Vec3(side * (.76 + retract), -.55, -.82),
                new Vec3(side * (.58 + retract), rise * .32, -1.12),
                new Vec3(side * (.33 + retract), rise * .21, -1.4),
                new Vec3(side * (.16 + retract), rise * .12, -1.66),
                new Vec3(side * (-.12 + retract), -rise * .06, -1.66),
                new Vec3(side * (-.37 + retract), -rise * .29, -1.58)
        };
        if (alternate && segmented) {
            for (int j = 0; j < points.length; j++) points[j] = points[j].multiply(1.45, 1.05, 1);
        }
        return points;
    }

    /** Appendages are rooted to the animated back and follow the restrained target. */
    private void submitGrab(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState player,Grab grab,MagicClient.Pose cast,MagicClient.TendrilPose form){
        var game=Minecraft.getInstance();var entity=game.level.getEntity(player.id);if(entity==null)return;
        float partial=player.partialTick;
        double age=game.level.getGameTime()-cast.start()+partial;
        double reveal=form!=null?1:Math.clamp(age/7,0,1);
        int stage=form==null?2:form.anatomy();
        float drain=form==null?0:form.drain(game.level.getGameTime(),partial);
        double reach=Math.clamp((age-2)/6,0,1);
        var victim=game.level.getEntity(grab.victim());
        Vec3 target=victim instanceof net.minecraft.world.entity.LivingEntity held&&held.isAlive()
            ?held.getPosition(partial).add(0,held.getBbHeight()*.5,0)
            :grab.previous().lerp(grab.target(),Math.clamp((game.level.getGameTime()-grab.tick()+partial+1)/2,0,1));
        Vec3 delta=target.subtract(entity.getPosition(partial));
        Vec3 forward=Vec3.directionFromRotation(0,player.bodyRot),left=new Vec3(0,1,0).cross(forward);
        var body=getParentModel().body;
        Vec3 modelTarget=new Vec3(delta.dot(left),1.50-delta.y,-delta.dot(forward)).subtract(body.x/16d,body.y/16d,body.z/16d);
        var rot=new org.joml.Quaternionf().rotationZYX(body.zRot,body.yRot,body.xRot).conjugate();
        var local=new org.joml.Vector3f((float)modelTarget.x,(float)modelTarget.y,(float)modelTarget.z).rotate(rot);
        Vec3 end=new Vec3(local.x(),local.y(),local.z());
        int armored=form==null?0:form.centipedeCount();
        int flexible=form==null?4:form.limbCount()-armored;
        Vec3[][] limbs=new Vec3[armored+flexible][];
        for(int i=0;i<limbs.length;i++){
            int side=i%2==0?-1:1;boolean upper=(i-armored)%4<2;
            if(i<armored){limbs[i]=armoredIdle(side,(float)age+i*5,armored,stage==5?1:0);continue;}
            int limb=i-armored;
            Vec3[] points=stage>=6?advancedIdle(stage,limb,(float)age,false):idle(side,upper,(float)age+i*5);
            Vec3 origin=points[0];
            double halfWidth=victim==null?.23:Math.min(.23,victim.getBbWidth()*.25);
            double halfHeight=victim==null?.24:Math.min(.24,victim.getBbHeight()*.15);
            Vec3 tip=end.add(side*halfWidth,upper?-halfHeight:halfHeight,0);
            for(int j=1;j<points.length;j++){
                double u=j/(double)(points.length-1);
                double spread = i >= 4 ? 1.5 : 1.05;
                Vec3 bent=origin.lerp(tip,u).add(side*Math.sin(Math.PI*u)*spread,(upper?-.8:.72)*Math.sin(Math.PI*u),.65*Math.sin(Math.PI*u));
                points[j]=origin.lerp(points[j].lerp(bent,reach),reveal);
            }
            limbs[i]=points;
        }
        stack.pushPose();body.translateAndRotate(stack);
        submitAbilityAnatomy(stack,collector,light,limbs,armored,stage,drain,Math.max(.02,reveal),KaguneProfiles.render(player.id,stage),true,player.id);
        stack.popPose();
    }
    private static float pulse(float elapsed, float duration) {
        return elapsed >= 0 && elapsed < duration ? Mth.sin(elapsed / duration * Mth.PI) : 0;
    }

    /** Reuse the four ordinary kagune meshes and their actual back roots.
     * Local positive Z and X point opposite the forward/right dodge axes. */
    private void submitVault(PoseStack stack,SubmitNodeCollector collector,int light,MagicClient.DirectionalDodge d,MagicClient.TendrilPose form,int owner){
        float t=d.progress();
        float reveal=form!=null?1:Math.clamp(Math.min(t/.18f,(1-t)/.32f),0,1);
        int stage=form==null?2:form.anatomy();
        int armored=form==null?0:form.centipedeCount();
        float drain=form==null?0:form.drain(Minecraft.getInstance().level.getGameTime(),0);
        reveal=reveal*reveal*(3-2*reveal);
        float push=(float)Math.sin(Math.PI*Math.clamp(t/.78f,0,1));
        Vec3[][] limbs=new Vec3[form==null?1:form.limbCount()][];
        for(int i=0;i<limbs.length;i++){
            boolean upper=(i-armored)%4<2;int side=i%2==0?-1:1;
            Vec3[] points=i<armored?armoredIdle(side,t*15+i*5,armored,stage==5?1:0):stage>=6?advancedIdle(stage,i,t*15,true):idle(side,upper,t*15+i*5);
            Vec3 origin=points[0];
            for(int j=1;j<points.length;j++){
                double u=j/(double)(points.length-1);
                Vec3 spring=armored==1&&i==0?centipedeSpring(origin,d.right(),d.forward())[j]:
                    origin.add(side*(.16+.66*u),(i<armored?1.38:1.65)*u,
                    .24*Math.sin(Math.PI*u)).add(d.right()*2.0*u,0,d.forward()*2.0*u);
                points[j]=origin.lerp(points[j].lerp(spring,push),reveal);
            }
            limbs[i]=points;
        }
        final float width=Math.max(.02f,reveal);
        stack.pushPose();
        getParentModel().body.translateAndRotate(stack);
        submitAbilityAnatomy(stack,collector,light,limbs,armored,stage,drain,width,KaguneProfiles.render(owner,stage),false,owner);
        stack.popPose();
    }

    private static void submitAbilityAnatomy(PoseStack stack,SubmitNodeCollector collector,int light,
                                             Vec3[][] limbs,int armored,int stage,float rawDrain,double width,KaguneProfiles.Profile profile,boolean preserveTarget,int owner){
        float drain=profile.strain(rawDrain);
        for(int i=0;i<limbs.length;i++)shape(limbs[i],profile.at(i),preserveTarget&&i>=armored&&i<armored+4?1:0);
        KagunePreviewScreen.captureSpline(owner,stack,limbs);
        boolean layered=dev.maxmod.BloodVitality.layeredMaterial();
        boolean bloom=layered&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy();
        var preview = KagunePreviewScreen.current(owner);
        boolean nativeShell = armored > 0 && (preview == null || !preview.originalMesh())
                && nativeMaterial(profile.material(), KaguneProfiles.TextureSlot.SHELL);
        var level = Minecraft.getInstance().level;
        float tick = level == null ? 0 : KagunePreviewScreen.textureClock(level.getGameTime()) % 24_000;
        if (nativeShell) {
            var tails = new KaguneCarapace.Tail[armored];
            for (int i = 0; i < armored; i++) tails[i] = KaguneCarapace.tail(limbs[i], (float) width,
                    (armored == 1 ? .40 : .39) * (1 + .12 * drain), profile.at(i), profile.material().aspect());
            KaguneCarapace.submit(stack, collector, light, tails, profile.material(), tick);
        }
        var live = MagicClient.tendrils(owner);
        boolean blood = live != null && live.shape() == KaguneForm.BLOOD;
        boolean frayed = blood && live.stage() == KaguneForm.BLOOD_FRAYED;
        for(int group=nativeShell ? 1 : 0;group<2;group++){
            final boolean chitin=group==0;
            final int from=chitin?0:armored,to=chitin?armored:limbs.length;
            if(from>=to)continue;
            SubmitNodeCollector.CustomGeometryRenderer geometry=(pose,out)->{
                for(int i=from;i<to;i++)
                    sculptTube(pose,out,limbs[i],width*(chitin?2.55:blood?KaguneForm.bloodWidth(live.stage()):stage==6?.72:1)*profile.at(i).width(),chitin,light,false,stage,drain,layered,profile.at(i),profile.material());
            };
            SpellGeometry.submit(collector,stack,chitin?(layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.SHELL,false):ARMOR):(layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,false):KAGUNE),geometry);
            if(bloom)SpellGeometry.submitEmission(collector,stack,PortalMaterials.kaguneLayer(profile.material(),chitin?KaguneProfiles.TextureSlot.SHELL:KaguneProfiles.TextureSlot.FLEXIBLE,true),geometry);
        }
        if (frayed && (preview == null || !preview.originalMesh())) {
            submitFrays(stack, collector, light, limbs, profile, tick, i -> width);
        }
    }

    /** Preserve exact contact anchors where an ability already targets an entity. */
    private static void shape(Vec3[] points,KaguneProfiles.Limb edit,float preserveEnd){
        Vec3 root=points[0];
        for(int j=1;j<points.length;j++){
            double u=j/(double)(points.length-1),weight=1-preserveEnd*u;
            Vec3 delta=points[j].subtract(root);
            var point=edit.point(j);
            Vec3 changed=root.add(delta.x*edit.length()*edit.spread()+point.x(),delta.y*edit.length()+edit.lift()*u+point.y(),delta.z*edit.length()+point.z());
            points[j]=points[j].lerp(changed,weight);
        }
    }

    private static Vec3[] advancedIdle(int anatomy, int limb, float now, boolean moving) {
        int side = limb % 2 == 0 ? -1 : 1;
        int pair = limb / 2;
        int pairs = dev.maxmod.KaguneAnatomy.limbs(anatomy) / 2;
        double spread = pairs <= 1 ? 0 : pair / (double)(pairs - 1);
        double length = anatomy == 6 ? 1.15 : anatomy == 7 ? 1.55 : 1.85;
        double sway = Math.sin(now * .10 + limb * 1.3) * (anatomy == 6 ? .045 : .10);
        Vec3 start = new Vec3(side * (.12 + .035 * pair), .56 + .045 * pair, .15);
        Vec3[] points = new Vec3[6];
        points[0] = start;
        for (int j = 1; j < points.length; j++) {
            double t = j / 5d;
            double fan = (spread * 2 - 1);
            double x = side * length * (Math.sin(t * 1.75) * (.72 + .20 * spread));
            double y = length * fan * t + sway * t;
            double z = .35 + length * Math.sin(t * Math.PI * .83) * (moving ? .78 : .46);
            points[j] = start.add(x, y, z);
        }
        return points;
    }

    private static Vec3 root(int side, boolean upper) {
        return new Vec3(side * (upper ? 0.13 : 0.19), upper ? 0.55 : 0.72, 0.14);
    }

    private static Vec3[] refinedIdle(int i,float now){
        int side=i%2==0?-1:1;boolean upper=i<2;
        Vec3[] points=idle(side,upper,now+i*8);
        Vec3 anchor=points[0];
        for(int j=1;j<points.length;j++){
            double t=j/(double)(points.length-1);
            points[j]=anchor.add(points[j].subtract(anchor).multiply(1.92,upper?1.44:1.10,1.65))
                    .add(side*.18*t,(.18+.13*Math.sin(now*.21-j*.86+i*2))*t,(.25+.20*Math.cos(now*.17-j*.84+i*2))*t);
        }
        return points;
    }
    /** Same four paths in both directions: unwrap the fused stalk and palm, then fan into idle tendrils. */
    private void submitRefinedMorph(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState player,
                                   MagicClient.TendrilPose form,float age){
        float t=KaguneMotion.refinedUnravel(age,form.shape()==KaguneForm.REFINED_TENDRIL);
        float clock=(Minecraft.getInstance().level.getGameTime()%24000+player.partialTick)*dev.maxmod.BloodVitality.animationSpeed();
        int side=player.mainArm==net.minecraft.world.entity.HumanoidArm.LEFT?1:-1;
        int refinement=MagicClient.kaguneResource(player.id);
        var profile=KaguneProfiles.render(player.id,form.anatomy());
        Vec3[] fused=KaguneModels.clawArm(side,clock,0,0,3,0,null,-1,false);
        Vec3[][] paths=new Vec3[4][];
        for(int i=0;i<4;i++){
            Vec3[] idle=refinedIdle(i,clock);
            paths[i]=new Vec3[6];
            float split=KaguneMotion.ease((t-i*.045f)/(.865f));
            for(int j=0;j<6;j++){
                double u=j/5d,a=i*Math.TAU/4+u*2.3*(1-t);
                Vec3 braid=fused[j].add(Math.cos(a)*.10*u,Math.sin(a)*.10*u,0);
                paths[i][j]=braid.lerp(idle[j],split);
            }
        }
        boolean layered=dev.maxmod.BloodVitality.layeredMaterial();
        stack.pushPose();getParentModel().body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,KaguneMesh.SOLID,(pose,out)->{
            var mesh=new KaguneMesh(pose,out,light,profile.material());
            KaguneModels.morphPalm(mesh,fused,1-KaguneMotion.ease(t/.55f),clock,profile,refinement);
        });
        SubmitNodeCollector.CustomGeometryRenderer strands=(pose,out)->{
            for(int i=0;i<4;i++){
                double width=KaguneMotion.ease(t/.44f)*.72*1.82*(1+.075*refinement)*profile.at(i).width();
                if(width>.015)sculptTube(pose,out,paths[i],width,false,light,false,2,0,layered,profile.at(i),profile.material());
            }
        };
        SpellGeometry.submit(collector,stack,layered?PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,false):KAGUNE,strands);
        if(layered&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(collector,stack,PortalMaterials.kaguneLayer(profile.material(),KaguneProfiles.TextureSlot.FLEXIBLE,true),strands);
        stack.popPose();
    }
    private static Vec3[] idle(int side, boolean upper, float time) {
        double sway = Mth.sin(time * 0.15f) * 0.13;
        double ripple = Mth.cos(time * 0.2f) * 0.15;
        return new Vec3[] {
                root(side, upper), new Vec3(side * 0.34, 0.66, 0.44),
                new Vec3(side * 0.78, upper ? 0.26 : 1.02, 0.72),
                new Vec3(side * 1.12, (upper ? -0.31 : 1.22) + sway, 0.70),
                new Vec3(side * 1.32, (upper ? -0.64 : 0.99) + sway, 0.31 + ripple),
                new Vec3(side * 1.22, (upper ? -0.89 : 0.68) + sway, 0.02 + ripple)
        };
    }

    private static Vec3[] frenzyIdle(int side, int pair, float tick) {
        Vec3 anchor = new Vec3(side * (.072 + pair * .014), .55 + pair * .044, .18 + pair * .019);
        Vec3[] path = switch (pair) {
            case 0 -> new Vec3[]{anchor, new Vec3(side * .47, .30, .50), new Vec3(side * .86, -.60, .87),
                    new Vec3(side * 1.17, -1.95, .68), new Vec3(side * 2.06, -2.94, .37), new Vec3(side * 1.78, -3.38, -.29)};
            case 1 -> new Vec3[]{anchor, new Vec3(side * .62, .47, .72), new Vec3(side * 1.51, -.06, 1.16),
                    new Vec3(side * 2.59, -.67, .82), new Vec3(side * 3.32, -1.38, .23), new Vec3(side * 3.64, -2.17, -.69)};
            case 2 -> new Vec3[]{anchor, new Vec3(side * .69, .73, .63), new Vec3(side * 1.66, .75, .98),
                    new Vec3(side * 2.87, .90, .65), new Vec3(side * 3.48, .70, -.37), new Vec3(side * 3.99, .28, -.98)};
            default -> new Vec3[]{anchor, new Vec3(side * .40, .91, .48), new Vec3(side * .91, 1.21, .31),
                    new Vec3(side * 1.85, 1.31, -.18), new Vec3(side * 2.61, 1.13, -.88), new Vec3(side * 3.25, .85, -1.65)};
        };
        for (int i = 1; i < path.length; i++) {
            double t = i / (double) (path.length - 1);
            double phase = tick * (.138 + .012 * pair) - 2.05 * i + side * .91 + pair * 1.67;
            path[i] = path[i].add(side * t * .13 * Math.cos(phase), t * .20 * Math.sin(phase),
                    t * .26 * Math.sin(phase * .92 - .77));
        }
        return path;
    }

    private static void submitFrays(PoseStack stack, SubmitNodeCollector collector, int light,
                                   Vec3[][] limbs, KaguneProfiles.Profile profile, float tick,
                                   java.util.function.IntToDoubleFunction growth) {
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, light, profile.material());
            for (int i = 0; i < limbs.length; i++) {
                double reveal = growth.applyAsDouble(i);
                if (reveal > .025) fray(mesh, limbs[i], reveal * profile.at(i).width(), tick, i);
            }
        });
    }

    private static void fray(KaguneMesh mesh, Vec3[] points, double growth, float tick, int limb) {
        for (int strand = 0; strand < 3; strand++) {
            double t = .49 + strand * .16 + (limb % 3) * .026;
            Vec3 root = spline(points, t);
            Vec3 direction = spline(points, t + .07).subtract(root).normalize();
            var frame = KaguneMesh.Basis.along(direction);
            double phase = tick * .19 - strand * 1.56 + limb * 1.52;
            double sign = (strand + limb) % 2 == 0 ? -1 : 1;
            double length = growth * (.31 + .14 * strand + .065 * (limb % 3));
            double drift = sign * length * (.43 + .16 * Math.sin(phase));
            Vec3 bend = frame.point(root, drift * .39, length * (.085 + .12 * Math.cos(phase)), length * .52);
            Vec3 tip = frame.point(root, drift, length * (.12 + .23 * Math.sin(phase + 1.2)), length);
            mesh.taper(root, bend, .031 * growth, .021 * growth, .016 * growth, .011 * growth, KaguneMesh.MUSCLE);
            mesh.taper(bend, tip, .016 * growth, .011 * growth, .002, .001, KaguneMesh.STINGER);
        }
    }

    private static Vec3[] longLimbs(int side, boolean upper, float now, boolean striding, boolean climbing, boolean moving, float walkCycle) {
        double sway = Math.sin(now * .18 + side + (upper ? 1.6 : 0)) * .28;
        if (striding) {
            double phase = (climbing ? now * .48 : walkCycle * 1.55) + (side < 0 ? Math.PI : 0) + (upper ? Math.PI : 0);
            double step = moving ? Math.sin(phase) : 0;
            double reach = (upper ? -1.44 : 1.48) + step * .51;
            double lift = moving ? Math.max(0, Math.cos(phase)) * .48 : 0;
            if (climbing) {
                double endY = (upper ? -1.15 : 1.78) + step * .48;
                return new Vec3[]{
                        root(side, upper), new Vec3(side * .72, .54, .52), new Vec3(side * 1.45, endY * .61, .21),
                        new Vec3(side * 1.35, endY * .93, -.51), new Vec3(side * 1.08, endY, -.86 - lift * .35),
                        new Vec3(side * .96, endY + .19, -.94)
                };
            }
            return new Vec3[]{
                    root(side, upper), new Vec3(side * .73, .48, upper ? .10 : .52), new Vec3(side * 1.28, .94, upper ? -.52 : .91),
                    new Vec3(side * 1.65, 2.30, reach * .77), new Vec3(side * 1.92, 3.67 - lift, reach),
                    new Vec3(side * 1.82, 4.39 - lift, reach + (upper ? -.26 : .26))
            };
        }
        Vec3[] points = idle(side, upper, now);
        for (int i = 1; i < points.length; i++) points[i] = points[i].multiply(1.85, 1.52, 1.55).add(0, sway, 0);
        return points;
    }

    private static void attachSupport(net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.Entity entity,
                                      Vec3 feet,float yaw,Vec3[] points,boolean climbing){
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=forward.cross(new Vec3(0,1,0));
        Vec3 tip=points[points.length-1],base=feet.add(0,1.50,0);
        Vec3 column=base.add(right.scale(tip.x)).subtract(forward.scale(tip.z));
        Vec3 start=climbing?base.add(right.scale(tip.x*.60)).add(0,-tip.y*.55,0):column.add(0,.8,0);
        Vec3 end=climbing?start.add(forward.scale(4)):column.add(0,-5,0);
        var hit=level.clip(new net.minecraft.world.level.ClipContext(start,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,entity));
        var roof=level.clip(new net.minecraft.world.level.ClipContext(base,base.add(0,4.5,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,entity));
        if(!climbing && roof.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK && roof.getDirection()==net.minecraft.core.Direction.DOWN){
            Vec3 upper=base.add(right.scale(tip.x*.75)).subtract(forward.scale(tip.z*.65));
            var candidate=level.clip(new net.minecraft.world.level.ClipContext(upper,upper.add(0,5,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,entity));
            if(candidate.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)hit=candidate;
        }
        if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK)return;
        Vec3 offset=hit.getLocation().subtract(base);
        offset=offset.add(hit.getDirection().getStepX()*.045,hit.getDirection().getStepY()*.045,hit.getDirection().getStepZ()*.045);
        Vec3 correction=new Vec3(offset.dot(right),-offset.y,-offset.dot(forward)).subtract(tip);
        if(correction.lengthSqr()>36)return;
        for(int j=1;j<points.length;j++)points[j]=points[j].add(correction.scale(Math.pow(j/(double)(points.length-1),2)));
    }

    private static void clipToFloor(net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.Entity entity,
                                    Vec3 feet, float yaw, Vec3[] points) {
        Vec3 forward = Vec3.directionFromRotation(0, yaw);
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        for (int i = 1; i < points.length; i++) {
            Vec3 point = points[i];
            Vec3 column = feet.add(right.scale(point.x)).subtract(forward.scale(point.z));
            var hit = level.clip(new net.minecraft.world.level.ClipContext(column.add(0, .82, 0), column.add(0, -4.8, 0),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) continue;
            double limit = feet.y + 1.50 - hit.getLocation().y - (i < 4 ? .23 : .16);
            points[i] = point.with(net.minecraft.core.Direction.Axis.Y, Math.min(point.y, limit));
        }
    }

    private static Vec3[] strike(int side, boolean upper, float distance, boolean alternate, boolean slam) {
        double elevation = upper ? 0.08 : 0.69;
        double reach = Mth.clamp(distance, 1.4, alternate ? 12 : 7);
        return new Vec3[] {
                root(side, upper), new Vec3(side * 0.46, 0.56, 0.32),
                new Vec3(side * 0.94, elevation, -reach * 0.12),
                new Vec3(side * 0.73, slam ? -1.55 : elevation - 0.1, -reach * 0.39),
                new Vec3(side * 0.43, elevation + 0.02, -reach * 0.70),
                new Vec3(side * 0.03, slam ? 2.3 : elevation + 0.12, -reach)
        };
    }

    private static Vec3[] spring(int side, boolean upper) {
        return new Vec3[] {
                root(side, upper), new Vec3(side * 0.32, 0.78, 0.45),
                new Vec3(side * 0.69, 1.13, 0.74), new Vec3(side * 0.87, 1.52, upper ? 0.92 : 0.30),
                new Vec3(side * 0.65, 1.93, upper ? 0.9 : -0.17), new Vec3(side * 0.42, 2.24, upper ? 0.71 : -0.28)
        };
    }

    private static Vec3[] shield(int side, boolean upper) {
        return new Vec3[] {
                root(side, upper), new Vec3(side * 0.61, 0.63, 0.29),
                new Vec3(side * 0.81, upper ? 0.05 : 1.14, -0.24),
                new Vec3(side * 0.51, upper ? 0.03 : 1.18, -0.71),
                new Vec3(side * -0.12, upper ? 0.73 : 0.45, -0.91),
                new Vec3(side * -0.64, upper ? 1.27 : -0.03, -0.81)
        };
    }

    private static Vec3[] centipedeSpring(Vec3 root,double right,double forward){
        return new Vec3[]{root,root.add(-.42,.15,.56),root.add(-.78,.58,1.05),
            root.add(-.54,1.22,1.34),root.add(-.18,1.75,1.20),
            root.add(.14-right*.8,2.15,1.14+forward*.75)};
    }

    private static Vec3[] armoredIdle(int side, float time, int tails, float spread) {
        double sway = Mth.sin(time * .12f) * .16;
        if (tails == 1) {
            return new Vec3[]{
                    new Vec3(0, .65, .15), new Vec3(-.46, .58, .88),
                    new Vec3(-.84, -.39, 1.22), new Vec3(-.52, -1.52 + sway, .57),
                    new Vec3(.39, -1.54 + sway, -.99), new Vec3(.92, -.17 + sway, -2.48)
            };
        }
        return new Vec3[]{
                new Vec3(side * .13, .64, .16), new Vec3(side * (.54 + .16 * spread), .47, .68),
                new Vec3(side * (1.12 + .51 * spread), -.24 + .65 * spread, .85),
                new Vec3(side * (1.58 + 1.00 * spread), -.97 + .79 * spread + sway, .57),
                new Vec3(side * (1.34 + 1.72 * spread), -1.22 + .77 * spread + sway, -.03),
                new Vec3(side * (.89 + 2.41 * spread), -.66 - .25 * spread + sway, -.93 + .47 * spread)
        };
    }

    private static Vec3[] combinedTendril(int side, boolean upper, float time) {
        double wave = Mth.sin(time * .16f) * .16;
        double inset = dev.maxmod.BloodVitality.combinedInset();
        return new Vec3[]{
                new Vec3(side * .1, upper ? .57 : .71, .195),
                new Vec3(side * .67, upper ? .17 : .91, .47),
                new Vec3(side * (1.49 - .4 * inset), upper ? -.47 : 1.14, .69),
                new Vec3(side * (2.49 - .6 * inset), upper ? -.86 + wave : 1.22 + wave, .62),
                new Vec3(side * (3.09 - .8 * inset), upper ? -1.42 + wave : .92 + wave, .26),
                new Vec3(side * (3.33 - inset), upper ? -2.20 + wave : .31 + wave, -.31)
        };
    }

    private static Vec3[] armoredStrike(int side, float distance, boolean slam, float time, boolean evolved) {
        double reach = Mth.clamp(distance, 1.3, evolved ? 12 : 6.5);
        double across = slam ? side * .20 : side * Mth.lerp(Mth.clamp((time - 3) / 10, 0, 1), 2.5, -2.1);
        return new Vec3[]{
                root(side, true), new Vec3(side * .60, .32, .24),
                new Vec3(side * .94, slam ? -.86 : .17, -reach * .18),
                new Vec3(across * .83, slam ? -1.48 : .40, -reach * .43),
                new Vec3(across, slam ? -.53 : .64, -reach * .72),
                new Vec3(across, slam ? 1.63 : .81, -reach)
        };
    }

    private static void maskVertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float u, float v, int light) {
        out.addVertex(pose, x, y, -.286f).setColor(0xffffffff).setUv(u, v)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 0, -1);
    }

    static Vec3 spline(Vec3[] points, double progress) {
        double step = Math.clamp(progress, 0, 1) * (points.length - 1);
        int section = Math.min(points.length - 2, (int) step);
        double t = step - section;
        Vec3 p0=points[Math.max(0,section-1)],p1=points[section],p2=points[section+1],p3=points[Math.min(points.length-1,section+2)];
        return p1.scale(2).add(p2.subtract(p0).scale(t))
                .add(p0.scale(2).subtract(p1.scale(5)).add(p2.scale(4)).subtract(p3).scale(t*t))
                .add(p0.scale(-1).add(p1.scale(3)).subtract(p2.scale(3)).add(p3).scale(t*t*t)).scale(.5);
    }

    // New anatomy renderer: parallel-transported ring frame, stage-specific cross sections,
    // coherent longitudinal UV and individual articulated shell collars. Water/legacy attacks retain their old mesh.
    private static void sculptTube(PoseStack.Pose pose, VertexConsumer out, Vec3[] points, double width,
                                   boolean armor, int light, boolean floorAligned, int stage, float drain, boolean layered,KaguneProfiles.Limb edit,KaguneProfiles.Material material) {
        int detail=dev.maxmod.BloodVitality.segments(armor);
        int count=(points.length-1)*detail+1, sides=armor?8:stage==6?6:8;
        Vec3[] spine=new Vec3[count];
        double[] radii=new double[count];
        for(int i=0;i<count;i++){
            int section=Math.min(points.length-2,i/detail);
            double t=(i-section*detail)/(double)detail;
            Vec3 p=spline(points,i/(double)(count-1));
            if(floorAligned)p=p.with(net.minecraft.core.Direction.Axis.Y,
                    Math.clamp(p.y,Math.min(points[section].y,points[section+1].y),Math.max(points[section].y,points[section+1].y)));
            spine[i]=p;
            double profile=armor ? .79+.31*Math.pow(Math.max(0,Math.sin(Math.PI*t)),.75) : 1+.06*Math.sin(i*.7);
            radii[i]=Mth.lerp(t,RADII[section],RADII[section+1])*width*profile*Mth.lerp(t,edit.point(section).radius(),edit.point(section+1).radius());
        }
        Vec3[][] ring=new Vec3[count][sides]; Vec3 previous=null;
        for(int i=0;i<count;i++){
            Vec3 tangent=spine[Math.min(count-1,i+1)].subtract(spine[Math.max(0,i-1)]).normalize();
            if(tangent.lengthSqr()<.001)tangent=new Vec3(0,0,1);
            Vec3 a=previous==null?tangent.cross(Math.abs(tangent.y)>.85?new Vec3(1,0,0):new Vec3(0,1,0)):
                    previous.subtract(tangent.scale(previous.dot(tangent)));
            if(a.lengthSqr()<.001)a=tangent.cross(Math.abs(tangent.y)>.85?new Vec3(1,0,0):new Vec3(0,1,0));
            a=a.normalize(); previous=a;
            Vec3 b=tangent.cross(a).normalize();
            double aspect=(armor?.65:stage==6?.53:stage==7?.76:stage==8?.70:.86)*material.aspect();
            for(int k=0;k<sides;k++){
                double angle=k*Math.PI*2/sides;
                double ridge=1+material.ridge()*(armor?.21:.12+drain*.12)*Math.cos(angle*(armor?4:stage==6?2:3));
                ring[i][k]=spine[i].add(a.scale(Math.cos(angle)*radii[i]*ridge)).add(b.scale(Math.sin(angle)*radii[i]*aspect*ridge));
            }
        }
        int color=layered?anatomyColor(stage,armor,drain,material):0xffffffff;
        boolean fibers = layered && !armor && nativeMaterial(material, KaguneProfiles.TextureSlot.FLEXIBLE);
        float textureBand = fibers ? 128 : 0;
        // Close both ends of the mesh rather than exposing the unrendered interior.
        float band=layered?glowOffset(material.glow(armor)):0;
        for(int cap:new int[]{0,count-1}){
            Vec3 n=spine[cap].subtract(spine[cap==0?1:count-2]).normalize();
            for(int k=0;k<sides;k++){
                int j=(k+1)%sides;Vec3 p=ring[cap][k],q=ring[cap][j];
                float u=band+k/(float)sides,v=band+(k+1)/(float)sides;
                if(cap==0){Vec3 swap=p;p=q;q=swap;float f=u;u=v;v=f;}
                coloredVertex(pose,out,p,u,textureBand,n,light,color);coloredVertex(pose,out,q,v,textureBand,n,light,color);
                coloredVertex(pose,out,spine[cap],(u+v)*.5f,textureBand+.5f,n,light,color);coloredVertex(pose,out,spine[cap],(u+v)*.5f,textureBand+.5f,n,light,color);
            }
        }
        for(int i=1;i<count;i++){
            float v0=textureBand+(layered?(i-1)/(float)detail:(i-1)%detail/(float)detail);
            float v1=v0+1f/detail;
            for(int k=0;k<sides;k++){
                int n=(k+1)%sides;
                Vec3 normal=ring[i][k].add(ring[i][n]).scale(.5).subtract(spine[i]).normalize();
                float offset=layered?glowOffset(material.glow(armor)):0;
                float u0=offset+k/(float)sides,u1=offset+(k+1)/(float)sides;
                coloredVertex(pose,out,ring[i-1][k],u0,v0,normal,light,color);
                coloredVertex(pose,out,ring[i-1][n],u1,v0,normal,light,color);
                coloredVertex(pose,out,ring[i][n],u1,v1,normal,light,color);
                coloredVertex(pose,out,ring[i][k],u0,v1,normal,light,color);
                if (armor && i % detail == detail / 2 && (k == 0 || k == sides / 2) && radii[i] > .055) {
                    Vec3 axis = spine[i + 1].subtract(spine[i - 1]).normalize();
                    Vec3 base = ring[i][k];
                    Vec3 radial = base.subtract(spine[i]).normalize();
                    double size = radii[i];
                    Vec3 knee = base.add(radial.scale(size * (.77 + drain * .25))).subtract(axis.scale(size * .31));
                    Vec3 tip = knee.add(radial.scale(size * .43)).add(axis.scale(size * .95));
                    Vec3 span = axis.cross(radial).normalize().scale(size * .23);
                    plate(pose, out, base.add(span), knee.add(span.scale(.45)), knee.subtract(span.scale(.45)),
                            base.subtract(span), knee.lerp(base, .31).add(axis.scale(size * .21)), color, light, band);
                    plate(pose, out, knee.add(span.scale(.45)), tip, tip.lerp(knee, .04),
                            knee.subtract(span.scale(.45)), knee.lerp(tip, .29).add(axis.scale(size * .17)), color, light, band);
                }
            }
        }
    }
    // Reserve disjoint UV bands; shader decodes the uniform gain without overloading strain alpha.
    private static float glowOffset(float gain){return 2f*Math.round(Math.clamp(gain,0,2)*16);}
    static int nativeTint(int stage,boolean armor){
        return armor?0x59313b:switch(stage){
            case 1 -> 0xa92c47; case 2 -> 0xd73c50; case 3,4,5 -> 0xa92242;
            case 6 -> 0x471a2d; case 7 -> 0xb32a45; case 8 -> 0xe04b5b; default -> 0xa92c47;
        };
    }
    private static int anatomyColor(int stage,boolean armor,float drain,KaguneProfiles.Material material){
        return Math.round(Math.clamp(drain,0,1)*255)<<24|material.tint(armor,nativeTint(stage,armor));
    }
    private static void coloredVertex(PoseStack.Pose pose,VertexConsumer out,Vec3 at,float u,float v,Vec3 normal,int light,int color){
        out.addVertex(pose,(float)at.x,(float)at.y,(float)at.z).setColor(color).setUv(u,v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose,(float)normal.x,(float)normal.y,(float)normal.z);
    }
    // Reference silhouette: one eye in a domed orbital shell, a hooked outer temple,
    // a split curved cheek ridge and a single long tapered lower plate. Not a cloth mask.
    private static void kanekiMask(PoseStack.Pose pose, VertexConsumer out, int stage, float strain, float reveal, int light) {
        if(reveal<.12f)return;
        int ink=0xff0d0b13, shell=0xff191321, lilac=0xff36283f, edge=0xff50405e;
        double g=KaguneMotion.ease(reveal);
        // A continuous curved face surface wraps from the centerline around the outside temple.
        Vec3[][] bands={
            {new Vec3(-.025,-.475,-.300),new Vec3(.085,-.507,-.340),new Vec3(.186,-.486,-.333),new Vec3(.265,-.457,-.285),new Vec3(.302,-.435,-.13),new Vec3(.301,-.42,.045)},
            {new Vec3(-.058,-.356,-.326),new Vec3(.044,-.388,-.398),new Vec3(.164,-.385,-.416),new Vec3(.265,-.36,-.348),new Vec3(.314,-.342,-.16),new Vec3(.320,-.33,.09)},
            {new Vec3(-.098,-.241,-.341),new Vec3(.035,-.254,-.411),new Vec3(.171,-.254,-.390),new Vec3(.270,-.24,-.306),new Vec3(.320,-.23,-.13),new Vec3(.293,-.205,.095)},
            {new Vec3(-.123,-.177,-.372),new Vec3(.023,-.162,-.435),new Vec3(.144,-.172,-.388),new Vec3(.231,-.166,-.305),new Vec3(.259,-.17,-.125),new Vec3(.254,-.148,.055)}
        };
        for(int y=0;y<bands.length-1;y++)for(int x=0;x<bands[y].length-1;x++)
            maskQuad(pose,out,bands[y][x],bands[y][x+1],bands[y+1][x+1],bands[y+1][x],
                    x==1&&y==0?lilac:y==1&&x==2?lilac:x==0?ink:shell,light);
        // Uneven hooked crown segments, joined to the upper edge of the main shell.
        double[] height={.066,.115,.056,.081,.04};
        for(int i=0;i<5;i++){
            Vec3 p=bands[0][i],q=bands[0][i+1];
            Vec3 apex=p.lerp(q,.48).add(i==3?.035:0,-height[i]*g,.025);
            plate(pose,out,p,q,bands[1][i+1],bands[1][i],apex,i%2==0?lilac:shell,light);
        }
        Vec3 hook=new Vec3(.303,-.10,.055);
        plate(pose,out,bands[1][4],bands[1][5],hook,bands[2][4],new Vec3(.365,-.235,-.025),shell,light);
        // Two swept cheek planes converge on the tapered plate below the jaw.
        Vec3 nose=new Vec3(-.123,-.177,-.372),crease=new Vec3(.025,-.10,-.464),outer=bands[3][3];
        Vec3 jawL=new Vec3(-.060,-.005,-.368),jawR=new Vec3(.135,.017,-.381),tip=new Vec3(.025,.245*g,-.394);
        plate(pose,out,nose,bands[3][1],outer,jawR,crease,lilac,light);
        maskQuad(pose,out,nose,crease,jawR,jawL,ink,light);
        plate(pose,out,jawL,crease,jawR,tip,new Vec3(.031,.039,-.450),shell,light);
        maskQuad(pose,out,jawL,new Vec3(.027,.035,-.453),tip,new Vec3(.005,.102,-.408),ink,light);
        if(stage>=4)plate(pose,out,outer,bands[3][4],hook,jawR,new Vec3(.28,-.08,-.19),shell,light);
        // Raised orbital ring with an inset black eye and small luminous crimson iris.
        Vec3 eye=new Vec3(.124,-.323,-.432);
        for(int i=0;i<16;i++){
            double u=i*Math.TAU/16,v=(i+1)*Math.TAU/16;
            Vec3 a=eye.add(Math.cos(u)*.096,Math.sin(u)*.090,.018);
            Vec3 b=eye.add(Math.cos(v)*.096,Math.sin(v)*.090,.018);
            Vec3 c=eye.add(Math.cos(v)*.071,Math.sin(v)*.066,-.012);
            Vec3 d=eye.add(Math.cos(u)*.071,Math.sin(u)*.066,-.012);
            maskQuad(pose,out,a,b,c,d,i<8?lilac:edge,light);
        }
        maskDisk(pose,out,eye.add(0,0,-.014),.071,ink,light);
        maskDisk(pose,out,eye.add(0,0,-.017),.037,0xff9e1534,0xf000f0);
        maskDisk(pose,out,eye.add(0,0,-.019),.023,0xffff3851,0xf000f0);
        maskDisk(pose,out,eye.add(0,0,-.022),.010,0xff27090f,0xf000f0);
    }

    private static void maskDisk(PoseStack.Pose pose,VertexConsumer out,Vec3 center,double radius,int color,int light){
        Vec3 normal=new Vec3(0,0,-1);
        for(int i=0;i<12;i++){
            double a=i*Math.TAU/12,b=(i+1)*Math.TAU/12;
            Vec3 p=center.add(Math.cos(a)*radius,Math.sin(a)*radius,0),q=center.add(Math.cos(b)*radius,Math.sin(b)*radius,0);
            for(Vec3 v:new Vec3[]{center,q,p,p})coloredVertex(pose,out,v,.5f,.5f,normal,light,color);
        }
    }

    private static void maskRect(PoseStack.Pose pose, VertexConsumer out, double x0,double y0,double x1,double y1,
                                 double z,int color,int light) {
        maskQuad(pose,out,new Vec3(x0,y0,z),new Vec3(x1,y0,z),new Vec3(x1,y1,z),new Vec3(x0,y1,z),color,light);
    }

    private static void maskQuad(PoseStack.Pose pose, VertexConsumer out, Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,int light) {
        Vec3 normal=b.subtract(a).cross(c.subtract(a)).normalize();
        for (Vec3 p : new Vec3[]{a,b,c,d}) coloredVertex(pose,out,p,.5f,.5f,normal,light,color);
        for (Vec3 p : new Vec3[]{d,c,b,a}) coloredVertex(pose,out,p,.5f,.5f,normal.scale(-1),light,color);
    }

    // Legacy custom-mask renderer retained for imported profiles.
    private static void sculptMask(PoseStack.Pose pose,VertexConsumer out,int stage,float strain,float reveal,int light){
        int cols=8,rows=8;
        for(int row=0;row<rows;row++)for(int col=0;col<cols;col++){
            boolean eye=row==3&&(col==1||col==2||col==5||col==6);
            if(eye)continue;
            boolean asymmetric=stage==3 && col<4;
            float required=asymmetric?.55f+(.45f*(3-col)/4f):stage==3&&row<2?.45f:stage==4&&row==0?.35f:0;
            if(strain<required)continue;
            double growth=Math.clamp(reveal*1.4-row*.045-col*.018,0,1);
            if(growth<.05)continue;
            double x0=(col-4)*.064,x1=x0+.064,y0=-.50+row*.064,y1=y0+.064;
            double edge=Math.abs(col-3.5)/3.5;
            double ridge=(stage==5?.040:.020)*growth*(1+.32*edge);
            double z0=-.268-ridge-(row==1||row==4?.018:0);
            int color=(row>=5&&col>=2&&col<=5)?0xffb4a5a0:0xffe1d7cd;
            Vec3 a=new Vec3(x0,y0,z0),b=new Vec3(x1,y0,z0),c=new Vec3(x1,y1,z0),d=new Vec3(x0,y1,z0);
            Vec3 mid=a.add(b).add(c).add(d).scale(.25).add(0,0,-.014*growth);
            Vec3[] v={a,b,c,d};
            for(int k=0;k<4;k++){
                Vec3 p=v[k],q=v[(k+1)%4],n=q.subtract(p).cross(mid.subtract(p)).normalize();
                if(n.z>0)n=n.scale(-1);
                maskVertex(pose,out,p,n,light,color);maskVertex(pose,out,q,n,light,color);
                maskVertex(pose,out,mid,n,light,color);maskVertex(pose,out,mid,n,light,color);
            }
        }
        // Complete Centipede closes the shell around the temples and back at high strain.
        // The original eye apertures remain uncovered.
        if(stage>=4){
            float cover=Math.clamp((strain+(stage==5?.50f:.10f))*.85f,0,1)*reveal;
            int color=0xffc6b5ab;
            for(int side:new int[]{-1,1})for(int row=0;row<4;row++){
                double growth=Math.clamp(cover*4-row,0,1);
                if(growth<.03)continue;
                double y=-.48+row*.115, x=side*(.265+.022*growth);
                Vec3 a=new Vec3(x,y,-.20),b=new Vec3(x,y,.12*growth),
                     c=new Vec3(x,y+.12,.12*growth),d=new Vec3(x,y+.12,-.20);
                Vec3 ridge=new Vec3(side*(.275+.040*growth),y+.06,-.06);
                plate(pose,out,a,b,c,d,ridge,color,light);
                if(stage==5&&strain>.40){
                    Vec3 p=new Vec3(side*.26,y,.252),q=new Vec3(side*.025,y,.267),
                         u=new Vec3(side*.025,y+.12,.267),v=new Vec3(side*.26,y+.12,.252);
                    plate(pose,out,p,q,u,v,new Vec3(side*.14,y+.06,.277+.030*growth),color,light);
                }
            }
        }
        // Angular cheek plates give the higher stages a real side silhouette.
        if(stage>=4)for(int side:new int[]{-1,1}){
            double extent=(stage==5?.12:.06)*reveal*(.55+.45*strain);
            Vec3 a=new Vec3(side*.23,-.30,-.28),b=new Vec3(side*(.25+extent),-.22,-.16),
                 c=new Vec3(side*.27,-.06,-.19),d=new Vec3(side*.22,-.09,-.28);
            int color=0xffcfc2b9;Vec3 n=new Vec3(side,0,-.4).normalize();
            coloredVertex(pose,out,a,0,0,n,light,color);coloredVertex(pose,out,b,1,0,n,light,color);
            coloredVertex(pose,out,c,1,1,n,light,color);coloredVertex(pose,out,d,0,1,n,light,color);
        }
    }

    private static void maskVertex(PoseStack.Pose pose,VertexConsumer out,Vec3 p,Vec3 n,int light,int color){
        coloredVertex(pose,out,p,(float)((p.x+.256)/.512),(float)((p.y+.50)/.512),n,light,color);
    }
    private static void tube(PoseStack.Pose pose, VertexConsumer output, Vec3[] points, double width,
                             boolean armor, int light, boolean floorAligned) {
        int detail = dev.maxmod.BloodVitality.segments(armor);
        int count = (points.length - 1) * detail + 1;
        Vec3[] spine = new Vec3[count];
        double[] radii = new double[count];
        for (int i = 0; i < count; i++) {
            int section = Math.min(points.length - 2, i / detail);
            float t = (i - section * detail) / (float) detail;
            Vec3 p0 = points[Math.max(0, section - 1)], p1 = points[section];
            Vec3 p2 = points[section + 1], p3 = points[Math.min(points.length - 1, section + 2)];
            spine[i] = p1.scale(2).add(p2.subtract(p0).scale(t))
                    .add(p0.scale(2).subtract(p1.scale(5)).add(p2.scale(4)).subtract(p3).scale(t * t))
                    .add(p0.scale(-1).add(p1.scale(3)).subtract(p2.scale(3)).add(p3).scale(t * t * t)).scale(.5);
            if (floorAligned) spine[i] = spine[i].with(net.minecraft.core.Direction.Axis.Y,
                    Math.clamp(spine[i].y, Math.min(p1.y, p2.y), Math.max(p1.y, p2.y)));
            double plate = armor ? (i % 3 == 0 ? .76 : 1.17) : 1;
            radii[i] = Mth.lerp(t, RADII[section], RADII[section + 1]) * width * plate;
        }
        Vec3[][] rings = new Vec3[count][4];
        for (int i = 0; i < count; i++) {
            Vec3 tangent = spine[Math.min(count - 1, i + 1)].subtract(spine[Math.max(0, i - 1)]).normalize();
            Vec3 reference = Math.abs(tangent.z) < 0.87 ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0);
            Vec3 a = tangent.cross(reference).normalize().scale(radii[i]);
            Vec3 b = tangent.cross(a).scale(0.72);
            rings[i][0] = spine[i].add(a);
            rings[i][1] = spine[i].add(b);
            rings[i][2] = spine[i].subtract(a);
            rings[i][3] = spine[i].subtract(b);
        }
        for (int i = 1; i < count; i++) {
            float v0 = (i - 1) % detail / (float) detail;
            float v1 = v0 + 1f / detail;
            for (int side = 0; side < 4; side++) {
                int next = (side + 1) % 4;
                Vec3 normal = rings[i][side].add(rings[i][next]).scale(.5).subtract(spine[i]).normalize();
                float u0 = side * .25f, u1 = u0 + .25f;
                vertex(pose, output, rings[i - 1][side], u0, v0, normal, light);
                vertex(pose, output, rings[i - 1][next], u1, v0, normal, light);
                vertex(pose, output, rings[i][next], u1, v1, normal, light);
                vertex(pose, output, rings[i][side], u0, v1, normal, light);
                if (armor && i % 3 == 1 && i < count - 3 && side % 2 == 0) {
                    Vec3 base = rings[i][side];
                    Vec3 point = base.add(base.subtract(spine[i]).scale(1.38)).lerp(spine[Math.min(i+2, count-1)], .18);
                    vertex(pose, output, base, .53f, .50f, normal, light);
                    vertex(pose, output, rings[i-1][side], .72f, .58f, normal, light);
                    vertex(pose, output, point, .70f, .95f, normal, light);
                    vertex(pose, output, point, .70f, .95f, normal, light);
                }
            }
        }
    }

    /** Folded shell facets, anchored to the torso, with actual raised ridges and thickness. */
    private static void kakujaPlates(PoseStack.Pose pose, VertexConsumer out,float coverage,int light,
                                     int stage,float drain,boolean layered,KaguneProfiles.Material material) {
        int color=layered?anatomyColor(stage,true,drain,material):0xffffffff;
        for(int side:new int[]{-1,1}){
            for(int row=0;row<5;row++){
                double grow=Math.clamp(coverage*5-row,0,1);
                if(grow<.02)continue;
                double y=.03+row*.14;
                double inner=side*.035,outer=side*(.12+.15*grow);
                Vec3 a=new Vec3(inner,y,.14),b=new Vec3(outer,y+.035,.16),
                        c=new Vec3(outer,y+.15,.18),d=new Vec3(inner,y+.16,.14);
                Vec3 ridge=new Vec3(side*(.08+.08*grow),y+.09,.15+.095*grow);
                plate(pose,out,a,b,c,d,ridge,color,light,layered?glowOffset(material.glow(true)):0);
            }
            // Shoulder and rib wrap only develop in the more mature shell or at high strain.
            double wrap=Math.clamp((coverage-.28)*1.55,0,1);
            if(wrap>.02){
                for(int row=0;row<3;row++){
                    double y=.035+row*.16,x=side*(.252+.038*wrap);
                    Vec3 a=new Vec3(side*.20,y,.12),b=new Vec3(x,y+.025,.015),
                         c=new Vec3(x,y+.16,-.05*wrap),d=new Vec3(side*.20,y+.17,.12);
                    Vec3 ridge=new Vec3(side*(.25+.075*wrap),y+.09,.06);
                    plate(pose,out,a,b,c,d,ridge,color,light,layered?glowOffset(material.glow(true)):0);
                }
            }
        }
    }

    /** New surface between independent limbs; follows current posed control points, not world-space billboards. */
    private static void adaptiveShell(PoseStack.Pose pose,VertexConsumer out,Vec3[][] limbs,
                                      float morph,float guard,float strain,int stage,int light,boolean layered,KaguneProfiles.Material material){
        int color=layered?anatomyColor(stage,true,strain,material):0xffffffff;
        if(limbs.length<6)return;
        for(int side=0;side<2;side++){
            for(int pair=0;pair<(stage==8?3:2);pair++){
                Vec3[] a=limbs[pair*2+side],b=limbs[(pair+1)*2+side];
                int end=guard>.4?4:5;
                for(int j=1;j<end;j++){
                    Vec3 a0=a[j],a1=a[j+1];
                    Vec3 b0=a0.lerp(b[j],morph),b1=a1.lerp(b[j+1],morph);
                    if(a0.distanceToSqr(b0)<.0001||a1.distanceToSqr(b1)<.0001)continue;
                    Vec3 center=a0.add(a1).add(b0).add(b1).scale(.25);
                    Vec3 normal=a1.subtract(a0).cross(b0.subtract(a0)).normalize();
                    if(normal.lengthSqr()<.001)continue;
                    Vec3 ridge=center.add(normal.scale((.035+.035*strain)*morph));
                    plate(pose,out,a0,a1,b1,b0,ridge,color,light,layered?glowOffset(material.glow(true)):0);
                }
            }
        }
    }
    private static void plate(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,
                              Vec3 ridge,int color,int light){plate(pose,out,a,b,c,d,ridge,color,light,0);}
    private static void plate(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,
                              Vec3 ridge,int color,int light,float offset){
        Vec3[] edges={a,b,c,d};
        for(int k=0;k<4;k++){
            Vec3 p=edges[k],q=edges[(k+1)%4],n=q.subtract(p).cross(ridge.subtract(p)).normalize();
            if(n.lengthSqr()<.001)continue;
            coloredVertex(pose,out,p,offset,0,n,light,color);coloredVertex(pose,out,q,offset+1,0,n,light,color);
            coloredVertex(pose,out,ridge,offset+.5f,1,n,light,color);coloredVertex(pose,out,ridge,offset+.5f,1,n,light,color);
            coloredVertex(pose,out,q,offset+1,0,n.scale(-1),light,color);coloredVertex(pose,out,p,offset,0,n.scale(-1),light,color);
            coloredVertex(pose,out,ridge,offset+.5f,1,n.scale(-1),light,color);coloredVertex(pose,out,ridge,offset+.5f,1,n.scale(-1),light,color);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer output, Vec3 at, float u, float v, Vec3 normal, int light) {
        output.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(0xffffffff).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }
}
