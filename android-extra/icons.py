import os
from PIL import Image, ImageDraw, ImageFont
RES = 'android/app/src/main/res'
def font(sz):
    for p in ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', '/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf']:
        if os.path.exists(p):
            return ImageFont.truetype(p, sz)
    return None
import math
BG=(14,64,61,255);GOLD=(201,162,77,255)
def star(d,cx,cy,R,r,col):
    pts=[]
    for i in range(8):
        a=-math.pi/2+i*math.pi/4;rr=R if i%2==0 else r
        pts.append((cx+rr*math.cos(a),cy+rr*math.sin(a)))
    d.polygon(pts,fill=col)
def mark(sz,bg=True,scale=1.0,round_=False):
    S=sz*4;im=Image.new('RGBA',(S,S),(0,0,0,0));d=ImageDraw.Draw(im)
    if bg:
        if round_: d.ellipse((0,0,S-1,S-1),fill=BG)
        else: d.rounded_rectangle((0,0,S-1,S-1),int(S*.22),fill=BG)
    c=S/2;R=S*.30*scale;w=max(2,int(S*.045*scale))
    d.ellipse((c-R,c-R,c+R,c+R),outline=(255,255,255,255),width=w)
    star(d,c,c,R*.62,R*.14,GOLD)
    return im.resize((sz,sz),Image.LANCZOS)
def legacy(sz, round_=False): return mark(sz,True,1.0,round_)
def fore(sz): return mark(sz,False,.78)
L = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
F = {'mdpi': 108, 'hdpi': 162, 'xhdpi': 216, 'xxhdpi': 324, 'xxxhdpi': 432}
for k in L:
    d = os.path.join(RES, 'mipmap-' + k)
    if not os.path.isdir(d): continue
    for name, im in [('ic_launcher.png', legacy(L[k])), ('ic_launcher_round.png', legacy(L[k], True)), ('ic_launcher_foreground.png', fore(F[k]))]:
        if os.path.exists(os.path.join(d, name)): im.save(os.path.join(d, name))
v = os.path.join(RES, 'values', 'ic_launcher_background.xml')
if os.path.exists(v):
    open(v, 'w').write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_launcher_background">#0E403D</color>\n</resources>\n')
