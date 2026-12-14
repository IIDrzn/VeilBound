package dev.maxmod.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MagicNetwork.Visual;
import dev.maxmod.MaxMod;
import dev.maxmod.Spell;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
enum SpellSurfaces {
    EMBER(PortalMaterials.FIRE), MAGMA(PortalMaterials.MAGMA), WATER(PortalMaterials.WATER), BASALT, CURRENT, LIGHTNING, SHADOW,
    MUGETSU_WAVE(PortalMaterials.MUGETSU_WAVE), DIVINE(PortalMaterials.DIVINE), BLACK_KI_BASE(PortalMaterials.BLACK_KI_BASE), ROSE_FLAME(PortalMaterials.ROSE_FLAME), CURSED_AURA(PortalMaterials.CURSED_AURA), DIVINE_RIFT(PortalMaterials.DIVINE_RIFT),
    SUSANOO(PortalMaterials.SUSANOO), HAKAI(PortalMaterials.HAKAI), GATE(PortalMaterials.GATE), CRYSTAL, CURSE, BLOOD(PortalMaterials.BLOOD), TIME, AETHER, STONE, WHITE(true),
    SPATIAL(SpatialVisual.MATERIAL), ICE_DISCIPLINE(IceDisciplineVisual.MATERIAL), CELESTIAL_FORGE(CelestialSignatureMaterials.FORGE), CELESTIAL_GLACIER(CelestialSignatureMaterials.GLACIER),
    CELESTIAL_ROOT(CelestialSignatureMaterials.ROOT), CELESTIAL_RELAY(CelestialSignatureMaterials.RELAY), CELESTIAL_ASTRAL(CelestialSignatureMaterials.ASTRAL),
    GRAN_REY_CHARGE(PortalMaterials.GRAN_REY_CHARGE), FULLBRING_INK(PortalMaterials.FULLBRING_INK), FULLBRING_SOLID(PortalMaterials.FULLBRING_CLOTH);

    final RenderType layer;

    SpellSurfaces() { this(false); }

    SpellSurfaces(boolean unlit) {
        var texture = MaxMod.id("textures/effect/surfaces/" + name().toLowerCase(java.util.Locale.ROOT) + ".png");
        layer = unlit ? unlit(texture) : RenderTypes.entityTranslucentEmissive(texture, false);
    }

    SpellSurfaces(RenderType material) { layer = material; }

    static RenderType unlit(net.minecraft.resources.Identifier texture) {
        return RenderType.create("veil_bound_unlit_spell",
                RenderSetup.builder(Unlit.PIPELINE).withTexture("Sampler0", texture).sortOnUpload().createRenderSetup());
    }

