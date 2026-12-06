const fs = require('node:fs');
const zlib = require('node:zlib');
const root = 'src/main/resources';
const string = value => {
  const utf8 = Buffer.from(value);
  const length = Buffer.alloc(2);
  length.writeUInt16BE(utf8.length);
  return Buffer.concat([length, utf8]);
};
const int = value => { const bytes = Buffer.alloc(4); bytes.writeInt32BE(value); return bytes; };
const tag = (type, name, value) => Buffer.concat([Buffer.from([type]), string(name), value]);
const compound = (...tags) => Buffer.concat([...tags, Buffer.from([0])]);
const list = (type, values) => Buffer.concat([Buffer.from([type]), int(values.length), ...values]);
const palette = [];
const blocks = new Map();
function place(x, y, z, name, properties, tile) {
  const packed = compound(tag(8, 'Name', string(name)), ...(properties ? [tag(10, 'Properties',
    compound(...Object.entries(properties).map(([key, value]) => tag(8, key, string(value)))))] : []));
  let index = palette.findIndex(value => value.equals(packed));
  if (index < 0) index = palette.push(packed) - 1;
  blocks.set([x,y,z].join(','), compound(tag(9, 'pos', list(3, [x,y,z].map(int))), tag(3, 'state', int(index)),
    ...(tile ? [tag(10, 'nbt', compound(tag(8, 'id', string(tile))))] : [])));
}
const stone = 'minecraft:polished_diorite', rim = 'minecraft:polished_tuff', light = 'minecraft:sea_lantern';
for (let x=1;x<25;x++) for(let z=6;z<28;z++) {
  const r=Math.hypot(x-12,z-17);
  if(r<=10.5) {
    place(x,2,z,r>9.5 ? rim : stone);
    if(r<=7.5) place(x,1,z,rim);
    if(r<=4.5) place(x,0,z,rim);
  }
}
for (let x=10;x<=14;x++) for(let z=2;z<=6;z++) place(x,5,z,stone);
for (let z of [7,9]) for (let x=11;x<=13;x++) place(x, z===7 ? 4 : 3,z,rim);
for (const [x,z] of [[5,18],[19,18],[6,22],[18,22]]) {
  place(x,2,z,light);
  const outside = x<12 ? x-2 : x+2;
  for(let y=3;y<9;y++) place(outside,y,z,y===8 ? light : stone);
  place(outside+(x<12?1:-1),8,z,rim);
}
place(12,5,4,light);
place(12,3,14,'maxmod:trial_altar',{site:'tempest_temple',facing:'south',lit:'false'},'maxmod:trial_altar');
const nbt = tag(10, '', compound(tag(3,'DataVersion',int(3955)),tag(9,'size',list(3,[25,10,29].map(int))),tag(9,'palette',list(10,palette)),
  tag(9,'blocks',list(10,[...blocks.values()])),tag(9,'entities',list(10,[]))));
fs.writeFileSync(root+'/data/maxmod/structure/tempest_temple.nbt',zlib.gzipSync(nbt));

function pngChunk(kind, body) {
  const data = Buffer.concat([Buffer.from(kind),body]);
  let crc = 0xffffffff;
  for(const byte of data){ crc ^= byte; for(let i=0;i<8;i++) crc=(crc>>>1)^((crc&1)?0xedb88320:0); }
  const check=Buffer.alloc(4); check.writeUInt32BE((crc^0xffffffff)>>>0);
  return Buffer.concat([int(body.length),data,check]);
}
const rows=[];
for(let y=0;y<32;y++){
  const row=Buffer.alloc(257);
  for(let x=0;x<64;x++){
    const face=x>=8&&x<16&&y>=8&&y<16;
    const eye=face&&y===11&&(x===9||x===10||x===13||x===14);
    const stone=(x>=18&&x<27&&y>=17&&y<26)||(y%7===2&&x%9<6);
    const a=(x*17+y*29+x*y)%49;
    const rgb=eye?[255,255,255]:face&&!stone?[60+a,119+a,134+a]:stone?[137+a,150+a,151+a]:[51+a,107+a,125+a];
    row.set([...rgb,255],1+x*4);
  }
  rows.push(row);
}
const header=Buffer.concat([int(64),int(32),Buffer.from([8,6,0,0,0])]);
fs.writeFileSync(root+'/assets/maxmod/textures/entity/tempest_avatar.png',Buffer.concat([
  Buffer.from([137,80,78,71,13,10,26,10]),pngChunk('IHDR',header),pngChunk('IDAT',zlib.deflateSync(Buffer.concat(rows))),
  pngChunk('IEND',Buffer.alloc(0))
]));
