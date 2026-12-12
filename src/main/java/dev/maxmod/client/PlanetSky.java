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
    private static Vec3 orbitalCamera;
    static void captureCamera(Vec3 camera){orbitalCamera=camera;}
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
        // Project fixed world coordinates onto the sky pass; angular size and parallax remain real,
        // independent of the chunk far plane. Terrain still renders in front of the sky.
        solarSystem(mesh,view);
    }

    private record Orbital(Vec3 center,double radius,dev.maxmod.CelestialBodies.Body body,boolean star){}
    private static void solarSystem(BufferBuilder mesh,Matrix4f view){
        var game=Minecraft.getInstance();if(game.level==null||game.player==null)return;
        Vec3 camera=orbitalCamera==null?game.player.getEyePosition():orbitalCamera;
        double clock=game.level.getGameTime()%24000;
        var bodies=new java.util.ArrayList<Orbital>();
        bodies.add(new Orbital(dev.maxmod.CelestialBodies.SUN_CENTER,dev.maxmod.CelestialBodies.SUN_RADIUS,null,true));
        for(var body:dev.maxmod.CelestialBodies.ALL)bodies.add(new Orbital(body.center(),body.radius(),body,false));
        var earth=SpellVisuals.orbitalEarth(game.level.getGameTime());
        if(earth!=null)bodies.add(new Orbital(earth.start(),earth.scale(),null,false));
        bodies.sort(java.util.Comparator.comparingDouble((Orbital b)->b.center().distanceToSqr(camera)).reversed());
        for(var body:bodies)orbitalGlobe(mesh,view,camera,body,clock);
    }

    private static void orbitalGlobe(BufferBuilder mesh,Matrix4f view,Vec3 camera,Orbital body,double clock){
        Vec3 rel=body.center().subtract(camera);double distance=rel.length(),r=body.radius();
        if(distance<=r+1||distance>160000)return;
        Vec3 axis=rel.normalize(),light=dev.maxmod.CelestialBodies.lightDirection(body.center());
        if(light.lengthSqr()<.001)light=new Vec3(0,1,0);
        Vec3 right=new Vec3(0,1,0).cross(axis);
        if(right.lengthSqr()<.001)right=new Vec3(1,0,0);
        right=right.normalize();Vec3 up=axis.cross(right).normalize();
        double angular=Math.asin(r/distance);
        if(body.star())corona(mesh,view,axis,distance,r,clock);
        // Camera rays intersect the real sphere; the outer tangent ring remains
        // continuous at every viewing angle, including close planetary approaches.
        int rings=angular>.25?32:angular>.08?22:12,slices=rings*3;
        Vec3[][] rays=new Vec3[rings+1][slices];
        int[][] colors=new int[rings+1][slices];
        for(int y=0;y<=rings;y++){
            double angle=angular*y/rings,cos=Math.cos(angle),sin=Math.sin(angle);
            double hit=distance*cos-Math.sqrt(Math.max(0,r*r-distance*distance*sin*sin));
            for(int x=0;x<slices;x++){
                double az=x*Math.TAU/slices;
                Vec3 ray=axis.scale(cos).add(right.scale(Math.cos(az)*sin)).add(up.scale(Math.sin(az)*sin));
                Vec3 normal=ray.scale(hit).subtract(rel).normalize();
                rays[y][x]=ray.scale(86);
                colors[y][x]=orbitalMaterial(body,normal,ray,light,clock);
            }
        }
        for(int y=0;y<rings;y++)for(int x=0;x<slices;x++){
            int next=(x+1)%slices;
            vertex(mesh,view,rays[y][x],colors[y][x]);
            vertex(mesh,view,rays[y][next],colors[y][next]);
            vertex(mesh,view,rays[y+1][next],colors[y+1][next]);
            vertex(mesh,view,rays[y+1][x],colors[y+1][x]);
        }
    }
    private static int orbitalMaterial(Orbital body,Vec3 n,Vec3 ray,Vec3 light,double clock){
        double longitude=Math.atan2(n.z,n.x),latitude=n.y;
        double terrain=Math.sin(n.x*9+n.z*7)+Math.cos(n.y*12-n.z*8)+.35*Math.sin(n.x*29+n.y*21);
        double fine=Math.sin(n.x*47+n.z*39)*Math.cos(n.y*52-n.z*28);
        double facing=Math.clamp(-n.dot(ray),0,1);
        if(body.star()){
            double granules=.53+.16*Math.sin(n.x*41+n.y*57+clock*.009)+.12*Math.cos(n.z*63-n.y*34-clock*.007)+.13*Math.sin(terrain*9)+.08*fine;
            double filament=Math.pow(Math.max(0,Math.sin(terrain*3+fine*2-clock*.004)),9);
            int c=rgbMix(Math.clamp(granules+.14*filament,0,1),0xb92d06,0xfff3b4);
            return rgbMix(.60+.40*facing,0x8b2608,c);
        }
        var p=body.body();double sun=Math.max(0,n.dot(light)),lit=.08+.92*Math.pow(sun,.75),limb=Math.pow(1-facing,5);
        int color,accent=0;double glow=0;
        if(p==null){
            color=terrain>.30?rgbMix(Math.clamp((terrain-.3)*.55,0,1),0x355e38,0x8e9b62):rgbMix(.5+.5*fine,0x102f65,0x2465a5);
            if(Math.abs(latitude)>.87+.03*fine)color=0xdbe9ee;
            double clouds=Math.sin(n.x*18+n.z*22+clock*.001)+Math.cos(n.y*28-n.z*13)+.32*fine;
            color=rgbMix(Math.clamp((clouds-1.05)*.55,0,.75),color,0xe3eaf2);
        }else{
            switch(p.id()){
                case "pyron"->{
                    double fracture=1-Math.abs(Math.sin(terrain*3.4+fine*.52));
                    color=rgbMix(.45+.3*fine,0x351e20,0x925039);glow=Math.pow(fracture,12)*.82;
                    accent=rgbMix(.55+.45*Math.sin(clock*.004+terrain*2),0xe74c0b,0xffcc53);
                }
                case "cryonis"->{
                    double ridge=Math.pow(1-Math.abs(Math.sin(terrain*2.8+fine*.2)),5);
                    color=rgbMix(Math.clamp(.35+.4*Math.abs(latitude)+ridge*.48,0,1),0x315b87,0xe0f6fa);
                    color=rgbMix(Math.pow(Math.max(0,fine),4)*.22,color,0x8ad7f1);
                }
                case "verdantis"->{
                    color=terrain>.0?rgbMix(Math.clamp(.4+terrain*.22+fine*.15,0,1),0x1a4830,0x89b857):0x164d55;
                    double cloud=Math.sin(n.x*21+n.y*13+clock*.001)+Math.cos(n.z*19-n.y*16);
                    color=rgbMix(Math.clamp((cloud-1.28)*.5,0,.4),color,0xbed7b3);
                }
                case "mechanos"->{
                    double grid=Math.max(Math.pow(Math.abs(Math.sin(latitude*34)),18),Math.pow(Math.abs(Math.sin(longitude*20)),18));
                    color=rgbMix(.45+fine*.16,0x242c3b,0x728392);color=rgbMix(grid*.6,color,0x121c2a);
                    glow=grid*Math.pow(Math.max(0,Math.sin(longitude*60+latitude*21-clock*.002)),8)*.65;accent=0xffc16d;
                }
                case "aetherion"->{
                    color=rgbMix(.5+.5*Math.sin(latitude*19+terrain*1.2+clock*.0015),0x61537f,0xd8c7e9);
                    glow=Math.pow(Math.max(0,fine),11)*.35;accent=0xffe5a2;
                }
                default->{
                    color=terrain>.15?rgbMix(Math.clamp(.35+terrain*.26,0,1),0x2d6c51,0x86c77e):0x1d6263;
                    double cloud=Math.sin(n.x*20+n.y*23+clock*.001)+Math.cos(n.z*27-n.x*11);
                    color=rgbMix(Math.clamp((cloud-1.25)*.5,0,.50),color,0xd2ebad);
                }
            }
        }
        color=rgbMix(lit,0x050713,color);
        if(glow>0)color=rgbMix(glow,color,accent);
        return rgbMix(limb*(.06+.22*sun),color,p==null?0x79b9ff:p.highlight());
    }
    private static int rgbMix(double t,int a,int b){return net.minecraft.util.ARGB.srgbLerp((float)Math.clamp(t,0,1),a,b)&0xffffff;}
    private static void corona(BufferBuilder mesh,Matrix4f view,Vec3 axis,double distance,double radius,double clock){
        Vec3 side=new Vec3(0,1,0).cross(axis);if(side.lengthSqr()<.001)side=new Vec3(1,0,0);side=side.normalize();
        Vec3 up=axis.cross(side).normalize();
        double tangent=radius/Math.sqrt(distance*distance-radius*radius);
        double depth=85/Math.sqrt(1+Math.pow(tangent*1.40,2));
        Vec3 center=axis.scale(depth);double disk=depth*tangent;
        int[] colors={0xffbf51,0xb43d13,0x411a15,0x08060f};
        double[] rings={.98,1.06,1.17,1.34};
        for(int band=0;band<3;band++)for(int i=0;i<96;i++)for(int j=0;j<4;j++){
            double a=(i+(j==1||j==2?1:0))*Math.TAU/96;
            int ring=band+(j>=2?1:0);
            double wave=1+.025*Math.sin(13*a+clock*.005)+.018*Math.sin(27*a-clock*.009);
            double rr=disk*rings[ring]*(ring==0?1:wave);
            vertex(mesh,view,center.add(side.scale(Math.cos(a)*rr)).add(up.scale(Math.sin(a)*rr)),colors[ring]);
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
