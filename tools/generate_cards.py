#!/usr/bin/env python3
"""Export the project's single-layer RGBA LibreSprite originals and compose cards."""
from pathlib import Path
import struct
import zlib
from PIL import Image, ImageChops

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "assets/cards/source"
EXPORT = ROOT / "assets/cards/export"
ANDROID = ROOT / "app/src/main/res/drawable-nodpi"
SIZE = (32, 48)
RED = (183, 68, 68)
RANKS = {"a": "As", **{str(i): str(i) for i in range(2, 11)},
         "j": "Jester", "q": "Queen", "k": "King"}
SUITS = {"spades": "spades", "hearts": "hearts", "clubs": "clover", "diamonds": "diamonds"}

def read_sprite(path):
    """Read frame zero of a single normal RGBA layer; fail on unsupported formats."""
    data = path.read_bytes()
    size, magic, frames, w, h, depth = struct.unpack_from("<I5H", data)
    if size != len(data) or magic != 0xA5E0 or (w,h) != SIZE or depth != 32 or frames < 1:
        raise ValueError(f"Unsupported header: {path}")
    frame_size, magic, count = struct.unpack_from("<IHH", data, 128)
    if magic != 0xF1FA:
        raise ValueError(f"Bad frame: {path}")
    out = Image.new("RGBA", SIZE)
    pos = 144
    layers = cels = 0
    for _ in range(count):
        length, kind = struct.unpack_from("<IH", data, pos)
        if length < 6 or pos + length > 128 + frame_size:
            raise ValueError(f"Invalid chunk: {path}")
        b = data[pos+6:pos+length]
        if kind == 0x2004:
            flags, layer_type, child, _, _, blend, opacity = struct.unpack_from("<6HB", b)
            if not flags & 1 or layer_type or child or blend or opacity != 255:
                raise ValueError(f"Unsupported layer: {path}")
            layers += 1
        elif kind == 0x2005:
            layer, x, y, opacity, typ = struct.unpack_from("<HhhBH", b)
            if layer or opacity != 255 or typ not in (0,2):
                raise ValueError(f"Unsupported cel: {path}")
            cw, ch = struct.unpack_from("<HH", b, 16)
            if min(x,y) < 0 or x+cw > w or y+ch > h:
                raise ValueError(f"Out-of-bounds cel: {path}")
            raw = zlib.decompress(b[20:]) if typ == 2 else b[20:]
            if len(raw) != cw*ch*4:
                raise ValueError(f"Bad pixel length: {path}")
            out.alpha_composite(Image.frombytes("RGBA", (cw,ch), raw), (x,y))
            cels += 1
        pos += length
    if layers != 1 or cels != 1 or not out.getbbox():
        raise ValueError(f"Expected one nonempty single-layer cel: {path}")
    if frames > 1:
        print(f"NOTE: {path.name}: {frames} frames; using frame 0.")
    return out

def save_original(name, sprite):
    p = EXPORT / name
    p.parent.mkdir(parents=True, exist_ok=True)
    sprite.save(p)

def main():
    base = read_sprite(SOURCE / "card-template.ase")
    back = read_sprite(SOURCE / "card-back.ase")
    save_original("card_template.png", base)
    save_original("card_back.png", back)
    ANDROID.mkdir(parents=True, exist_ok=True)
    back.save(ANDROID / "card_back.png")
    ranks = {}
    for rank, stem in RANKS.items():
        im = read_sprite(SOURCE / "ranks" / f"{stem}.ase")
        save_original(f"ranks/{rank}.png", im)
        ranks[rank] = im
        if im.tobytes() != im.transpose(Image.Transpose.ROTATE_180).tobytes():
            print(f"NOTE: {rank}: original corner placement is not exactly rotationally symmetric; preserved.")
    suits = {}
    for suit, stem in SUITS.items():
        im = read_sprite(SOURCE / "suits" / f"{stem}.ase")
        save_original(f"suits/{suit}.png", im)
        suits[suit] = im
    count = 0
    for suit, symbol in suits.items():
        for rank, glyph in ranks.items():
            if ImageChops.multiply(glyph.getchannel("A"), symbol.getchannel("A")).getbbox():
                raise ValueError(f"Rank and suit overlap: {rank} {suit}")
            if suit in ("hearts", "diamonds"):
                colored = Image.new("RGBA", SIZE, (*RED, 0))
                colored.putalpha(glyph.getchannel("A"))
            else:
                colored = glyph
            card = Image.alpha_composite(Image.alpha_composite(base, colored), symbol)
            assert card.getchannel("A").tobytes() == base.getchannel("A").tobytes()
            card.save(ANDROID / f"card_{suit}_{rank}.png")
            count += 1
    assert count == 52
    print(f"Generated {count} faces and one back.")

if __name__ == "__main__":
    main()
