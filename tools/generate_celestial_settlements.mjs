// Deterministic settlement NBT authoring source. Run with Node.js from repository root.
import {writeFileSync} from 'node:fs';
import {gzipSync} from 'node:zlib';
const defs=[
  [
    "pyron",
    "polished_blackstone_bricks",
    "basalt",
    "orange_stained_glass",
    "ochre_froglight",
    "blackstone",
    "magma_block"
  ],
  [
    "cryonis",
    "packed_ice",
    "smooth_quartz",
    "light_blue_stained_glass",
    "sea_lantern",
    "snow_block",
    "blue_ice"
  ],
  [
    "verdantis",
    "mossy_stone_bricks",
    "stripped_jungle_log",
    "green_stained_glass",
    "shroomlight",
    "moss_block",
    "flowering_azalea_leaves[persistent=true,distance=7,waterlogged=false]"
  ],
  [
    "mechanos",
    "deepslate_tiles",
    "polished_deepslate",
    "gray_stained_glass",
    "sea_lantern",
    "tuff_bricks",
    "yellow_concrete"
  ],
  [
    "aetherion",
    "smooth_quartz",
    "quartz_pillar",
    "purple_stained_glass",
    "sea_lantern",
    "calcite",
    "amethyst_block"
  ]
];
function make([id,floor,trim,glass,light,wall,detail]){
 const size=[41,21,41],blocks=new Map(),entities=[];
 function put(x,y,z,state,nbt){if(x<0||y<0||z<0||x>=41||y>=21||z>=41)throw Error(id+" bounds "+[x,y,z]);blocks.set(`${x},${y},${z}`,{pos:[x,y,z],state:"minecraft:"+state,nbt});}
 function box(x0,y0,z0,x1,y1,z1,s){for(let y=y0;y<=y1;y++)for(let z=z0;z<=z1;z++)for(let x=x0;x<=x1;x++)put(x,y,z,s)}
 function house(x,z,w,d,h,roof,doorNorth=false){
   box(x,2,z,x+w-1,2,z+d-1,floor);
   box(x+1,3,z+1,x+w-2,h-1,z+d-2,"air");
   for(let a=x;a<x+w;a++)for(let b=z;b<z+d;b++)if(a===x||a===x+w-1||b===z||b===z+d-1)
      for(let y=3;y<h;y++)put(a,y,b,(a===x||a===x+w-1)&&(b===z||b===z+d-1)?trim:y>=5&&y<=6&&(a+b)%3!==0?glass:wall);
   box(x, h,z,x+w-1,h,z+d-1,roof);
   const mid=x+Math.floor(w/2),edge=doorNorth?z:z+d-1;
   box(mid-1,3,edge,mid+1,5,edge,"air");
   put(x+1,h-1,z+1,light);put(x+w-2,h-1,z+d-2,light);
 }
 function lamp(x,z){box(x,3,z,x,5,z,trim);put(x,6,z,light)}
 function chest(x,y,z){put(x,y,z,"chest[facing=north,type=single,waterlogged=false]",{id:"minecraft:chest",LootTable:"maxmod:chests/"+id+"_outpost"})}
 function citizen(x,z){entities.push({pos:[x+.5,3,z+.5],blockPos:[x,3,z],id:"veil:"+id+"_envoy"})}
 // Solid platform with separate lower footing and clear walking surface.
 for(let z=1;z<40;z++)for(let x=1;x<40;x++){
   const round=id==="verdantis"||id==="aetherion";
   if(round&&Math.hypot(x-20,z-20)>19)continue;
   put(x,0,z,wall);put(x,1,z,trim);put(x,2,z,floor);
   for(let y=3;y<=4;y++)put(x,y,z,"air");
 }
 if(id==="pyron"){
   // Fortified forge court: separate workshops and stepped furnace hall.
   for(let x=2;x<=38;x++)for(let z of [2,38])if(x<17||x>23||z===2){box(x,3,z,x,6,z,wall);if(x%3===0)put(x,7,z,trim)}
   for(let z=2;z<=38;z++)for(let x of [2,38]){box(x,3,z,x,6,z,wall);if(z%3===0)put(x,7,z,trim)}
   house(6,6,11,12,9,trim);house(24,6,11,12,9,trim);
   house(7,24,27,12,11,floor,true);
   for(let j=0;j<4;j++)box(7+j,12+j,24+j,33-j,12+j,35-j,trim);
   for(let x of [12,28]){box(x,12,29,x+2,18,31,wall);box(x+1,18,30,x+1,18,30,detail)}
   for(let x of [10,30]){box(x,3,28,x+2,3,32,detail);box(x,4,28,x+2,4,32,glass)}
   for(let x of [16,24])lamp(x,21);chest(9,3,33);citizen(20,28);
 }else if(id==="cryonis"){
   // Vaulted glacier enclave: ribbed roofs, insulated houses, covered passage.
   house(5,6,12,13,8,wall);house(24,6,12,13,8,wall);
   house(9,23,23,13,10,trim,true);
   for(let j=0;j<5;j++){box(9+j,11+j,23,9+j,11+j,35,detail);box(31-j,11+j,23,31-j,11+j,35,detail)}
   for(let j=0;j<7;j++)box(14+j,15+Math.min(j,6-j),23,14+j,15+Math.min(j,6-j),35,glass);
   for(let z=13;z<=26;z++){put(18,8,z,trim);put(22,8,z,trim);box(19,8,z,21,8,z,glass);if(z%4===0){box(18,3,z,18,7,z,trim);box(22,3,z,22,7,z,trim)}}
   for(let x of [13,27])lamp(x,21);chest(12,3,32);citizen(20,29);
 }else if(id==="verdantis"){
   // Open radial grove: organic trunk supports, branching canopy, sheltered meeting pavilion.
   for(let i=0;i<8;i++){
      const a=i*Math.PI/4,x=Math.round(20+14*Math.cos(a)),z=Math.round(20+14*Math.sin(a));
      box(x,3,z,x,13,z,trim);
      for(let dx=-3;dx<=3;dx++)for(let dz=-3;dz<=3;dz++)if(dx*dx+dz*dz<=10){put(x+dx,13,z+dz,detail);if(dx*dx+dz*dz<=5)put(x+dx,14,z+dz,detail)}
      put(x,10,z,light);
   }
   house(12,7,9,9,8,detail);house(21,7,9,9,8,detail);
   for(let z=22;z<=33;z++)for(let x=10;x<=30;x++)if(Math.hypot((x-20)*.8,z-27)<8){
      put(x,2,z,trim);put(x,10,z,detail);
      if(Math.hypot((x-20)*.8,z-27)>6.8&&((x+z)%3===0))box(x,3,z,x,9,z,trim);
   }
   for(let x=15;x<=25;x++)put(x,9,27,trim);
   for(let x of [16,20,24])put(x,8,27,light);
   chest(15,3,29);citizen(20,26);
 }else if(id==="mechanos"){
   // Modular industrial hub: tall relay tower, connected workshops and marked lanes.
   house(4,6,12,12,9,trim);house(25,6,12,12,9,trim);
   house(11,24,19,13,10,floor,true);
   box(17,11,27,23,16,33,trim);box(18,12,28,22,15,32,glass);
   box(20,17,30,20,19,30,trim);put(20,20,30,light);
   for(let z=2;z<=37;z++)for(let x of [17,23])put(x,2,z,z%3===0?detail:trim);
   for(let x=8;x<=32;x++)for(let z of [19,22])put(x,2,z,x%3===0?detail:trim);
   for(let x of [6,34]){box(x,3,22,x,12,22,trim);box(Math.min(x,20),12,22,Math.max(x,20),12,22,trim);put(x,13,22,light)}
   chest(13,3,33);citizen(20,29);
 }else{
   // Sacred radial sanctuary: open colonnade, twin cloisters and a stepped celestial dome.
   for(let i=0;i<12;i++){const a=i*(2*Math.PI)/12,x=Math.round(20+16*Math.cos(a)),z=Math.round(20+16*Math.sin(a));box(x,3,z,x,9,z,trim);put(x,10,z,light)}
   house(9,7,10,10,8,wall);house(22,7,10,10,8,wall);
   for(let y=10;y<=17;y++){const r=9-(y-10)*.85;for(let x=10;x<=30;x++)for(let z=18;z<=37;z++){const q=Math.hypot(x-20,z-27);if(q<r+1&&q>Math.max(0,r-1.5))put(x,y,z,(x+z)%5===0?detail:glass)}}
   for(let i=0;i<8;i++){const a=i*Math.PI/4,x=Math.round(20+8*Math.cos(a)),z=Math.round(27+8*Math.sin(a));box(x,3,z,x,10,z,trim);put(x,11,z,light)}
   box(18,18,25,22,18,29,detail);put(20,19,27,light);
   box(17,3,32,23,3,34,trim);chest(18,4,33);citizen(20,26);
 }
 // Preserve a clear flat home for the persistent envoy and its nearest approach.
 for(const e of entities){const [x,y,z]=e.blockPos;box(x-1,y,z-1,x+1,y+2,z+1,"air");box(x-1,2,z-1,x+1,2,z+1,floor)}
 return{size,blocks:[...blocks.values()].sort((a,b)=>a.pos[1]-b.pos[1]||a.pos[2]-b.pos[2]||a.pos[0]-b.pos[0]),entities};
}
const u32=n=>[n>>>24&255,n>>>16&255,n>>>8&255,n&255];const str=s=>[s.length>>>8,s.length&255,...s.split("").map(c=>c.charCodeAt(0))];const tag=(t,n,p)=>[t,...str(n)].concat(p);const list=(t,arr)=>[t,...u32(arr.length)].concat(...arr);const intTag=(n,v)=>tag(3,n,u32(v));const st=(n,v)=>tag(8,n,str(v));const double=v=>{let a=new ArrayBuffer(8);new DataView(a).setFloat64(0,v);return [...new Uint8Array(a)]};
function paletteEntry(value){const [name,p]=value.split("[");let out=st("Name",name);if(p){const props=p.slice(0,-1).split(",").map(kv=>kv.split("="));out=out.concat(tag(10,"Properties",props.flatMap(([k,v])=>st(k,v)).concat([0])))}return out.concat([0])}
function nbt(site){const palette=[...new Set(site.blocks.map(b=>b.state))].sort();const index=new Map(palette.map((s,i)=>[s,i]));const blocks=site.blocks.map(b=>{let v=tag(9,"pos",list(3,b.pos.map(u32))).concat(intTag("state",index.get(b.state)));if(b.nbt)v=v.concat(tag(10,"nbt",Object.entries(b.nbt).flatMap(([k,val])=>st(k,val)).concat([0])));return v.concat([0])});const ents=site.entities.map(e=>tag(9,"pos",list(6,e.pos.map(double))).concat(tag(9,"blockPos",list(3,e.blockPos.map(u32))),tag(10,"nbt",st("id",e.id).concat(tag(1,"PersistenceRequired",[1]),[0])),[0]));return tag(10,"",intTag("DataVersion",3955).concat(tag(9,"size",list(3,site.size.map(u32))),tag(9,"palette",list(10,palette.map(paletteEntry))),tag(9,"blocks",list(10,blocks)),tag(9,"entities",list(10,ents)),[0]))}
for(const d of defs){const site=make(d);writeFileSync('src/main/resources/data/maxmod/structure/'+d[0]+'_outpost.nbt',gzipSync(Buffer.from(nbt(site))));}
