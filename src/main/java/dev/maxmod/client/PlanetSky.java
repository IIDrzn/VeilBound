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
    private static final RenderPipeline ORBITAL_MATERIAL=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/orbital_material"))
            .withVertexShader(MaxMod.id("core/orbital_material")).withFragmentShader(MaxMod.id("core/orbital_material"))
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false).withDepthStencilState(Optional.empty()).build();
    private static final RenderPipeline ORBITAL_EMISSION=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/orbital_emission"))
            .withVertexShader(MaxMod.id("core/orbital_material")).withFragmentShader(MaxMod.id("core/orbital_material"))
            .withShaderDefine("ORBITAL_EMISSION")
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(Optional.empty(),com.mojang.blaze3d.GpuFormat.RGBA16_FLOAT,com.mojang.blaze3d.pipeline.ColorTargetState.WRITE_ALL))
            .withCull(false).withDepthStencilState(Optional.empty()).build();
    private static Vec3 orbitalCamera;
    static void captureCamera(Vec3 camera){orbitalCamera=camera;}
    private final boolean namek;
    private final boolean space;
    private final String surfacePlanet;

    private PlanetSky(boolean namek) { this(namek,false); }
    private PlanetSky(boolean namek,boolean space) { this(namek,space,null); }
    private PlanetSky(boolean namek,boolean space,String surfacePlanet) { this.namek=namek;this.space=space;this.surfacePlanet=surfacePlanet; }

    @SubscribeEvent
    public static void register(RegisterCustomEnvironmentEffectRendererEvent event) {
        event.registerSkyboxRenderer(MaxMod.id("hueco_mundo"), new PlanetSky(false));
        event.registerSkyboxRenderer(MaxMod.id("namek"), new PlanetSky(true));
        event.registerSkyboxRenderer(MaxMod.id("space"), new PlanetSky(false,true));
        for(String id:new String[]{"pyron","cryonis","verdantis","mechanos","aetherion"})event.registerSkyboxRenderer(MaxMod.id(id),new PlanetSky(false,false,id));
    }

    @SubscribeEvent
    public static void pipeline(RegisterRenderPipelinesEvent event) { event.registerPipeline(PIPELINE); event.registerPipeline(ORBITAL_MATERIAL); if(OrbitalBloom.enabled())event.registerPipeline(ORBITAL_EMISSION); }

    @Override
    public boolean renderSky(LevelRenderState level, SkyRenderState sky, Matrix4fc modelView, Runnable setupFog) {
        setupFog.run();
        if (level.cameraRenderState.fogType != FogType.NONE) return true;
        drawSky(PIPELINE,DefaultVertexFormat.POSITION_COLOR,modelView,mesh->build(mesh,new Matrix4f()));
        if(space)solarSystem(modelView);
        return true;
    }

    private static void drawSky(RenderPipeline pipeline,com.mojang.blaze3d.vertex.VertexFormat format,Matrix4fc modelView,java.util.function.Consumer<BufferBuilder> build){
        drawSky(pipeline,format,modelView,Minecraft.getInstance().gameRenderer.mainRenderTarget(),build);
    }
    private static void drawSky(RenderPipeline pipeline,com.mojang.blaze3d.vertex.VertexFormat format,Matrix4fc modelView,com.mojang.blaze3d.pipeline.RenderTarget target,java.util.function.Consumer<BufferBuilder> build){
        try(var storage=new ByteBufferBuilder(65536)){
            var mesh=new BufferBuilder(storage,PrimitiveTopology.QUADS,format);
            build.accept(mesh);
            try(var data=mesh.buildOrThrow();
                var vertices=RenderSystem.getDevice().createBuffer(()->"MaxMod celestial sky",32,data.vertexBuffer())){
                int count=data.drawState().indexCount();
                var indices=RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
                var index=indices.getBuffer(count);
                var transforms=RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelView));
                try(var pass=RenderSystem.getDevice().createCommandEncoder().createRenderPass(()->"MaxMod celestial sky",
                        target.getColorTextureView(),Optional.empty(),target.getDepthTextureView(),OptionalDouble.empty())){
                    pass.setPipeline(pipeline);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms",transforms);
                    pass.setVertexBuffer(0,vertices.slice());
                    pass.setIndexBuffer(index,indices.type());
                    pass.drawIndexed(count,1,0,0,0);
                }
            }
        }
    }

    private void build(BufferBuilder mesh, Matrix4f view) {
        if(space){buildSpace(mesh,view);return;}
        if(surfacePlanet!=null){buildSurface(mesh,view,surfacePlanet);return;}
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

    private record Atmosphere(int ground,int horizon,int zenith,int haze,int sun,double opacity,double solarAngle){}
    private static Atmosphere atmosphere(String planet){
        return switch(planet){
            case "pyron"->new Atmosphere(0x321a19,0xa44d32,0x352032,0xc36b3e,0xffe6b2,.70,.56);
            case "cryonis"->new Atmosphere(0x799db4,0xd0e9f0,0x42688d,0xc9edf8,0xfffbef,.32,.42);
            case "verdantis"->new Atmosphere(0x4c774d,0xb7d88b,0x4c8395,0xe2edb4,0xfff1c0,.43,.72);
            case "mechanos"->new Atmosphere(0x44444d,0x8b8377,0x303e53,0xa39a8b,0xffddaa,.76,.38);
            default->new Atmosphere(0x726685,0xd2bbda,0x39365e,0xb8a4e2,0xffe6b2,.38,.52);
        };
    }
    private static void buildSurface(BufferBuilder mesh,Matrix4f view,String planet){
        var a=atmosphere(planet);var game=Minecraft.getInstance();
        double time=game.level==null?0:game.level.getGameTime()%24000;
        // Fixed local sky orientation matches the projected Sun direction from orbit.
        var local=dev.maxmod.CelestialBodies.ALL.stream().filter(b->b.id().equals(planet)).findFirst().orElse(null);
        double az=local==null?.5:Math.atan2(-local.z(),-local.x());
        Vec3 sun=direction(az,a.solarAngle());
        int rows=24,cols=72;
        for(int y=0;y<rows;y++)for(int x=0;x<cols;x++)for(int j=0;j<4;j++){
            double angle=(x+(j==1||j==2?1:0))*Math.TAU/cols;
            double elev=Math.PI*((y+(j>=2?1:0))/(double)rows-.5);
            Vec3 d=direction(angle,elev);
            double above=Math.max(0,d.y),below=Math.max(0,-d.y);
            int c=rgbMix(Math.pow(above,.65),a.horizon(),a.zenith());
            c=rgbMix(Math.pow(below,.55),c,a.ground());
            double drift=.5+.28*Math.sin(d.x*13+d.z*7-time*.0007)+.22*Math.cos(d.y*21-d.z*9+time*.0005);
            double band=Math.exp(-Math.pow((above-.14)*5.8,2))*a.opacity();
            c=rgbMix(band*Math.clamp(drift,0,1)*.46,c,a.haze());
            double glow=Math.pow(Math.max(0,d.dot(sun)),24)*.34;
            c=rgbMix(glow,c,a.sun());
            // Thin luminous ribbons only on the sacred highlands, not a weather event.
            if(planet.equals("aetherion")){
                double ribbon=above-.54-.09*Math.sin(angle*3+time*.0004);
                double light=Math.exp(-ribbon*ribbon*850)*(.20+.16*Math.sin(angle*7-time*.0008));
                c=rgbMix(Math.max(0,light),c,0xc9d7f8);
            }
            vertex(mesh,view,d.scale(120),c);
        }
        // Frost and celestial highlands retain a subdued visible daytime star field.
        if(planet.equals("cryonis")||planet.equals("aetherion")){
            java.util.Random rng=new java.util.Random(planet.hashCode());
            for(int i=0;i<220;i++){
                double longitude=rng.nextDouble()*Math.TAU,elev=.34+rng.nextDouble()*1.05;
                body(mesh,view,longitude,elev,.035+rng.nextDouble()*.035,planet.equals("cryonis")?0xa5c8de:0xa9a3d7,false);
            }
        }
        // Solid solar disk over the haze, scaled consistently with the fixed orbit.
        double size=local==null?10:98*Math.tan(Math.asin(dev.maxmod.CelestialBodies.SUN_RADIUS/local.center().subtract(dev.maxmod.CelestialBodies.SUN_CENTER).length()));
        body(mesh,view,az,a.solarAngle(),size,a.sun(),false);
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
        // Orbital bodies are composited in their own material pass after the background.
    }

    private record Orbital(Vec3 center,double radius,dev.maxmod.CelestialBodies.Body body,boolean star){}
    private static void solarSystem(Matrix4fc modelView){
        var game=Minecraft.getInstance();if(game.level==null||game.player==null)return;
        Vec3 camera=orbitalCamera==null?game.player.getEyePosition():orbitalCamera;
        double clock=game.level.getGameTime()%24000;
        var bodies=new java.util.ArrayList<Orbital>();
        bodies.add(new Orbital(dev.maxmod.CelestialBodies.SUN_CENTER,dev.maxmod.CelestialBodies.SUN_RADIUS,null,true));
        for(var body:dev.maxmod.CelestialBodies.ALL)bodies.add(new Orbital(body.center(),body.radius(),body,false));
        var earth=SpellVisuals.orbitalEarth(game.level.getGameTime());
        if(earth!=null)bodies.add(new Orbital(earth.start(),earth.scale(),null,false));
        bodies.sort(java.util.Comparator.comparingDouble((Orbital b)->b.center().distanceToSqr(camera)).reversed());
        for(var body:bodies){
            Vec3 rel=body.center().subtract(camera);double distance=rel.length(),r=body.radius();
            if(distance<=r+1||distance>160000)continue;
            if(body.star())drawSky(PIPELINE,DefaultVertexFormat.POSITION_COLOR,modelView,mesh->corona(mesh,new Matrix4f(),rel.normalize(),distance,r,clock));
            drawSky(ORBITAL_MATERIAL,DefaultVertexFormat.ENTITY,modelView,mesh->orbitalGlobe(mesh,camera,body));
        }
        OrbitalBloom.render(target->{
            for(var body:bodies){
                double d=body.center().subtract(camera).length();
                if(d<=body.radius()+1||d>160000)continue;
                drawSky(ORBITAL_EMISSION,DefaultVertexFormat.ENTITY,modelView,target,mesh->orbitalGlobe(mesh,camera,body));
            }
        });
    }

    private record SurfaceVertex(Vec3 ray,Vec3 normal){}
    private static int material(Orbital body){
        if(body.star())return 0;
        if(body.body()==null)return 1;
        return switch(body.body().id()){
            case "pyron"->2;case "cryonis"->3;case "verdantis"->4;
            case "mechanos"->5;case "aetherion"->6;default->7;
        };
    }
    private static void orbitalGlobe(BufferBuilder mesh,Vec3 camera,Orbital body){
        Vec3 rel=body.center().subtract(camera);double distance=rel.length(),r=body.radius();
        Vec3 axis=rel.normalize(),light=dev.maxmod.CelestialBodies.lightDirection(body.center());
        if(light.lengthSqr()<.001)light=new Vec3(0,1,0);
        Vec3 right=new Vec3(0,1,0).cross(axis);
        if(right.lengthSqr()<.001)right=new Vec3(1,0,0);
        right=right.normalize();Vec3 up=axis.cross(right).normalize();
        double angular=Math.asin(r/distance);
        int rings=angular>.25?32:angular>.08?22:12,slices=rings*3;
        var vertices=new SurfaceVertex[rings+1][slices];
        for(int y=0;y<=rings;y++){
            double angle=angular*y/rings,cos=Math.cos(angle),sin=Math.sin(angle);
            double hit=distance*cos-Math.sqrt(Math.max(0,r*r-distance*distance*sin*sin));
            for(int x=0;x<slices;x++){
                double az=x*Math.TAU/slices;
                Vec3 ray=axis.scale(cos).add(right.scale(Math.cos(az)*sin)).add(up.scale(Math.sin(az)*sin));
                vertices[y][x]=new SurfaceVertex(ray.scale(86),ray.scale(hit).subtract(rel).normalize());
            }
        }
        int id=material(body);
        int red=(int)Math.round((light.x*.5+.5)*255),green=(int)Math.round((light.y*.5+.5)*255),blue=(int)Math.round((light.z*.5+.5)*255);
        int packed=0xff000000|red<<16|green<<8|blue;
        for(int y=0;y<rings;y++)for(int x=0;x<slices;x++){
            int next=(x+1)%slices;
            surface(mesh,vertices[y][x],packed,id);
            surface(mesh,vertices[y][next],packed,id);
            surface(mesh,vertices[y+1][next],packed,id);
            surface(mesh,vertices[y+1][x],packed,id);
        }
    }
    private static void surface(BufferBuilder mesh,SurfaceVertex v,int light,int material){
        Vec3 p=v.ray(),n=v.normal();
        mesh.addVertex((float)p.x,(float)p.y,(float)p.z).setColor(light)
            .setUv(material,0).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(15728880).setNormal((float)n.x,(float)n.y,(float)n.z);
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
