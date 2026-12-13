package dev.maxmod.client;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MaxMod;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
final class PortalMaterials {
    private static final RenderPipeline VOID_PIPELINE = pipeline("veil_void", "VEIL_VOID", true);
    private static final RenderPipeline GLASS_PIPELINE = pipeline("veil_glass", "VEIL_GLASS", false);
    private static final RenderPipeline FIST_PIPELINE = pipeline("divergent_fist", "DIVERGENT_FIST", false);
    private static final RenderPipeline SUSANOO_PIPELINE = pipeline("susanoo_chakra", "SUSANOO_CHAKRA", false);
    static final RenderType SUSANOO = layer("susanoo_chakra", SUSANOO_PIPELINE, "effect/surfaces/curse", "effect/surfaces/current", false);
    private static final RenderPipeline MUGETSU_FIRE_PIPELINE = pipeline("mugetsu_fire", "MUGETSU_FIRE", false);
    private static final RenderPipeline MUGETSU_WAVE_PIPELINE = pipeline("mugetsu_wave", "MUGETSU_WAVE", false);

    private static final RenderPipeline FLOW_PIPELINE = pipeline("spell_flow", "ENERGY_FLOW", false);
    private static final RenderPipeline BLOOD_PIPELINE = pipeline("blood_current", "BLOOD_CURRENT", false);
    private static final RenderPipeline DOMAIN_PIPELINE = pipeline("closed_domain", "CLOSED_DOMAIN", false);
    private static final RenderPipeline SEALED_DOMAIN_PIPELINE = pipeline("sealed_domain", "CLOSED_DOMAIN", true);
    private static final RenderPipeline WATER_PIPELINE = pipeline("water_spell", "VANILLA_WATER", false);
    private static final RenderPipeline STEAM_PIPELINE = pipeline("steam_vapor", "STEAM_VAPOR", false);
    private static final RenderPipeline WIND_PIPELINE = pipeline("wind_pressure", "WIND_PRESSURE", false);
    private static final RenderPipeline RIFT_PIPELINE = pipeline("spell_rift", "RIFT_DEPTH", false);