    private static final class Unlit {
        private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.ENTITY_EMISSIVE_SNIPPET)
                .withLocation(MaxMod.id("pipeline/unlit_spell"))
                .withShaderDefine("NO_OVERLAY")
                .withShaderDefine("NO_CARDINAL_LIGHTING")
                .withCull(false)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
                .build();
    }

    @SubscribeEvent
    public static void registerPipeline(RegisterRenderPipelinesEvent event) { event.registerPipeline(Unlit.PIPELINE); }

    static SpellSurfaces forSchool(Spell.School school) {
        return switch (school) {
            case FIRE -> EMBER;
            case EARTH -> BASALT;
            case METAL -> CURRENT;
            case LAVA -> MAGMA;
            case WATER, WIND, ICE, STEAM -> CURRENT;
            case LIGHTNING, KI,SPEEDSTER -> LIGHTNING;
            case SHADOW, HOLLOW, WITHER, QUIRK, NINJUTSU -> SHADOW;
            case DEVIL_FRUIT, HEAVENLY_RESTRICTION -> WHITE;
            case SPATIAL -> SPATIAL;
            case QUINCY, FULLBRING, SHARINGAN, KIDO -> CRYSTAL;
            case CURSE, BLOOD, KAGUNE, VAMPIRISM -> CURSE;
            case TIME -> TIME;
            case GRAVITY, SPIRIT, ARCANE, HAMON, STAND, CONSTRUCTION, TRANSMUTATION -> AETHER;
        };
    }

    static SpellSurfaces forEffect(Visual visual) {
        return switch (visual.effect()) {
            case SPEEDSTER_ARC -> WHITE;
            case SPATIAL_FOLD,SPATIAL_ANCHOR,SPATIAL_SHEAR,SPATIAL_GATE -> SPATIAL;
            case HR_PRESSURE,HR_STEP,HR_BRACE,HR_SHOCKWAVE,HR_RISING,HR_CANNON,HR_COUNTER,HR_FLASH,HR_METEOR_DIVE,HR_METEOR_IMPACT,HR_WALL,HR_RUPTURE,HR_LIMIT,HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP -> WHITE;
            case FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT, ICE_LANCE, ICE_PIN -> ICE_DISCIPLINE;
            case CELESTIAL_FORGE_RING -> CELESTIAL_FORGE;
            case CELESTIAL_GLACIER_CORRIDOR -> CELESTIAL_GLACIER;
            case CELESTIAL_ROOT_BLOOM -> CELESTIAL_ROOT;
            case CELESTIAL_RELAY_CROSS -> CELESTIAL_RELAY;
            case CELESTIAL_ASTRAL_SPOKE -> CELESTIAL_ASTRAL;
            case HEIAN_RISE -> CURSE;
            case HEIAN_STATE -> WHITE;
            case HEIAN_AURA -> CURSED_AURA;
            case HEIAN_SLASH, HEIAN_CLEAVE -> WHITE;
            case HEIAN_FURNACE_CHARGE, HEIAN_FURNACE_SHOT, HEIAN_FURNACE_IMPACT -> EMBER;
            case CAST_INLAY -> forSchool(Spell.byIndex(Math.round(visual.scale())).school());
            case EARTH_BURST, GRAVITY_DEBRIS -> BASALT;
            case SWAP_DECOY -> STONE;
            case ELEMENTAL_ORB -> visual.scale() == 1 ? BASALT : visual.scale() == 3 ? MAGMA : visual.scale() < 0 ? SHADOW : EMBER;
            case ELEMENTAL_BURST -> visual.scale() < 0 ? SHADOW : EMBER;
            case REPLAY_SHOT -> Math.round(visual.scale()) == Spell.FIREBALL.color ? EMBER : CURRENT;
            case FLAME_CONE, FLAME_SLASH, FLAME_TRAIL -> visual.scale() < 0 ? SHADOW : EMBER;
            case FUGA_CHARGE, FUGA_ARROW, FUGA_IMPACT, FIREBALL_SHELL -> EMBER;
            case GUIDING_ORB, FINAL_EXPLOSION_WAVE, DRAGON_CHARGE, DRAGON_STRIKE -> EMBER;
            case TIDAL_WALL, WATER_DRAW -> WATER;
            case STEAM, WATER_CAGE, VAMPIRE_ICE, BANKAI_DRAGON, BANKAI_ICE_FIELD -> CURRENT;
            case VASTO_CERO, VASTO_CERO_CHARGE, VASTO_SHOCK -> WHITE;
            case CHIDORI_CHARGE, CHIDORI_THRUST, LIGHTNING_FLIGHT, KIRIN_DESCENT, STORM_TARGET, RAIGO_ORB, RAIGO_FALL,
                    RAIGO_WAVE, HAMON_PUNCH, HAMON_SPARK, KI_BEAM, KI_BLAST, KI_FLARE,
                    KI_AURA, KI_CHARGE, SPECIAL_CHARGE, SPECIAL_BEAM, DIVERGENT_HANDS, FIST_PULSE -> LIGHTNING;
            case DIVERGENT_HIT, STYLE_CURSED_CONTACT, STYLE_GHOUL_CONTACT, STYLE_UNARMED_CONTACT, STYLE_SWORD_CONTACT, COMBAT_LAUNCH, COMBAT_PURSUIT, COMBAT_SLAM,
                    DRAGON_WISH, DRAGON_SUMMON, SUPER_PLANET -> WHITE;
            case ZOLTRAAK_BOLT -> WHITE;
            case GATE_PORTAL -> GATE;
            case DIVINE_CHARGE -> visual.scale() < 0 ? BLACK_KI_BASE : visual.scale() > 1 ? HAKAI : DIVINE;
            case HAKAI_IMPACT -> HAKAI;
            case BLACK_KI_BEAM -> visual.scale() < 0 ? BLACK_KI_BASE : DIVINE;
            case ROSE_AURA -> ROSE_FLAME;
            case DODGE_CURSED_AURA -> CURSED_AURA;
            case DODGE_KAGUNE -> BLOOD;
            case GOD_SPLIT, DIVINE_SCYTHE -> DIVINE;
            case DIVINE_RIFT_FIELD -> DIVINE_RIFT;
            case MUGETSU -> MUGETSU_WAVE;
            case SHADOW_SINK, PHASE_SWIRL, MUGETSU_CHARGE, BLACK_HORIZON, HOLLOW_SLASH, HOLLOW_SLASH_LEFT, HOLLOW_ENTRY, HOLLOW_AURA,
                    HOLLOW_WARD, BLACK_FLASH_BURST,
                    SHADOW_HIDE, SHADOW_SHOW, REBIRTH_RITUAL, REBIRTH_RISE, VAMPIRE_BAT, VAMPIRE_BAT_END -> SHADOW;
            case HOLLOW_PURPLE_CHARGE -> visual.scale()==Spell.DIRECT_PURPLE_RADIUS?WHITE:SHADOW;
            case HOLLOW_PURPLE_IMPACT -> visual.scale()<0?WHITE:SHADOW;
            case PURPLE_FLIGHT, INSTINCT_AURA, GRAVITY_SOVEREIGN_FIELD, GETSUGA_WAVE, PROJECTILE_CONTACT -> WHITE;
            case FULLBRING_GUARD -> FULLBRING_SOLID;
            case FULLBRING_BLADE_PROJECTILE, FULLBRING_CROSS_FLIGHT, FULLBRING_CROSS_CHARGE, HOLLOW_PRESSURE, HOLLOW_MELEE, REBIRTH_AURA -> FULLBRING_INK;
            case FULLBRING_IMPACT -> visual.scale() < 0 ? WHITE : FULLBRING_INK;
            case FULLBRING_MANIFEST, FULLBRING_STEP, FULLBRING_BLADE_EDGE, FULLBRING_GOLD, FULLBRING_GOLD_CHARGE,
                    FULLBRING_KICK -> WHITE;
            case DANKU_WALL, QUINCY_BOW, QUINCY_ARROW, QUINCY_RAIN, QUINCY_BLUT, QUINCY_MARK, QUINCY_ASCENSION,
                    QUINCY_RISE, REISHI_STEP, VOLLSTANDIG_WINGS, BLUT_VEINS, BADGE_PARRY, FULLBRING_ARMOR, BRINGER_LIGHT,
                    CROSS_CHARGE, CROSS_FANG, BALA -> CRYSTAL;
            case CAJA_BIND -> visual.origin()==MagicNetwork.VisualOrigin.CAJA_SUPREME?FULLBRING_INK:AETHER;
            case CERO -> visual.origin().transformedPointBlank()?FULLBRING_INK:CRYSTAL;
            case CERO_DOBLE -> visual.origin().transformedDoble()?FULLBRING_INK:CRYSTAL;
            case GRAN_CERO -> visual.origin().transformedGran()?FULLBRING_INK:CRYSTAL;
            case GRAN_CHARGE -> visual.origin().transformedGran()?FULLBRING_INK:GRAN_REY_CHARGE;
            case CERO_CHARGE -> visual.origin().transformedDoble()?FULLBRING_INK:WHITE;
            case BLACK_WHIP, ZANPAKUTO_AWAKENING, ZANPAKUTO_MEDITATION, GETSUGA_ARC, BANKAI_RELEASE, BANKAI_GOLD_SHOT, BANKAI_GOLD_IMPACT, BANKAI_CRIMSON_BEAM,
                    FINAL_EXPLOSION_CHARGE, SAIYAN_CHARGE, SAIYAN_AURA,
                    LEGENDARY_RISE, LEGENDARY_AURA, INSTINCT_RISE, KI_DISK, DISK_CHARGE, ELEMENTAL_AURA,
                    SUSANOO_SLAM, FULLBRING_SUMMON -> WHITE;
            case SUSANOO -> SUSANOO;
            case LASH -> visual.scale() == 1 ? WATER : visual.scale() == 5 ? CURRENT : BLOOD;
            case BLOOD_ARC, BLOOD_BEAM, BLOOD_ENTRY, CENTIPEDE_ENTRY, CENTIPEDE_SLAM, CRIMSON_BLOOM_FIELD,
                    CENTIPEDE_NEST_RIBS, CRIMSON_ORB, CRIMSON_RESTRAINT, BLOOD_RESONANCE -> BLOOD;
            case VAMPIRE_AWAKEN, VAMPIRE_DRAIN, CURSED_SLASH, CURSE_TAKEOVER, CURSE_WARNING,
                    CLEAVE_CONTACT, DISMANTLE_IMPACT, TOUCH_BLAST -> CURSE;
            case RIFT_SPIKE, TIME_FIELD, WORLD_STOP, WORLD_RESUME, BORROWED_SECONDS -> TIME;
            default -> AETHER;
        };
    }

    static final class Writer {
        private final PoseStack.Pose pose;
        private final VertexConsumer output;
        private final Vec3[] quad = new Vec3[4];
        private final int[] colors = new int[4];
        private final float[] us = new float[4], vs = new float[4];
        private final boolean[] explicit = new boolean[4];
        private final float time;
        private final int light;
        private int count, face;
        private float opacityScale = 1;
        private double emissionMultiplier=1;
        private int layerTint=0xffffff,shaderTint=-1;
        void withShaderTint(int rgb,Runnable geometry){int prior=shaderTint;shaderTint=rgb;try{geometry.run();}finally{shaderTint=prior;}}
        void withTint(int tint,Runnable geometry){int previous=layerTint;layerTint=multiplyTint(previous,tint);try{geometry.run();}finally{layerTint=previous;}}
        private static int multiplyTint(int a,int b){return (((a>>16&255)*(b>>16&255)/255)<<16)|(((a>>8&255)*(b>>8&255)/255)<<8)|((a&255)*(b&255)/255);}
        private dev.maxmod.client.veilfx.VeilFxMoveProfiles.Style moveStyle=dev.maxmod.client.veilfx.VeilFxMoveProfiles.Style.DEFAULT;
        private Vec3 moveOrigin=Vec3.ZERO;
        private dev.maxmod.MagicNetwork.Visual pickVisual;
        private dev.maxmod.client.veilfx.VeilFxGraph.Node explicitPick,pickNode;
        private boolean pickEnabled=true;
        void suppressPicking(){pickEnabled=false;}
        void pickNative(dev.maxmod.client.veilfx.VeilFxGraph.Node node){explicitPick=node;pickNode=node;}
        void pickVisual(dev.maxmod.MagicNetwork.Visual visual){pickVisual=visual;explicitPick=null;pickNode=null;}
        void pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer renderer){pickNode=explicitPick!=null?explicitPick:dev.maxmod.client.veilfx.VeilFxPickCapture.nativePrimitive(pickVisual,renderer);}
        void moveStyle(dev.maxmod.MagicNetwork.Visual visual,Vec3 origin){
            moveStyle=dev.maxmod.client.veilfx.VeilFxMoveProfiles.style(visual);moveOrigin=origin;pickVisual=visual;explicitPick=null;pickNode=null;
        }
        private java.util.function.UnaryOperator<Vec3> deformation;
        Writer deform(java.util.function.UnaryOperator<Vec3> mapping){
            deformation=mapping;
            return this;
        }
        void opacityScale(float value) { opacityScale = Math.clamp(value,0,1); }
        void withLayer(java.util.function.UnaryOperator<Vec3> mapping,double alpha,Runnable geometry){withLayer(mapping,alpha,1,geometry);}
        void withLayer(java.util.function.UnaryOperator<Vec3> mapping,double alpha,double emissivity,Runnable geometry){
            var previous=deformation;float previousAlpha=opacityScale;double previousEmission=emissionMultiplier;
            deformation=point->mapping.apply(previous==null?point:previous.apply(point));opacityScale=(float)(previousAlpha*Math.clamp(alpha,0,1));
            emissionMultiplier=Math.clamp(previousEmission*emissivity,0,32);
            try{geometry.run();}finally{deformation=previous;opacityScale=previousAlpha;emissionMultiplier=previousEmission;}
        }

        Writer(PoseStack.Pose pose, VertexConsumer output, float time) {
            this(pose, output, time, 0xf000f0);
        }

        Writer(PoseStack.Pose pose, VertexConsumer output, float time, int light) {
            this.pose = pose;
            this.output = output;
            this.time = time;
            this.light = light;
        }

        void vertex(float x, float y, float z, int color) {
            vertex(new Vec3(x, y, z), color);
        }

        void vertex(Vec3 point, int color) { vertex(point,color,0,0,false); }
        void vertex(Vec3 point, int color, float u, float v) { vertex(point,color,u,v,true); }
        private void vertex(Vec3 point, int color, float texU, float texV, boolean mapped) {
            us[count]=texU;vs[count]=texV;explicit[count]=mapped;
            quad[count] = moveStyle.point(deformation==null?point:deformation.apply(point),moveOrigin);
            colors[count++] = multiplyTint(color,layerTint) | ((int)((color >>> 24)*opacityScale*moveStyle.opacity()) << 24);
            if (count < 4) return;
            count = 0;
            if(pickEnabled&&pickNode!=null)dev.maxmod.client.veilfx.VeilFxPickCapture.nativeQuad(pickVisual,pickNode,pose,quad,colors);
            Vec3 across = quad[1].subtract(quad[0]), along = quad[3].subtract(quad[0]);
            Vec3 normal = across.cross(along).normalize();
            if (normal.lengthSqr() < .5) normal = new Vec3(0, 1, 0);
            float u = (float) Math.clamp(across.length(), .24, 4.5);
            float v = (float) Math.clamp(along.length(), .27, 7);
            float shear = (face++ * .117f) % 1;
            for (int i = 0; i < 4; i++) {
                Vec3 at = quad[i];
                output.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(colors[i])
                        .setUv(explicit[i] ? us[i] : shear + (i == 1 || i == 2 ? u : 0),
                                explicit[i] ? vs[i] : time + (i >= 2 ? v : 0))
                        .setOverlay(dev.maxmod.client.veilfx.VeilFxLegacyEmission.shaderTint(dev.maxmod.client.veilfx.VeilFxLegacyEmission.overlay(OverlayTexture.NO_OVERLAY,emissionMultiplier),shaderTint)).setLight(light)
                        .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
            }
        }
    }
}
