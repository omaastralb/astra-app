import os
from PIL import Image, ImageDraw, ImageFont
RES = 'android/app/src/main/res'
def font(sz):
    for p in ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', '/usr/share/fonts/dejavu/DejaVuSans-Bold.ttf']:
        if os.path.exists(p):
            return ImageFont.truetype(p, sz)
    return None
def legacy(sz, round_=False):
    im = Image.new('RGBA', (sz, sz), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    if round_: d.ellipse((0, 0, sz - 1, sz - 1), fill='#0b6b5e')
    else: d.rounded_rectangle((0, 0, sz - 1, sz - 1), int(sz * .22), fill='#0b6b5e')
    d.text((sz / 2, sz / 2), 'A', fill='white', font=font(int(sz * .6)), anchor='mm')
    d.ellipse((sz * .68, sz * .16, sz * .84, sz * .32), fill='#1f5fbf')
    return im
def fore(sz):
    im = Image.new('RGBA', (sz, sz), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.text((sz / 2, sz / 2), 'A', fill='white', font=font(int(sz * .42)), anchor='mm')
    return im
L = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
F = {'mdpi': 108, 'hdpi': 162, 'xhdpi': 216, 'xxhdpi': 324, 'xxxhdpi': 432}
for k in L:
    d = os.path.join(RES, 'mipmap-' + k)
    if not os.path.isdir(d): continue
    for name, im in [('ic_launcher.png', legacy(L[k])), ('ic_launcher_round.png', legacy(L[k], True)), ('ic_launcher_foreground.png', fore(F[k]))]:
        if os.path.exists(os.path.join(d, name)): im.save(os.path.join(d, name))
v = os.path.join(RES, 'values', 'ic_launcher_background.xml')
if os.path.exists(v):
    open(v, 'w').write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_launcher_background">#0B6B5E</color>\n</resources>\n')
