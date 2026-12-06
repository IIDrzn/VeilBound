package dev.maxmod.client;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MaxMod;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class PlanetSky implements CustomSkyboxRenderer {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(MaxMod.id("pipeline/planet_sky")).withCull(false)
            .withDepthStencilState(Optional.empty()).build();
    private final boolean namek;
    private final boolean space;

    private PlanetSky(boolean namek) { this(namek,false); }
    private PlanetSky(boolean namek,boolean space) { this.namek=namek;this.space=space; }

    @SubscribeEvent
    public static void register(RegisterCustomEnvironmentEffectRendererEvent event) {
        event.registerSkyboxRenderer(MaxMod.id("hueco_mundo"), new PlanetSky(false));
        event.registerSkyboxRenderer(MaxMod.id("namek"), new PlanetSky(true));
        event.registerSkyboxRenderer(MaxMod.id("space"), new PlanetSky(false,true));
    }

    @SubscribeEvent
    public static void pipeline(RegisterRenderPipelinesEvent event) { event.registerPipeline(PIPELINE); }

    @Override
    public boolean renderSky(LevelRenderState level, SkyRenderState sky, Matrix4fc modelView, Runnable setupFog) {
        setupFog.run();
        if (level.cameraRenderState.fogType != FogType.NONE) return true;
        try (var storage = new ByteBufferBuilder(65536)) {
            var mesh = new BufferBuilder(storage, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Matrix4f view = new Matrix4f();
            build(mesh, view);
            try (var data = mesh.buildOrThrow();
                 var vertices = RenderSystem.getDevice().createBuffer(() -> "MaxMod planet sky", 32, data.vertexBuffer())) {
                int count = data.drawState().indexCount();
                var indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                var index = indices.getBuffer(count);
                var target = Minecraft.getInstance().gameRenderer.mainRenderTarget();
                var transforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelView));
                try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "MaxMod planet sky",
                        target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                    pass.setPipeline(PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", transforms);
                    pass.setVertexBuffer(0, vertices.slice());
                    pass.setIndexBuffer(index, indices.type());
                    pass.drawIndexed(count, 1, 0, 0, 0);
                }
            }
        }
        return true;
    }

    private void build(BufferBuilder mesh, Matrix4f view) {
        if(space){buildSpace(mesh,view);return;}
        int[] bands = namek ? new int[]{0x205b60, 0x7fe99e, 0x378a73, 0x11464a}
                : new int[]{0x141820, 0x384450, 0x111927, 0x03060e};
        double[] elevation = {-Math.PI / 2, -.02, .40, Math.PI / 2};
        for (int band = 0; band < elevation.length - 1; band++) {
            for (int i = 0; i < 36; i++) {
                double a = i * Math.TAU / 36, b = (i + 1) * Math.TAU / 36;
                vertex(mesh, view, direction(a, elevation[band]).scale(120), bands[band]);
                vertex(mesh, view, direction(b, elevation[band]).scale(120), bands[band]);
                vertex(mesh, view, direction(b, elevation[band + 1]).scale(120), bands[band + 1]);
                vertex(mesh, view, direction(a, elevation[band + 1]).scale(120), bands[band + 1]);
            }
        }
        if (namek) {
            body(mesh, view, -.76, .47, 8.6, 0xfffbc4, false);
            body(mesh, view, -.42, .32, 5.7, 0xffe59d, false);
            body(mesh, view, -.12, .49, 4.4, 0xfff6bd, false);
        } else {
            for (int i = 0; i < 118; i++) {
                double angle = i * 2.399963;
                double height = .06 + (i * 67 % 127) * .011;
                body(mesh, view, angle, height, .065 + (i % 4) * .035, i % 3 == 0 ? 0x97aebc : 0x56697b, false);
            }
            body(mesh, view, -.54, .38, 8.1, 0xe1faff, true);
        }
    }

    // Entire celestial backdrop is camera-centered: no End texture, horizon or cloud layer.
    private static void buildSpace(BufferBuilder mesh,Matrix4f view){
        int rows=36,cols=96;
        for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
            for(int j=0;j<4;j++){
                int xx=x+(j==1||j==2?1:0),yy=y+(j>=2?1:0);
                Vec3 d=direction(xx*Math.TAU/cols,Math.PI*(yy/(double)rows-.5));
                double band=Math.exp(-Math.pow((d.y+.32*d.x-.18*d.z)*4.1,2));
                double clouds=.5+.22*Math.sin(9*d.x+7*d.z)+.19*Math.cos(16*d.y-9*d.z)+.09*Math.sin(31*d.x+21*d.y);
                double glow=Math.max(0,band*clouds);
                int c=((int)(2+18*glow)<<16)|((int)(3+13*glow)<<8)|(int)(10+38*glow);
                vertex(mesh,view,d.scale(125),c);
            }
        }
        // Fixed isotropic star distribution; angular sizes stay tiny, not giant square sprites.
        java.util.Random rng=new java.util.Random(761203L);
        for(int i=0;i<1800;i++){
            double a=rng.nextDouble()*Math.TAU,e=Math.asin(2*rng.nextDouble()-1);
            double r=.035+rng.nextDouble()*.060;int c=i%13==0?0xffe4bd:i%5==0?0xbddaff:i%3==0?0xc9cddb:0x78869e;
            if(i%97==0)r*=2.4;
            body(mesh,view,a,e,r,c,false);
        }
        // Distant curved world, shaded by a single directional light. Pure sky geometry.
        Vec3 axis=direction(-1.16,-.68),center=axis.scale(96),right=new Vec3(0,1,0).cross(axis).normalize(),up=axis.cross(right);
        for(int ring=0;ring<20;ring++)for(int j=0;j<96;j++){
            for(int k=0;k<4;k++){
                double r=(ring+(k>=2?1:0))/20d,a=(j+(k==1||k==2?1:0))*Math.TAU/96;
                double x=r*Math.cos(a),y=r*Math.sin(a),z=Math.sqrt(Math.max(0,1-r*r));
                double sun=Math.max(.06,.30*x+.70*y+.55*z);double continent=Math.sin(x*11+y*7)+Math.cos(y*13-x*6)+.45*Math.sin(x*24-y*17);
                int raw=continent>.55?0x548b6f:0x285caa;if(continent<-.95&&y>.15)raw=0xa3c8d9;
                double rim=Math.pow(r,15);int red=(int)Math.min(255,((raw>>16)&255)*sun+rim*35),green=(int)Math.min(255,((raw>>8)&255)*sun+rim*75),blue=(int)Math.min(255,(raw&255)*sun+rim*110);
                vertex(mesh,view,center.add(right.scale(x*20)).add(up.scale(y*20)).subtract(axis.scale(z*3)),red<<16|green<<8|blue);
            }
        }
    }

    private static Vec3 direction(double azimuth, double elevation) {
        return new Vec3(Math.cos(azimuth) * Math.cos(elevation), Math.sin(elevation), Math.sin(azimuth) * Math.cos(elevation));
    }

    private static void body(BufferBuilder mesh, Matrix4f view, double azimuth, double elevation, double radius, int rgb,
                             boolean crescent) {
        Vec3 axis = direction(azimuth, elevation);
        Vec3 center = axis.scale(98);
        Vec3 side = new Vec3(0, 1, 0).cross(axis).normalize();
        Vec3 up = axis.cross(side);
        if (crescent) {
            for (int i = 0; i < 64; i++) {
                double y0 = radius * (-1 + i / 32.0);
                double y1 = y0 + radius / 32;
                double x0 = Math.max(0, circle(radius, y0));
                double x1 = Math.max(0, circle(radius, y1));
                double inner0 = Math.max(-x0, circle(radius * .93, y0 + radius * .10) - radius * .42);
                double inner1 = Math.max(-x1, circle(radius * .93, y1 + radius * .10) - radius * .42);
                vertex(mesh, view, center.add(up.scale(y0)).add(side.scale(Math.min(x0, inner0))), rgb);
                vertex(mesh, view, center.add(up.scale(y0)).add(side.scale(x0)), rgb);
                vertex(mesh, view, center.add(up.scale(y1)).add(side.scale(x1)), rgb);
                vertex(mesh, view, center.add(up.scale(y1)).add(side.scale(Math.min(x1, inner1))), rgb);
            }
            return;
        }
        int slices = radius < 1 ? 4 : 40;
        for (int i = 0; i < slices; i++) {
            double a = i * Math.TAU / slices;
            double b = (i + 1) * Math.TAU / slices;
            Vec3 p = center.add(side.scale(radius * Math.cos(a))).add(up.scale(radius * Math.sin(a)));
            Vec3 q = center.add(side.scale(radius * Math.cos(b))).add(up.scale(radius * Math.sin(b)));
            vertex(mesh, view, center, rgb);
            vertex(mesh, view, p, rgb);
            vertex(mesh, view, q, rgb);
            vertex(mesh, view, center, rgb);
        }
    }

    private static double circle(double radius, double y) {
        return Math.abs(y) >= radius ? -radius : Math.sqrt(radius * radius - y * y);
    }

    private static void vertex(BufferBuilder mesh, Matrix4f view, Vec3 point, int rgb) {
        mesh.addVertex(view, (float) point.x, (float) point.y, (float) point.z).setColor(0xff000000 | rgb);
    }
}
