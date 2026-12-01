"""Export four authored construction frames as one static table."""
from pathlib import Path
import struct
import zlib
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]

def frames(data):
    size, magic, count, w,h,depth=struct.unpack_from('<I5H',data)
    if size!=len(data) or magic!=0xA5E0 or depth!=32:
        raise ValueError("Expected RGBA ASE")
    pos=128
    results=[]
    for f in range(count):
        length,magic,n=struct.unpack_from('<IHH',data,pos)
        if magic!=0xF1FA: raise ValueError("Invalid frame")
        p=pos+16
        im=Image.new('RGBA',(w,h))
        cels=0
        for _ in range(n):
            sz,t=struct.unpack_from('<IH',data,p)
            if sz<6 or p+sz>pos+length: raise ValueError("Invalid chunk")
            b=data[p+6:p+sz]
            if t==0x2004:
                flags,kind,child,_,_,blend,op=struct.unpack_from('<6HB',b)
                if not flags&1 or kind or child or blend or op!=255:
                    raise ValueError("Unsupported layer")
            elif t==0x2005:
                layer,x,y,opacity,typ=struct.unpack_from('<HhhBH',b)
                if layer or opacity!=255 or typ not in (0,2): raise ValueError("Unsupported cel")
                cw,ch=struct.unpack_from('<HH',b,16)
                if min(x,y)<0 or x+cw>w or y+ch>h: raise ValueError("Cel out of bounds")
                raw=zlib.decompress(b[20:]) if typ==2 else b[20:]
                if len(raw)!=cw*ch*4: raise ValueError("Invalid cel size")
                im.alpha_composite(Image.frombytes('RGBA',(cw,ch),raw),(x,y))
                cels+=1
            p+=sz
        if cels!=1: raise ValueError("Expected exactly one cel per frame")
        results.append(im)
        pos+=length
    return results

def main():
    images=frames((ROOT/'assets/table/source/table.ase').read_bytes())
    if len(images)!=4 or images[0].size!=(256,128): raise ValueError("Expected four construction frames")
    table=Image.new('RGBA',(256,128))
    for im in images: table.alpha_composite(im)
    out=ROOT/'app/src/main/res/drawable-nodpi/table.png'
    out.parent.mkdir(parents=True,exist_ok=True)
    table.save(out)
    print("Exported table.png")
if __name__=='__main__': main()
