#!/usr/bin/env python3
"""Generate poker chip PNGs from the original 16x16 RGBA LibreSprite sprite."""
from pathlib import Path
import struct
import zlib
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "assets/chips/source/chip-template.ase"
OUT = ROOT / "app/src/main/res/drawable-nodpi"
PALETTES = {
    1: ("#B8B8B0", "#77776E"),
    5: ("#B74444", "#833333"),
    25: ("#549267", "#326348"),
    100: ("#465EAC", "#293866"),
    500: ("#87558D", "#593760"),
}

def read_sprite(path):
    data = path.read_bytes()
    size, magic, frames, w, h, depth = struct.unpack_from("<I5H", data)
    if (size,magic,frames,w,h,depth) != (len(data),0xA5E0,1,16,16,32):
        raise ValueError("Expected a single-frame 16x16 RGBA sprite")
    frame_size, magic, count = struct.unpack_from("<IHH", data, 128)
    if magic != 0xF1FA:
        raise ValueError("Invalid frame")
    pos = 144
    layers, cels = 0, []
    for _ in range(count):
        length, kind = struct.unpack_from("<IH", data, pos)
        if length < 6 or pos+length > 128+frame_size:
            raise ValueError("Invalid chunk")
        b = data[pos+6:pos+length]
        if kind == 0x2004:
            flags, layer_type, child, _, _, blend, opacity = struct.unpack_from("<6HB", b)
            if not flags & 1 or layer_type or child or blend or opacity != 255:
                raise ValueError("Unsupported layer")
            layers += 1
        elif kind == 0x2005:
            layer,x,y,opacity,typ = struct.unpack_from("<HhhBH", b)
            cw,ch = struct.unpack_from("<HH", b,16)
            if layer or opacity!=255 or typ not in (0,2) or min(x,y)<0 or x+cw>w or y+ch>h:
                raise ValueError("Unsupported cel")
            raw = zlib.decompress(b[20:]) if typ==2 else b[20:]
            if len(raw)!=cw*ch*4:
                raise ValueError("Invalid cel size")
            cels.append((Image.frombytes("RGBA",(cw,ch),raw),(x,y)))
        pos += length
    if layers!=1 or len(cels)!=1:
        raise ValueError("Expected one normal layer and one cel")
    im = Image.new("RGBA",(w,h))
    im.alpha_composite(*cels[0])
    return im

def rgba(hex_color):
    return (*bytes.fromhex(hex_color.lstrip("#")),255)

def main():
    original = read_sprite(SOURCE)
    colors = list(original.getdata())
    red, shadow = rgba("#B74444"), rgba("#833333")
    if red not in colors or shadow not in colors:
        raise ValueError("Missing expected red and shadow colors")
    OUT.mkdir(parents=True,exist_ok=True)
    for amount,(base,shade) in PALETTES.items():
        lookup = {red:rgba(base),shadow:rgba(shade)}
        im = Image.new("RGBA",original.size)
        im.putdata([lookup.get(p,p) for p in colors])
        assert im.getchannel("A").tobytes()==original.getchannel("A").tobytes()
        im.save(OUT/f"chip_{amount}.png")
    assert Image.open(OUT/"chip_5.png").tobytes()==original.tobytes()
    print("5 denominations generated.")

if __name__ == "__main__":
    main()
