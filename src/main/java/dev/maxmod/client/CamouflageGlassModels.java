package dev.maxmod.client;

import dev.maxmod.MaxMod;
import dev.maxmod.SurvivalUtilityBlocks;
import java.util.*;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

final class CamouflageGlassModels {
    private CamouflageGlassModels(){}
    static void bake(ModelEvent.ModifyBakingResult event){
        var models=event.getBakingResult().blockStateModels();
        Map<BlockState,BlockStateModel> originals=Map.copyOf(models);
        models.replaceAll((state,model)->BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(MaxMod.id("camouflage_glass"))?new Camouflage(model,originals):model);
    }
    private static final class Camouflage extends DelegateBlockStateModel {
        private final Map<BlockState,BlockStateModel> models;
        Camouflage(BlockStateModel delegate,Map<BlockState,BlockStateModel> models){super(delegate);this.models=models;}
        private record Source(BlockPos pos,BlockState state,BlockStateModel model){}
        private boolean camouflage(BlockState state){
            return BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(MaxMod.id("camouflage_glass"));
        }
        private Source source(BlockAndTintGetter level,BlockPos pos,BlockState state){
            if(!state.hasProperty(SurvivalUtilityBlocks.FACING))return null;
            Direction dark=state.getValue(SurvivalUtilityBlocks.FACING);
            // Follow contiguous, coplanar camo panes to their nearest solid source.
            // Use the loaded client world for searches beyond the section snapshot.
            var world=net.minecraft.client.Minecraft.getInstance().level;
            BlockAndTintGetter lookup=world==null?level:world;
            var queue=new ArrayDeque<BlockPos>();var visited=new HashSet<BlockPos>();
            queue.add(pos.immutable());visited.add(pos.immutable());
            Direction[] lateral={dark.getCounterClockWise(),dark.getClockWise(),Direction.DOWN,Direction.UP};
            while(!queue.isEmpty()&&visited.size()<=96){
                BlockPos current=queue.removeFirst();
                for(Direction direction:lateral){
                    BlockPos at=current.relative(direction);
                    if(at.distManhattan(pos)>24||!visited.add(at))continue;
                    if(world!=null&&!world.hasChunkAt(at))continue;
                    BlockState other=lookup.getBlockState(at);
                    if(camouflage(other)){
                        if(other.hasProperty(SurvivalUtilityBlocks.FACING)&&other.getValue(SurvivalUtilityBlocks.FACING)==dark)queue.addLast(at);
                        continue;
                    }
                    if(other.isAir()||other.getBlock() instanceof SurvivalUtilityBlocks.OneWayGlass||other.hasBlockEntity()||!other.isCollisionShapeFullBlock(lookup,at))continue;
                    BlockStateModel model=models.get(other);
                    if(model!=null)return new Source(at,other,model);
                }
            }
            return null;
        }
        @Override public int materialFlags(BlockAndTintGetter level,BlockPos pos,BlockState state){
            Source s=source(level,pos,state);
            return super.materialFlags(level,pos,state)|(s==null?0:s.model.materialFlags(net.minecraft.client.Minecraft.getInstance().level==null?level:net.minecraft.client.Minecraft.getInstance().level,s.pos,s.state));
        }
        @Override public void collectParts(BlockAndTintGetter level,BlockPos pos,BlockState state,RandomSource random,List<BlockStateModelPart> output){
            Source src=source(level,pos,state);
            if(src==null){super.collectParts(level,pos,state,random,output);return;}
            Direction dark=state.getValue(SurvivalUtilityBlocks.FACING);
            var original=new ArrayList<BlockStateModelPart>();var copied=new ArrayList<BlockStateModelPart>();
            super.collectParts(level,pos,state,random,original);
            src.model.collectParts(net.minecraft.client.Minecraft.getInstance().level==null?level:net.minecraft.client.Minecraft.getInstance().level,src.pos,src.state,RandomSource.create(src.state.getSeed(src.pos)),copied);
            var faces=new ArrayList<BlockStateModelPart>();
            for(var part:copied){
                var quads=new ArrayList<BakedQuad>();quads.addAll(part.getQuads(dark));
                for(var quad:part.getQuads(null))if(quad.direction()==dark)quads.add(quad);
                // Keep only full-face, untinted quads. Tinted or special
                // models need their own color provider, so fall back safely.
                quads.removeIf(q->q.materialInfo().isTinted()||!onFace(q,dark));
                if(!quads.isEmpty())faces.add(new FacePart(part,dark,List.copyOf(quads),true));
            }
            if(faces.isEmpty()){output.addAll(original);return;}
            for(var part:original)output.add(new FacePart(part,dark,List.of(),false));
            output.addAll(faces);
        }
        private static boolean onFace(BakedQuad q,Direction d){
            float edge=d.getAxisDirection()==Direction.AxisDirection.POSITIVE?1:0;
            for(int i=0;i<4;i++){
                var p=q.position(i);float v=d.getAxis()==Direction.Axis.X?p.x():p.z();
                if(Math.abs(v-edge)>.001f)return false;
            }
            return true;
        }
        private record FacePart(BlockStateModelPart base,Direction dark,List<BakedQuad> copied,boolean overlay) implements BlockStateModelPart{
            @Override public List<BakedQuad> getQuads(Direction dir){
                if(overlay)return dir==null?copied:List.of();
                if(dir==dark)return List.of();
                return base.getQuads(dir).stream().filter(q->q.direction()!=dark).toList();
            }
            @Override public boolean useAmbientOcclusion(){return base.useAmbientOcclusion();}
            @Override public Material.Baked particleMaterial(){return base.particleMaterial();}
            @Override public int materialFlags(){return base.materialFlags();}
        }
    }
}
