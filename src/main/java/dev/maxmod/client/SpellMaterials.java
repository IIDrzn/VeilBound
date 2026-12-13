package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class SpellMaterials {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final dev.maxmod.client.veilfx.VeilFxGraph.Renderer SHADER=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SHADER;
    private static final net.minecraft.client.renderer.rendertype.RenderType LAYER =
            RenderTypes.entityTranslucentEmissive(MaxMod.id("textures/effect/filaments.png"), false);
    record Surface(MagicNetwork.Visual effect, float age, float opacity) {}

    private enum Material {
        CURRENT(0), SPARK(2), SHADOW(3);
        final int row;
        Material(int row) { this.row = row; }
    }

    private SpellMaterials() {}

    static void submit(SubmitNodeCollector collector, PoseStack stack, Vec3 camera, List<Surface> surfaces) {
        SpellGeometry.submit(collector, stack, LAYER, (pose, out) -> {
            for (Surface surface : surfaces) VeilFxNativeDraw.raw(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_FILAMENT,()->draw(pose,out,surface,camera));
        });
        AnimeArtVisuals.submit(collector,stack,camera,surfaces);
        var heian=surfaces.stream().filter(surface->surface.effect().effect()==MagicNetwork.Effect.HEIAN_RISE
                ||surface.effect().effect()==MagicNetwork.Effect.HEIAN_AURA).toList();
        if(!heian.isEmpty()){
            SpellGeometry.submit(collector,stack,PortalMaterials.HEIAN,(pose,out)->{
                var writer=new SpellSurfaces.Writer(pose,out,0);
                for(Surface surface:heian){
                    var v=surface.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
                    writer.pickVisual(v);
                    VeilFxNativeDraw.pass(writer,v,a,b,surface.age(),SHADER,()->heianVolume(writer,surface,a,b));
                }
            });
            if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector,stack,PortalMaterials.heianEmission(),(pose,out)->{
                    var writer=new SpellSurfaces.Writer(pose,out,0);writer.suppressPicking();
                    for(Surface surface:heian){
                        var v=surface.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
                        VeilFxNativeDraw.passEmission(writer,v,a,b,surface.age(),SHADER,()->heianVolume(writer,surface,a,b));
                    }
                });
        }
        var authorities=surfaces.stream().filter(s->HeianVisuals.authority(s.effect())!=0).toList();
        if(!authorities.isEmpty()){
            SpellGeometry.submit(collector,stack,PortalMaterials.HEIAN,(pose,out)->{
                var writer=new SpellSurfaces.Writer(pose,out,0);
                for(Surface s:authorities){
                    var v=s.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
                    writer.pickVisual(v);
                    VeilFxNativeDraw.pass(writer,v,a,b,s.age(),SHADER,()->HeianVisuals.authorityMesh(writer,v,a,s.age(),s.opacity()));
                }
            });
            if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector,stack,PortalMaterials.heianEmission(),(pose,out)->{
                    var writer=new SpellSurfaces.Writer(pose,out,0);writer.suppressPicking();
                    for(Surface s:authorities){
                        var v=s.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
                        VeilFxNativeDraw.passEmission(writer,v,a,b,s.age(),SHADER,()->HeianVisuals.authorityMesh(writer,v,a,s.age(),s.opacity()));
                    }
                });
        }
        var furnace=surfaces.stream().filter(surface->switch(surface.effect().effect()){
            case FUGA_CHARGE,FUGA_ARROW,FUGA_IMPACT,HEIAN_FURNACE_CHARGE -> true;
            default -> false;
        }).toList();
        if(!furnace.isEmpty())SpellGeometry.submit(collector,stack,PortalMaterials.FUGA,(pose,out)->{
            for(Surface surface:furnace)VeilFxNativeDraw.raw(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),SHADER,()->flamePlumes(pose,out,surface,camera));
        });
        var supreme=surfaces.stream().filter(surface->HeianVisuals.supports(surface.effect().effect())&&!furnace.contains(surface)).toList();
        if(!supreme.isEmpty())SpellGeometry.submit(collector,stack,PortalMaterials.HEIAN,(pose,out)->{
            var writer=new SpellSurfaces.Writer(pose,out,0);
            for(Surface surface:supreme){writer.pickVisual(surface.effect());VeilFxNativeDraw.pass(writer,surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),SHADER,()->HeianVisuals.material(writer,surface,camera));}
        });
        if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested()){
            var boosted=furnace.stream().filter(s->VeilFxNativeDraw.extraBloom(s.effect(),s.age(),SHADER)).toList();
            var boostedSupreme=supreme.stream().filter(s->VeilFxNativeDraw.extraBloom(s.effect(),s.age(),SHADER)).toList();
            if((!boosted.isEmpty()||!boostedSupreme.isEmpty())&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy()){
                if(!boosted.isEmpty())SpellGeometry.submitEmission(collector,stack,PortalMaterials.fugaEmission(),(pose,out)->{
                    for(Surface surface:boosted)VeilFxNativeDraw.rawEmission(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),SHADER,()->flamePlumes(pose,out,surface,camera));
                });
                if(!boostedSupreme.isEmpty())SpellGeometry.submitEmission(collector,stack,PortalMaterials.heianEmission(),(pose,out)->{
                    var writer=new SpellSurfaces.Writer(pose,out,0);
                    for(Surface surface:boostedSupreme)VeilFxNativeDraw.passEmission(writer,surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),SHADER,()->HeianVisuals.material(writer,surface,camera));
                });
            }
        }
        var wind = surfaces.stream().filter(surface -> WindSurfaces.supports(surface.effect().effect()) && !WindSurfaces.steam(surface.effect().effect()) && !WindSurfaces.water(surface.effect())).toList();
        if (!wind.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.WIND, (pose, out) -> {
            for (Surface surface : wind) VeilFxNativeDraw.raw(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_WIND_MATERIAL,()->WindSurfaces.world(pose,out,surface,camera));
        });
        var water = surfaces.stream().filter(surface -> WindSurfaces.water(surface.effect())).toList();
        if (!water.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.WATER, (pose, out) -> {
            for (Surface surface : water) VeilFxNativeDraw.raw(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_WATER_MATERIAL,()->WindSurfaces.world(pose,out,surface,camera));
        });
        var steam = surfaces.stream().filter(surface -> WindSurfaces.steam(surface.effect().effect())).toList();
        if (!steam.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.STEAM, (pose, out) -> {
            for (Surface surface : steam) VeilFxNativeDraw.raw(surface.effect(),surface.effect().start().subtract(camera),surface.effect().end().subtract(camera),surface.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_STEAM_MATERIAL,()->WindSurfaces.world(pose,out,surface,camera));
        });
        var flames = surfaces.stream().filter(surface -> switch (surface.effect().effect()) {
            case FLAME_CONE, FLAME_SLASH, FLAME_TRAIL, FIREBALL_SHELL, FIRE_BODY, INFERNAL_BODY, BLACK_BURN,
                    ELEMENTAL_BURST, NOVA_RING, FIRE_PALM_RING, BLACK_FLAME_FIELD, FIRE_CRESCENT, FIRE_AVATAR_RISE -> true;
            case ELEMENTAL_ORB -> Math.abs(surface.effect().scale()) > 1 && Math.abs(surface.effect().scale()) != 4;
            default -> false;
        }).toList();
        if (!flames.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.FLAME, (pose, out) -> {
            for (Surface flame : flames) VeilFxNativeDraw.raw(flame.effect(),flame.effect().start().subtract(camera),flame.effect().end().subtract(camera),flame.age(),SHADER,()->flamePlumes(pose,out,flame,camera));
        });
        if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested()){
            var boosted=flames.stream().filter(s->VeilFxNativeDraw.extraBloom(s.effect(),s.age(),SHADER)).toList();
            if(!boosted.isEmpty()&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,out)->{
                for(Surface flame:boosted)VeilFxNativeDraw.rawEmission(flame.effect(),flame.effect().start().subtract(camera),flame.effect().end().subtract(camera),flame.age(),SHADER,()->flamePlumes(pose,out,flame,camera));
            });
        }
    }

    private static void heianVolume(SpellSurfaces.Writer writer,Surface surface,Vec3 a,Vec3 b){
        if(surface.effect().effect()==MagicNetwork.Effect.HEIAN_AURA)
            HeianVisuals.mantle(writer,a,b,surface.age(),surface.opacity(),surface.effect().scale());
        else HeianVisuals.incarnation(writer,a,surface.age(),surface.opacity());
    }
    private static void flamePlumes(PoseStack.Pose pose, VertexConsumer out, Surface surface, Vec3 camera) {
        Vec3 start = surface.effect().start().subtract(camera), end = surface.effect().end().subtract(camera);
        if (start.lengthSqr() > 150 * 150 && end.lengthSqr() > 150 * 150) return;
        surface=AnimeArtVisuals.supportSurface(surface,camera);
        if(surface.opacity()<.002f)return;
        var effect = surface.effect().effect();
        float clock = surface.age();
        if (effect == MagicNetwork.Effect.FIRE_AVATAR_RISE) {
            double height = 1 + Math.sin(Math.min(1, clock / 32) * Math.PI * .8) * 6;
            for (int i = 0; i < 20; i++) {
                double angle = i * 2.39996 + clock * (.12 + i % 3 * .025);
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 tangent = radial.cross(UP);
                double radius = (1.72 + i % 4 * .20) * Math.max(.34, 1 - clock / 56);
                Vec3 root = start.add(radial.scale(radius)).add(0, i % 3 * .11, 0);
                Vec3 tip = root.add(tangent.scale(.82)).add(radial.scale(-.56)).add(0, height * (.36 + i % 6 * .12), 0);
                plume(pose, out, tip, root, tangent.scale(.57), clock, i, tint(0x220f30, surface.opacity()));
                plume(pose, out, tip.lerp(root, .19), root, tangent.scale(.25), clock, i, tint(0xb66bfc, surface.opacity() * .86f));
            }
            return;
        }
        if (effect == MagicNetwork.Effect.FIRE_CRESCENT) {
            Vec3 forward = end.subtract(start).normalize();
            Vec3 up = dev.maxmod.FireCrescent.up(forward);
            Vec3 side = forward.cross(up);
            Vec3 center = start.lerp(end, Math.min(1, clock));
            double scale = Math.abs(surface.effect().scale());
            boolean black = surface.effect().scale() < 0;
            int outer = tint(black ? 0x201128 : 0xc04019, surface.opacity());
            int inner = tint(black ? 0xa85bff : 0xffb552, surface.opacity() * .93f);
            for (int i = 0; i < 22; i++) {
                double t = i / 11d - 1;
                Vec3 root = center.add(dev.maxmod.FireCrescent.offset(forward, up, t, scale));
                double blade = (.29 + .34 * Math.sin(Math.PI * i / 22)) * scale;
                double flicker = .71 + .20 * Math.sin(clock * 1.7 + i * 2.39996);
                Vec3 tip = root.subtract(forward.scale(blade * flicker)).add(up.scale(t * .22 * scale));
                plume(pose, out, tip, root, side.scale(.24 * scale * flicker), clock, i, outer);
                plume(pose, out, tip.lerp(root, .25), root.add(forward.scale(.03)),
                        side.scale(.093 * scale), clock, i, inner);
            }
            return;
        }
        if (effect == MagicNetwork.Effect.BLACK_FLAME_FIELD) {
            double radius = start.distanceTo(end);
            int count = Math.clamp((int) (10 * radius), 5, 32);
            for (int i = 0; i < count; i++) {
                double angle = i * 2.39996 + clock * .037;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 tangent = radial.cross(UP);
                double ring = radius * Math.sqrt((i + .5) / count);
                double rise = (.26 + .12 * Math.sin(i + clock * .39)) * Math.min(2.4, radius);
                Vec3 root = start.add(radial.scale(ring));
                Vec3 tip = root.add(tangent.scale(rise * .43)).add(0, rise, 0);
                plume(pose, out, tip, root, tangent.scale(.21), clock, i, tint(0x21122b, surface.opacity()));
                plume(pose, out, tip.lerp(root, .18), root.add(0, .02, 0), tangent.scale(.082),
                        clock, i, tint(0xac67ea, surface.opacity() * .86f));
            }
            return;
        }
        if (effect == MagicNetwork.Effect.NOVA_RING || effect == MagicNetwork.Effect.FIRE_PALM_RING) {
            boolean palm = effect == MagicNetwork.Effect.FIRE_PALM_RING;
            double radius = Math.abs(surface.effect().scale()) * Math.clamp(clock / (palm ? 12 : 40), 0, 1);
            if (radius < .06) return;
            boolean black = surface.effect().scale() < 0;
            int count = Math.clamp((int) (radius * 5), 24, 96);
            for (int i = 0; i < count; i++) {
                double angle = i * Math.TAU / count;
                Vec3 outward = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 tangent = UP.cross(outward);
                Vec3 root = start.add(outward.scale(radius - .18)).add(0, .04, 0);
                double rise = .48 + .34 * Math.sin(clock * .42 + i * 2.39996);
                Vec3 tip = root.add(outward.scale(.32)).add(tangent.scale(.16)).add(0, rise, 0);
                double width = Math.max(.18, radius * Math.PI / count);
                plume(pose, out, tip, root, tangent.scale(width), clock, i,
                        tint(black ? 0x211129 : 0xf34915, surface.opacity()));
                plume(pose, out, tip.lerp(root, .28), root.add(0, .04, 0), tangent.scale(width * .43), clock, i,
                        tint(black ? 0xb77bf7 : 0xffbc59, surface.opacity() * .92f));
            }
            return;
        }
        if (effect == MagicNetwork.Effect.FUGA_ARROW) {
            boolean black = surface.effect().scale() < 0;
            Vec3 direction = end.subtract(start).normalize();
            Vec3 horizontal = direction.cross(UP).normalize();
            if (horizontal.lengthSqr() < .01) horizontal = new Vec3(1, 0, 0);
            Vec3 vertical = horizontal.cross(direction);
            Vec3 nose = end;
            fugaHead(pose, out, nose, direction, horizontal, vertical, 1.24, clock, surface.opacity(), black);
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.TAU / 12 + clock * .19;
                Vec3 outward = horizontal.scale(Math.cos(angle)).add(vertical.scale(Math.sin(angle)));
                Vec3 around = direction.cross(outward);
                double pulse = .8 + .25 * Math.sin(i * 3.4 + clock * .38);
                Vec3 root = nose.subtract(direction.scale(.23 + i % 3 * .15));
                Vec3 tip = root.subtract(direction.scale(1.1 + i % 5 * .39))
                        .add(outward.scale((.95 + i % 4 * .25) * pulse));
                flameVolume(pose, out, root, tip, around, outward, .30 * pulse, clock, i,
                        tint(black ? 0x34204f : 0xff441b, surface.opacity()));
                plume(pose, out, tip.lerp(root, .29), root, outward.scale(.27), clock, i,
                        tint(black ? 0x9e62ee : 0xffb049, surface.opacity() * .9f));
            }
            return;
        }
        if (effect == MagicNetwork.Effect.FIRE_BODY || effect == MagicNetwork.Effect.INFERNAL_BODY
                || effect == MagicNetwork.Effect.BLACK_BURN) {
            double height = start.distanceTo(end);
            boolean manifestation = effect == MagicNetwork.Effect.INFERNAL_BODY;
            boolean dark = surface.effect().scale() < 0;
            boolean zone = surface.effect().scale() < -1.4f;
            boolean infernal = surface.effect().scale() < -1.1f;
            for (int i = 0; i < (infernal || manifestation ? 18 : 10); i++) {
                int color = manifestation ? dark ? i % 3 == 0 ? 0xbe7aff : 0x281033 : i % 3 == 0 ? 0xffcc73 : 0xf45027
                        : infernal ? i % 3 == 0 ? zone ? 0xff334d : 0xff762d : 0x311622
                        : dark ? i % 3 == 0 ? 0xa577d1 : 0x241330 : 0xff6328;
                double age = (clock + i * 1.8) / 18;
                age -= Math.floor(age);
                double angle = i * 2.39996 + clock * .069;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 foot = start.add(radial.scale((infernal ? .55 : .37) + age * .20)).add(0, height * (.10 + age * .72), 0);
                Vec3 tip = foot.add(radial.scale(.16)).add(0, height * (.28 - age * .16), 0);
                plume(pose, out, tip, foot, radial.cross(UP).scale(.20 * (1 - age)), clock, i,
                        tint(color, surface.opacity() * (float) Math.sin(age * Math.PI)));
            }
            return;
        }
        if (effect == MagicNetwork.Effect.FUGA_CHARGE || effect == MagicNetwork.Effect.HEIAN_FURNACE_CHARGE || effect == MagicNetwork.Effect.FUGA_IMPACT
                || effect == MagicNetwork.Effect.ELEMENTAL_BURST) {
            boolean supreme=effect==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE;
            boolean charging = effect == MagicNetwork.Effect.FUGA_CHARGE||supreme;
            boolean black = surface.effect().scale() < 0;
            double strength = charging ? Math.abs(surface.effect().scale())*(supreme?1.5:1) : Math.min(1, clock / 14);
            double radius = charging ? 1.08 + strength * 1.52 : .32 + strength * Math.abs(surface.effect().scale()) * .58;
            Vec3 ground = charging ? start.subtract(end.subtract(start).normalize().scale(.54)).add(0, -1.27, 0) : start;
            if (charging) {
                Vec3 direction = end.subtract(start).normalize();
                Vec3 right = direction.cross(UP).normalize();
                if (right.lengthSqr() < .01) right = new Vec3(1, 0, 0);
                fugaHead(pose, out, start.add(direction.scale(.74 + strength * 1.67)), direction,
                        right, right.cross(direction), .34 + strength * .86, clock, surface.opacity(), black);
            }
            for (int i = 0; i < (charging ? (supreme?42:28) : 32); i++) {
                double angle = i * 2.39996 + clock * (.084 + i % 3 * .028);
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle)), tangent = radial.cross(UP);
                double orbit = radius * (.66 + (i % 5) * .085);
                Vec3 foot = ground.add(radial.scale(orbit)).add(0, i % 4 * (charging ? .32 : .19), 0);
                double sway = .93 + .31 * Math.sin(clock * .45 + i);
                double height = (.48 + strength * (.48 + i % 4 * .22)) * (charging ? .95 : 1 + radius * .23);
                Vec3 tip = foot.add(tangent.scale(sway * (charging ? 1.35 : .82 + radius * .17)))
                        .add(radial.scale(.30 * Math.sin(clock * .34 + i))).add(0, height, 0);
                double width = charging ? .42 : Math.min(1.4, .24 + radius * .12);
                plume(pose, out, tip, foot, radial.scale(width), clock, i,
                        tint(black ? 0x20112e : 0xff411a, surface.opacity()));
                if (charging && i % 2 == 0) flameVolume(pose, out, foot, tip, radial, UP,
                        width * .75, clock, i, tint(black ? 0x361951 : 0xff6925, surface.opacity() * .69f));
                plume(pose, out, tip.lerp(foot, .31), foot, radial.scale(width * .55), clock, i,
                        tint(black ? 0xc498ff : 0xffb146, surface.opacity() * .83f));
                if (charging && i % 2 == 0) {
                    double age = (clock + i * 1.7) / 14;
                    age -= Math.floor(age);
                    double shrink = 1 - age;
                    Vec3 wisp = foot.lerp(tip, .65 + .52 * age).add(0, .20 + age * .37, 0);
                    Vec3 curl = wisp.add(tangent.scale(.39 * shrink)).add(0, .25 * shrink, 0);
                    plume(pose, out, curl, wisp, radial.scale(.17 * shrink), clock, i,
                            tint(black ? 0xa465ee : 0xff882a, surface.opacity() * (float) (Math.sin(Math.PI * age) * .92)));
                }
            }
            return;
        }
        if (effect == MagicNetwork.Effect.ELEMENTAL_ORB || effect == MagicNetwork.Effect.FIREBALL_SHELL) {
            boolean fireball = effect == MagicNetwork.Effect.FIREBALL_SHELL;
            if (!fireball && surface.effect().scale() == 3) return;
            boolean black = surface.effect().scale() < 0;
            double radius = fireball ? .25 * Math.abs(surface.effect().scale()) : start.distanceTo(end);
            if (fireball) start = start.lerp(end, Math.min(1, clock));
            int count = fireball ? 7 : 19;
            for (int i = 0; i < count; i++) {
                double angle = i * 2.39996 + clock * .088;
                double y = (i / (count - 1d) - .5) * 1.68;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 base = start.add(radial.scale(radius * Math.sqrt(1 - y * y) * .88)).add(0, y * radius, 0);
                Vec3 tip = base.add(radial.scale(radius * .36)).add(0, radius * (.46 + i % 4 * .11), 0);
                Vec3 edge = radial.cross(UP).scale(radius * .41);
                plume(pose, out, tip, base, edge, clock, i, tint(black ? 0x5b2381 : 0xff3e12, surface.opacity() * .98f));
                plume(pose, out, tip.lerp(base, .32), base, edge.scale(.52), clock, i,
                        tint(black ? 0xcd78ff : 0xff8f29, surface.opacity() * .9f));
            }
            return;
        }
        Vec3 forward = end.subtract(start).normalize();
        Vec3 side = UP.cross(forward).normalize();
        if (side.lengthSqr() < .05) side = new Vec3(1, 0, 0);
        Vec3 up = forward.cross(side).normalize();
        boolean trail = surface.effect().effect() == MagicNetwork.Effect.FLAME_TRAIL;
        boolean blade = surface.effect().effect() == MagicNetwork.Effect.FLAME_SLASH;
        boolean black = surface.effect().scale() < 0;
        double scale = Math.abs(surface.effect().scale());
        double age = Math.clamp(surface.age() / 10, 0, 1);
        int count = trail ? 5 : 13;
        for (int n = 0; n < count; n++) {
            double fan = (n / (count - 1d) - .5) * 2;
            double advance = trail ? n / (count - 1d) : Math.clamp(.25 + age * .56 - Math.abs(fan) * .17, .04, .93);
            Vec3 base = start.lerp(end, advance).add((blade ? up : side).scale(trail ? .06 * Math.sin(n * 6)
                    : fan * (blade ? 1.3 : 2.05) * advance * scale));
            double height = (trail ? .56 : .75 + n % 3 * .24) * (.7 + age * .51) * scale;
            Vec3 tip = base.add(forward.scale(trail ? -.35 : .78 + age * .96))
                    .add(up.scale(height * (blade ? -1 : 1))).add(side.scale((blade ? 0 : fan) * .48));
            for (Vec3 axis : new Vec3[]{side, up}) {
                Vec3 edge = axis.scale((trail ? .27 : .55) * (.88 + n % 3 * .13) * scale);
                plume(pose, out, tip, base, edge, clock, n, tint(black ? 0x7d46ad : 0xff7123, surface.opacity() * .95f));
                plume(pose, out, tip.lerp(base, .31), base.subtract(forward.scale(.025)), edge.scale(.52), clock, n,
                        tint(black ? 0xc592ff : 0xffdf8b, surface.opacity() * .90f));
            }
        }
    }

    private static void fugaHead(PoseStack.Pose pose, VertexConsumer out, Vec3 nose, Vec3 direction,
                                 Vec3 right, Vec3 up, double scale, float clock, float alpha, boolean black) {
        Vec3 shoulder = nose.subtract(direction.scale(1.24 * scale));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.TAU / 8;
            Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 tangent = direction.cross(radial);
            double flicker = .95 + .12 * Math.sin(clock * .67 + i * 1.8);
            Vec3 wing = shoulder.add(radial.scale(scale * (.72 + .28 * (i % 2)) * flicker));
            flameVolume(pose, out, nose, wing.subtract(direction.scale(scale * (.31 + i % 3 * .11))),
                    radial, tangent, scale * .26, clock, 31 + i, tint(black ? 0x21102f : 0xff4b16, alpha));
            plume(pose, out, wing, nose.lerp(wing, .06), tangent.scale(scale * .20),
                    clock, 16 + i, tint(black ? 0xb982f9 : 0xffbf3b, alpha));
            Vec3 tongue = wing.subtract(direction.scale(scale * (1.05 + .17 * (i % 3)))).add(radial.scale(.22 * scale));
            plume(pose, out, tongue, shoulder.lerp(wing, .74), tangent.scale(scale * .19),
                    clock, 20 + i, tint(black ? 0x563186 : 0xff3108, alpha * .80f));
        }
    }

    static void skeletalTongue(PoseStack.Pose pose, VertexConsumer out, Vec3 root, Vec3 tip, Vec3 edge,
                               float clock, int seed, int color) {
        plume(pose, out, tip, root, edge, clock, seed, color);
    }

    private static void plume(PoseStack.Pose pose, VertexConsumer out, Vec3 tip, Vec3 root, Vec3 edge,
                              float clock, int seed, int color) {
        for (int row = 0; row < 6; row++) {
            float a = row / 6f, b = (row + 1) / 6f;
            plumeVertex(pose, out, tip, root, edge, clock, seed, a, 0, color);
            plumeVertex(pose, out, tip, root, edge, clock, seed, a, 1, color);
            plumeVertex(pose, out, tip, root, edge, clock, seed, b, 1, color);
            plumeVertex(pose, out, tip, root, edge, clock, seed, b, 0, color);
        }
    }

    private static void flameVolume(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end,
                                    Vec3 right, Vec3 up, double width, float clock, int seed, int color) {
        for (int ring = 0; ring < 7; ring++) {
            for (int side = 0; side < 6; side++) {
                for (int vertex = 0; vertex < 4; vertex++) {
                    float rise = (ring + (vertex >= 2 ? 1 : 0)) / 7f;
                    float around = (side + (vertex == 1 || vertex == 2 ? 1 : 0)) / 6f;
                    double angle = around * Math.TAU;
                    double radius = width * Math.sin(Math.PI * Math.pow(rise, .58));
                    double curl = Math.sin(rise * 8.2 - clock * .58 + seed) * rise * width * 1.2;
                    Vec3 point = start.lerp(end, rise).add(right.scale(Math.cos(angle) * radius + curl))
                            .add(up.scale(Math.sin(angle) * radius + width * Math.sin(rise * Math.PI)));
                    vertex(pose, out, point, around + seed * .13f, rise, color);
                }
            }
        }
    }

    private static void plumeVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 tip, Vec3 root, Vec3 edge,
                                    float clock, int seed, float rise, float side, int color) {
        double width = Math.pow(Math.max(0, Math.sin(Math.PI * (rise * .74 + .26))), .43);
        double curl = Math.sin(rise * 10 - clock * .48 + seed) * rise * .92;
        Vec3 sweep = root.lerp(tip, rise * rise).add(0, Math.sin(rise * Math.PI) * edge.length() * .68, 0);
        Vec3 point = sweep.add(edge.scale(curl + (side * 2 - 1) * width));
        int alpha = (int) ((color >>> 24) * (.3 + .7 * Math.sin(Math.PI * rise)));
        vertex(pose, out, point, side * .54f + seed * .29f, rise, (color & 0xffffff) | alpha << 24);
    }

    private static void draw(PoseStack.Pose pose, VertexConsumer out, Surface surface, Vec3 camera) {
        var effect = surface.effect;
        var start = effect.start().subtract(camera);
        var end = effect.end().subtract(camera);
        float alpha = surface.opacity * AnimeArtVisuals.supportWeight(effect,start,end,surface.age,surface.opacity);
        if (alpha < .06 || start.lengthSqr() > 150 * 150 && end.lengthSqr() > 150 * 150) return;
        float time = surface.age;
        double range = start.distanceTo(end);
        switch (effect.effect()) {
            case SPIRIT_ORB -> sphere(pose, out, start, range * 1.013,
                    time, Material.CURRENT, tint(0xa4e7ff, alpha * .70f));
            case ELEMENTAL_ORB -> {
                if (effect.scale() == 1)
                    sphere(pose, out, start, range * 1.025, time, Material.SHADOW, tint(0x694c47, alpha * .65f));
            }
            case RAIGO_ORB -> sphere(pose, out, start, Math.max(.35, Math.abs(effect.scale()) * .70),
                    time, Material.SPARK, tint(0x8ac7ff, alpha * .59f));
            case HOLLOW_PURPLE_CHARGE -> sphere(pose, out, start, .69 + Math.min(10, time) * .076,
                    time, Material.SHADOW, tint(0xbe77f4, alpha * .68f));
            case BLOOD_BEAM, DISMANTLE_IMPACT, BLOOD_ARC -> {
                if (effect.effect() == MagicNetwork.Effect.BLOOD_ARC && effect.scale() >= 4) {
                    sphere(pose, out, start, effect.scale() == 4 ? .75 : .9 + time * .16, time, Material.SHADOW,
                            tint(0xff6f93, alpha * .56f));
                } else ribbon(pose, out, start, end, time, .32, Material.SHADOW, tint(0xe55488, alpha * .72f));
            }
            case ZOLTRAAK_BOLT -> {
                if(effect.scale()>=0)ribbon(pose,out,start,end,time,.24,Material.CURRENT,tint(0x72d6ff,alpha*.42f));
            }
            case KI_BLAST, SPECIAL_BEAM -> ribbon(pose, out, start, end, time, .29,
                    Material.CURRENT, tint(0x72d6ff, alpha * .68f));
            case LASH -> {
                if (effect.scale() <= 0)
                    ribbon(pose, out, start, end, time, .22, Material.SPARK, tint(0x96ccff, alpha * .68f));
            }
            case CHIDORI_THRUST, KIRIN_DESCENT, QUINCY_ARROW, INSTINCT_STEP, SONIDO, FLASH,
                    BRINGER_LIGHT, GRAVITY_TETHER ->
                    ribbon(pose, out, start, end, time, .22, Material.SPARK, tint(0x96ccff, alpha * .68f));
            case TIME_FIELD, GRAVITY_HALO, HOLLOW_PURPLE_IMPACT,
                    QUINCY_ASCENSION, VOLLSTANDIG_WINGS -> {
                double radius = effect.effect() == MagicNetwork.Effect.TIME_FIELD ? Math.max(.8, effect.scale())
                        : effect.effect() == MagicNetwork.Effect.GRAVITY_HALO ? Math.max(.1, effect.scale())
                        : effect.effect() == MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT ? 1.8 + time * .18 : 1.3;
                circle(pose, out, start.add(0, .075, 0), radius, time, Material.SPARK,
                        tint(effect.effect() == MagicNetwork.Effect.TIME_FIELD ? 0xa1edbf : 0xb79df2, alpha * .65f));
            }
            case BLACK_HORIZON -> {
                Vec3 tip = start.lerp(end, Math.min(1, (time + .2) / 9));
                var low = start.add(0, -.8, 0);
                var high = tip.add(0, 8.7, 0);
                quad(pose, out, low, tip.add(0, -.8, 0), high, start.add(0, 8.7, 0),
                        Material.SHADOW, tint(0x9363a6, alpha * .70f), time * .03f);
            }
            default -> { }
        }
    }

    private static void ribbon(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end, float time,
                               double width, Material mat, int color) {
        Vec3 f = end.subtract(start).normalize();
        if (f.lengthSqr() < .1) return;
        Vec3 side = UP.cross(f).normalize();
        if (side.lengthSqr() < .1) side = new Vec3(1, 0, 0);
        Vec3 cross = f.cross(side).normalize();
        for (int layer = 0; layer < 3; layer++) {
            double angle = layer * Math.PI / 3 + time * .11;
            Vec3 n = side.scale(Math.cos(angle)).add(cross.scale(Math.sin(angle)));
            for (int band = 0; band < 5; band++) {
                double a = band / 5d, b = (band + 1) / 5d;
                Vec3 origin = start.lerp(end, a), tip = start.lerp(end, b);
                Vec3 wideA = n.scale(width * (.42 + a * .7)), wideB = n.scale(width * (.42 + b * .7));
                quad(pose, out, origin.subtract(wideA), tip.subtract(wideB), tip.add(wideB), origin.add(wideA),
                        mat, color, band * .14f - time * .02f);
            }
        }
    }

    private static void sphere(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double radius, float time,
                               Material mat, int color) {
        if (radius < .055) return;
        for (int y = 0; y < 5; y++) for (int i = 0; i < 12; i++) {
            double a = i * Math.TAU / 12 + time * .06, b = (i + 1) * Math.TAU / 12 + time * .06;
            double low = (y / 5d - .5) * Math.PI, high = ((y + 1) / 5d - .5) * Math.PI;
            quad(pose, out, point(center, radius, a, low), point(center, radius, b, low), point(center, radius, b, high),
                    point(center, radius, a, high), mat, color, i * .081f + y * .165f);
        }
    }

    private static Vec3 point(Vec3 center, double radius, double azimuth, double elevation) {
        double off = radius * Math.cos(elevation);
        return center.add(Math.cos(azimuth) * off, radius * Math.sin(elevation), Math.sin(azimuth) * off);
    }

    private static void circle(PoseStack.Pose pose, VertexConsumer out, Vec3 pos, double radius, float time,
                               Material mat, int color) {
        for (int i = 0; i < 18; i++) {
            double a = i * Math.TAU / 18 + time * .02, b = (i + 1) * Math.TAU / 18 + time * .02;
            quad(pose, out, point(pos, radius * .84, a, 0), point(pos, radius * .84, b, 0),
                    point(pos, radius * 1.04, b, 0), point(pos, radius * 1.04, a, 0), mat, color, i * .053f);
        }
    }

    static Vec3 wavePoint(Vec3 start, Vec3 aim, Vec3 side, double width, float time, double column, double rise, double height) {
        double crest = 2.86 + .32 * Math.sin(column * 5.2 + time * .36) - .72 * Math.abs(column);
        double lip = Math.max(0, (rise - .68) / .32);
        return start.add(side.scale(column * width * (1 - .13 * rise)))
                .add(aim.scale(.12 + .50 * rise + .74 * lip * lip))
                .add(0, (rise * crest - .37 * lip * lip) * height, 0);
    }

    private static int tint(int rgb, float opacity) { return Math.clamp((int) (opacity * 255), 0, 255) << 24 | rgb; }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                             Material mat, int color, float shift) {
        float u = (shift - (float) Math.floor(shift)) * .70f;
        float v = mat.row * .25f + .014f;
        vertex(pose, out, a, u, v, color);
        vertex(pose, out, b, u + .27f, v, color);
        vertex(pose, out, c, u + .27f, v + .219f, color);
        vertex(pose, out, d, u, v + .219f, color);
        vertex(pose, out, d, u, v + .219f, color);
        vertex(pose, out, c, u + .27f, v + .219f, color);
        vertex(pose, out, b, u + .27f, v, color);
        vertex(pose, out, a, u, v, color);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 at, float u, float v, int color) {
        at=VeilFxNativeDraw.rawPoint(at);color=VeilFxNativeDraw.rawColor(color);VeilFxNativeDraw.rawPick(pose,at,color);
        out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color).setUv(u, v)
                .setOverlay(VeilFxNativeDraw.rawOverlay(OverlayTexture.NO_OVERLAY)).setLight(0xf000f0).setNormal(pose, 0, 1, 0);
    }
}