    private static final RenderPipeline BLACK_KI_BASE_PIPELINE = pipeline("black_ki_base", "BLACK_KI_BASE", false);
    private static final RenderPipeline ROSE_FLAME_PIPELINE = pipeline("rose_flame", "ROSE_FLAME", false);
    private static final RenderPipeline CURSED_AURA_PIPELINE = pipeline("cursed_aura", "CURSED_AURA", false);
    private static final RenderPipeline GARGANTA_TEAR_PIPELINE=pipeline("garganta_tear","GARGANTA_TEAR",true);
    static final RenderType GARGANTA_TEAR=layer("garganta_tear",GARGANTA_TEAR_PIPELINE,"effect/veil_depth","effect/surfaces/current",true);
    private static final RenderPipeline GRAN_REY_PIPELINE=pipeline("gran_rey_charge","GRAN_REY_CHARGE",false);
    static final RenderType GRAN_REY_CHARGE=layer("gran_rey_charge",GRAN_REY_PIPELINE,"effect/surfaces/lightning","effect/surfaces/current",false);
    private static final RenderPipeline FULLBRING_INK_PIPELINE = pipeline("fullbring_ink", "FULLBRING_INK", false);
    private static final RenderPipeline FULLBRING_CLOTH_PIPELINE = pipeline("fullbring_cloth", "FULLBRING_INK", true);
    private static final RenderPipeline FULLBRING_ROBE_PIPELINE = pipeline("fullbring_robe", "FULLBRING_ROBE", true);
    static final RenderType FULLBRING_INK = layer("fullbring_ink", FULLBRING_INK_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", false);
    static final RenderType FULLBRING_CLOTH = layer("fullbring_cloth", FULLBRING_CLOTH_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", true);
    static final RenderType FULLBRING_ROBE = layer("fullbring_robe", FULLBRING_ROBE_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", true);
    private static final RenderPipeline HEIAN_PIPELINE = pipeline("heian_crimson", "HEIAN_CRIMSON", false);
    static final RenderType HEIAN = layer("heian_crimson", HEIAN_PIPELINE, "effect/surfaces/curse", "effect/surfaces/current", false);
    static final RenderType CURSED_AURA = layer("cursed_aura", CURSED_AURA_PIPELINE, "effect/surfaces/curse", "effect/surfaces/current", false);
    static final RenderType BLACK_KI_BASE = layer("black_ki_base", BLACK_KI_BASE_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", false);
    static final RenderType ROSE_FLAME = layer("rose_flame", ROSE_FLAME_PIPELINE, "effect/surfaces/ember", "effect/surfaces/current", false);
    private static final RenderPipeline DIVINE_PIPELINE = pipeline("divine_current", "DIVINE_CURRENT", false);
    private static final RenderPipeline DIVINE_RIFT_PIPELINE = pipeline("divine_rift", "DIVINE_RIFT", false);
    private static final RenderPipeline HAKAI_PIPELINE = pipeline("hakai_depth", "HAKAI_DEPTH", false);
    private static final RenderPipeline GATE_PIPELINE = pipeline("gate_aperture", "GATE_APERTURE", false);
    private static final RenderPipeline DIVINE_WEAPON_PIPELINE = pipeline("divine_weapon", "DIVINE_WEAPON", true);
    static final RenderType DIVINE = layer("divine_current", DIVINE_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", false);
    static final RenderType DIVINE_RIFT = layer("divine_rift", DIVINE_RIFT_PIPELINE, "effect/veil_depth", "effect/surfaces/current", false);
    static final RenderType HAKAI = layer("hakai_depth", HAKAI_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/curse", false);
    static final RenderType GATE = layer("gate_aperture", GATE_PIPELINE, "effect/veil_depth", "effect/surfaces/current", false);
    static final RenderType DIVINE_WEAPON = layer("divine_weapon", DIVINE_WEAPON_PIPELINE, "effect/surfaces/shadow", "effect/surfaces/current", true);

    private static final RenderPipeline FIRE_PIPELINE = pipeline("fire_current", "FIRE_CURRENT", false);
    private static final RenderPipeline FLAME_PIPELINE = pipeline("fire_plume", "FIRE_PLUME", false);
    private static final RenderPipeline FUGA_PIPELINE = pipeline("fuga_flame", "FUGA_FLAME", false);
    private static final RenderPipeline MAGMA_PIPELINE = pipeline("magma_current", "MAGMA_CURRENT", false);
    static final RenderType FIRE = layer("fire_current", FIRE_PIPELINE, "effect/surfaces/ember", "effect/surfaces/current", false);
    static final RenderType FLAME = layer("fire_plume", FLAME_PIPELINE, "effect/surfaces/ember", "effect/surfaces/current", false);
    static final RenderType FUGA = layer("fuga_flame", FUGA_PIPELINE, "effect/surfaces/ember", "effect/surfaces/current", false);
    static final RenderType MAGMA = layer("magma_current", MAGMA_PIPELINE, "block/molten_fissures", "effect/surfaces/ember", false);

    static final RenderType FLOW = layer("spell_flow", FLOW_PIPELINE, "effect/surfaces/aether", "effect/surfaces/current", false);
    static final RenderType BLOOD = layer("blood_current", BLOOD_PIPELINE, "effect/surfaces/curse", "effect/surfaces/current", false);
    static final RenderType DOMAIN = layer("closed_domain", DOMAIN_PIPELINE, "effect/veil_depth", "effect/surfaces/current", false);
    static final RenderType SEALED_DOMAIN = layer("sealed_domain", SEALED_DOMAIN_PIPELINE, "effect/veil_depth", "effect/surfaces/current", false);
    private static final RenderPipeline KAGUNE_EVOLVED_PIPELINE=pipeline("kagune_evolved_depth","KAGUNE_EVOLVED_DEPTH",true);
    static final RenderType KAGUNE_EVOLVED=layer("kagune_evolved_depth",KAGUNE_EVOLVED_PIPELINE,"entity/kagune_evolved","entity/kagune/reworked_channels",true);
    private static final RenderPipeline KAGUNE_FLESH_PIPELINE = pipeline("kagune_flesh", "KAGUNE_FLESH", true);
    private static final RenderPipeline KAGUNE_CHITIN_PIPELINE = pipeline("kagune_chitin", "KAGUNE_CHITIN", true);
    private static final RenderPipeline KAGUNE_MASK_PIPELINE = pipeline("kagune_mask", "KAGUNE_MASK", true);
    static final RenderType KAGUNE_FLESH = layer("kagune_flesh", KAGUNE_FLESH_PIPELINE, "entity/kagune/reworked_rinkaku", "entity/kagune/reworked_channels", true);
    static final RenderType KAGUNE_CHITIN = layer("kagune_chitin", KAGUNE_CHITIN_PIPELINE, "entity/kagune/reworked_chitin", "entity/kagune/reworked_channels", true);
    static final RenderType KAGUNE_MASK = layer("kagune_mask", KAGUNE_MASK_PIPELINE, "entity/kagune/reworked_mask", "entity/kagune/reworked_channels", true);
    static final RenderType TENDRIL = layer("blood_tendril", BLOOD_PIPELINE, "entity/kagune", "effect/surfaces/current", false);
    static final RenderType WATER = RenderType.create("vanilla_water_spell",
            RenderSetup.builder(WATER_PIPELINE)
                    .withTexture("Sampler0", net.minecraft.resources.Identifier.withDefaultNamespace("textures/block/water_still.png"))
                    .withTexture("Sampler1", net.minecraft.resources.Identifier.withDefaultNamespace("textures/block/water_flow.png"))
                    .sortOnUpload().createRenderSetup());
    static final RenderType STEAM = layer("steam_vapor", STEAM_PIPELINE, "effect/surfaces/aether", "effect/surfaces/current", false);
    static final RenderType WIND = layer("wind_pressure", WIND_PIPELINE, "effect/surfaces/aether", "effect/surfaces/current", false);
    static final RenderType RIFT = layer("spell_rift", RIFT_PIPELINE, "effect/surfaces/shadow", "effect/veil_depth", false);
    static final RenderType VOID = layer("veil_void", VOID_PIPELINE, "effect/veil_gloss", "effect/veil_depth", true);
    static final RenderType GLASS = layer("veil_glass", GLASS_PIPELINE, "effect/veil_gloss", "effect/veil_depth", false);
    static final RenderType FIST = layer("divergent_fist", FIST_PIPELINE, "effect/curse_wrap", "effect/surfaces/curse", false);
    static final RenderType MUGETSU_FIRE = layer("mugetsu_fire", MUGETSU_FIRE_PIPELINE,
            "effect/surfaces/ember", "effect/surfaces/current", false);
    static final RenderType MUGETSU_WAVE = layer("mugetsu_wave", MUGETSU_WAVE_PIPELINE,
            "effect/surfaces/shadow", "effect/surfaces/current", false);

    // Separate emission variants reuse the identical legacy material shader and textures.
    // They are never submitted to the main scene and are enabled only by the preview flag.
    private static final class BloomVariants {
        private static final RenderPipeline AURA=emissionPipeline("rose_flame","ROSE_FLAME");
        private static final RenderPipeline FIST=emissionPipeline("divergent_fist","DIVERGENT_FIST");
        private static final RenderPipeline CONTACT=emissionPipeline("divergent_contact","VEILFX_TINT_EMISSION");
        private static final RenderPipeline CURSED=emissionPipeline("cursed_aura","CURSED_AURA");
        private static final RenderPipeline CRYSTAL_AURA=emissionPipeline("crystal_aura","VEILFX_TINT_EMISSION");
        private static final RenderPipeline KAGUNE_FLESH=emissionPipeline("kagune_flesh","KAGUNE_FLESH");
        private static final RenderPipeline KAGUNE_CHITIN=emissionPipeline("kagune_chitin","KAGUNE_CHITIN");
        private static final RenderType KAGUNE_FLESH_LAYER=emissionLayer("kagune_flesh",KAGUNE_FLESH,"entity/kagune/reworked_rinkaku","entity/kagune/reworked_channels");
        private static final RenderType KAGUNE_CHITIN_LAYER=emissionLayer("kagune_chitin",KAGUNE_CHITIN,"entity/kagune/reworked_chitin","entity/kagune/reworked_channels");
        private static final RenderPipeline VASTO_FLOW=emissionPipeline("vasto_awakening_flow","ENERGY_FLOW");
        private static final RenderPipeline EDITABLE_DEPTH=emissionPipeline("editable_depth","ENERGY_FLOW");
        private static final RenderPipeline EDITABLE_FUGA=emissionPipeline("editable_fuga","FUGA_FLAME");
        private static final RenderPipeline EDITABLE_FLAME=emissionPipeline("editable_flame","FIRE_PLUME");
        private static final RenderPipeline EDITABLE_HEIAN=emissionPipeline("editable_heian","HEIAN_CRIMSON");
        private static final RenderType EDITABLE_DEPTH_LAYER=emissionLayer("editable_depth",EDITABLE_DEPTH,"effect/surfaces/aether","effect/surfaces/current");
        private static final RenderType EDITABLE_FUGA_LAYER=emissionLayer("editable_fuga",EDITABLE_FUGA,"effect/surfaces/ember","effect/surfaces/current");
        private static final RenderType EDITABLE_FLAME_LAYER=emissionLayer("editable_flame",EDITABLE_FLAME,"effect/surfaces/ember","effect/surfaces/current");
        private static final RenderType EDITABLE_HEIAN_LAYER=emissionLayer("editable_heian",EDITABLE_HEIAN,"effect/surfaces/curse","effect/surfaces/current");
        private static final RenderType AURA_LAYER=emissionLayer("rose_flame",AURA,"effect/surfaces/ember","effect/surfaces/current");
        private static final RenderType FIST_LAYER=emissionLayer("divergent_fist",FIST,"effect/curse_wrap","effect/surfaces/curse");
        private static final RenderType CONTACT_LAYER=emissionLayer("divergent_contact",CONTACT,"effect/surfaces/white","effect/surfaces/current");
        private static final RenderType CURSED_LAYER=emissionLayer("cursed_aura",CURSED,"effect/surfaces/curse","effect/surfaces/current");
        private static final RenderType CRYSTAL_AURA_LAYER=emissionLayer("crystal_aura",CRYSTAL_AURA,"effect/surfaces/crystal","effect/surfaces/current");
        private static final RenderType VASTO_FLOW_LAYER=emissionLayer("vasto_awakening_flow",VASTO_FLOW,"effect/surfaces/aether","effect/surfaces/current");
    }
    private record KaguneTextureKey(KaguneProfiles.TextureSlot slot,String surface,String channels,boolean emission){}
    private static final java.util.Map<KaguneTextureKey,RenderType> KAGUNE_TEXTURES=new java.util.HashMap<>();
    static RenderType kaguneLayer(KaguneProfiles.Material material,KaguneProfiles.TextureSlot slot,boolean emission){
        var level=net.minecraft.client.Minecraft.getInstance().level;long tick=KagunePreviewScreen.textureClock(level==null?0:level.getGameTime());
        String surface=material.textureAt(slot,tick),channels=material.textureAt(KaguneProfiles.TextureSlot.CHANNELS,tick);
        if(surface!=null&&!dev.maxmod.client.veilfx.VeilFxImportedTextures.ensureLocal(surface))surface=null;
        if(channels!=null&&!dev.maxmod.client.veilfx.VeilFxImportedTextures.ensureLocal(channels))channels=null;
        boolean shell=slot==KaguneProfiles.TextureSlot.SHELL,mask=slot==KaguneProfiles.TextureSlot.MASK;
        RenderType fallback=emission?kaguneEmission(shell):mask?KAGUNE_MASK:shell?KAGUNE_CHITIN:KAGUNE_FLESH;
        if(surface==null&&channels==null)return fallback;
        var key=new KaguneTextureKey(slot,surface,channels,emission);
        var existing=KAGUNE_TEXTURES.get(key);if(existing!=null)return existing;
        if(KAGUNE_TEXTURES.size()>=256)return fallback;
        var base=surface==null?MaxMod.id("textures/entity/kagune/reworked_"+(mask?"mask":shell?"chitin":"rinkaku")+".png"):net.minecraft.resources.Identifier.tryParse(surface);
        var inside=channels==null?MaxMod.id("textures/entity/kagune/reworked_channels.png"):net.minecraft.resources.Identifier.tryParse(channels);
        var pipeline=emission?(shell?BloomVariants.KAGUNE_CHITIN:BloomVariants.KAGUNE_FLESH):mask?KAGUNE_MASK_PIPELINE:shell?KAGUNE_CHITIN_PIPELINE:KAGUNE_FLESH_PIPELINE;
        var builder=RenderSetup.builder(pipeline).withTexture("Sampler0",base).withTexture("Sampler1",inside);
        if(emission)builder.setOutputTarget(dev.maxmod.client.veilfx.VeilFxBloom.emissionTarget()).sortOnUpload();
        var layer=RenderType.create("kagune_custom_"+KAGUNE_TEXTURES.size(),builder.createRenderSetup());KAGUNE_TEXTURES.put(key,layer);return layer;
    }
    static RenderType kaguneEmission(boolean chitin){return chitin?BloomVariants.KAGUNE_CHITIN_LAYER:BloomVariants.KAGUNE_FLESH_LAYER;}
    static RenderType auraEmission(){return BloomVariants.AURA_LAYER;}
    static RenderType fistEmission(){return BloomVariants.FIST_LAYER;}
    static RenderType contactEmission(){return BloomVariants.CONTACT_LAYER;}
    static RenderType cursedEmission(){return BloomVariants.CURSED_LAYER;}
    static RenderType crystalAuraEmission(){return BloomVariants.CRYSTAL_AURA_LAYER;}
    static RenderType vastoFlowEmission(){return BloomVariants.VASTO_FLOW_LAYER;}
    static RenderType depthEmission(){return BloomVariants.EDITABLE_DEPTH_LAYER;}
    static RenderType fugaEmission(){return BloomVariants.EDITABLE_FUGA_LAYER;}
    static RenderType flameEmission(){return BloomVariants.EDITABLE_FLAME_LAYER;}
    static RenderType heianEmission(){return BloomVariants.EDITABLE_HEIAN_LAYER;}
    private static RenderPipeline emissionPipeline(String name,String mode){
        var shader=MaxMod.id("core/portal_material");
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(MaxMod.id("pipeline/"+name+"_veilfx_emission"))
                .withVertexShader(shader).withFragmentShader(shader)
                .withShaderDefine(mode).withShaderDefine("VEILFX_LEGACY_EMISSION")
                .withShaderDefine("VEILFX_LEGACY_STRENGTH",dev.maxmod.client.veilfx.VeilFxBloom.legacyIntensity())
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
                .withVertexBinding(0,DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
                .withCull(false)
                .withColorTargetState(new ColorTargetState(java.util.Optional.of(BlendFunction.ADDITIVE),
                        com.mojang.blaze3d.GpuFormat.RGBA16_FLOAT,ColorTargetState.WRITE_ALL)).build();
    }
    private static RenderType emissionLayer(String name,RenderPipeline pipeline,String surface,String interior){
        return RenderType.create(name+"_veilfx_emission",RenderSetup.builder(pipeline)
                .withTexture("Sampler0",MaxMod.id("textures/"+surface+".png"))
                .withTexture("Sampler1",MaxMod.id("textures/"+interior+".png"))
                .setOutputTarget(dev.maxmod.client.veilfx.VeilFxBloom.emissionTarget())
                .sortOnUpload().createRenderSetup());
    }
    private PortalMaterials() {}

    @SubscribeEvent
    public static void waterTint(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.water()),
                net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(MaxMod.id("summoned_water")));
    }

    private static RenderPipeline pipeline(String name, String mode, boolean opaque) {
        var shader = MaxMod.id("core/portal_material");
        var builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(MaxMod.id("pipeline/" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withShaderDefine(mode)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, opaque))
                .withCull("CLOSED_DOMAIN".equals(mode));
        if (!opaque) builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        return builder.build();
    }

    private static RenderType layer(String name, RenderPipeline pipeline, String surface, String interior, boolean opaque) {
        var setup = RenderSetup.builder(pipeline)
                .withTexture("Sampler0", MaxMod.id("textures/" + surface + ".png"))
                .withTexture("Sampler1", MaxMod.id("textures/" + interior + ".png"));
        if (!opaque) setup.sortOnUpload();
        return RenderType.create(name, setup.createRenderSetup());
    }

    @SubscribeEvent
    public static void register(RegisterRenderPipelinesEvent event) {
        if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested()){
            event.registerPipeline(BloomVariants.AURA);
            event.registerPipeline(BloomVariants.FIST);
            event.registerPipeline(BloomVariants.CONTACT);
            event.registerPipeline(BloomVariants.CURSED);
            event.registerPipeline(BloomVariants.CRYSTAL_AURA);
            event.registerPipeline(BloomVariants.VASTO_FLOW);
            event.registerPipeline(BloomVariants.EDITABLE_DEPTH);
            event.registerPipeline(BloomVariants.EDITABLE_FUGA);
            event.registerPipeline(BloomVariants.EDITABLE_FLAME);
            event.registerPipeline(BloomVariants.EDITABLE_HEIAN);
            event.registerPipeline(BloomVariants.KAGUNE_FLESH);
            event.registerPipeline(BloomVariants.KAGUNE_CHITIN);
        }
        event.registerPipeline(VOID_PIPELINE);
        event.registerPipeline(GLASS_PIPELINE);
        event.registerPipeline(FIST_PIPELINE);
        event.registerPipeline(SUSANOO_PIPELINE);
        event.registerPipeline(MUGETSU_FIRE_PIPELINE);
        event.registerPipeline(MUGETSU_WAVE_PIPELINE);
        event.registerPipeline(FLOW_PIPELINE);
        event.registerPipeline(BLOOD_PIPELINE);
        event.registerPipeline(KAGUNE_EVOLVED_PIPELINE);
        event.registerPipeline(KAGUNE_FLESH_PIPELINE);
        event.registerPipeline(KAGUNE_CHITIN_PIPELINE);
        event.registerPipeline(KAGUNE_MASK_PIPELINE);
        event.registerPipeline(DOMAIN_PIPELINE);
        event.registerPipeline(SEALED_DOMAIN_PIPELINE);
        event.registerPipeline(WIND_PIPELINE);
        event.registerPipeline(STEAM_PIPELINE);
        event.registerPipeline(WATER_PIPELINE);
        event.registerPipeline(RIFT_PIPELINE);
        event.registerPipeline(BLACK_KI_BASE_PIPELINE);
        event.registerPipeline(ROSE_FLAME_PIPELINE);
        event.registerPipeline(CURSED_AURA_PIPELINE);
        event.registerPipeline(HEIAN_PIPELINE);
        event.registerPipeline(FULLBRING_INK_PIPELINE);
        event.registerPipeline(GRAN_REY_PIPELINE);
        event.registerPipeline(GARGANTA_TEAR_PIPELINE);
        event.registerPipeline(FULLBRING_CLOTH_PIPELINE);
        event.registerPipeline(FULLBRING_ROBE_PIPELINE);
        event.registerPipeline(DIVINE_PIPELINE);
        event.registerPipeline(DIVINE_RIFT_PIPELINE);
        event.registerPipeline(HAKAI_PIPELINE);
        event.registerPipeline(GATE_PIPELINE);
        event.registerPipeline(DIVINE_WEAPON_PIPELINE);
        event.registerPipeline(FIRE_PIPELINE);
        event.registerPipeline(FLAME_PIPELINE);
        event.registerPipeline(FUGA_PIPELINE);
        event.registerPipeline(MAGMA_PIPELINE);
    }
}
