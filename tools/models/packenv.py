# 把場景、道具、圖示縮裁成遊戲用的 WebP（assets/e）。
import os,glob,sys
import numpy as np
from concurrent.futures import ThreadPoolExecutor
from PIL import Image,ImageEnhance
O=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../app/src/main/assets/e'); os.makedirs(O,exist_ok=True)
def tone(im,b,c): a=im.getchannel('A') if im.mode=='RGBA' else None; r=ImageEnhance.Color(ImageEnhance.Brightness(im).enhance(b)).enhance(c); a and r.putalpha(a); return r
def scene(f):
    n=os.path.basename(f)[:-4]
    if n[:3]=='bg_': im=tone(Image.open(f).convert('RGB'),.93,1.06); im.save(f'{O}/{n}.webp',quality=72,method=6)
    else: tone(Image.open(f).convert('RGBA'),1.08,1.1).save(f'{O}/{n}.webp',quality=80,alpha_quality=80,method=6)
def small(f):
    n=os.path.basename(f)[:-4]; ic=n[:2] in('i_','s_'); im=tone(Image.open(f).convert('RGBA'),1.12,1.22 if ic else 1.14); S=im.width; u=(44 if ic else 130)/S
    a=np.array(im); a[a[...,3]<4]=0; im=Image.fromarray(a); x0,y0,x1,y1=im.getbbox(); x0=max(0,x0-1); y0=max(0,y0-1); x1=min(S,x1+1); y1=min(S,y1+1); m=n if ic else 'p_'+n
    dy=0 if ic else 27-(y1*u-85)+2; im.crop((x0,y0,x1,y1)).save(f'{O}/{m}.webp',quality=88,alpha_quality=90,method=6); ox,oy=(22,22) if ic else (65,85)
    return f'{m} {x0*u-ox:.2f} {y0*u-oy+dy:.2f} {(x1-x0)*u:.2f} {(y1-y0)*u:.2f}'
if __name__=='__main__':
    with ThreadPoolExecutor(3) as e: list(e.map(scene,sorted(glob.glob(sys.argv[1]+'/*.png')))); L=list(e.map(small,sorted(glob.glob(sys.argv[2]+'/*.png'))))
    Image.open('nt/night.png').convert('RGB').save(O+'/night.webp',quality=86,method=6); Image.open('nt/day_.png').save(O+'/day.webp',quality=82,method=6); open(O+'/index.txt','w').write('\n'.join(L)+'\n'); print(len(L),sum(os.path.getsize(f) for f in glob.glob(O+'/*'))/1e6,'MB')
