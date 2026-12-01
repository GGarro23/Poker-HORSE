from PIL import Image,ImageDraw,ImageFont
from pathlib import Path
import random,math
ROOT=Path(__file__).resolve().parents[1]
W,H=720,330
F='#f5e7ce';G='#e4bb70';O='#172c25';WOOD='#795039'
random.seed(23)
# Background painted on half resolution to match a native pixel-art scene.
b=Image.new('RGB',(360,165),'#211e1b');d=ImageDraw.Draw(b)
# Back wall: wood and dark plaster under low candlelight.
d.rectangle((0,0,359,49),fill='#342a23')
for x in range(0,360,9):
 d.rectangle((x,0,x+7,48),fill=random.choice(['#352921','#382c24','#3b2d25','#332820']))
 d.line((x,0,x,48),fill='#291f1c')
 for _ in range(3):
  y=random.randrange(5,42);d.line((x+2,y,x+2,y+random.randrange(1,6)),fill='#403026')
# beams and baseboard
for x in [0,68,178,287,350]:
 d.rectangle((x,0,x+6,52),fill='#201e1a');d.line((x+1,0,x+1,49),fill='#50392a')
d.rectangle((0,30,359,34),fill='#241f1c');d.line((0,30,359,30),fill='#64452e')
d.rectangle((0,47,359,52),fill='#211d19');d.line((0,47,359,47),fill='#745036')
# Two carved arch recesses / windows.
for cx in [37,325]:
 pts=[(cx-16,34),(cx-16,12),(cx-12,7),(cx-6,3),(cx+6,3),(cx+12,7),(cx+16,12),(cx+16,34)]
 d.polygon(pts,fill='#795039',outline='#191d19')
 d.polygon([(cx-13,32),(cx-13,13),(cx-9,8),(cx-4,6),(cx+4,6),(cx+9,8),(cx+13,13),(cx+13,32)],fill='#142e2a')
 d.line((cx,6,cx,32),fill='#8a623d',width=2);d.line((cx-13,19,cx+13,19),fill='#8a623d',width=2)
 d.rectangle((cx-11,14,cx-3,17),fill='#284c42');d.rectangle((cx+3,21,cx+11,30),fill='#204239')
 d.rectangle((cx-18,34,cx+18,36),fill='#936540');d.line((cx-18,36,cx+18,36),fill='#382823')
# Tavern banners (a few embroidered diamond motifs)
for cx in [89,270]:
 d.rectangle((cx-12,4,cx+12,5),fill='#c79e59')
 d.polygon([(cx-10,6),(cx+10,6),(cx+10,26),(cx,33),(cx-10,26)],fill='#624236',outline='#201c1a')
 d.line((cx-8,7,cx-8,25,cx,30,cx+8,25,cx+8,7),fill='#9d784b')
 d.polygon([(cx,12),(cx+4,16),(cx,20),(cx-4,16)],fill='#d3ae6c')
# Floorboards, with varying tones and perspective seams.
y=52
row=0
while y<165:
 h=8+row//3
 d.rectangle((0,y,359,min(164,y+h-1)),fill=random.choice(['#49352a','#463229','#4b382b','#503a2b']))
 d.line((0,y,359,y),fill='#302722')
 d.line((0,y+1,359,y+1),fill='#614534')
 start=-(row*23)%63
 for x in range(start-63,360,63):
  d.line((x,y,x,y+h-1),fill='#2e261f')
  if x+3>=0 and x+10<360:
   d.point((x+2,y+2),fill='#846044')
 for j in range(14):
  x=random.randrange(360);yy=random.randrange(y,min(165,y+h));length=random.randrange(2,10)
  d.line((x,yy,min(359,x+length),yy),fill=random.choice(['#554034','#614534','#3c3027']))
 row+=1;y+=h
# Oval/ stepped woven rug: warm faded burgundy, slight hand-built ornament.
def octago(x,y,w,h,c):
 return [(x+c,y),(x+w-c-1,y),(x+w-1,y+c),(x+w-1,y+h-c-1),(x+w-c-1,y+h-1),(x+c,y+h-1),(x,y+h-c-1),(x,y+c)]
