# Placeholder art generator (own assets, not Facepunch's). Replace PNGs with your own.
from PIL import Image, ImageDraw
import random, os
R = "src/main/resources/assets/rustmod/textures"
BLK=(30,30,34,255); GRY=(70,72,78,255); WOOD=(130,82,40,255); WOOD2=(98,60,28,255); STL=(110,114,122,255); BRS=(190,150,60,255)
def cv(n=32):
    im = Image.new("RGBA", (n, n), (0,0,0,0)); return im, ImageDraw.Draw(im)
def save(im, name): im.save(f"{R}/items/{name}.png")

im,d = cv()  # AK
d.rectangle((1,13,8,18),fill=WOOD); d.rectangle((1,13,8,14),fill=WOOD2)
d.rectangle((8,12,20,16),fill=BLK); d.rectangle((20,12,26,15),fill=WOOD)
d.rectangle((20,11,27,11),fill=STL); d.rectangle((26,12,31,13),fill=STL)
d.polygon([(13,17),(17,17),(21,25),(17,25)],fill=BLK); d.rectangle((9,17,11,22),fill=WOOD2)
d.rectangle((30,10,30,11),fill=STL); d.rectangle((10,10,12,11),fill=STL); save(im,"ak47")

im,d = cv()  # Thompson
d.rectangle((1,13,9,18),fill=WOOD); d.rectangle((9,12,22,16),fill=BLK)
d.ellipse((12,16,20,25),fill=GRY,outline=BLK); d.rectangle((22,12,31,14),fill=STL)
for x in (24,26,28): d.line((x,11,x,15),fill=BLK)
d.rectangle((21,16,23,21),fill=WOOD); save(im,"thompson")

im,d = cv()  # MP5
d.rectangle((6,12,24,17),fill=BLK); d.rectangle((1,13,5,14),fill=BLK); d.rectangle((1,16,5,17),fill=BLK); d.rectangle((1,13,2,17),fill=BLK)
d.rectangle((18,12,27,17),fill=GRY); d.rectangle((27,13,31,14),fill=STL)
d.polygon([(12,18),(15,18),(17,26),(14,26)],fill=BLK); d.rectangle((7,18,9,23),fill=BLK)
d.rectangle((9,10,11,11),fill=STL); d.rectangle((29,11,29,12),fill=STL); save(im,"mp5")

im,d = cv()  # Bolt
d.polygon([(1,13),(12,13),(12,19),(1,18)],fill=WOOD); d.rectangle((12,13,17,15),fill=STL)
d.rectangle((17,13,31,14),fill=STL); d.rectangle((17,14,24,16),fill=WOOD)
d.rectangle((13,9,23,10),fill=BLK); d.rectangle((14,11,15,12),fill=BLK); d.rectangle((21,11,22,12),fill=BLK)
d.rectangle((14,15,16,16),fill=STL); save(im,"bolt")

def box(name, base):
    im,d = cv(16); d.rectangle((2,4,13,12),fill=base); d.rectangle((4,6,11,10),fill=BRS)
    d.rectangle((4,2,5,4),fill=BRS); d.rectangle((7,2,8,4),fill=BRS); d.rectangle((10,2,11,4),fill=BRS); save(im,name)
box("ammo_rifle",(70,80,50,255)); box("ammo_pistol",(110,100,60,255))

im,d = cv(16); d.ellipse((3,2,12,13),fill=STL,outline=GRY); d.rectangle((5,6,6,7),fill=BLK); d.rectangle((9,6,10,7),fill=BLK)
d.rectangle((6,10,9,10),fill=BLK); save(im,"metal_facemask")
im,d = cv(16); d.polygon([(2,3),(6,3),(8,5),(10,3),(14,3),(14,13),(2,13)],fill=STL,outline=GRY); d.rectangle((4,7,6,9),fill=(150,80,40,255)); save(im,"metal_chestplate")
im,d = cv(16); d.polygon([(3,3),(13,3),(14,13),(2,13)],fill=(190,170,60,255),outline=BLK)
for x in (4,8,12): d.line((x,4,x,12),fill=BLK)
save(im,"roadsign_kilt")
im,d = cv(16); d.polygon([(4,3),(8,3),(8,9),(13,9),(13,13),(4,13)],fill=STL,outline=GRY); save(im,"metal_boots")

def layer(name, base):
    im = Image.new("RGBA",(64,32)); px = im.load(); rnd = random.Random(name)
    for x in range(64):
        for y in range(32):
            n = rnd.randint(-14,14); c = tuple(max(0,min(255,v+n)) for v in base)
            if x%8==0 or y%8==0: c = tuple(int(v*0.65) for v in c)
            if rnd.random()<0.06: c = (150+n,80+n//2,40)
            px[x,y] = c+(255,)
    im.save(f"{R}/models/armor/{name}.png")
layer("metal_layer_1",(120,122,128)); layer("metal_layer_2",(150,135,55))
