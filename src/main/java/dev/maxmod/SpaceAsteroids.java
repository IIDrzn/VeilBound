package dev.maxmod;

import java.util.ArrayList;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;

/** Persistent sparse, mineable orbital rocks. Never overwrites existing blocks or forces new chunks. */
final class SpaceAsteroids {
    private static final int CELL=128;
    private static final WeakHashMap<ServerLevel,Long> LAST=new WeakHashMap<>();
    private static final SavedDataType<Field> STORE=new SavedDataType<>(MaxMod.id("space_asteroids"),Field::new,CompoundTag.CODEC.xmap(Field::load,Field::save));
    private static final class Field extends SavedData {
        long salt=new Random().nextLong();CompoundTag generated=new CompoundTag();
        Field(){setDirty();}
        static Field load(CompoundTag tag){var f=new Field();f.salt=tag.getLongOr("salt",f.salt);f.generated=tag.getCompoundOrEmpty("generated");return f;}
        CompoundTag save(){var t=new CompoundTag();t.putLong("salt",salt);t.put("generated",generated);return t;}
    }
    private record Rock(BlockPos pos,BlockState state){}
    private SpaceAsteroids(){}
    static void tick(ServerPlayer p){
        ServerLevel level=p.level();
        if(level.dimension()!=SpacePlanets.LEVEL||p.isSpectator()||!p.isAlive())return;
        if(LAST.getOrDefault(level,Long.MIN_VALUE)==level.getGameTime())return;
        var field=level.getDataStorage().computeIfAbsent(STORE);
        int cx=Math.floorDiv(p.blockPosition().getX(),CELL),cz=Math.floorDiv(p.blockPosition().getZ(),CELL);
        for(int gx=cx-1;gx<=cx+1;gx++)for(int gz=cz-1;gz<=cz+1;gz++){
            String key=gx+"/"+gz;if(field.generated.contains(key))continue;
            var random=new Random(field.salt^((long)gx*341873128712L)^((long)gz*132897987541L));
            int x=gx*CELL+24+random.nextInt(CELL-48),z=gz*CELL+24+random.nextInt(CELL-48),y=64+random.nextInt(128);
            double orbit=Math.hypot(x,z);
            boolean belt=(orbit>=700&&orbit<=1250)||(orbit>=1900&&orbit<=2600);
            if(random.nextDouble()>=(belt?.72:.075))continue;
            if(orbit<280||Math.hypot(x,z-512)<150)continue;
            Vec3 center=new Vec3(x+.5,y+.5,z+.5);
            boolean clear=true;for(var body:CelestialBodies.ALL)if(center.distanceToSqr(body.center())<Math.pow(body.radius()+36,2)){clear=false;break;}
            if(!clear||p.position().distanceToSqr(center)>64*64||p.position().distanceToSqr(center)<16*16)continue;
            int radius=belt?4+random.nextInt(3):2+random.nextInt(3);
            if(!level.hasChunkAt(new BlockPos(x-radius,y,z-radius))||!level.hasChunkAt(new BlockPos(x+radius,y,z+radius))||
                    !level.hasChunkAt(new BlockPos(x-radius,y,z+radius))||!level.hasChunkAt(new BlockPos(x+radius,y,z-radius)))continue;
            var rocks=new ArrayList<Rock>();String[] ores={"meteoric_iron_ore","meteoric_iron_ore","starsteel_ore","voidstone_ore","neutron_alloy_ore"};
            for(int dx=-radius;dx<=radius;dx++)for(int dy=-radius;dy<=radius;dy++)for(int dz=-radius;dz<=radius;dz++){
                double shape=dx*dx+dy*dy*1.35+dz*dz*.85;
                if(shape>radius*radius*(.78+random.nextDouble()*.24))continue;
                BlockPos pos=new BlockPos(x+dx,y+dy,z+dz);
                if(!level.isInWorldBounds(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.mayInteract(p,pos)||CurtainVeils.protectsTerrain(level,Vec3.atCenterOf(pos))||!level.getBlockState(pos).isAir()){clear=false;break;}
                BlockState state=Blocks.DEEPSLATE.defaultBlockState();
                if(random.nextDouble()<.095){String id=ores[random.nextInt(ores.length)];state=MaxMod.CELESTIAL_ORES.get(id).get().defaultBlockState();}
                else if(random.nextDouble()<.3)state=Blocks.TUFF.defaultBlockState();
                rocks.add(new Rock(pos,state));
            }
            // A collision aborts the whole body, so existing builds and protected terrain remain untouched.
            if(!clear){field.generated.putBoolean(key,true);field.setDirty();return;}
            for(var rock:rocks)level.setBlock(rock.pos(),rock.state(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            field.generated.putBoolean(key,true);field.setDirty();LAST.put(level,level.getGameTime());return;
        }
    }
}