d.polygon(octago(56,38,248,109,17),fill='#211e1b')
d.polygon(octago(59,38,242,104,15),fill='#664039',outline='#3d2925')
d.polygon(octago(62,41,236,98,14),fill='#553833',outline='#ad8052')
d.polygon(octago(66,45,228,90,13),fill='#69423a',outline='#976d49')
# weaving marks and carpet tassels at bottom.
for x in range(79,282,9):
 d.rectangle((x,41,x+2,42),fill='#c09861');d.rectangle((x,137,x+2,138),fill='#b38454')
for yy in range(58,124,8):
 for xx in [65,294]:
  d.polygon([(xx,yy),(xx+2,yy+2),(xx,yy+4),(xx-2,yy+2)],fill='#a37c52')
for x in range(77,284,7):d.line((x,142,x,145),fill='#b58f5e')
# Ambient lamp pools on wall/edges using limited pixel clusters, not a flat panel.
for cx in [14,345]:
 for radius,color in [(17,'#463326'),(12,'#60452e'),(7,'#805937')]:
  d.polygon([(cx-radius,25),(cx-radius+3,18-radius//4),(cx-4,17-radius//2),(cx+4,17-radius//2),(cx+radius-3,18-radius//4),(cx+radius,25),(cx+radius-3,34),(cx+5,38),(cx-5,38),(cx-radius+3,34)],fill=color)
 d.rectangle((cx-3,16,cx+3,34),fill='#3b2c23')
 d.rectangle((cx-5,20,cx+5,30),fill='#201c19',outline='#ad8150')
 d.rectangle((cx-3,22,cx+3,28),fill='#e5b76a');d.rectangle((cx-1,23,cx+1,26),fill='#fff1b4')
 d.line((cx,20,cx,30),fill='#ad8150');d.rectangle((cx-4,31,cx+4,32),fill='#7b5334')
# barrels / tiny wall details at edges
for cx in [13,347]:
 d.ellipse((cx-9,43,cx+9,58),fill='#2a241e')
 d.polygon([(cx-8,40),(cx+8,40),(cx+9,46),(cx+7,57),(cx-7,57),(cx-9,46)],fill='#775239',outline='#382b22')
 d.ellipse((cx-8,38,cx+8,44),fill='#976844',outline='#463125')
 for yy in [44,52]:d.rectangle((cx-8,yy,cx+8,yy+1),fill='#34362b')
 d.line((cx-3,44,cx-3,54),fill='#986941')
# Vignette discrete darkened edges for legibility, maintain pixel grain.
pix=b.load()
for yy in range(165):
 for xx in range(360):
  dist=((xx-180)/190)**2+((yy-83)/125)**2
  factor=1.0 if dist<0.37 else .89 if dist<.8 else .77 if dist<1.2 else .65
  if factor!=1.0: pix[xx,yy]=tuple(int(v*factor) for v in pix[xx,yy])

# editable flattened pixel original and lossless runtime export
import struct,zlib
out=ROOT/'app/src/main/res/drawable-nodpi/tavern_background.png'
out.parent.mkdir(parents=True,exist_ok=True)
im=b.convert('RGBA');im.save(out)
source=ROOT/'assets/backgrounds/source/tavern.ase'
source.parent.mkdir(parents=True,exist_ok=True)
name=b'Tavern background'
def chunk(t,data):return struct.pack('<IH',len(data)+6,t)+data
layer=struct.pack('<6HB',3,0,0,0,0,0,255)+bytes(3)+struct.pack('<H',len(name))+name
w,h=im.size
cel=struct.pack('<HhhBH',0,0,0,255,2)+bytes(7)+struct.pack('<HH',w,h)+zlib.compress(im.tobytes(),9)
payload=chunk(0x2004,layer)+chunk(0x2005,cel)
frame=struct.pack('<IHHH',16+len(payload),0xf1fa,2,100)+bytes(6)+payload
header=bytearray(128);struct.pack_into('<I5HIH',header,0,128+len(frame),0xa5e0,1,w,h,32,1,100)
header[34]=header[35]=1
source.write_bytes(header+frame)
