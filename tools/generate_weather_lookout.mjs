// Rebuild the independent weather lookout template from repository root.
import {writeFileSync} from 'node:fs';
import {gzipSync} from 'node:zlib';
function site(){
 const size=[19,14,19],blocks=new Map();
 function put(x,y,z,state,nbt){if(![x,y,z].every(Number.isInteger)||x<0||y<0||z<0||x>=size[0]||y>=size[1]||z>=size[2])throw Error("bounds");blocks.set([x,y,z].join(","),{pos:[x,y,z],state:"minecraft:"+state,nbt});}
 function box(x0,y0,z0,x1,y1,z1,s){for(let y=y0;y<=y1;y++)for(let z=z0;z<=z1;z++)for(let x=x0;x<=x1;x++)put(x,y,z,s);}
 // Elevated field lab, open observation deck, copper weather instrument.
 box(1,0,1,17,1,17,"stone_bricks");box(2,2,2,16,2,16,"polished_andesite");
 box(4,3,4,14,8,14,"air");
 for(let x=3;x<=15;x++)for(let z=3;z<=15;z++)if(x===3||x===15||z===3||z===15)for(let y=3;y<=6;y++)put(x,y,z,(x===3||x===15)&&(z===3||z===15)?"polished_andesite":y===5?"glass":"stone_bricks");
 box(8,3,15,10,5,15,"air");box(8,2,16,10,2,18,"polished_andesite");
 box(3,7,3,15,7,15,"cut_copper");box(4,8,4,14,8,14,"polished_andesite");
 // Accessible ladder through deck; sheltered laboratory below.
 for(let y=3;y<=8;y++){put(5,y,5,"ladder[facing=south,waterlogged=false]");put(5,y,4,"stone_bricks");}
 for(let y=3;y<=9;y++)put(5,y,6,"air");
 for(let x=4;x<=14;x++)for(let z=4;z<=14;z++)if(x===4||x===14||z===4||z===14)put(x,9,z,"iron_bars");
 box(8,9,8,10,9,10,"cut_copper");box(9,10,9,9,12,9,"copper_block");
 for(let x=6;x<=12;x++)put(x,12,9,"cut_copper");
 for(let z=6;z<=12;z++)put(9,12,z,"cut_copper");
 put(9,13,9,"lightning_rod[facing=up,powered=false,waterlogged=false]");
 put(6,3,11,"cartography_table");put(7,3,11,"lectern[facing=north,has_book=false,powered=false]");
 put(12,3,11,"chest[facing=north,type=single,waterlogged=false]",{id:"minecraft:chest",LootTable:"maxmod:chests/weather_lookout"});
 for(const [x,z] of [[4,4],[14,4],[4,14],[14,14]])put(x,6,z,"sea_lantern");
 return{size,blocks:[...blocks.values()].sort((a,b)=>a.pos[1]-b.pos[1]||a.pos[2]-b.pos[2]||a.pos[0]-b.pos[0])};
}
const u32=n=>[n>>>24&255,n>>>16&255,n>>>8&255,n&255];const str=s=>[s.length>>>8,s.length&255,...s.split("").map(c=>c.charCodeAt(0))];const tag=(t,n,p)=>[t,...str(n)].concat(p);const list=(t,arr)=>[t,...u32(arr.length)].concat(...arr);const intTag=(n,v)=>tag(3,n,u32(v));const st=(n,v)=>tag(8,n,str(v));
function paletteEntry(v){const [name,p]=v.split("[");let out=st("Name",name);if(p)out=out.concat(tag(10,"Properties",p.slice(0,-1).split(",").map(k=>k.split("=")).flatMap(([k,v])=>st(k,v)).concat([0])));return out.concat([0]);}
function nbt(s){const palette=[...new Set(s.blocks.map(b=>b.state))].sort();const blocks=s.blocks.map(b=>{let v=tag(9,"pos",list(3,b.pos.map(u32))).concat(intTag("state",palette.indexOf(b.state)));if(b.nbt)v=v.concat(tag(10,"nbt",Object.entries(b.nbt).flatMap(([k,val])=>st(k,val)).concat([0])));return v.concat([0])});return tag(10,"",intTag("DataVersion",3955).concat(tag(9,"size",list(3,s.size.map(u32))),tag(9,"palette",list(10,palette.map(paletteEntry))),tag(9,"blocks",list(10,blocks)),tag(9,"entities",list(10,[])),[0]));}
writeFileSync('src/main/resources/data/maxmod/structure/weather_lookout.nbt',gzipSync(Buffer.from(nbt(site()))));
