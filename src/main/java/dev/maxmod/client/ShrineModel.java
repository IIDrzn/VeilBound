package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class ShrineModel {
    private record Placement(Vec3 base, Vec3 front) {}
    static final net.minecraft.client.renderer.rendertype.RenderType LAYER =
            SpellSurfaces.unlit(MaxMod.id("textures/effect/surfaces/shrine.png"));
    static final net.minecraft.client.renderer.rendertype.RenderType SOLID =
            net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/shrine.png"));
    private static final int[][] FACES = {
            {0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2},
            {1, 3, 7, 5}, {2, 6, 7, 3}, {0, 1, 5, 4}
    };

    private ShrineModel() {}

    static void draw(PoseStack.Pose pose, VertexConsumer out, Vec3 base, Vec3 front, float rise, float opacity) {
        Placement center = new Placement(base, front);
        int alpha = Math.round(255 * Math.clamp(opacity, 0, 1)) << 24;
        for (int step = 0; step < 3; step++)
            box(pose, out, center, 0, .14 + step * .24, 0, 2.7 - step * .23, .12, 1.85 - step * .2, rise, 0, alpha);
        for (int side : new int[]{-1, 1}) {
            for (int back : new int[]{-1, 1}) {
                double x = side * 1.78, z = back * 1.1;
                box(pose, out, center, x, 2.07, z, .19, 1.42, .19, rise, 1, alpha);
                box(pose, out, center, x, .81, z, .26, .15, .26, rise, 2, alpha);
                box(pose, out, center, x, 3.37, z, .26, .13, .26, rise, 2, alpha);
            }
            for (int step = 0; step < 5; step++)
                box(pose, out, center, side * (2.38 + step * .13), 3.76 + step * step * .045, 0,
                        .16 - step * .023, .09, 1.68 - step * .29, rise, 2, alpha);
            for (int horn = 0; horn < 2; horn++) {
                for (int segment = 0; segment < 9; segment++) {
                    double t = segment / 8d;
                    double x = side * (1.74 - horn * .69 + .36 * Math.sin(t * Math.PI));
                    double y = 4.72 + t * (1.42 - horn * .27);
                    double half = .12 - t * .083;
                    box(pose, out, center, x, y, -.59 + horn * .14, half, .115, half, rise, segment == 0 ? 2 : 0, alpha);
                }
            }
        }
        mouth(pose, out, center, 2.06, .69, 1.42, rise, alpha);
        Vec3 right = new Vec3(front.z, 0, -front.x);
        for (int side : new int[]{-1, 1}) {
            Vec3 outward = right.scale(side);
            Placement flank = new Placement(base.add(outward.scale(1.72)), outward);
            mouth(pose, out, flank, 1.93, 0, .91, rise, alpha);
        }
        box(pose, out, center, 0, 3.48, 0, 2.28, .17, 1.64, rise, 0, alpha);
        for (int tier = 0; tier < 8; tier++)
            box(pose, out, center, 0, 3.67 + tier * .21, 0, 2.65 - tier * .21, .12,
                    1.9 - tier * .16, rise, tier == 0 ? 2 : 4, alpha);
        box(pose, out, center, 0, 5.28, 0, 1.1, .13, .39, rise, 4, alpha);
        for (int rib = -13; rib <= 13; rib++)
            box(pose, out, center, rib * .187, 3.63, 1.93, .052, .070, .12, rise, 2, alpha);
    }

    /** Incomplete Shrine: broken asymmetrical pillars, exposed vaulted maw and suspended fragments. */
    static void incomplete(PoseStack.Pose pose,VertexConsumer out,Vec3 base,Vec3 front,float rise,float opacity){
        Placement center=new Placement(base,front);int alpha=Math.round(255*Math.clamp(opacity,0,1))<<24;
        for(int i=0;i<4;i++)box(pose,out,center,0,.15+i*.22,0,3.9-i*.35,.13,2.7-i*.20,rise,4,alpha);
        mouth(pose,out,center,3.65,1.65,2.35,rise,alpha);
        for(int sign:new int[]{-1,1}){
            for(int j=0;j<12;j++){
                double t=j/11d;
                box(pose,out,center,sign*(3.1-1.85*t+.3*Math.sin(t*5)),1.7+6.8*t,-.7,.23-.10*t,.38,.26,rise,4,alpha);
                if(j%3!=1)box(pose,out,center,sign*(3.55-t*.48),3+j*.49,.45+Math.sin(j*.65),.21,.20,.45,rise,2,alpha);
            }
        }
        for(int j=0;j<9;j++){
            double x=(j-4)*.69;
            if(j==2||j==7)continue;
            box(pose,out,center,x,6.15+.8*Math.sin(j*.8),-.1,.31,.28,1.72-Math.abs(x)*.21,rise,4,alpha);
            box(pose,out,center,x,7.5+.6*Math.sin(j*1.7),-.6,.16,.46,.17,rise,2,alpha);
        }
        for(int j=0;j<18;j++){
            double a=j*2.399963,r=4.3+j%3*.7;
            box(pose,out,center,Math.cos(a)*r,2.9+j%5*.93,Math.sin(a)*r,.15+j%3*.09,.15+j%2*.16,.20,rise,4,alpha);
        }
    }

    private static void mouth(PoseStack.Pose pose, VertexConsumer out, Placement center, double y,
                              double z, double size, float rise, int alpha) {
        for (int strip = -4; strip <= 4; strip++) {
            double across = strip / 4.5;
            double arch = Math.sqrt(1 - across * across);
            box(pose, out, center, strip * size * .23, y, z - .13, size * .116, size * (.18 + .62 * arch),
                    size * .19, rise, 5, alpha);
            for (int jaw : new int[]{-1, 1}) {
                double rim = y + jaw * size * (.19 + .65 * arch);
                box(pose, out, center, strip * size * .23, rim, z + size * .035,
                        size * .129, size * .147, size * .24, rise, 4, alpha);
            }
        }
        int teeth = size > 1 ? 9 : 7;
        for (int index = 0; index < teeth; index++) {
            double across = 2d * index / (teeth - 1) - 1;
            double curve = Math.sqrt(1 - .79 * across * across);
            double offset = across * size * .86;
            for (int jaw : new int[]{-1, 1}) {
                double length = size * (.09 + .044 * (index % 3));
                double root = y + jaw * size * (.18 + .54 * curve);
                box(pose, out, center, offset, root, z + size * .12,
                        size * .100, length, size * .161, rise, 6, alpha);
                box(pose, out, center, offset, root - jaw * length, z + size * .10,
                        size * .059, length * .57, size * .094, rise, 6, alpha);
            }
        }
    }

    private static void box(PoseStack.Pose pose, VertexConsumer out, Placement center, double x, double y, double z,
                            double width, double height, double depth, float rise, int material, int alpha) {
        Vec3[] corners = new Vec3[8];
        Vec3 front = center.front();
        Vec3 right = new Vec3(front.z, 0, -front.x);
        for (int i = 0; i < corners.length; i++)
            corners[i] = center.base().add(right.scale(x + ((i & 1) == 0 ? -width : width)))
                    .add(front.scale(z + ((i & 4) == 0 ? -depth : depth)))
                    .add(0, (y + ((i & 2) == 0 ? -height : height)) * rise, 0);
        int sprite = material == 6 ? 4 : material % 4;
        float u = (sprite % 2) * .5f, v = (sprite / 2) / 3f;
        for (int face = 0; face < FACES.length; face++) {
            int shade = material == 3 ? 255 : face == 4 ? 255 : face == 5 ? 135 : 200 + (face & 1) * 25;
            int tint = switch (material) {
                case 1 -> 0xff834b;
                case 4 -> 0x8c252d;
                case 5 -> 0x121b29;
                case 6 -> 0xfff3dd;
                default -> 0xffffff;
            };
            int color = alpha | ((tint >> 16) * shade / 255) << 16
                    | (((tint >> 8) & 255) * shade / 255) << 8 | (tint & 255) * shade / 255;
            int[] indices = FACES[face];
            Vec3 normal = corners[indices[1]].subtract(corners[indices[0]])
                    .cross(corners[indices[3]].subtract(corners[indices[0]])).normalize();
            for (int i = 0; i < 4; i++) {
                Vec3 point = corners[indices[i]];
                out.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color)
                        .setUv(u + (i == 1 || i == 2 ? .496f : .004f), v + (i >= 2 ? .330f : .003f))
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0)
                        .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
            }
        }
    }
}
