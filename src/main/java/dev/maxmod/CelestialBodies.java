package dev.maxmod;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
/** Stable shared orbit coordinates; positive visual IDs cannot collide with collectible negative IDs. */
public final class CelestialBodies {
    private CelestialBodies() {}
    public record Body(String id,String name,int visual,int x,int z,int radius,int shadow,int surface,int highlight) {
        public Vec3 center(){return new Vec3(x,128,z);}
        public ResourceKey<Level> level(){return ResourceKey.create(Registries.DIMENSION,MaxMod.id(id));}
    }
    public static final List<Body> ALL=List.of(
        new Body("pyron","Pyron",2000000000,1600,0,110,0x5b2520,0xd95f30,0xff9b42),
        new Body("cryonis","Cryonis",2000000001,800,1386,116,0x234e72,0x7ed3e9,0xe8faff),
        new Body("verdantis","Verdantis",2000000002,-800,1386,122,0x163c29,0x559e3e,0xbcd67b),
        new Body("mechanos","Mechanos",2000000003,-1600,0,100,0x252b37,0x788698,0xc39c5b),
        new Body("aetherion","Aetherion",2000000004,-800,-1386,96,0x484273,0xb8a6e8,0xffe9b1),
        new Body("namek","Namek",2000000005,800,-1386,112,0x164846,0x55b97b,0xb0e2a3)
    );
    public static Body forVisual(int id){for(var b:ALL)if(b.visual()==id)return b;return null;}
}
