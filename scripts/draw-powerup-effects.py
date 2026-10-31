"""Pixel-grid sources for the approved effect reference; no extraction or halo removal.

Only writes assets/effects. Standard-library PNG encoder keeps authoring repeatable.
"""
from pathlib import Path
import struct
import zlib

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/effects"
OUT.mkdir(parents=True, exist_ok=True)
NAVY = (4, 18, 34, 255)
MINT = (30, 224, 174, 255)
WHITE = (222, 255, 246, 255)
GOLD = (255, 198, 42, 255)


def canvas(w, h):
    return [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]


def rect(im, x, y, w, h, color):
    for yy in range(max(0, y), min(len(im), y+h)):
        for xx in range(max(0, x), min(len(im[0]), x+w)):
            im[yy][xx] = color


def png(name, im):
    def chunk(tag, data):
        return struct.pack('>I', len(data))+tag+data+struct.pack('>I', zlib.crc32(tag+data))
    w, h = len(im[0]), len(im)
    raw = b''.join(b'\0'+bytes(v for pixel in row for v in pixel) for row in im)
    data = b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
    (OUT/name).write_bytes(data+chunk(b'IDAT', zlib.compress(raw, 9))+chunk(b'IEND', b''))


# One shared path, canvas and alpha silhouette; only highlight locations change.
path = []
points = [(18,4),(46,4),(58,16),(58,48),(54,56),(32,76),(10,56),(6,48),(6,16),(18,4)]
for (x,y),(tx,ty) in zip(points,points[1:]):
    steps = max(abs(tx-x),abs(ty-y))//2
    for i in range(steps+1):
        path.append((round((x+(tx-x)*i/steps)/2)*2, round((y+(ty-y)*i/steps)/2)*2))
for frame in range(3):
    im = canvas(64,80)
    for x,y in path:
        rect(im,x-2,y-2,6,6,NAVY)
    for i,(x,y) in enumerate(path):
        color = WHITE if (i+frame*7)%37 < 3 else ((85,246,199,255) if (i+frame*7)%37 < 7 else MINT)
        rect(im,x,y,2,2,color)
    png(f'shield-{frame}.png',im)

for kind in range(3):
    im=canvas(8,8)
    rect(im,2,2,4,4,(109,226,246,255))
    if kind:
        rect(im,3,0,2,8,(109,226,246,255));rect(im,0,3,8,2,(109,226,246,255))
    rect(im,3,3,2,2,WHITE)
    if kind==2:
        for x,y in [(0,0),(6,0),(0,6),(6,6)]:rect(im,x,y,2,2,(109,226,246,255))
    png(f'snow-{kind}.png',im)

im=canvas(16,16)
rect(im,4,0,12,6,NAVY);rect(im,0,4,6,12,NAVY);rect(im,2,2,14,4,NAVY)
rect(im,4,2,12,2,GOLD);rect(im,2,4,2,12,GOLD);rect(im,4,4,2,2,WHITE)
png('gold-corner.png',im)
im=canvas(8,6);rect(im,0,0,8,6,NAVY);rect(im,0,2,8,2,GOLD);png('gold-edge.png',im)

for style in ['mint','gold','combined']:
    im=canvas(72,24)
    rect(im,4,0,64,24,NAVY);rect(im,0,4,72,16,NAVY)
    edge=GOLD if style!='mint' else MINT
    rect(im,6,2,60,2,edge);rect(im,6,20,60,2,edge)
    rect(im,2,6,2,12,edge);rect(im,68,6,2,12,edge)
    for x,y in [(4,4),(66,4),(4,18),(66,18)]:rect(im,x,y,2,2,MINT if style=='combined' else WHITE)
    png(f'plaque-{style}.png',im)
print(f'Wrote 11 effect PNGs to {OUT}')
