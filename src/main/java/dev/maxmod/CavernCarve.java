package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Connected cavern: narrow entrance, broader irregular chamber, tapered floor. */
final class CavernCarve {
    private record Cell(BlockPos pos,boolean floor){}
    private final List<Cell> cells=new ArrayList<>();
    private final EarthMaterials.Supply supply;
    private final boolean lava;
    private int next;
    private boolean paid;
    CavernCarve(BlockPos center,int radius,boolean lava,EarthMaterials.Supply supply){
        this.supply=supply;this.lava=lava;
        int depth=Math.max(4,radius*2);
        double[][] footprint=new double[depth][1];
        for(int y=0;y<depth;y++){
            double t=y/(double)(depth-1);
            footprint[y][0]=radius*(.59+.41*Math.sin(Math.PI*t)-.18*t);
        }
        // Entrance first; each complete layer opens into the one above it.
        for(int y=0;y<depth;y++)for(int x=-radius-1;x<=radius+1;x++)for(int z=-radius-1;z<=radius+1;z++){
            double angle=Math.atan2(z,x);
            double irregular=1+.09*Math.sin(angle*3+.4)+.07*Math.cos(angle*5-1.2);
            double d=Math.hypot(x,z);
            if(d>footprint[y][0]*irregular)continue;
            boolean bottom=y==depth-1||d>footprint[y+1][0]*irregular;
            cells.add(new Cell(center.offset(x,-y,z),bottom));
        }
    }
    private boolean valid(ServerPlayer player,Cell cell){
        var level=player.level();var p=cell.pos();
        if(!level.isInWorldBounds(p)||!level.hasChunkAt(p)||!level.getWorldBorder().isWithinBounds(p)
                ||!level.mayInteract(player,p)||CurtainVeils.protectsTerrain(level,Vec3.atCenterOf(p)))return false;
        var s=level.getBlockState(p);
        return !s.hasBlockEntity()&&!s.isAir()&&s.getFluidState().isEmpty()&&s.getDestroySpeed(level,p)>=0
                &&(EarthMaterials.valid(player,p)||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(BlockTags.BASE_STONE_NETHER)
                ||s.is(BlockTags.DIRT)||s.is(BlockTags.SAND)||s.is(Blocks.GRAVEL));
    }
    boolean hasCandidate(ServerPlayer player){return cells.stream().anyMatch(c->valid(player,c));}
    boolean advance(ServerPlayer player){
        if(!player.mayBuild()||!player.isAlive()||Fullbring.sealed(player)||CurtainVeils.noMagic(player))return false;
        long deadline=System.nanoTime()+3_000_000L;
        int changed=0,scanned=0;
        while(next<cells.size()&&changed<240&&scanned<1800){
            if(scanned>=64&&(scanned&31)==0&&System.nanoTime()>=deadline)break;
            Cell cell=cells.get(next++);scanned++;
            if(!valid(player,cell))continue;
            // Revalidate fallback inventory before any terrain mutation.
            if(!paid&&supply.cost()>0){
                int count=0;var inv=player.getInventory();
                for(int i=0;i<inv.getContainerSize();i++)if(inv.getItem(i).is(supply.item()))count+=inv.getItem(i).getCount();
                if(count<supply.cost())return false;
            }
            boolean success=lava&&cell.floor()
                ?FracturedTerrain.summon(player,cell.pos(),FracturedTerrain.Kind.MOLTEN,EarthBalance.CARVE_LIFETIME.get(),true)
                :FracturedTerrain.fracture(player,cell.pos(),35);
            if(success){changed++;if(!paid){supply.consume(player);paid=true;}}
        }
        return next<cells.size();
    }
}
